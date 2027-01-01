package dev.kof.compiler.runtime;

/**
 * B5 (#1163): OTLP/JSON export of the completed W3C spans on the native
 * x86-64 runtime — the native half of observability.exportSpans()
 * (OBS003 retired). The completed-span ring is kept by
 * RuntimeObservabilitySpans (span_end appends; cap 256, oldest dropped) and
 * this emitter renders the exact OTLP/JSON payload the JVM runtime builds
 * (resourceSpans -> scopeSpans -> spans).
 */
public final class RuntimeObservabilityExport {

    private RuntimeObservabilityExport() {}

    public static void emit(StringBuilder sb) {
        sb.append("""
            .section .data
            .Lstr_otlp_pre: .asciz "{\\"resourceSpans\\":[{\\"resource\\":{\\"attributes\\":[{\\"key\\":\\"service.name\\",\\"value\\":{\\"stringValue\\":\\"kof\\"}}]},\\"scopeSpans\\":[{\\"scope\\":{\\"name\\":\\"kof.observability\\"},\\"spans\\":["
            .Lstr_otlp_s0: .asciz "{\\"traceId\\":\\""
            .Lstr_otlp_s1: .asciz "\\",\\"spanId\\":\\""
            .Lstr_otlp_s2: .asciz "\\",\\"parentSpanId\\":\\"\\",\\"name\\":\\""
            .Lstr_otlp_s3: .asciz "\\",\\"kind\\":1,\\"startTimeUnixNano\\":\\""
            .Lstr_otlp_s4: .asciz "\\",\\"endTimeUnixNano\\":\\""
            .Lstr_otlp_s5: .asciz "\\"}"
            .Lstr_otlp_suf: .asciz "]}]}]}"
            .Lstr_otlp_comma: .asciz ","
            .section .text

            # kof_observability_export_spans() -> OTLP/JSON payload (JVM parity)
            .globl kof_observability_export_spans
            .type kof_observability_export_spans, @function
            kof_observability_export_spans:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                leaq .Lstr_otlp_pre(%rip), %rdi
                movq $161, %rsi
                call kof_string_from_literal
                movq %rax, %rbx
                movq .Lkof_obs_done_len(%rip), %r13
                xorq %r12, %r12
            .Lotlp_loop:
                cmpq %r13, %r12
                jge .Lotlp_done
                testq %r12, %r12
                jz .Lotlp_nocomma
                leaq .Lstr_otlp_comma(%rip), %rdi
                movq $1, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
            .Lotlp_nocomma:
                movq %r12, %rax
                imulq $5, %rax
                leaq .Lkof_obs_done(%rip), %r14
                leaq (%r14, %rax, 8), %r14
                leaq .Lstr_otlp_s0(%rip), %rdi
                movq $12, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                movq %rbx, %rdi
                movq 0(%r14), %rsi
                call kof_string_concat
                movq %rax, %rbx
                leaq .Lstr_otlp_s1(%rip), %rdi
                movq $12, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                movq %rbx, %rdi
                movq 8(%r14), %rsi
                call kof_string_concat
                movq %rax, %rbx
                leaq .Lstr_otlp_s2(%rip), %rdi
                movq $28, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                movq %rbx, %rdi
                movq 16(%r14), %rsi
                call kof_string_concat
                movq %rax, %rbx
                leaq .Lstr_otlp_s3(%rip), %rdi
                movq $32, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                movq 24(%r14), %rdi
                imulq $1000, %rdi
                call kof_long_to_string
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                leaq .Lstr_otlp_s4(%rip), %rdi
                movq $21, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                movq 32(%r14), %rdi
                imulq $1000, %rdi
                call kof_long_to_string
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                leaq .Lstr_otlp_s5(%rip), %rdi
                movq $2, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                incq %r12
                jmp .Lotlp_loop
            .Lotlp_done:
                leaq .Lstr_otlp_suf(%rip), %rdi
                movq $6, %rsi
                call kof_string_from_literal
                movq %rbx, %rdi
                movq %rax, %rsi
                call kof_string_concat
                movq %rax, %rbx
                movq %rbx, %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }
}
