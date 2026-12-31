package dev.kof.compiler.nat;

/**
 * kof.web server x86-64 (WEB004/#1159) — codec de frames e API de contexto:
 * {@code write_all}/{@code readn} sobre o socket, {@code send_frame}
 * (servidor não mascara; FIN=1; len &lt;126/126+2B/127+8B BE como o
 * {@code encode} do JVM/JS), {@code close_frame} (código 2B BE + razão) e as
 * context-fns {@code wsSend}/{@code wsMessage}.
 */
public final class NativeWebWsFrames {

    private NativeWebWsFrames() {}

    static String source() {
        return """
            # =========== Web runtime x86-64: WS frames (#1159) ===========
            .section .bss
            .balign 8
            .Lweb_ws_fd:      .quad 0
            .Lweb_ws_msglen:  .quad 0
            .Lweb_ws_fhdr:    .space 16
            .Lweb_ws_cpayload: .space 64
            .Lweb_ws_payload: .space 1048576
            .section .text

            # ------------------------------------------------------------------
            # kof_web_ws_write_all(rdi=fd, rsi=buf, rdx=len)
            # ------------------------------------------------------------------
            kof_web_ws_write_all:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq %rsi, %r12
                movq %rdx, %r13
            .Lweb_ws_wa_loop:
                testq %r13, %r13
                jle .Lweb_ws_wa_done
                movq %rbx, %rdi
                movq %r12, %rsi
                movq %r13, %rdx
                call kof_plat_write
                cmpq $0, %rax
                jle .Lweb_ws_wa_done
                addq %rax, %r12
                subq %rax, %r13
                jmp .Lweb_ws_wa_loop
            .Lweb_ws_wa_done:
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_readn(rdi=fd, rsi=dst, rdx=n) -> rax 0 ok / -1 fail
            # Drena primeiro os bytes já lidos em .Lweb_reqbuf além da request
            # (.Lweb_ws_inptr/.Lweb_ws_inlen) — o reqbuf NÃO é reescrito para
            # os params (que apontam para dentro dele) sobreviverem à sessão.
            # ------------------------------------------------------------------
            kof_web_ws_readn:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                movq %rsi, %r12
                movq %rdx, %r13
            .Lweb_ws_rn_drain:
                testq %r13, %r13
                jle .Lweb_ws_rn_ok
                movq .Lweb_ws_inlen(%rip), %r14
                testq %r14, %r14
                jle .Lweb_ws_rn_read
                movq .Lweb_ws_inptr(%rip), %r15
                movb (%r15), %al
                movb %al, (%r12)
                incq %r15
                decq %r14
                movq %r15, .Lweb_ws_inptr(%rip)
                movq %r14, .Lweb_ws_inlen(%rip)
                incq %r12
                decq %r13
                jmp .Lweb_ws_rn_drain
            .Lweb_ws_rn_read:
                movq %rbx, %rdi
                movq %r12, %rsi
                movq %r13, %rdx
                call kof_plat_read
                testq %rax, %rax
                jle .Lweb_ws_rn_fail
                addq %rax, %r12
                subq %rax, %r13
                jmp .Lweb_ws_rn_drain
            .Lweb_ws_rn_ok:
                xorq %rax, %rax
                jmp .Lweb_ws_rn_ret
            .Lweb_ws_rn_fail:
                movq $-1, %rax
            .Lweb_ws_rn_ret:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_drain(rdi=fd, rsi=n) — descarta n bytes do socket.
            # Usado pelas recusas 1003/1002: o resto do frame do cliente fica
            # no recv; fechar com bytes nao lidos faz o Linux mandar RST e
            # descartar o close frame que acabou de sair.
            # ------------------------------------------------------------------
            kof_web_ws_drain:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq %rsi, %r12
            .Lweb_ws_dr_loop:
                testq %r12, %r12
                jle .Lweb_ws_dr_done
                movq %r12, %r13
                cmpq $1048576, %r13
                jle .Lweb_ws_dr_go
                movq $1048576, %r13
            .Lweb_ws_dr_go:
                movq %rbx, %rdi
                leaq .Lweb_ws_payload(%rip), %rsi
                movq %r13, %rdx
                call kof_web_ws_readn
                testq %rax, %rax
                js .Lweb_ws_dr_done
                subq %r13, %r12
                jmp .Lweb_ws_dr_loop
            .Lweb_ws_dr_done:
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_send_frame(rdi=opcode, rsi=payload, rdx=len)
            # ------------------------------------------------------------------
            kof_web_ws_send_frame:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %r12
                movq %rsi, %r13
                movq %rdx, %r14
                leaq .Lweb_ws_fhdr(%rip), %rbx
                movl %r12d, %eax
                orl $0x80, %eax
                movb %al, 0(%rbx)
                cmpq $125, %r14
                ja .Lweb_ws_sf_ext16
                movl %r14d, %eax
                movb %al, 1(%rbx)
                movq $2, %r15
                jmp .Lweb_ws_sf_write
            .Lweb_ws_sf_ext16:
                cmpq $65535, %r14
                ja .Lweb_ws_sf_ext64
                movb $126, 1(%rbx)
                movq %r14, %rax
                movb %ah, 2(%rbx)
                movb %al, 3(%rbx)
                movq $4, %r15
                jmp .Lweb_ws_sf_write
            .Lweb_ws_sf_ext64:
                movb $127, 1(%rbx)
                movq %r14, %rax
                movq $9, %rcx
            .Lweb_ws_sf_e64:
                movb %al, (%rbx,%rcx)
                shrq $8, %rax
                decq %rcx
                cmpq $2, %rcx
                jae .Lweb_ws_sf_e64
                movq $10, %r15
            .Lweb_ws_sf_write:
                movq .Lweb_ws_fd(%rip), %rdi
                movq %rbx, %rsi
                movq %r15, %rdx
                call kof_web_ws_write_all
                testq %r14, %r14
                jle .Lweb_ws_sf_done
                movq .Lweb_ws_fd(%rip), %rdi
                movq %r13, %rsi
                movq %r14, %rdx
                call kof_web_ws_write_all
            .Lweb_ws_sf_done:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_close_frame(rdi=code, rsi=reason cstr)
            # payload = [code>>8, code&0xff] + reason; frame opcode 8.
            # ------------------------------------------------------------------
            kof_web_ws_close_frame:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %r12
                movq %rsi, %r13
                leaq .Lweb_ws_cpayload(%rip), %rbx
                movl %r12d, %eax
                movb %ah, 0(%rbx)
                movb %al, 1(%rbx)
                xorq %rcx, %rcx
            .Lweb_ws_cf_loop:
                movzbl (%r13,%rcx), %eax
                testb %al, %al
                jz .Lweb_ws_cf_send
                movb %al, 2(%rbx,%rcx)
                incq %rcx
                jmp .Lweb_ws_cf_loop
            .Lweb_ws_cf_send:
                movq $8, %rdi
                movq %rbx, %rsi
                leaq 2(%rcx), %rdx
                call kof_web_ws_send_frame
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_send(rdi=kofstr text) — context-fn `wsSend(text)`.
            # No-op sem conexão WS ativa (.Lweb_ws_fd == 0), como o JVM.
            # ------------------------------------------------------------------
            .globl kof_web_ws_send
            .type kof_web_ws_send, @function
            kof_web_ws_send:
                pushq %rbx
                movq %rdi, %rbx
                cmpq $0, .Lweb_ws_fd(%rip)
                je .Lweb_ws_ws_skip
                testq %rbx, %rbx
                jz .Lweb_ws_ws_skip
                movq $1, %rdi
                leaq 24(%rbx), %rsi
                movl 16(%rbx), %edx
                call kof_web_ws_send_frame
            .Lweb_ws_ws_skip:
                movq %rbx, %rax
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_message() -> String — context-fn `wsMessage()`.
            # Copia os bytes da mensagem TEXT corrente para uma Kof String
            # (o payload é reutilizado no próximo frame).
            # ------------------------------------------------------------------
            .globl kof_web_ws_message
            .type kof_web_ws_message, @function
            kof_web_ws_message:
                subq $8, %rsp
                leaq .Lweb_ws_payload(%rip), %rdi
                movq .Lweb_ws_msglen(%rip), %rsi
                call kof_string_from_literal
                addq $8, %rsp
                ret

            """;
    }
}
