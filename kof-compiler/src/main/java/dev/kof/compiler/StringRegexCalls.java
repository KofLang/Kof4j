package dev.kof.compiler;

import java.util.List;

/**
 * MISSÃO 1.0 A13 (01/01/2027): the three regex {@code String} members
 * ({@code matches}/{@code replaceAll}/{@code replaceFirst}) on JS and Native
 * lower to the pure-Kof regex engine injected by {@link CompilerRegex}
 * ({@code /dev/kof/regex-engine.kf}).
 *
 * <p>Before this unit {@link StringTargetGaps} refused them with {@code
 * STR003} (D-STR-UNICODE deferred the regex engine to 1.0). The engine is one
 * Kof implementation compiled by the normal pipeline for every non-JVM target,
 * so JS, x86-64, riscv64 and aarch64 share the exact same semantics (the JVM
 * keeps java.util.regex and is the oracle the conformance tests compare
 * against).
 */
final class StringRegexCalls {

    private StringRegexCalls() {}

    /** Engine function + signature for a regex String member, or null. */
    private static String functionFor(String method) {
        return switch (method) {
            case "matches" -> "kofRegexMatches";
            case "replaceAll" -> "kofRegexReplaceAll";
            case "replaceFirst" -> "kofRegexReplaceFirst";
            default -> null;
        };
    }

    private static List<Type> paramsFor(String method) {
        Type str = BuiltinTypes.STRING;
        return "matches".equals(method) ? List.of(str, str) : List.of(str, str, str);
    }

    private static Type returnFor(String method) {
        return "matches".equals(method) ? Type.PrimitiveType.BOOL : BuiltinTypes.STRING;
    }

    /** Targets with the full runtime (not the minimal MCU slices) that lower
     *  the regex members to the injected pure-Kof engine. The MCU targets keep
     *  the honest STR003/VAL001 refusal (their runtime cannot carry the engine). */
    static boolean engineTarget(Target target) {
        return target == Target.JS || target == Target.NATIVE || target == Target.NATIVE_MACOS
                || target == Target.NATIVE_RISCV64 || target == Target.NATIVE_AARCH64;
    }

    /** True when the call must take the engine path (receiver String pushed). */
    static boolean handles(Target target, String methodName) {
        if (functionFor(methodName) == null) return false;
        return engineTarget(target);
    }

    /** Emits the arguments and the FUNCTION call to the injected Kof engine. */
    static int lower(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                     String owner, int localIdx, List<IRLocalVariable> locals) {
        String fn = functionFor(mc.methodName());
        List<Type> params = paramsFor(mc.methodName());
        Type ret = returnFor(mc.methodName());
        localIdx = driver.emitArgumentsWithFormalTypes(mc.arguments(), params, ops, owner, localIdx, locals);
        ops.add(new KofCall(CompilerTypes.mainClassType(driver.currentModule), fn, params, ret,
                KofCallKind.FUNCTION));
        return localIdx;
    }
}
