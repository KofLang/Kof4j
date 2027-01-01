package dev.kof.compiler.nat;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Issue #97 / S-4.1 (T1a.3): o mapa de PEÇAS do runtime nativo riscv64
 * (espelho riscv de {@link RuntimeSlices}, que cobre o x86 — S-2).
 *
 * <p>O runtime riscv NÃO é uma sequência de chamadas de emissão como o x86:
 * são 48 constantes {@code String} ({@code NativeRiscvAsmRt0.RISCV_RUNTIME_ASM_0}
 * … {@code NativeRiscvAsmRtB39.RISCV_RUNTIME_ASM_B_39}, Strn0/1, Mapset0/1/2)
 * concatenadas em {@code NativeRiscvAsm} e anexadas como bloco único pelo
 * {@code NativeArchEmitter} (riscv direto; aarch64 traduz a concatenação
 * inteira — podar aqui vale p/ os 2 alvos). A ORDEM é derivada do fonte de
 * produção (parse de {@code NativeRiscvAsm.java} na ordem das ocorrências
 * {@code NativeRiscvAsmXxx.CONST}), nunca transcrita: reordenar as concatenações
 * sem atualizar nada → o teste de paridade byte-a-byte quebra.
 *
 * <p>Diferenças riscv medidas (12/09) — o modelo é MAIS simples que o x86:
 * <ul>
 *   <li>0 homônimos {@code .L} entre peças (cada fatia B* namespaceia os
 *       rótulos próprios — a disciplina dos ports);</li>
 *   <li>33 arestas {@code .L} cross-peça distintas (o fecho UNIFICADO kof∪.L continua
 *       obrigatório — a lição da S-2.5 vale aqui também);</li>
 *   <li>1 externo program-side ({@code kof_super_table}), 0 locais do programa.</li>
 * </ul>
 *
 * <p>DRY com {@link RuntimeSlices}: os padrões/BFS são copiados, não extraídos,
 * para NÃO tocar no modelo x86 byte-provado das S-2/S-3 (fila ≤500 tem a
 * extração dum engine compartilhado como follow-up).
 */
public final class RiscvSlices {

    private RiscvSlices() {}

    /** Uma peça: classe dona + campo-constante + texto. Mesma forma do
     *  {@link RuntimeSlices.Slice} (method = nome do campo). */
    public record Piece(int index, String className, String field,
                        String text, Set<String> provides, Set<String> needs,
                        Set<String> localProvides, Set<String> localNeeds) {}

    /** S-4.2: o runtime riscv define ALSO símbolos de método sem prefixo kof_
     *  (String_compareTo/String_hashCode/String_equals, kdv_epoch/kdv_valid,
     *  _kof_heap/_kof_strings_joinWords) chamados pelo lowering do programa E
     *  entre peças. O modelo kof-only da S-4.1 ficou CEGO a eles: a poda
     *  removeu a peça-dona (undefined reference no ld — 4 testes riscv + 4
     *  aarch pegos na prova). GLOBL_ANY/LABEL_ANY capturam o vocabulário
     *  completo; IDENT_REF casa tokens do texto e o fecho/seed só aceita um
     *  token não-kof se ele está no vocabulário (super-inclusão é segura:
     *  falso-positivo em string-literal do usuário só mantém peça extra;
     *  falso-negativo de call site real é impossível). */
    private static final Pattern GLOBL_ANY =
            Pattern.compile("(?m)^\\s*\\.globl\\s+([A-Za-z_]\\w*)");
    private static final Pattern LABEL_ANY =
            Pattern.compile("(?m)^\\s*([A-Za-z_]\\w*):");
    private static final Pattern IDENT_REF =
            Pattern.compile("(?<![\\w.])([A-Za-z_]\\w*)");
    private static final Pattern LOCAL_DEF =
            Pattern.compile("(?m)^\\s*(\\.L\\w+):");
    private static final Pattern LOCAL_REF =
            Pattern.compile("(?<![\\w.])(\\.L\\w+)\\b");
    private static final Pattern ASM_COMMENT = Pattern.compile("(?m)#.*$");
    /** Ocorrências de {@code NativeRiscvAsmXxx.CONST} no fonte agregador,
     *  na ordem em que aparecem — É a ordem de concatenação de produção. */
    private static final Pattern PIECE_REF =
            Pattern.compile("NativeRiscvAsm(\\w+)\\.(RISCV_[A-Z0-9_]+)\\b");

    /** Externos definidos pelo caminho de programa (medido 12/09: o runtime
     *  riscv referencia exatamente este; ver teste de needs órfãos). */
    public static Set<String> programSideSymbols() {
        // row 10 (27/09): `pow` é externo LIBRESOLVIDO (libm) — o needs da peça
        // kof_math_pow (NativeRiscvAsmMathPow) aponta p/ ele; entra por `-lm`
        // só-por-uso. Nunca é definido pelo runtime, então é nó externo.
        // MATH-TRIG (01/01/2027): sin/cos/tan/asin/acos/atan/atan2 são mais
        // externos LIBRESOLVIDOS (libm) — o needs da peça kof_math_sin... aponta
        // p/ eles; entram por `-lm` só-por-uso, nunca definidos pelo runtime.
        return Set.of("kof_super_table", "kof_tostring_table", "kof_equals_table", "kof_hashcode_table", "pow", "log", "exp",
                "sin", "cos", "tan", "asin", "acos", "atan", "atan2");
    }

    /** O runtime riscv NÃO referencia rótulos `.L` do programa (medido 12/09:
     *  órfãos = ∅). Mantido p/ simetria com o modelo x86.
     *
     *  <p>G-3 (15/09): o mark conservador passou a varrer as raízes estáticas
     *  emitidas pelo NativeArchEmitter no .data do programa — os rótulos
     *  LOCAIS `.Lkof_heap_root_start`/`.Lkof_heap_root_end` (espelho riscv do
     *  `kof_heap_root_start` x86, mas `.L` p/ não inchar o .symtab — a lição
     *  do G-1 no ArtifactSizeTest). Eles são program-side: o emitter define-os
     *  e o runtime apenas os lê (a BFS de poda do keepForProgramText não pode
     *  podar a peça-dona nem marcar labels como órfãos que já existem no asm
     *  do programa). */
    public static Set<String> programSideLocals() {
        return Set.of(".Lkof_heap_root_start", ".Lkof_heap_root_end");
    }

    private static volatile List<Piece> cached;

    public static List<Piece> pieces() {
        List<Piece> s = cached;
        if (s == null) {
            synchronized (RiscvSlices.class) {
                s = cached;
                if (s == null) {
                    s = build();
                    cached = s;
                }
            }
        }
        return s;
    }

    /** Concatenação de TODAS as peças — byte-a-byte o bloco que o
     *  NativeArchEmitter anexa hoje. */
    public static String renderRuntime() {
        StringBuilder sb = new StringBuilder();
        for (Piece p : pieces()) sb.append(p.text());
        return sb.toString();
    }

    private static final Pattern SECTION_DIR =
            Pattern.compile("^\\.section\\s+(\\S+)|^\\.(text|data|bss|rodata)\\b");

    private static String sectionSwitch(String line) {
        String t = line.trim();
        if (t.startsWith("#")) return null;
        Matcher m = SECTION_DIR.matcher(t);
        if (!m.find()) return null;
        return m.group(1) != null ? m.group(1) : "." + m.group(2);
    }

    /** Última seção deixada pelo texto da peça (ou a entrada, se não troca). */
    private static String exitSection(Piece p, String entry) {
        String cur = entry;
        for (String line : p.text().split("\n", -1)) {
            String s = sectionSwitch(line);
            if (s != null) cur = s;
        }
        return cur;
    }

    /** Seção corrente NA ENTRADA de cada peça, derivada do passeio completo
     *  (o {@code NativeArchEmitter} abre {@code .section .text} antes do
     *  runtime — linhas 91/225; as peças trocam de seção sozinhas e as
     *  "carry" ({@code .globl} sem {@code .section}) dependem da anterior).
     *  S-4.2 usa isto p/ restaurar a seção quando a poda quebra o
     *  carry-over; no keep-all a seção corrente do subconjunto SEMPRE bate
     *  com a entrada → nenhuma diretiva extra → byte-idêntico. */
    public static Map<Integer, String> entrySections() {
        Map<Integer, String> m = new LinkedHashMap<>();
        String cur = ".text";
        for (Piece p : pieces()) {
            m.put(p.index(), cur);
            cur = exitSection(p, cur);
        }
        return m;
    }

    /** Só as peças em {@code keep}, na mesma ordem (S-4.2). Quando a poda
     *  pula uma peça-dona de seção e a próxima keep é "carry", restaura a
     *  seção de entrada explicitamente (keep-all: zero diretivas extras). */
    public static String renderSubset(Set<Integer> keep) {
        Map<Integer, String> entry = entrySections();
        StringBuilder sb = new StringBuilder();
        String cur = ".text";
        for (Piece p : pieces()) {
            if (!keep.contains(p.index())) continue;
            String want = entry.get(p.index());
            if (!want.equals(cur)) {
                sb.append(".section ").append(want).append("\n");
                cur = want;
            }
            sb.append(p.text());
            cur = exitSection(p, cur);
        }
        return sb.toString();
    }

    public static Map<String, Integer> providerIndex() {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (Piece p : pieces()) {
            for (String s : p.provides()) {
                Integer prev = m.put(s, p.index());
                if (prev != null) {
                    throw new IllegalStateException("symbol defined by 2 pieces: "
                            + s + " [" + prev + "," + p.index() + "]");
                }
            }
        }
        return m;
    }

    public static Map<String, Integer> localProviderIndex() {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (Piece p : pieces()) for (String s : p.localProvides()) m.putIfAbsent(s, p.index());
        return m;
    }

    public static int crossPieceLocalEdgeCount() {
        Map<String, Integer> lp = localProviderIndex();
        int n = 0;
        for (Piece p : pieces()) {
            for (String l : p.localNeeds()) {
                Integer d = lp.get(l);
                if (d != null && d != p.index()) n++;
            }
        }
        return n;
    }

    /** Fecho UNIFICADO kof ∪ .L (a regra da S-2.5 vale no riscv: arestas
     *  cross-peça medidas). */
    public static Set<Integer> reachableFrom(Set<String> kofSeeds, Set<String> localSeeds) {
        Map<String, Integer> gp = providerIndex();
        Map<String, Integer> lp = localProviderIndex();
        Set<Integer> seen = new LinkedHashSet<>();
        ArrayDeque<String> kofQ = new ArrayDeque<>(kofSeeds);
        ArrayDeque<String> locQ = new ArrayDeque<>(localSeeds);
        while (!kofQ.isEmpty() || !locQ.isEmpty()) {
            while (!kofQ.isEmpty()) {
                Integer idx = gp.get(kofQ.poll());
                if (idx == null) continue;
                if (seen.add(idx)) { kofQ.addAll(pieces().get(idx).needs()); locQ.addAll(pieces().get(idx).localNeeds()); }
            }
            while (!locQ.isEmpty()) {
                Integer idx = lp.get(locQ.poll());
                if (idx == null) continue;
                if (seen.add(idx)) { kofQ.addAll(pieces().get(idx).needs()); locQ.addAll(pieces().get(idx).localNeeds()); }
            }
        }
        return seen;
    }

    /** Piso obrigatório do riscv (print/panic/alloc — medido 7/48). */
    public static Set<Integer> mandatoryRoots() {
        return reachableFrom(
                Set.of("kof_panic", "kof_alloc", "kof_print", "kof_println",
                        "kof_print_string", "kof_println_string"),
                Set.of());
    }

    /** S-4.2: seeds do programa = todo token que é símbolo DO RUNTIME
     *  (globalSymbols) — não só `kof_*`: o lowering chama String_compareTo,
     *  String_hashCode, kdv_* etc. O filtro por vocabulário fecha o ruído de
     *  identificar qualquer palavra (registradores, mnemônicos, literais). */
    public static Set<String> textKofSeeds(String programText) {
        Map<String, Integer> gp = providerIndex();
        Set<String> s = new LinkedHashSet<>();
        Matcher m = IDENT_REF.matcher(ASM_COMMENT.matcher(programText).replaceAll(""));
        while (m.find()) {
            String tok = m.group(1);
            if (gp.containsKey(tok)) s.add(tok);
        }
        s.removeAll(programSideSymbols());
        return s;
    }

    public static Set<String> textLocalSeeds(String programText) {
        Map<String, Integer> lp = localProviderIndex();
        Set<String> s = new LinkedHashSet<>();
        Matcher m = LOCAL_REF.matcher(ASM_COMMENT.matcher(programText).replaceAll(""));
        while (m.find()) {
            String l = m.group(1);
            if (lp.containsKey(l)) s.add(l);
        }
        s.removeAll(programSideLocals());
        return s;
    }

    public static Set<Integer> keepForProgramText(String programText) {
        Set<Integer> keep = new LinkedHashSet<>(mandatoryRoots());
        keep.addAll(reachableFrom(textKofSeeds(programText), textLocalSeeds(programText)));
        return keep;
    }

    // ── construção ─────────────────────────────────────────────────────

    private static List<Piece> build() {
        List<String[]> order = readOrderFromSource();
        // passada 1: texto + vocabulário GLOBAL (globls/labels definidos em
        // qualquer peça) e LOCAL — necessário antes de calcular needs, que é
        // por interseção com o vocabulário (S-4.2).
        List<String> texts = new ArrayList<>();
        List<String> codes = new ArrayList<>();
        Set<String> globalSymbols = new LinkedHashSet<>();
        Set<String> allLocalProvides = new LinkedHashSet<>();
        for (int i = 0; i < order.size(); i++) {
            String cls = "dev.kof.compiler.nat.NativeRiscvAsm" + order.get(i)[0];
            String fld = order.get(i)[1];
            String text;
            try {
                Class<?> c = Class.forName(cls);
                Field f = c.getDeclaredField(fld);
                f.setAccessible(true);
                text = (String) f.get(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("piece " + cls + "." + fld
                        + " not resolved by reflection (visibility/name changed?)", e);
            }
            String code = ASM_COMMENT.matcher(text).replaceAll("");
            texts.add(text);
            codes.add(code);
            Matcher g = GLOBL_ANY.matcher(code);
            while (g.find()) globalSymbols.add(g.group(1));
            Matcher lb = LABEL_ANY.matcher(code);
            while (lb.find()) globalSymbols.add(lb.group(1));
            Matcher lg = LOCAL_DEF.matcher(code);
            while (lg.find()) allLocalProvides.add(lg.group(1));
        }
        globalSymbols.removeAll(programSideSymbols()); // definidos pelo programa, não pelo runtime
        allLocalProvides.removeAll(programSideLocals());
        // passada 2: provides/needs por interseção com o vocabulário.
        List<Piece> out = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            String cls = "dev.kof.compiler.nat.NativeRiscvAsm" + order.get(i)[0];
            String fld = order.get(i)[1];
            String text = texts.get(i);
            String code = codes.get(i);
            Set<String> provides = new LinkedHashSet<>();
            Matcher g = GLOBL_ANY.matcher(code);
            while (g.find()) {
                if (globalSymbols.contains(g.group(1))) provides.add(g.group(1));
            }
            Matcher lb = LABEL_ANY.matcher(code);
            while (lb.find()) {
                if (globalSymbols.contains(lb.group(1))) provides.add(lb.group(1));
            }
            Set<String> needs = new LinkedHashSet<>();
            Matcher r = IDENT_REF.matcher(code);
            while (r.find()) {
                String sym = r.group(1);
                if (globalSymbols.contains(sym) && !provides.contains(sym)) needs.add(sym);
            }
            Set<String> localProvides = new LinkedHashSet<>();
            Matcher lg = LOCAL_DEF.matcher(code);
            while (lg.find()) localProvides.add(lg.group(1));
            Set<String> localNeeds = new LinkedHashSet<>();
            Matcher lr = LOCAL_REF.matcher(code);
            while (lr.find()) {
                String l = lr.group(1);
                if (allLocalProvides.contains(l) && !localProvides.contains(l)) localNeeds.add(l);
            }
            out.add(new Piece(i, cls, fld, text,
                    Collections.unmodifiableSet(provides),
                    Collections.unmodifiableSet(needs),
                    Collections.unmodifiableSet(localProvides),
                    Collections.unmodifiableSet(localNeeds)));
        }
        return Collections.unmodifiableList(out);
    }

    /** Ordem DERIVADA do fonte de produção: as ocorrências de
     *  {@code NativeRiscvAsmXxx.CONST} na ordem em que aparecem em
     *  {@code NativeRiscvAsm.java} (campos agregadores + cadeia B). Uma
     *  constante por (classe,campo) — repetições são dedupadas (não há hoje). */
    private static List<String[]> readOrderFromSource() {
        // §371: classpath primeiro (funciona do jar shipped), CWD-relativo só
        // como fallback dev.
        String src = RuntimeSourceLoader.read(RiscvSlices.class,
                "/dev/kof/compiler/nat/NativeRiscvAsm.java",
                "kof-compiler/src/main/java/dev/kof/compiler/nat/NativeRiscvAsm.java",
                "src/main/java/dev/kof/compiler/nat/NativeRiscvAsm.java");
        List<String[]> pairs = new ArrayList<>();
        java.util.Set<String> seen = new java.util.LinkedHashSet();
        Matcher m = PIECE_REF.matcher(src);
        while (m.find()) {
            String key = m.group(1) + "#" + m.group(2);
            if (seen.add(key)) pairs.add(new String[]{m.group(1), m.group(2)});
        }
        if (pairs.size() < 40) {
            throw new IllegalStateException("piece order under-derived: " + pairs.size());
        }
        return pairs;
    }
}
