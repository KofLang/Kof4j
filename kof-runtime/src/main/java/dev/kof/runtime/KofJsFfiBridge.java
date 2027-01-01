package dev.kof.runtime;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.ArrayList;
import java.util.List;

/**
 * FFI (R3, fatia 3.6-F1): downcall no host do runner GraalJS/node — o runner É uma
 * JVM com {@code java.lang.foreign}, então o mesmo bridge que o target JVM usa pode
 * servir o alvo JS (browser não pode {@code dlopen} → fica {@code FFI002} honesto, R7).
 *
 * <p>Paridade por construção com o runtime JVM gerado por
 * {@code JvmFfiRuntime.kof_ffi}: MESMA codificação de assinatura (chars
 * {@code i/j/f/d/b/S} de parâmetro e {@code v}/{@code i}/{@code j}/{@code f}/{@code d}/
 * {@code b}/{@code S} de retorno), MESMO {@code ValueLayout}, mesmo {@code asSpreader}
 * sobre o {@code Object[]} boxado e mesma leitura de {@code char*} de volta
 * ({@code getString} após {@code reinterpret} com guard de NULL). Uma String
 * retornada é lida do ponteiro nativo; {@code void} devolve {@code null}.
 *
 * <p><b>Estado 21/09:</b> o gate do JS está aberto para escalares + callbacks
 * (3.4-C3) e, desde o bridge de struct (D6-1/3.8b), para {@code record} de campos
 * escalares passado POR VALOR — token {@code @<n><chars>} ({@link #structCharsAt}):
 * o {@code KofJsFfiMarshal} empacota os campos (via {@code __kof_ffi_fields} do
 * record) num {@code MemorySegment} da arena da chamada (D6-5) e aqui o
 * {@code StructLayout} entra no descriptor, idêntico ao caminho reflexivo do
 * {@code JvmFfiRuntime}. Desde 21/09 o array escalar {@code T[]} (token
 * {@code p<elem>}, D6-2) e o out-buffer {@code Buffer(U8)} INOUT (token
 * {@code B}, D6-3) também entram por ponteiro {@code ADDRESS}. Desde 21/09 o
 * struct de RETORNO também binda: o token {@code @<n><chars>} no índice 0 traz o
 * layout, o {@link #call} materializa o struct devolvido por valor na arena da
 * chamada e devolve os campos (ordem de declaração) num {@code Object[]} que o
 * guest reconstrói via {@code __kof_ffi_from} — paridade com o
 * {@code kof_ffi_read_struct} do JVM. O gate cobre JVM+JS; Native fica
 * {@code FFI001} (R6, nunca stub silencioso).
 */
public final class KofJsFfiBridge {

    private KofJsFfiBridge() {
    }

    /**
     * The native library is loaded ONCE per path and its lookup is reused across
     * calls. The old code loaded it into the per-call confined {@link Arena},
     * whose {@code close()} released the library and reset its globals, so a
     * stateful C library lost its state between Kof calls on the JS host — while
     * Native (link-by-use) persists it. The lookup arena is shared and never
     * closed; the per-call arena still owns the argument/return memory.
     */
    private static final java.util.Map<String, SymbolLookup> LOOKUPS =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static SymbolLookup lookupFor(String lib) {
        if (lib == null || lib.isEmpty()) {
            return SymbolLookup.loaderLookup();
        }
        String key = resolveLib(lib);
        return LOOKUPS.computeIfAbsent(key, k -> SymbolLookup.libraryLookup(k, Arena.ofShared()));
    }

    /** A10 (01/01/2027): per-target resolution of a PORTABLE library name (no
     *  slash, no dot): Linux -> the SONAME from the ldconfig cache (pcap ->
     *  libpcap.so.0.8), macOS -> lib&lt;name&gt;.dylib, Windows ->
     *  &lt;name&gt;.dll; explicit sonames/paths pass through. Same rule as
     *  FfiLibraryResolve.forHost and the JVM generated runtime. */
    static String resolveLib(String lib) {
        if (lib == null || lib.isEmpty()) return lib;
        if (lib.indexOf('/') >= 0 || lib.indexOf('.') >= 0) return lib;
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("mac")) return "lib" + lib + ".dylib";
        if (os.contains("win")) return lib + ".dll";
        String out = null;
        for (String cmd : new String[]{"/sbin/ldconfig", "/usr/sbin/ldconfig", "ldconfig"}) {
            try {
                Process pr = new ProcessBuilder(cmd, "-p").redirectErrorStream(true).start();
                String o2 = new String(pr.getInputStream().readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8);
                if (pr.waitFor() == 0 && !o2.isBlank()) { out = o2; break; }
            } catch (Exception ignored) { }
        }
        if (out != null) {
            String prefix = "lib" + lib + ".so";
            String fallback = null;
            for (String line : out.split("\n")) {
                String t = line.trim();
                if (!t.startsWith(prefix)) continue;
                int sp = t.indexOf(' ');
                if (sp < 0) continue;
                String soname = t.substring(0, sp);
                if (soname.length() > prefix.length()) {
                    char c = soname.charAt(prefix.length());
                    if (c != '.' && !Character.isDigit(c)) continue;
                }
                if (t.contains("x86-64") || t.contains("x86_64")) return soname;
                if (fallback == null) fallback = soname;
            }
            if (fallback != null) return fallback;
        }
        return "lib" + lib + ".so";
    }

    public static Object call(String lib, String name, String sig, Object[] args) {
        Arena arena = Arena.ofConfined();
        try {
            SymbolLookup lookup = lookupFor(lib);
            Linker linker = Linker.nativeLinker();
            char ret = sig.charAt(0);
            StructLayout retStruct = null;
            String retChars = null;
            int cur = 1;
            if (ret == '@') {
                // Retorno struct por valor: o sig JS carrega os chars do layout
                // (`@<n><chars>`); o cursor de params começa depois do token.
                int[] ref = { 0 };
                retChars = structCharsAt(sig, ref);
                cur = ref[0];
                retStruct = structLayout(retChars);
            }
            MemoryLayout[] pl = new MemoryLayout[args.length];
            Object[] real = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                char c = sig.charAt(cur);
                if (c == '(') {
                    // callback (R3, 3.4-C3): token "(<ret><params>)" aninhado; o stub
                    // MemorySegment já vem pronto em args[i] (montado pelo KofJsRunner).
                    int j = cur + 1;
                    int depth = 1;
                    while (depth > 0) {
                        char x = sig.charAt(j);
                        if (x == '(') depth++;
                        else if (x == ')') depth--;
                        j++;
                    }
                    cur = j;
                    pl[i] = ValueLayout.ADDRESS;
                    real[i] = args[i];
                } else if (c == 'p' || c == 'P') {
                    // 'p' = D6-2/3.8b fatia 3 (bridge JS): array escalar -> `ptr`
                    // C; o Marshal já copiou os elementos para a arena da chamada.
                    // 'P' = a fatia COPY-OUT (o #1156 face, o módulo borrowed): o
                    // Marshal registra o copy-back element-typed — o downcall é o
                    // MESMO `ptr` C.
                    cur += 2;
                    pl[i] = ValueLayout.ADDRESS;
                    real[i] = args[i];
                } else if (c == 'B') {
                    // D6-3/D-R3-BUFFER (bridge JS 21/09): `Buffer(U8)` INOUT -> `ptr`
                    // C; o Marshal copiou os bytes para a arena da chamada e faz o
                    // copy-back depois do downcall (espelho de kof_ffi_buffer_in/out).
                    cur++;
                    pl[i] = ValueLayout.ADDRESS;
                    real[i] = args[i];
                } else if (c == '@') {
                    // D6-1/3.8b (bridge JS 21/09): `record` Kof -> struct C por
                    // valor. O Marshal JÁ empacotou os campos num MemorySegment
                    // da arena da chamada (D6-5); aqui só o layout entra no
                    // descriptor — espelho do `pl[i] = sl` do JvmFfiRuntime.
                    int[] ref = { cur };
                    String chars = structCharsAt(sig, ref);
                    cur = ref[0];
                    pl[i] = structLayout(chars);
                    real[i] = args[i];
                } else if (c == 'H') {
                    // D-R3-3.3 / A9 (01/01/2027): the opaque Handle — the guest
                    // carries the MemorySegment returned by a previous 'H' call;
                    // null -> NULL. Mirror of JvmFfiRuntime kof_ffi's 'H' branch.
                    cur++;
                    pl[i] = ValueLayout.ADDRESS;
                    real[i] = (args[i] == null) ? MemorySegment.NULL : args[i];
                } else {
                    cur++;
                    pl[i] = layout(c);
                    real[i] = (c == 'S') ? arena.allocateFrom((String) args[i]) : args[i];
                }
            }
            FunctionDescriptor fd = (ret == 'v')
                    ? FunctionDescriptor.ofVoid(pl)
                    : (ret == '@')
                            ? FunctionDescriptor.of(retStruct, pl)
                            : FunctionDescriptor.of(layout(ret), pl);
            MethodHandle handle = linker.downcallHandle(
                    lookup.find(name).orElseThrow(), fd);
            if (ret == '@') {
                // Struct devolvido por valor: o Linker materializa na arena da
                // chamada (arg SegmentAllocator à frente) — lido logo abaixo.
                handle = handle.bindTo(arena);
            }
            handle = handle.asSpreader(Object[].class, args.length);
            Object r = handle.invoke(real);
            if (ret == 'v') {
                return null;
            }
            if (ret == '@') {
                return readStruct((MemorySegment) r, retChars);
            }
            if (ret == 'S') {
                MemorySegment seg = (MemorySegment) r;
                if (seg == null || seg.address() == 0L) {
                    return null;
                }
                return seg.reinterpret(Long.MAX_VALUE).getString(0L);
            }
            if (ret == 'H') {
                // A9 (01/01/2027): the opaque Handle — the raw segment goes back
                // as the host object (NULL -> null), reusable as a 'H' param.
                MemorySegment seg = (MemorySegment) r;
                if (seg == null || seg.address() == 0L) return null;
                return seg.reinterpret(Long.MAX_VALUE);
            }
            return r;
        } catch (Throwable t) {
            throw new RuntimeException("kof_ffi: " + lib + "::" + name + " (" + sig + ") failed: "
                    + t.getMessage(), t);
        } finally {
            arena.close();
        }
    }

    public static void callVoid(String lib, String name, String sig, Object[] args) {
        call(lib, name, sig, args);
    }

    /**
     * Lê os campos do struct devolvido por valor (ordem de declaração) num
     * {@code Object[]} — o guest reconstrói o record via {@code __kof_ffi_from}
     * (paridade com o {@code kof_ffi_read_struct} reflexivo do JVM). Os offsets
     * vêm do MESMO {@link #structLayout} que gerou o descriptor (CodeQL #1165:
     * `fieldOffset` reconstrói o mesmo padding a partir só de `chars`, entao o
     * StructLayout em si nunca entra aqui — ficou no param por simetria com o
     * `structLayout(retChars)` que o chamador já tinha à mão).
     */
    private static Object[] readStruct(MemorySegment seg, String chars) {
        Object[] out = new Object[chars.length()];
        for (int k = 0; k < chars.length(); k++) {
            long off = fieldOffset(chars, k);   // §762
            out[k] = switch (chars.charAt(k)) {
                case 'i' -> seg.get(ValueLayout.JAVA_INT, off);
                case 'j' -> seg.get(ValueLayout.JAVA_LONG, off);
                case 'f' -> seg.get(ValueLayout.JAVA_FLOAT, off);
                case 'd' -> seg.get(ValueLayout.JAVA_DOUBLE, off);
                case 'b' -> seg.get(ValueLayout.JAVA_BOOLEAN, off);
                default -> throw new IllegalArgumentException(
                        "ffi: bad struct return field char: " + chars.charAt(k));
            };
        }
        return out;
    }

    static ValueLayout layout(char c) {
        return switch (c) {
            case 'i' -> ValueLayout.JAVA_INT;
            case 'j' -> ValueLayout.JAVA_LONG;
            case 'f' -> ValueLayout.JAVA_FLOAT;
            case 'd' -> ValueLayout.JAVA_DOUBLE;
            case 'b' -> ValueLayout.JAVA_BOOLEAN;
            case 'S', 'H' -> ValueLayout.ADDRESS;
            default -> throw new IllegalArgumentException("bad ffi layout char: " + c);
        };
    }

    /**
     * Token de struct por valor no sig do JS: {@code '@'} + TAMANHO decimal +
     * chars do layout (ex. {@code @2ij}) — o prefixo de tamanho elimina a
     * ambiguidade com o escalar seguinte. Avança {@code cur[0]} para depois do
     * token. O retorno {@code @:Nome} nunca chega aqui (o gate do JS mantém
     * struct de retorno em {@code FFI002}).
     */
    static String structCharsAt(String sig, int[] cur) {
        int j = cur[0] + 1;
        int len = 0;
        while (j < sig.length() && Character.isDigit(sig.charAt(j))) {
            len = len * 10 + (sig.charAt(j) - '0');
            j++;
        }
        if (len <= 0 || j + len > sig.length()) {
            throw new IllegalArgumentException("bad ffi struct token at " + cur[0] + ": " + sig);
        }
        cur[0] = j + len;
        return sig.substring(j, j + len);
    }

    /**
     * StructLayout C a partir dos chars dos campos — mesmos ValueLayout do JVM,
     * inclusive o padding de cauda: a ABI C arredonda o struct até o alinhamento
     * do maior membro e o FFM exige esse tamanho exato (ex. {long,double,int} =
     * 24, não 20) — espelho de {@code kof_ffi_struct_layout_of} do JVM.
     */
    static StructLayout structLayout(String chars) {
        // §762: a ABI C paddinga o struct ENTRE os campos (cada membro começa no
        // múltiplo do seu alinhamento; ex. {_Bool,int} põe o int em 4) e na CAUDA.
        // Os dois paddings entram EXPLÍCITOS: sem o interno,
        // MemoryLayout.structLayout rejeita i1 seguido de i4.
        String cs = (chars == null || chars.startsWith(":")) ? "" : chars;
        List<MemoryLayout> members = new ArrayList<>(cs.length() + 2);
        long off = 0;
        long align = 1;
        for (int k = 0; k < cs.length(); k++) {
            MemoryLayout m = layout(cs.charAt(k));
            long a = m.byteAlignment();
            long gap = Math.floorMod(-off, a);
            if (gap > 0) {
                members.add(MemoryLayout.paddingLayout(gap));
                off += gap;
            }
            members.add(m);
            off += m.byteSize();
            if (a > align) align = a;
        }
        long padded = (off + align - 1) / align * align;
        if (padded > off) members.add(MemoryLayout.paddingLayout(padded - off));
        return MemoryLayout.structLayout(members.toArray(new MemoryLayout[0]));
    }

    /** §762: o offset C do k-ésimo campo (o layout carrega padding explícito, então
     *  {@code PathElement.groupElement(k)} deixaria de ser o campo k). */
    static long fieldOffset(String chars, int k) {
        String cs = (chars == null || chars.startsWith(":")) ? "" : chars;
        long off = 0;
        for (int i = 0; i <= k && i < cs.length(); i++) {
            MemoryLayout m = layout(cs.charAt(i));
            long a = m.byteAlignment();
            off += Math.floorMod(-off, a);
            if (i == k) return off;
            off += m.byteSize();
        }
        return off;
    }
}
