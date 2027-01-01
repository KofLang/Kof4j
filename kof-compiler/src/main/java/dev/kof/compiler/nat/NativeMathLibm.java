package dev.kof.compiler.nat;

/**
 * Quais funções do {@code kof.math} chegam ao libm no nativo (e portanto
 * ligam {@code -lm} por uso — x86 via {@code NativeAssembler}/{@code usesPow},
 * cross via {@code NativeCrossLink.needsLibm} sobre o texto podado).
 *
 * <p>MATH-TRIG (01/01/2027, MISSÃO 1.0 A12): a trig entra pelo MESMO caminho
 * do pow/log/exp — shims próprios ({@code RuntimeMathTrig} no x86,
 * {@code NativeRiscvAsmMathTrig} no cross) que chamam {@code sin@PLT} etc.;
 * {@code toRadians}/{@code toDegrees} ficam FORA porque são multiplicação
 * pura (constantes do JDK, sem libm).
 */
final class NativeMathLibm {

    private NativeMathLibm() {}

    static boolean needsLibm(String methodName) {
        return switch (methodName) {
            case "kof_math_pow", "kof_math_log", "kof_math_exp",
                 "kof_math_sin", "kof_math_cos", "kof_math_tan",
                 "kof_math_asin", "kof_math_acos", "kof_math_atan",
                 "kof_math_atan2" -> true;
            default -> false;
        };
    }
}
