package dev.kof.compiler.nat;

/**
 * MATH-TRIG (01/01/2027, MISSÃO 1.0 A12): trig do {@code kof.math} no cross
 * riscv64/aarch64 — shims para a libm ({@code sin@PLT} ... {@code atan2@PLT}),
 * ligados POR USO ({@code -lm} em {@code NativeCrossLink.needsLibm}, que já
 * lista sin/cos/tan/asin/acos/atan/atan2 em {@code LIBM_SYMBOLS}). Peça PRÓPRIA
 * (o mesmo motivo do pow e do log/exp) para a poda manter libm-free quem nunca
 * chama trig. aarch64 herda via {@code NativeAarch64Translator}.
 *
 * <p>{@code toRadians}/{@code toDegrees} NÃO chamam libm: o JDK 25 os compila
 * como UMA multiplicação pelas constantes arredondadas
 * ({@code 0.017453292519943295} = 0x3F91DF46A2529D39 e
 * {@code 57.29577951308232} = 0x404CA5DC1A63C1F8); o shim reproduz a mulsd
 * exata — bit-idêntico ao oráculo JVM (a fórmula {@code v/180*PI} diverge em
 * 1 ulp, medido em 1e10).
 *
 * <p>Convenção riscv: arg em a0 (bits IEEE 64), retorno em a0 (o caller faz
 * pushRiscv a0). A pilha de operandos tem paridade imprevisível (1 push = 8B):
 * auto-alinha por um scratch antes do {@code call}, como no pow/log/exp.
 */
public final class NativeRiscvAsmMathTrig {

    private NativeRiscvAsmMathTrig() {}

    static String RISCV_ASM_MATH_TRIG = """

            .section .text

            # kof_math_sin(a0=v) -> a0=bits de sin(v) (libm)
            .globl kof_math_sin
            kof_math_sin:
                fmv.d.x fa0, a0
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call sin
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_cos(a0=v) -> a0=bits de cos(v) (libm)
            .globl kof_math_cos
            kof_math_cos:
                fmv.d.x fa0, a0
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call cos
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_tan(a0=v) -> a0=bits de tan(v) (libm)
            .globl kof_math_tan
            kof_math_tan:
                fmv.d.x fa0, a0
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call tan
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_asin(a0=v) -> a0=bits de asin(v) (libm)
            .globl kof_math_asin
            kof_math_asin:
                fmv.d.x fa0, a0
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call asin
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_acos(a0=v) -> a0=bits de acos(v) (libm)
            .globl kof_math_acos
            kof_math_acos:
                fmv.d.x fa0, a0
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call acos
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_atan(a0=v) -> a0=bits de atan(v) (libm)
            .globl kof_math_atan
            kof_math_atan:
                fmv.d.x fa0, a0
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call atan
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_atan2(a0=y, a1=x) -> a0=bits de atan2(y,x) (libm)
            .globl kof_math_atan2
            kof_math_atan2:
                fmv.d.x fa0, a0
                fmv.d.x fa1, a1
                mv   t0, sp
                mv   t1, sp
                andi t1, t1, -16
                addi t1, t1, -16
                mv   sp, t1
                sd   ra, 8(sp)
                sd   t0, 0(sp)
                call atan2
                fmv.x.d a0, fa0
                ld   ra, 8(sp)
                ld   t2, 0(sp)
                mv   sp, t2
                ret

            # kof_math_toRadians(a0=v) -> a0=bits (v * 0.017453292519943295;
            # o bytecode do Math.toRadians do JDK 25, sem libm)
            .globl kof_math_toRadians
            kof_math_toRadians:
                fmv.d.x fa0, a0
                li     t0, 0x3F91DF46A2529D39
                fmv.d.x fa1, t0
                fmul.d fa0, fa0, fa1
                fmv.x.d a0, fa0
                ret

            # kof_math_toDegrees(a0=v) -> a0=bits (v * 57.29577951308232)
            .globl kof_math_toDegrees
            kof_math_toDegrees:
                fmv.d.x fa0, a0
                li     t0, 0x404CA5DC1A63C1F8
                fmv.d.x fa1, t0
                fmul.d fa0, fa0, fa1
                fmv.x.d a0, fa0
                ret
            """;
}
