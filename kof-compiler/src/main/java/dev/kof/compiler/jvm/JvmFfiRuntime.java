package dev.kof.compiler.jvm;

/**
 * FFI (R3, TIER 2.1.4/2.1.6): downcall JVM-first via FFM
 * ({@code java.lang.foreign}) para o target JVM. Mantido fora de
 * {@code JvmRuntime} para a regra de ≤500 linhas/classe.
 */
final class JvmFfiRuntime {

    private JvmFfiRuntime() {}

    static String source() {
        // O source gerado é compilado IN-PROCESS (ToolProvider) pelo MESMO JDK
        // que roda o compilador — e o gate de preview em JvmRuntime usa a mesma
        // condição. JDK 21 (FFM preview): Arena.allocateUtf8String(String);
        // JDK 22+ (FFM final, JEP 454): Arena.allocateFrom(String).
        String alloc = Runtime.version().feature() < 22 ? "allocateUtf8String" : "allocateFrom";
        return FORMATTED.formatted(alloc) + JvmFfiCopyRuntime.CHUNK;
    }

    private static final String FORMATTED = """
                public static int kof_ffi_i(String lib, String name, int a) {
                    java.lang.foreign.Arena arena = java.lang.foreign.Arena.ofConfined();
                    try {
                        java.lang.foreign.SymbolLookup lookup = kof_ffi_lookup(lib);
                        java.lang.foreign.Linker linker = java.lang.foreign.Linker.nativeLinker();
                        java.lang.invoke.MethodHandle handle = linker.downcallHandle(
                                lookup.find(name).orElseThrow(),
                                java.lang.foreign.FunctionDescriptor.of(
                                        java.lang.foreign.ValueLayout.JAVA_INT,
                                        java.lang.foreign.ValueLayout.JAVA_INT));
                        return (int) handle.invoke(a);
                    } catch (Throwable t) {
                        throw new InteropError("kof_ffi_i: " + lib + "::" + name + " failed: "
                                + t.getMessage(), t);
                    } finally {
                        arena.close();
                    }
                }

                public static int kof_ffi_si(String lib, String name, String a) {
                    java.lang.foreign.Arena arena = java.lang.foreign.Arena.ofConfined();
                    try {
                        java.lang.foreign.SymbolLookup lookup = kof_ffi_lookup(lib);
                        java.lang.foreign.Linker linker = java.lang.foreign.Linker.nativeLinker();
                        java.lang.invoke.MethodHandle handle = linker.downcallHandle(
                                lookup.find(name).orElseThrow(),
                                java.lang.foreign.FunctionDescriptor.of(
                                        java.lang.foreign.ValueLayout.JAVA_INT,
                                        java.lang.foreign.ValueLayout.ADDRESS));
                        java.lang.foreign.MemorySegment seg = arena.%1$s(a);
                        return (int) handle.invoke(seg);
                    } catch (Throwable t) {
                        throw new InteropError("kof_ffi_si: " + lib + "::" + name + " failed: "
                                + t.getMessage(), t);
                    } finally {
                        arena.close();
                    }
                }

                public static double kof_ffi_dd(String lib, String name, double a) {
                    java.lang.foreign.Arena arena = java.lang.foreign.Arena.ofConfined();
                    try {
                        java.lang.foreign.SymbolLookup lookup = kof_ffi_lookup(lib);
                        java.lang.foreign.Linker linker = java.lang.foreign.Linker.nativeLinker();
                        java.lang.invoke.MethodHandle handle = linker.downcallHandle(
                                lookup.find(name).orElseThrow(),
                                java.lang.foreign.FunctionDescriptor.of(
                                        java.lang.foreign.ValueLayout.JAVA_DOUBLE,
                                        java.lang.foreign.ValueLayout.JAVA_DOUBLE));
                        return (double) handle.invoke(a);
                    } catch (Throwable t) {
                        throw new InteropError("kof_ffi_dd: " + lib + "::" + name + " failed: "
                                + t.getMessage(), t);
                    } finally {
                        arena.close();
                    }
                }

                public static Object kof_ffi(String lib, String name, String sig, Object[] args) {
                    java.lang.foreign.Arena arena = java.lang.foreign.Arena.ofConfined();
                    java.util.ArrayList<Buffer> borrowHolds = new java.util.ArrayList<>();
                    try {
                        java.lang.foreign.SymbolLookup lookup = kof_ffi_lookup(lib);
                        java.lang.foreign.Linker linker = java.lang.foreign.Linker.nativeLinker();
                        char ret = sig.charAt(0);
                        java.lang.foreign.MemoryLayout[] pl =
                                new java.lang.foreign.MemoryLayout[args.length];
                        Object[] real = new Object[args.length];
                        java.util.ArrayList<Object[]> copybacks = new java.util.ArrayList<>();
                        int cur = 1;
                        for (int i = 0; i < args.length; i++) {
                            char c = sig.charAt(cur);
                            if (c == '(') {
                                int j = cur + 1;
                                int depth = 1;
                                StringBuilder inner = new StringBuilder();
                                while (depth > 0) {
                                    char x = sig.charAt(j);
                                    if (x == '(') { depth++; inner.append(x); }
                                    else if (x == ')') { depth--; if (depth > 0) inner.append(x); }
                                    else inner.append(x);
                                    j++;
                                }
                                cur = j;
                                pl[i] = java.lang.foreign.ValueLayout.ADDRESS;
                                real[i] = kof_ffi_upcall(linker, arena, args[i], inner.toString());
                            } else if (c == '@') {
                                // D6-1(A)/3.8b: `record` Kof -> struct C por valor. O
                                // layout e os valores vêm da própria classe do argumento
                                // (RecordComponent); a arena confinada da chamada é a dona
                                // da memória do struct (D6-5).
                                cur++;
                                java.lang.foreign.StructLayout sl = kof_ffi_struct_layout(args[i]);
                                pl[i] = sl;
                                java.lang.foreign.MemorySegment sseg = arena.allocate(sl);
                                kof_ffi_write_struct(sl, sseg, args[i]);
                                real[i] = sseg;
                            } else if (c == 'p' || c == 'P') {
                                // 'p' = BY-VALUE copy-in (o default D6-2 — o C não
                                // altera o array do chamador); 'P' = a fatia
                                // COPY-OUT (o módulo declarou `ownership borrowed` —
                                // o write da C volta pós-retorno, o #1156 face).
                                char e = sig.charAt(cur + 1);
                                cur += 2;
                                pl[i] = java.lang.foreign.ValueLayout.ADDRESS;
                                // D-MEM-FFI-CROSS-FULL face 2: `String[]` -> `char**`
                                // (cada elemento vira um cstr NUL-terminado na arena).
                                // Strings NUNCA fazem copy-back (o C não deve escrever
                                // um cstr imutável).
                                if (e == 'S') {
                                    real[i] = kof_ffi_copy_in_strings(arena, args[i]);
                                } else {
                                    // D6-2 (3.8b fatia 3): o copy-in para a arena
                                    // (sem pinning). O copy-back SÓ para 'P' (o
                                    // módulo borrowed — o write da C volta); o
                                    // 'p' by-value NUNCA copia de volta (o
                                    // contrato D6-2: o C não altera o array).
                                    // O 'H' (a fatia OUT-PARAM) despacha dentro
                                    // de kof_ffi_copy_in (o split do gate-500).
                                    java.lang.foreign.MemorySegment aseg =
                                            kof_ffi_copy_in(arena, args[i], e);
                                    real[i] = aseg;
                                    if (c == 'P') {
                                        copybacks.add(new Object[] { args[i], aseg, e });
                                    }
                                }
                            } else if (c == 'B') {
                                // D6-3 / D-R3-BUFFER: Buffer(U8) INOUT — copy-in
                                // para a arena da chamada; o copy-back acontece
                                // depois do retorno (a vida do buffer e da
                                // linguagem, nunca malloc/free do programador).
                                cur++;
                                pl[i] = java.lang.foreign.ValueLayout.ADDRESS;
                                java.lang.foreign.MemorySegment bseg =
                                        kof_ffi_buffer_in(arena, args[i]);
                                real[i] = bseg;
                                copybacks.add(new Object[] { args[i], bseg });
                                // MEM020 runtime: exclusive writable borrow for
                                // the duration of the FFI call.
                                kof_buffer_borrow_acquire((Buffer) args[i]);
                                borrowHolds.add((Buffer) args[i]);
                            } else if (c == 'H') {
                                // D-R3-3.3: o Handle nominal opaco — o slot JVM
                                // carrega o MemorySegment do downcall anterior
                                // (o mesmo Object volta; o cast é seguro pela
                                // própria cadeia de chamadas). NULL → 0.
                                cur++;
                                pl[i] = java.lang.foreign.ValueLayout.ADDRESS;
                                Object hv = args[i];
                                real[i] = (hv == null)
                                        ? java.lang.foreign.MemorySegment.NULL
                                        : (java.lang.foreign.MemorySegment) hv;
                            } else {
                                cur++;
                                pl[i] = kof_ffi_layout(c);
                                real[i] = (c == 'S') ? arena.%1$s((String) args[i]) : args[i];
                            }
                        }
                        java.lang.foreign.StructLayout retStruct = null;
                        Class<?> retClass = null;
                        if (ret == '@') {
                            // 3.8b fatia 2: retorno struct por valor — o nome binário
                            // do record veio como sufixo `:` do sig.
                            String cls = sig.substring(cur);
                            if (cls.startsWith(":")) cls = cls.substring(1);
                            retClass = Class.forName(cls);
                            retStruct = kof_ffi_struct_layout_of(retClass);
                        }
                        java.lang.foreign.FunctionDescriptor fd = (ret == 'v')
                                ? java.lang.foreign.FunctionDescriptor.ofVoid(pl)
                                : (ret == '@')
                                        ? java.lang.foreign.FunctionDescriptor.of(retStruct, pl)
                                        : java.lang.foreign.FunctionDescriptor.of(kof_ffi_layout(ret), pl);
                        java.lang.invoke.MethodHandle handle = linker.downcallHandle(
                                lookup.find(name).orElseThrow(), fd);
                        if (ret == '@') {
                            // Retorno struct por valor: o handle do Linker recebe um
                            // SegmentAllocator à frente p/ materializar o struct
                            // devolvido (lido logo abaixo, antes de fechar a arena).
                            handle = handle.bindTo(arena);
                        }
                        handle = handle.asSpreader(Object[].class, args.length);
                        Object r = handle.invoke(real);
                        for (Object[] cb : copybacks) {
                            if (cb.length == 3) {
                                // the array copy-out: the segment content returns
                                // to the Java array (the '#1156' face)
                                kof_ffi_copy_out(cb[0],
                                        (java.lang.foreign.MemorySegment) cb[1],
                                        (Character) cb[2]);
                            } else {
                                kof_ffi_buffer_out(cb[0],
                                        (java.lang.foreign.MemorySegment) cb[1]);
                            }
                        }
                        if (ret == 'v') return null;
                        if (ret == '@') {
                            return kof_ffi_read_struct(retStruct,
                                    (java.lang.foreign.MemorySegment) r, retClass);
                        }
                        if (ret == 'S') {
                            java.lang.foreign.MemorySegment seg = (java.lang.foreign.MemorySegment) r;
                            if (seg == null || seg.address() == 0L) {
                                return null;
                            }
                            return seg.reinterpret(Long.MAX_VALUE).getString(0L);
                        }
                        if (ret == 'H') {
                            // D-R3-3.3: o Handle nominal opaco — o segmento cru
                            // volta NO SLOT (o Object opaco); reinterpret para o
                            // reuso como param 'H' em chamadas seguintes.
                            java.lang.foreign.MemorySegment seg = (java.lang.foreign.MemorySegment) r;
                            if (seg == null || seg.address() == 0L) return null;
                            return seg.reinterpret(Long.MAX_VALUE);
                        }
                        return r;
                    } catch (Throwable t) {
                        throw new InteropError("kof_ffi: " + lib + "::" + name + " (" + sig + ") failed: "
                                + t.getMessage(), t);
                    } finally {
                        for (Buffer bh : borrowHolds) kof_buffer_borrow_release(bh);
                        arena.close();
                    }
                }

                public static void kof_ffi_void(String lib, String name, String sig, Object[] args) {
                    kof_ffi(lib, name, sig, args);
                }

                // F2: the library is loaded ONCE per path and the lookup is reused across
                // calls. Loading it into a per-call confined Arena (the old code) released
                // the native library when the arena closed, so a stateful C library
                // (globals/init state) lost its state between Kof calls on the JVM — while
                // Native (link-by-use) persists it. The loader lookup needs no arena.
                static final java.util.Map<String, java.lang.foreign.SymbolLookup> kof_ffi_lookups =
                        new java.util.concurrent.ConcurrentHashMap<>();

                static java.lang.foreign.SymbolLookup kof_ffi_lookup(String lib) {
                    if (lib == null || lib.isEmpty()) {
                        return java.lang.foreign.SymbolLookup.loaderLookup();
                    }
                    String key = kof_ffi_resolve_lib(lib);
                    return kof_ffi_lookups.computeIfAbsent(key, k ->
                            java.lang.foreign.SymbolLookup.libraryLookup(
                                    k, java.lang.foreign.Arena.ofShared()));
                }

                // A10 (01/01/2027): per-target resolution of a PORTABLE library
                // name (no slash, no dot): Linux -> the SONAME from `ldconfig -p`
                // (pcap -> libpcap.so.0.8), macOS -> lib<name>.dylib, Windows ->
                // <name>.dll. Explicit sonames/paths pass through unchanged.
                static String kof_ffi_resolve_lib(String lib) {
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
                        for (String line : out.split("\\n")) {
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

                static java.lang.foreign.ValueLayout kof_ffi_layout(char c) {
                    return switch (c) {
                        case 'i' -> java.lang.foreign.ValueLayout.JAVA_INT;
                        case 'j' -> java.lang.foreign.ValueLayout.JAVA_LONG;
                        case 'f' -> java.lang.foreign.ValueLayout.JAVA_FLOAT;
                        case 'd' -> java.lang.foreign.ValueLayout.JAVA_DOUBLE;
                        case 'b' -> java.lang.foreign.ValueLayout.JAVA_BOOLEAN;
                        case 'S', 'H' -> java.lang.foreign.ValueLayout.ADDRESS;
                        default -> throw new IllegalArgumentException("bad ffi layout char: " + c);
                    };
                }

                // D6-1(A)/3.8b: layout FFM de um `record` Kof com campos escalares
                // (numérico/bool). O struct atravessa POR VALOR (o Linker classifica
                // pela StructLayout) — sem refatorar a ABI escalar.
                // §762: o offset C do k-esimo campo, calculado pela MESMA regra do
                // layout (alinhamento por membro). Nao da para usar
                // PathElement.groupElement(k) porque o layout agora carrega membros
                // de PADDING explicitos — o grupo k deixaria de ser o campo k.
                static long kof_ffi_field_offset(java.lang.reflect.RecordComponent[] cs, int k) {
                    long off = 0;
                    for (int i = 0; i <= k; i++) {
                        java.lang.foreign.MemoryLayout m = kof_ffi_field_layout(cs[i].getType());
                        long a = m.byteAlignment();
                        long gap = java.lang.Math.floorMod(-off, a);
                        off += gap;
                        if (i == k) return off;
                        off += m.byteSize();
                    }
                    return off;
                }

                static java.lang.foreign.StructLayout kof_ffi_struct_layout(Object rec) {
                    return kof_ffi_struct_layout_of(rec.getClass());
                }

                static java.lang.foreign.StructLayout kof_ffi_struct_layout_of(Class<?> cls) {
                    java.lang.reflect.RecordComponent[] cs = cls.getRecordComponents();
                    // §762: a ABI C paddinga o struct em DOIS lugares — ENTRE os
                    // campos (cada membro começa no múltiplo do seu alinhamento;
                    // ex. {_Bool,int} põe o int em 4) e na CAUDA (até o alinhamento
                    // do maior membro). O FFM exige o layout com os offsets/size
                    // exatos, então os dois paddings entram EXPLÍCITOS. Sem o
                    // interno, `MemoryLayout.structLayout` rejeita i1 seguido de i4
                    // ("Invalid alignment constraint").
                    java.util.List<java.lang.foreign.MemoryLayout> lp =
                            new java.util.ArrayList<>(cs.length + 2);
                    long off = 0;
                    long align = 1;
                    for (java.lang.reflect.RecordComponent c : cs) {
                        java.lang.foreign.MemoryLayout m = kof_ffi_field_layout(c.getType());
                        long a = m.byteAlignment();
                        long gap = java.lang.Math.floorMod(-off, a);
                        if (gap > 0) {
                            lp.add(java.lang.foreign.MemoryLayout.paddingLayout(gap));
                            off += gap;
                        }
                        lp.add(m);
                        off += m.byteSize();
                        if (a > align) align = a;
                    }
                    long padded = (off + align - 1) / align * align;
                    if (padded > off) {
                        lp.add(java.lang.foreign.MemoryLayout.paddingLayout(padded - off));
                    }
                    return java.lang.foreign.MemoryLayout.structLayout(
                            lp.toArray(new java.lang.foreign.MemoryLayout[0]));
                }

                // 3.8b fatia 2: lê o struct devolvido POR VALOR e reconstrói o
                // `record` Kof pelo construtor canônico (componentes na ordem do
                // RecordComponent — a mesma ordem do layout). Leitura imediata: o
                // segmento devolvido pelo Linker só é válido logo após o downcall.
                static Object kof_ffi_read_struct(java.lang.foreign.StructLayout sl,
                        java.lang.foreign.MemorySegment seg, Class<?> cls) throws Throwable {
                    java.lang.reflect.RecordComponent[] cs = cls.getRecordComponents();
                    Class<?>[] types = new Class<?>[cs.length];
                    Object[] vals = new Object[cs.length];
                    for (int k = 0; k < cs.length; k++) {
                        types[k] = cs[k].getType();
                        long off = kof_ffi_field_offset(cs, k);   // §762
                        vals[k] = kof_ffi_read_field(seg, off, types[k]);
                    }
                    java.lang.reflect.Constructor<?> ctor = cls.getDeclaredConstructor(types);
                    ctor.setAccessible(true);
                    return ctor.newInstance(vals);
                }

                static Object kof_ffi_read_field(java.lang.foreign.MemorySegment seg,
                        long off, Class<?> t) {
                    if (t == int.class || t == Integer.class) {
                        return seg.get(java.lang.foreign.ValueLayout.JAVA_INT, off);
                    }
                    if (t == long.class || t == Long.class) {
                        return seg.get(java.lang.foreign.ValueLayout.JAVA_LONG, off);
                    }
                    if (t == float.class || t == Float.class) {
                        return seg.get(java.lang.foreign.ValueLayout.JAVA_FLOAT, off);
                    }
                    if (t == double.class || t == Double.class) {
                        return seg.get(java.lang.foreign.ValueLayout.JAVA_DOUBLE, off);
                    }
                    if (t == boolean.class || t == Boolean.class) {
                        return seg.get(java.lang.foreign.ValueLayout.JAVA_BOOLEAN, off);
                    }
                    throw new IllegalArgumentException("ffi struct: unsupported field type " + t);
                }

                static java.lang.foreign.MemoryLayout kof_ffi_field_layout(Class<?> t) {
                    if (t == int.class || t == Integer.class) return java.lang.foreign.ValueLayout.JAVA_INT;
                    if (t == long.class || t == Long.class) return java.lang.foreign.ValueLayout.JAVA_LONG;
                    if (t == float.class || t == Float.class) return java.lang.foreign.ValueLayout.JAVA_FLOAT;
                    if (t == double.class || t == Double.class) return java.lang.foreign.ValueLayout.JAVA_DOUBLE;
                    if (t == boolean.class || t == Boolean.class) return java.lang.foreign.ValueLayout.JAVA_BOOLEAN;
                    throw new IllegalArgumentException("ffi struct: unsupported field type " + t);
                }

                static void kof_ffi_write_struct(java.lang.foreign.StructLayout sl,
                        java.lang.foreign.MemorySegment seg, Object rec) throws Throwable {
                    java.lang.reflect.RecordComponent[] cs = rec.getClass().getRecordComponents();
                    for (int k = 0; k < cs.length; k++) {
                        Object v = cs[k].getAccessor().invoke(rec);
                        long off = kof_ffi_field_offset(cs, k);
                        Class<?> t = cs[k].getType();
                        if (t == int.class || t == Integer.class) {
                            seg.set(java.lang.foreign.ValueLayout.JAVA_INT, off, ((Integer) v).intValue());
                        } else if (t == long.class || t == Long.class) {
                            seg.set(java.lang.foreign.ValueLayout.JAVA_LONG, off, ((Long) v).longValue());
                        } else if (t == float.class || t == Float.class) {
                            seg.set(java.lang.foreign.ValueLayout.JAVA_FLOAT, off, ((Float) v).floatValue());
                        } else if (t == double.class || t == Double.class) {
                            seg.set(java.lang.foreign.ValueLayout.JAVA_DOUBLE, off, ((Double) v).doubleValue());
                        } else if (t == boolean.class || t == Boolean.class) {
                            seg.set(java.lang.foreign.ValueLayout.JAVA_BOOLEAN, off, ((Boolean) v).booleanValue());
                        } else {
                            throw new IllegalArgumentException("ffi struct: unsupported field type " + t);
                        }
                    }
                }

                // D-MEM-FFI-CROSS-FULL face 2: `String[]` -> `char**`. Cada String
                // vira um cstr NUL-terminado na arena da chamada (mesma forma do
                // escalar 'S') e um array de ADDRESS recebe os ponteiros; null -> 0.
                static java.lang.foreign.MemorySegment kof_ffi_copy_in_strings(
                        java.lang.foreign.Arena arena, Object arr) {
                    int n = java.lang.reflect.Array.getLength(arr);
                    java.lang.foreign.MemorySegment seg = arena.allocate(
                            java.lang.foreign.ValueLayout.ADDRESS, n == 0 ? 1 : n);
                    for (int i = 0; i < n; i++) {
                        String s = (String) java.lang.reflect.Array.get(arr, i);
                        if (s != null) {
                            seg.setAtIndex(java.lang.foreign.ValueLayout.ADDRESS, i,
                                    arena.%1$s(s));
                        }
                    }
                    return seg;
                }



                // D6-2 (3.8b fatia 3): o copy-in (e os demais helpers de cópia)
                // vive em JvmFfiCopyRuntime.CHUNK (o split do gate-500; o 'H' da
                // fatia OUT-PARAM despacha lá dentro).



                // Callback/upcall (R3, 3.4): um valor de função Kof (objeto que
                // implementa a interface sintética `invoke(...)`) vira ponteiro de
                // função C. A interface do Kof é ESPECIALIZADA (ex. int invoke(int,int)),
                // então o `unreflect` já dá um MethodHandle de carrier unboxed; o
                // `.asType(mt)` é o bridge (no-op quando o tipo bate). O stub vive na
                // arena da chamada → só callback SÍNCRONO/não-escapante (medido em C1).
                static java.lang.foreign.MemorySegment kof_ffi_upcall(
                        java.lang.foreign.Linker linker, java.lang.foreign.Arena arena,
                        Object closure, String inner) throws Throwable {
                    char rb = inner.charAt(0);
                    int arity = inner.length() - 1;
                    java.lang.foreign.MemoryLayout[] il =
                            new java.lang.foreign.MemoryLayout[arity];
                    // carrier NATIVO do stub (ADDRESS -> MemorySegment) e carrier do
                    // invoke Kof (String -> java.lang.String). Só divergem nos 'S'.
                    Class<?>[] up = new Class<?>[arity];
                    Class<?>[] cb = new Class<?>[arity];
                    int[] strPos = new int[arity];
                    int ns = 0;
                    for (int k = 0; k < arity; k++) {
                        char c = inner.charAt(k + 1);
                        il[k] = kof_ffi_layout(c);
                        if (c == 'S') {
                            up[k] = java.lang.foreign.MemorySegment.class;
                            cb[k] = String.class;
                            strPos[ns++] = k;
                        } else {
                            up[k] = kof_ffi_carrier(c);
                            cb[k] = kof_ffi_carrier(c);
                        }
                    }
                    // Retorno do invoke Kof (String → java.lang.String) e do stub
                    // nativo (String → ADDRESS). Só divergem quando rb == 'S'
                    // (M1 unidade-4 face S: o char* do retorno é alocado na arena).
                    Class<?> rret = (rb == 'S') ? String.class : kof_ffi_carrier(rb);
                    Class<?> upRet = (rb == 'S')
                            ? java.lang.foreign.MemorySegment.class : rret;
                    java.lang.invoke.MethodType cbMt =
                            java.lang.invoke.MethodType.methodType(rret, cb);
                    java.lang.invoke.MethodType upMt =
                            java.lang.invoke.MethodType.methodType(upRet, up);
                    java.lang.reflect.Method m = null;
                    for (java.lang.reflect.Method cand : closure.getClass().getMethods()) {
                        if (cand.getName().equals("invoke")
                                && cand.getParameterCount() == arity) {
                            m = cand;
                            break;
                        }
                    }
                    if (m == null) {
                        throw new InteropError("kof_ffi: callback "
                                + closure.getClass().getName()
                                + " has no arity-" + arity + " invoke()");
                    }
                    java.lang.invoke.MethodHandles.Lookup lookup =
                            java.lang.invoke.MethodHandles.lookup();
                    java.lang.invoke.MethodHandle mh =
                            lookup.unreflect(m).bindTo(closure).asType(cbMt);
                    if (ns > 0) {
                        // fronteira ADDRESS->String do upcall: o C entrega um `char*`;
                        // o invoke Kof deve ver um String (reinterpret+getString, como
                        // no downcall). Sem filtro p/ callback só-primitivo (no-op).
                        java.lang.invoke.MethodHandle cstr = lookup.findStatic(
                                lookup.lookupClass(), "kof_ffi_cstr",
                                java.lang.invoke.MethodType.methodType(String.class,
                                        java.lang.foreign.MemorySegment.class));
                        for (int p = 0; p < ns; p++) {
                            mh = java.lang.invoke.MethodHandles.filterArguments(mh, strPos[p], cstr);
                        }
                    }
                    if (rb == 'S') {
                        // fronteira String->ADDRESS do RETORNO: o `invoke` devolve um
                        // String Kof; o C espera um `char*` NUL-terminado. Copia na
                        // arena da chamada (síncrono/não-escapante, o mesmo contrato
                        // da face de arg; a arena fecha no fim do call).
                        java.lang.invoke.MethodHandle retc = lookup.findStatic(
                                lookup.lookupClass(), "kof_ffi_ret_cstr",
                                java.lang.invoke.MethodType.methodType(
                                        java.lang.foreign.MemorySegment.class,
                                        java.lang.foreign.Arena.class, String.class))
                                .bindTo(arena);
                        mh = java.lang.invoke.MethodHandles.filterReturnValue(mh, retc);
                    }
                    mh = mh.asType(upMt);
                    java.lang.foreign.FunctionDescriptor fd = (rb == 'v')
                            ? java.lang.foreign.FunctionDescriptor.ofVoid(il)
                            : java.lang.foreign.FunctionDescriptor.of(kof_ffi_layout(rb), il);
                    return linker.upcallStub(mh, fd, arena);
                }

                // char* (ADDRESS) entregue por C no callback -> String UTF-8; NULL vira
                // null (nunca um segfault silencioso). Espelha a leitura do downcall.
                public static String kof_ffi_cstr(java.lang.foreign.MemorySegment seg) {
                    if (seg == null || seg.address() == 0L) return null;
                    return seg.reinterpret(java.lang.Long.MAX_VALUE).getString(0L);
                }

                // String devolvido pelo invoke Kof -> char* NUL-terminado na arena da
                // chamada (M1 unidade-4 face S). NULL vira o ponteiro nulo (o C vê
                // NULL, como no downcall). O buffer vive até a arena fechar no fim do
                // call — contrato síncrono/não-escapante.
                public static java.lang.foreign.MemorySegment kof_ffi_ret_cstr(
                        java.lang.foreign.Arena arena, String s) {
                    if (s == null) return java.lang.foreign.MemorySegment.NULL;
                    return arena.%1$s(s);
                }

                static Class<?> kof_ffi_carrier(char c) {
                    return switch (c) {
                        case 'i' -> int.class;
                        case 'j' -> long.class;
                        case 'f' -> float.class;
                        case 'd' -> double.class;
                        case 'b' -> boolean.class;
                        case 'v' -> void.class;
                        default -> throw new IllegalArgumentException("bad ffi carrier char: " + c);
                    };
                }

    """;
}