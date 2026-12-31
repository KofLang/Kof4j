package dev.kof.compiler.nat;

/**
 * kof.web server x86-64 (WEB002/#1159) — SSE handler-scoped: rota kind=1
 * (o matching ignora o método, contrato JVM RouteKind), head
 * text/event-stream, frames `data:`/`event:` e o estado open da conexão.
 *
 * <p>Mesmo modelo do host JS: single-thread, os frames saem DURANTE o
 * handler e o stream termina no retorno dele (push pós-return é modelo
 * ThreadLocal do JVM, fora do runtime nativo). O `sse.close()` zera o open
 * (frames seguintes viram no-op, como o SseConnection do JVM).
 */
public final class NativeWebSse {

    private NativeWebSse() {}

    static String source() {
        return """
            # ================= Web runtime x86-64: SSE (#1159) =================
            .section .data
            .Lweb_sse_head:
                .asciz "HTTP/1.1 200 OK\\r\\nContent-Type: text/event-stream\\r\\nCache-Control: no-cache\\r\\nConnection: keep-alive\\r\\nX-Accel-Buffering: no\\r\\n\\r\\n"
            .Lweb_sse_prefix:   .asciz "data: "
            .Lweb_sse_evprefix: .asciz "event: "
            .Lweb_sse_nl:       .asciz "\\n"
            .section .bss
            .balign 8
            .Lweb_sse_open:  .quad 0
            .Lweb_sse_fd:    .quad 0
            .section .text

            # ------------------------------------------------------------------
            # kof_web_sse_route(rdi=app, rsi=method kofstr, rdx=path kofstr,
            #                   rcx=handler) — kind=1 (SSE) em 24(slot)
            # ------------------------------------------------------------------
            .globl kof_web_sse_route
            .type kof_web_sse_route, @function
            kof_web_sse_route:
                movq .Lweb_nroutes(%rip), %r8
                imulq $32, %r8, %r9
                leaq .Lweb_routes(%rip), %r10
                addq %r9, %r10
                movq %rsi, 0(%r10)
                movq %rdx, 8(%r10)
                movq %rcx, 16(%r10)
                movq $1, 24(%r10)
                incq %r8
                movq %r8, .Lweb_nroutes(%rip)
                ret

            # ------------------------------------------------------------------
            # write_all(rdi=fd, rsi=buf, rdx=len) — loop nos writes parciais
            # ------------------------------------------------------------------
            kof_web_sse_write_all:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq %rsi, %r12
                movq %rdx, %r13
            .Lwssa_loop:
                testq %r13, %r13
                jle .Lwssa_done
                movq %rbx, %rdi
                movq %r12, %rsi
                movq %r13, %rdx
                call kof_plat_write
                cmpq $0, %rax
                jle .Lwssa_done
                addq %rax, %r12
                subq %rax, %r13
                jmp .Lwssa_loop
            .Lwssa_done:
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # data_lines(rdi=kofstr) — `data: <line>\\n` por linha (split
            # "\\n" com cauda vazia, como o String.split("\\n", -1) do JVM)
            # + o frame separador "\\n" no fim.
            # ------------------------------------------------------------------
            kof_web_sse_data_lines:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                cmpq $0, .Lweb_sse_open(%rip)
                je .Lwsd_done
                leaq 24(%rdi), %r12          # chars (inline @24, como o handle_client)
                movl 16(%rdi), %r13d         # len
                movq .Lweb_sse_fd(%rip), %rbx
                xorq %r14, %r14              # pos
            .Lwsd_line:
                # prefix "data: "
                movq %rbx, %rdi
                leaq .Lweb_sse_prefix(%rip), %rsi
                movq $6, %rdx
                call kof_web_sse_write_all
                movq %r14, %r15              # scan cursor
            .Lwsd_scan:
                cmpq %r13, %r15
                jae .Lwsd_emit_end
                movb (%r12,%r15), %al
                cmpb $10, %al
                je .Lwsd_emit_nl
                incq %r15
                jmp .Lwsd_scan
            .Lwsd_emit_nl:
                movq %r15, %rdx
                subq %r14, %rdx
                jz .Lwsd_nl_skip
                movq %rbx, %rdi
                leaq (%r12,%r14), %rsi
                call kof_web_sse_write_all
            .Lwsd_nl_skip:
                movq %rbx, %rdi
                leaq .Lweb_sse_nl(%rip), %rsi
                movq $1, %rdx
                call kof_web_sse_write_all
                leaq 1(%r15), %r14
                jmp .Lwsd_line
            .Lwsd_emit_end:
                movq %r13, %rdx
                subq %r14, %rdx
                jz .Lwsd_end_skip
                movq %rbx, %rdi
                leaq (%r12,%r14), %rsi
                call kof_web_sse_write_all
            .Lwsd_end_skip:
                # fim da última linha + frame separador
                movq %rbx, %rdi
                leaq .Lweb_sse_nl(%rip), %rsi
                movq $1, %rdx
                call kof_web_sse_write_all
                movq %rbx, %rdi
                leaq .Lweb_sse_nl(%rip), %rsi
                movq $1, %rdx
                call kof_web_sse_write_all
            .Lwsd_done:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_sse_send(rdi=kofstr text) -> rax=text
            # (context-fn `sse(text)` e `sse.send(text)` — no-op se fechado)
            # ------------------------------------------------------------------
            .globl kof_web_sse_send
            .type kof_web_sse_send, @function
            kof_web_sse_send:
                pushq %rbx
                movq %rdi, %rbx
                cmpq $0, .Lweb_sse_open(%rip)
                je .Lwss_skip
                call kof_web_sse_data_lines
            .Lwss_skip:
                movq %rbx, %rax
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_sse_event(rdi=name kofstr, rsi=data kofstr)
            # `event: <name>\\n` + os frames data do payload
            # ------------------------------------------------------------------
            .globl kof_web_sse_event
            .type kof_web_sse_event, @function
            kof_web_sse_event:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq %rsi, %r12
                cmpq $0, .Lweb_sse_open(%rip)
                je .Lwsev_done
                movq .Lweb_sse_fd(%rip), %rdi
                leaq .Lweb_sse_evprefix(%rip), %rsi
                movq $7, %rdx
                call kof_web_sse_write_all
                movl 16(%rbx), %edx
                testl %edx, %edx
                jz .Lwsev_name_skip
                movq .Lweb_sse_fd(%rip), %rdi
                leaq 24(%rbx), %rsi
                call kof_web_sse_write_all
            .Lwsev_name_skip:
                movq .Lweb_sse_fd(%rip), %rdi
                leaq .Lweb_sse_nl(%rip), %rsi
                movq $1, %rdx
                call kof_web_sse_write_all
                movq %r12, %rdi
                call kof_web_sse_data_lines
            .Lwsev_done:
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_sse_close() / kof_web_sse_is_open() -> rax (0|1)
            # ------------------------------------------------------------------
            .globl kof_web_sse_close
            .type kof_web_sse_close, @function
            kof_web_sse_close:
                movq $0, .Lweb_sse_open(%rip)
                ret

            .globl kof_web_sse_is_open
            .type kof_web_sse_is_open, @function
            kof_web_sse_is_open:
                movq .Lweb_sse_open(%rip), %rax
                ret

            # ------------------------------------------------------------------
            # kof_web_sse_serve(rdi=client_fd, rsi=handler)
            # head 200 text/event-stream → open=1 → invoke(handler, 0) →
            # open=0 (o socket fecha no retorno ao handle_client).
            # ------------------------------------------------------------------
            .globl kof_web_sse_serve
            .type kof_web_sse_serve, @function
            kof_web_sse_serve:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                movq %rsi, %r12
                leaq .Lweb_skb(%rip), %r13
                leaq .Lweb_sse_head(%rip), %rsi
                movq %r13, %rdi
                call kof_web_append_cstr
                movq %rax, %r13
                leaq .Lweb_skb(%rip), %rsi
                movq %r13, %rdx
                subq %rsi, %rdx
                movq %rbx, %rdi
                call kof_web_sse_write_all
                movq $1, .Lweb_sse_open(%rip)
                movq %rbx, .Lweb_sse_fd(%rip)
                testq %r12, %r12
                jz .Lwssv_after
                movq %r12, %rdi
                xorl %esi, %esi
                movq 8(%rdi), %rax
                movq (%rax), %rax
                call *%rax
            .Lwssv_after:
                movq $0, .Lweb_sse_open(%rip)
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            """;
    }
}
