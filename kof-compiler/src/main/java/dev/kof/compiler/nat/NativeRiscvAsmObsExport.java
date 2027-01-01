package dev.kof.compiler.nat;

/**
 * B5 (#1163): OTLP/JSON export of the completed W3C spans on riscv64
 * (aarch64 inherits via the translator) — the native half of
 * {@code observability.exportSpans()} (OBS003 retired). The completed-span
 * ring lives in {@code NativeRiscvAsmRtB4} (.Lrkof_obs_done, 256 x 5 qwords:
 * traceId, spanId, escaped name, startMicros, endMicros; span_end appends)
 * and this piece renders the exact OTLP/JSON payload the JVM runtime builds.
 */
public final class NativeRiscvAsmObsExport {

    private NativeRiscvAsmObsExport() {}

    static String RISCV_ASM_OBS_EXPORT = """
            # kof_observability_export_spans() -> a0=KofString* (OTLP/JSON, paridade JVM)
            .globl kof_observability_export_spans
            kof_observability_export_spans:
                addi sp, sp, -56
                sd   ra, 48(sp)
                sd   s0, 40(sp)
                sd   s1, 32(sp)
                sd   s2, 24(sp)
                sd   s3, 16(sp)
                sd   s4, 8(sp)
                sd   s5, 0(sp)
                la   a0, .Lrobs_otlp_pre
                li   a1, 161
                call kof_string_from_literal
                mv   s0, a0                    # acc
                la   t0, .Lrkof_obs_done_len
                ld   s2, 0(t0)                 # len
                mv   s1, zero                  # i
            .Lroex_loop:
                bge  s1, s2, .Lroex_done
                beqz s1, .Lroex_nocomma
                la   a0, .Lrobs_otlp_comma
                li   a1, 1
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
            .Lroex_nocomma:
                li   t0, 5
                mul  t0, s1, t0
                slli t0, t0, 3
                la   s3, .Lrkof_obs_done
                add  s3, s3, t0
                la   a0, .Lrobs_otlp_s0
                li   a1, 12
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                mv   a0, s0
                ld   a1, 0(s3)
                call kof_string_concat
                mv   s0, a0
                la   a0, .Lrobs_otlp_s1
                li   a1, 12
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                mv   a0, s0
                ld   a1, 8(s3)
                call kof_string_concat
                mv   s0, a0
                la   a0, .Lrobs_otlp_s2
                li   a1, 28
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                mv   a0, s0
                ld   a1, 16(s3)
                call kof_string_concat
                mv   s0, a0
                la   a0, .Lrobs_otlp_s3
                li   a1, 32
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                ld   a0, 24(s3)
                li   t1, 1000
                mul  a0, a0, t1
                call kof_long_to_string
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                la   a0, .Lrobs_otlp_s4
                li   a1, 21
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                ld   a0, 32(s3)
                li   t1, 1000
                mul  a0, a0, t1
                call kof_long_to_string
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                la   a0, .Lrobs_otlp_s5
                li   a1, 2
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                addi s1, s1, 1
                j    .Lroex_loop
            .Lroex_done:
                la   a0, .Lrobs_otlp_suf
                li   a1, 6
                call kof_string_from_literal
                mv   a1, a0
                mv   a0, s0
                call kof_string_concat
                mv   s0, a0
                mv   a0, s0
                ld   s5, 0(sp)
                ld   s4, 8(sp)
                ld   s3, 16(sp)
                ld   s2, 24(sp)
                ld   s1, 32(sp)
                ld   s0, 40(sp)
                ld   ra, 48(sp)
                addi sp, sp, 56
                ret
            """;
}
