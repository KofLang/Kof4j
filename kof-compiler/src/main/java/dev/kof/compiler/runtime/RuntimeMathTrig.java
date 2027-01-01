package dev.kof.compiler.runtime;

/**
 * Emissão do ASM de trigonomia do {@code kof.math} no runtime nativo x86_64
 * (MISSÃO 1.0 A12, 01/01/2027 — fecha o MATH001 da trig no nativo).
 *
 * <p>Convenção idêntica aos shims libm do pow/log/exp ({@link RuntimeMath}): o
 * caminho genérico entrega os args como 8 bits crus em rdi (e rsi no atan2),
 * o shim os move para xmm0/xmm1, auto-alinha a pilha por rbx (paridade
 * imprevisível da pilha de operandos) e devolve os bits crus em rax. O símbolo
 * libm é {@code .weak} pelo mesmo motivo do pow: sem {@code -lm} (link-by-use
 * via {@code usesPow}) o símbolo resolve a 0 e nunca é chamado.
 *
 * <p>{@code toRadians}/{@code toDegrees} NÃO chamam libm: o bytecode do
 * {@code java.lang.Math} do JDK 25 é uma única multiplicação pelas constantes
 * arredondadas ({@code 0.017453292519943295} / {@code 57.29577951308232}); o
 * shim reproduz essa ordem exata (mulsd), bit-idêntico ao oráculo JVM — a
 * fórmula {@code v/180*PI} diverge em 1 ulp do JDK (medido em 1e10).
 */
public final class RuntimeMathTrig {

    private RuntimeMathTrig() {}

    public static void emit(StringBuilder sb) {
        sb.append("""
            # MATH-TRIG (01/01/2027, MISSÃO 1.0 A12): sin/cos/tan/asin/acos/atan
            # e atan2 -> libm (sin@PLT ...), ligados por uso (-lm via usesPow).
            # toRadians/toDegrees = multiplicação SSE pelas constantes do JDK.
            .weak sin
            .globl kof_math_sin
            .type kof_math_sin, @function
            kof_math_sin:
                movq %rdi, %xmm0
                movq %rsp, %rbx
                andq $-16, %rsp
                call sin
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            .weak cos
            .globl kof_math_cos
            .type kof_math_cos, @function
            kof_math_cos:
                movq %rdi, %xmm0
                movq %rsp, %rbx
                andq $-16, %rsp
                call cos
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            .weak tan
            .globl kof_math_tan
            .type kof_math_tan, @function
            kof_math_tan:
                movq %rdi, %xmm0
                movq %rsp, %rbx
                andq $-16, %rsp
                call tan
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            .weak asin
            .globl kof_math_asin
            .type kof_math_asin, @function
            kof_math_asin:
                movq %rdi, %xmm0
                movq %rsp, %rbx
                andq $-16, %rsp
                call asin
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            .weak acos
            .globl kof_math_acos
            .type kof_math_acos, @function
            kof_math_acos:
                movq %rdi, %xmm0
                movq %rsp, %rbx
                andq $-16, %rsp
                call acos
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            .weak atan
            .globl kof_math_atan
            .type kof_math_atan, @function
            kof_math_atan:
                movq %rdi, %xmm0
                movq %rsp, %rbx
                andq $-16, %rsp
                call atan
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            .weak atan2
            .globl kof_math_atan2
            .type kof_math_atan2, @function
            kof_math_atan2:
                movq %rdi, %xmm0
                movq %rsi, %xmm1
                movq %rsp, %rbx
                andq $-16, %rsp
                call atan2
                movq %rbx, %rsp
                movq %xmm0, %rax
                ret

            # toRadians(v) = v * 0.017453292519943295 (JDK 25 Math.toRadians,
            # uma mulsd pela constante DEGREES_TO_RADIANS arredondada).
            .globl kof_math_toRadians
            .type kof_math_toRadians, @function
            kof_math_toRadians:
                movq %rdi, %xmm0
                movabsq $0x3F91DF46A2529D39, %rax
                movq %rax, %xmm1
                mulsd %xmm1, %xmm0
                movq %xmm0, %rax
                ret

            # toDegrees(v) = v * 57.29577951308232 (JDK 25 Math.toDegrees).
            .globl kof_math_toDegrees
            .type kof_math_toDegrees, @function
            kof_math_toDegrees:
                movq %rdi, %xmm0
                movabsq $0x404CA5DC1A63C1F8, %rax
                movq %rax, %xmm1
                mulsd %xmm1, %xmm0
                movq %xmm0, %rax
                ret
            """);
    }
}
