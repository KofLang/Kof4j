package dev.kof.compiler;

import java.util.List;

/**
 * Fase 2 (plataforma): matriz de targets e capacidades — ÚNICA fonte da
 * topologia backend×frontend. Proibido espalhar {@code if target == X} pelo
 * compilador/CLI (restrição 20 do plano). Os gates de CAPACIDADE por API
 * (supportedOn/gapCode nos Kof*.java: DB001, WEB001, ...) continuam a fonte
 * do que CADA API suporta em CADA alvo; esta classe só decide quem pode ser
 * backend e quem pode ser frontend.
 *
 * <pre>
 *   BACKEND:  JVM · NATIVE(+arch) · SCRIPT · (ANDROID = app inteira)
 *   FRONTEND: JS (KofJS) · SCRIPT (KofScript)
 *   WASM:     planejado Fase 6 — rejeitado com gap honesto, nunca silencioso
 * </pre>
 */
public final class TargetMatrix {

    private TargetMatrix() {}

    /** Targets que podem servir de backend. */
    public static boolean isBackend(Target t) {
        return t == Target.JVM || t.isNative() || t == Target.SCRIPT || t == Target.WASM || t == Target.WASI;
    }

    /**
     * Targets que podem servir de frontend.
     *
     * <p>15.4 (D-WASI-FLIP-SCOPE, 25/12): WASI is a FRONTEND target too — it
     * is the web/desktop default; kofjs stays explicit.
     */
    public static boolean isFrontend(Target t) {
        return t == Target.JS || t == Target.SCRIPT || t == Target.WASI;
    }

    /** ANDROID empacota o app inteiro (não é um lado da matriz). */
    public static boolean isWholeApp(Target t) {
        return t == Target.ANDROID;
    }

    /**
     * Valida uma combinação backend×frontend (null = não especificado).
     * Retorna null se válida; senão mensagem legível para a CLI reportar
     * ANTES de compilar.
     */
    public static String validate(Target backend, Target frontend) {
        if (backend != null && !isBackend(backend)) {
            return "target '" + name(backend) + "' cannot be a backend"
                    + backendGapHint(backend);
        }
        if (frontend != null && !isFrontend(frontend)) {
            if (frontend == Target.WASM) {
                return "target '" + name(frontend) + "' cannot be a frontend"
                        + " — it emits a reactactor module (no _start, needs an embedder);"
                        + " the web/desktop frontend default is `wasi` (unit 15.4): see"
                        + " docs/wasm-wasi-plan.md (TIER 15, issue #776);"
                        + " frontend: wasi, kofjs, script";
            }
            return "target '" + name(frontend) + "' cannot be a frontend"
                    + " (frontend: wasi, kofjs, script)";
        }
        return null;
    }

    /**
     * 15.1 (#776) colocou wasm/wasi na topologia; 15.2 deu ao wasm um backend
     * de subset escalar. WASI ainda recusa — a recusa nomeia o gap (WASM001),
     * o plano e a unidade que implementa, em vez da lista generica de backends
     * (R6: nunca "unknown" para alvo real).
     */
    private static String backendGapHint(Target t) {
        return " (backend: jvm, native, script, wasm, wasi)";
    }

    /** Nome canônico do alvo (o que vai no kof.toml / CLI). */
    public static String name(Target t) {
        return switch (t) {
            case JVM -> "jvm";
            case NATIVE -> "native";
            // M-8 (#1135, D-NATIVE-MACOS): o alvo Mach-O x86-64 de primeira
            // classe (o perfil macOS implícito).
            case NATIVE_MACOS -> "native.mac";
            case NATIVE_RISCV64 -> "native.riscv64";
            case NATIVE_AARCH64 -> "native.aarch64";
            case NATIVE_RISCV32 -> "native.riscv32";
            case NATIVE_MCU_ARM -> "native.cortex-m";
            case NATIVE_ESP8266 -> "native.esp8266";
            case JS -> "kofjs";
            case ANDROID -> "android";
            case SCRIPT -> "script";
            case WASM -> "wasm";
            case WASI -> "wasi";
        };
    }

    /**
     * Gap code honesto para um frontend pedido que ainda não existe como
     * target (ex.: "wasm"/"kofwebasm" → WASM001). null se é frontend real.
     */
    public static String frontendGapFor(String requested) {
        if (requested == null) return null;
        String r = requested.toLowerCase();
        // 15.1 (07/10, #776): "wasm"/"wasi" sao targets REAIS da topologia
        // (parse abaixo) — o gap deles e de EMISsAO (WASM001 via validate/
        // compile), nao de existencia. Os ALIAS/solecismos longos (incl. os
        // cobertos pela lane .30:9092 em 233724b40) seguem gap de string.
        if (r.equals("kofwasm") || r.equals("kofwebasm")
                || r.equals("kofwebassembly") || r.equals("webassembly")
                || r.equals("wasm32") || r.equals("wasm32-wasi")
                || r.equals("wasi-preview1") || r.equals("wasip1")
                || r.equals("kofwasi")) {
            return "WASM001";
        }
        return null;
    }

    /**
     * Resolve o valor de {@code --backend/--frontend}/kof.toml para um
     * Target. Retorna null se desconhecido; {@code outError} (opcional)
     * recebe a mensagem honesta — inclui WASM (planejado, não existe).
     */
    public static Target parse(String value, List<String> outError) {
        if (value == null) return null;
        String gap = frontendGapFor(value);
        if (gap != null) {
            if (outError != null) outError.add(
                    "target '" + value + "' is not a Kof target spelling — the"
                            + " canonical names are `wasm` and `wasi`, which ARE real"
                            + " targets and emit modules today (`kof build --target=wasm`);"
                            + " `wasi` is also a frontend target (unit 15.4):"
                            + " docs/wasm-wasi-plan.md, issue #776,"
                            + " D-WEB-WASI-DEFAULT-0710, docs/development/DECISIONS.md"
                            + " [" + gap + "]");
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "jvm" -> Target.JVM;
            case "native" -> Target.NATIVE;
            // M-8 (#1135, D-NATIVE-MACOS): o nome canônico é `native.mac`;
            // `native.macos`/`macos` são o mesmo alvo (Mach-O x86-64).
            case "native.mac", "native.macos", "macos" -> Target.NATIVE_MACOS;
            case "native.risc", "native.riscv64", "native.riscv" -> Target.NATIVE_RISCV64;
            case "native.arm", "native.aarch64", "native.aarch" -> Target.NATIVE_AARCH64;
            case "js", "kofjs" -> Target.JS;
            case "android" -> Target.ANDROID;
            case "script", "kofscript" -> Target.SCRIPT;
            case "native.esp8266", "esp8266", "native.esp" -> Target.NATIVE_ESP8266;
            case "wasm" -> Target.WASM;
            case "wasi" -> Target.WASI;
            default -> {
                if (outError != null) outError.add("unknown target: " + value);
                yield null;
            }
        };
    }

    /** Combinações backend×frontend suportadas (para docs/info/CLI). */
    public static List<String> supportedCombinations() {
        return List.of(
                // 15.4 (25/12): wasi é o frontend padrão de web/desktop.
                "jvm+wasi", "jvm+kofjs", "jvm+script",
                "native+wasi", "native+kofjs", "native+script",
                // M-8 (#1135): o alvo macOS (Mach-O x86-64) com os frontends.
                "native.mac+wasi", "native.mac+kofjs", "native.mac+script",
                "native.riscv64+wasi", "native.riscv64+kofjs", "native.riscv64+script",
                "native.aarch64+wasi", "native.aarch64+kofjs", "native.aarch64+script",
                "script+wasi", "script+kofjs", "script+script");
    }
}
