package dev.kof.compiler.nat;

/**
 * kof.web server x86-64 (WEB004/#1159) — WebSocket handler-scoped: rota
 * kind=2, handshake RFC 6455 (Upgrade/Connection por token, versão "13",
 * chave não-vazia -> 101 com {@code Sec-WebSocket-Accept} ou 400), e o laço
 * de frames do {@code KofJsWsConnection} (PING->PONG, CLOSE->1000, TEXT
 * despacha o handler com {@code wsMessage()}/{@code wsSend}; recusas 1003
 * fragmento / 1002 sem máscara / 1009 frame > 1 MiB).
 */
public final class NativeWebWs {

    private NativeWebWs() {}

    static String source() {
        return """
            # =========== Web runtime x86-64: WS server (#1159) ===========
            .section .data
            .Lweb_ws_n_upgrade:     .asciz "upgrade"
            .Lweb_ws_n_conn:        .asciz "connection"
            .Lweb_ws_n_version:     .asciz "sec-websocket-version"
            .Lweb_ws_n_key:         .asciz "sec-websocket-key"
            .Lweb_ws_tok_websocket: .asciz "websocket"
            .Lweb_ws_tok_upgrade:   .asciz "upgrade"
            .Lweb_ws_head101:       .asciz "HTTP/1.1 101 Switching Protocols\\r\\nUpgrade: websocket\\r\\nConnection: Upgrade\\r\\nSec-WebSocket-Accept: "
            .Lweb_ws_tail:          .asciz "\\r\\n\\r\\n"
            .Lweb_ws_head400:       .asciz "HTTP/1.1 400 Bad Request\\r\\nContent-Length: 0\\r\\nConnection: close\\r\\n\\r\\n"
            .Lweb_ws_r1003:         .asciz "fragmented frames not supported"
            .Lweb_ws_r1002:         .asciz "client frame must be masked"
            .Lweb_ws_r1009:         .asciz "frame too large"
            .Lweb_ws_r1000:         .asciz ""
            .section .bss
            .balign 8
            .Lweb_ws_inptr:  .quad 0
            .Lweb_ws_inlen:  .quad 0
            .Lweb_ws_plen:   .quad 0
            .Lweb_ws_op:     .quad 0
            .Lweb_ws_fin:    .quad 0
            .Lweb_ws_masked: .quad 0
            .Lweb_ws_hdr:    .space 16
            .Lweb_ws_mask:   .space 4
            .section .text

            # ------------------------------------------------------------------
            # kof_web_ws_route(rdi=app, rsi=path kofstr, rdx=handler) — kind=2
            # ------------------------------------------------------------------
            .globl kof_web_ws_route
            .type kof_web_ws_route, @function
            kof_web_ws_route:
                movq .Lweb_nroutes(%rip), %r8
                imulq $32, %r8, %r9
                leaq .Lweb_routes(%rip), %r10
                addq %r9, %r10
                movq $0, 0(%r10)
                movq %rsi, 8(%r10)
                movq %rdx, 16(%r10)
                movq $2, 24(%r10)
                incq %r8
                movq %r8, .Lweb_nroutes(%rip)
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_hdrval(rdi=buf, rsi=len, rdx=name_cstr) -> rax=valptr
            # (0 ausente), rdx=vallen. Linhas separadas por \\n; nome ci até ':';
            # valor trim (espaço/TAB/CR/LF nas pontas) — o parse do host JS.
            # ------------------------------------------------------------------
            kof_web_ws_hdrval:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                leaq (%rdi,%rsi), %r12
                movq %rdx, %r13
                xorq %r14, %r14
            .Lweb_ws_hv_nlen:
                cmpb $0, (%r13,%r14)
                je .Lweb_ws_hv_nlen_done
                incq %r14
                jmp .Lweb_ws_hv_nlen
            .Lweb_ws_hv_nlen_done:
                cmpq %r12, %rbx
                jae .Lweb_ws_hv_miss
                movq %rbx, %r15
            .Lweb_ws_hv_scan:
                cmpq %r12, %r15
                jae .Lweb_ws_hv_scan_done
                cmpb $10, (%r15)
                je .Lweb_ws_hv_scan_done
                incq %r15
                jmp .Lweb_ws_hv_scan
            .Lweb_ws_hv_scan_done:
                movq %rbx, %rcx
            .Lweb_ws_hv_colon:
                cmpq %r15, %rcx
                jae .Lweb_ws_hv_next_line
                cmpb $58, (%rcx)
                je .Lweb_ws_hv_colon_found
                incq %rcx
                jmp .Lweb_ws_hv_colon
            .Lweb_ws_hv_colon_found:
                movq %rbx, %rax
            .Lweb_ws_hv_nlead:
                cmpq %rcx, %rax
                jae .Lweb_ws_hv_nlead_done
                movzbl (%rax), %edx
                cmpb $32, %dl
                je .Lweb_ws_hv_nlead_inc
                cmpb $9, %dl
                je .Lweb_ws_hv_nlead_inc
                jmp .Lweb_ws_hv_nlead_done
            .Lweb_ws_hv_nlead_inc:
                incq %rax
                jmp .Lweb_ws_hv_nlead
            .Lweb_ws_hv_nlead_done:
                movq %rcx, %rdx
            .Lweb_ws_hv_ntrail:
                cmpq %rax, %rdx
                jbe .Lweb_ws_hv_ntrail_done
                movzbl -1(%rdx), %r8d
                cmpb $32, %r8b
                je .Lweb_ws_hv_ntrail_dec
                cmpb $9, %r8b
                je .Lweb_ws_hv_ntrail_dec
                jmp .Lweb_ws_hv_ntrail_done
            .Lweb_ws_hv_ntrail_dec:
                decq %rdx
                jmp .Lweb_ws_hv_ntrail
            .Lweb_ws_hv_ntrail_done:
                movq %rdx, %rsi
                subq %rax, %rsi
                cmpq %r14, %rsi
                jne .Lweb_ws_hv_next_line
                xorq %r8, %r8
            .Lweb_ws_hv_cmp:
                cmpq %r14, %r8
                jae .Lweb_ws_hv_match
                movzbl (%rax,%r8), %edx
                orl $0x20, %edx
                movzbl (%r13,%r8), %edi
                orl $0x20, %edi
                cmpl %edi, %edx
                jne .Lweb_ws_hv_next_line
                incq %r8
                jmp .Lweb_ws_hv_cmp
            .Lweb_ws_hv_match:
                leaq 1(%rcx), %rax
            .Lweb_ws_hv_vlead:
                cmpq %r15, %rax
                jae .Lweb_ws_hv_vlead_done
                movzbl (%rax), %edx
                cmpb $32, %dl
                je .Lweb_ws_hv_vlead_inc
                cmpb $9, %dl
                je .Lweb_ws_hv_vlead_inc
                jmp .Lweb_ws_hv_vlead_done
            .Lweb_ws_hv_vlead_inc:
                incq %rax
                jmp .Lweb_ws_hv_vlead
            .Lweb_ws_hv_vlead_done:
                movq %r15, %rdx
            .Lweb_ws_hv_vtrail:
                cmpq %rax, %rdx
                jbe .Lweb_ws_hv_vtrail_done
                movzbl -1(%rdx), %r8d
                cmpb $32, %r8b
                je .Lweb_ws_hv_vtrail_dec
                cmpb $9, %r8b
                je .Lweb_ws_hv_vtrail_dec
                cmpb $13, %r8b
                je .Lweb_ws_hv_vtrail_dec
                cmpb $10, %r8b
                je .Lweb_ws_hv_vtrail_dec
                jmp .Lweb_ws_hv_vtrail_done
            .Lweb_ws_hv_vtrail_dec:
                decq %rdx
                jmp .Lweb_ws_hv_vtrail
            .Lweb_ws_hv_vtrail_done:
                subq %rax, %rdx
                jmp .Lweb_ws_hv_ret
            .Lweb_ws_hv_next_line:
                leaq 1(%r15), %rbx
                jmp .Lweb_ws_hv_nlen_done
            .Lweb_ws_hv_miss:
                xorq %rax, %rax
                xorq %rdx, %rdx
            .Lweb_ws_hv_ret:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_has_token(rdi=val, rsi=len, rdx=token_cstr) -> eax 1/0
            # Regra de lista RFC 7230: partes separadas por vírgula, trim,
            # igualdade case-insensitive (o hasToken do KofJsHeaders).
            # ------------------------------------------------------------------
            kof_web_ws_has_token:
                movq %rdi, %r8
                movq %rsi, %r9
                movq %rdx, %r10
                xorq %r11, %r11
            .Lweb_ws_ht_nlen:
                cmpb $0, (%r10,%r11)
                je .Lweb_ws_ht_nlen_done
                incq %r11
                jmp .Lweb_ws_ht_nlen
            .Lweb_ws_ht_nlen_done:
                testq %r11, %r11
                jz .Lweb_ws_ht_no
                xorq %rcx, %rcx
            .Lweb_ws_ht_outer:
                cmpq %r9, %rcx
                jae .Lweb_ws_ht_no
            .Lweb_ws_ht_skip:
                cmpq %r9, %rcx
                jae .Lweb_ws_ht_no
                movzbl (%r8,%rcx), %eax
                cmpb $44, %al
                je .Lweb_ws_ht_skip_inc
                cmpb $32, %al
                je .Lweb_ws_ht_skip_inc
                cmpb $9, %al
                je .Lweb_ws_ht_skip_inc
                cmpb $13, %al
                je .Lweb_ws_ht_skip_inc
                jmp .Lweb_ws_ht_part
            .Lweb_ws_ht_skip_inc:
                incq %rcx
                jmp .Lweb_ws_ht_skip
            .Lweb_ws_ht_part:
                movq %rcx, %rdi
            .Lweb_ws_ht_parts:
                cmpq %r9, %rcx
                jae .Lweb_ws_ht_parts_done
                cmpb $44, (%r8,%rcx)
                je .Lweb_ws_ht_parts_done
                incq %rcx
                jmp .Lweb_ws_ht_parts
            .Lweb_ws_ht_parts_done:
                movq %rcx, %rsi
            .Lweb_ws_ht_trim:
                cmpq %rdi, %rsi
                jbe .Lweb_ws_ht_trim_done
                movzbl -1(%r8,%rsi), %eax
                cmpb $32, %al
                je .Lweb_ws_ht_trim_dec
                cmpb $9, %al
                je .Lweb_ws_ht_trim_dec
                cmpb $13, %al
                je .Lweb_ws_ht_trim_dec
                jmp .Lweb_ws_ht_trim_done
            .Lweb_ws_ht_trim_dec:
                decq %rsi
                jmp .Lweb_ws_ht_trim
            .Lweb_ws_ht_trim_done:
                movq %rsi, %rax
                subq %rdi, %rax
                cmpq %r11, %rax
                jne .Lweb_ws_ht_next
                leaq (%r8,%rdi), %rsi
                xorq %rdx, %rdx
            .Lweb_ws_ht_cmp:
                cmpq %r11, %rdx
                jae .Lweb_ws_ht_yes
                movzbl (%rsi,%rdx), %eax
                orl $0x20, %eax
                movzbl (%r10,%rdx), %edi
                orl $0x20, %edi
                cmpl %edi, %eax
                jne .Lweb_ws_ht_next
                incq %rdx
                jmp .Lweb_ws_ht_cmp
            .Lweb_ws_ht_next:
                cmpq %r9, %rcx
                jae .Lweb_ws_ht_no
                incq %rcx
                jmp .Lweb_ws_ht_outer
            .Lweb_ws_ht_yes:
                movl $1, %eax
                ret
            .Lweb_ws_ht_no:
                xorl %eax, %eax
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_serve(rdi=client_fd, rsi=handler)
            # Handshake 101/400 e o laço de frames até EOF/timeout/close.
            # ------------------------------------------------------------------
            .globl kof_web_ws_serve
            .type kof_web_ws_serve, @function
            kof_web_ws_serve:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                movq %rsi, %r12
            # (a) Upgrade contém o token "websocket"
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_ws_n_upgrade(%rip), %rdx
                call kof_web_ws_hdrval
                testq %rax, %rax
                jz .Lweb_ws_sv_bad
                movq %rax, %rdi
                movq %rdx, %rsi
                leaq .Lweb_ws_tok_websocket(%rip), %rdx
                call kof_web_ws_has_token
                testl %eax, %eax
                jz .Lweb_ws_sv_bad
            # (b) Connection contém o token "upgrade"
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_ws_n_conn(%rip), %rdx
                call kof_web_ws_hdrval
                testq %rax, %rax
                jz .Lweb_ws_sv_bad
                movq %rax, %rdi
                movq %rdx, %rsi
                leaq .Lweb_ws_tok_upgrade(%rip), %rdx
                call kof_web_ws_has_token
                testl %eax, %eax
                jz .Lweb_ws_sv_bad
            # (c) Sec-WebSocket-Version == "13"
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_ws_n_version(%rip), %rdx
                call kof_web_ws_hdrval
                testq %rax, %rax
                jz .Lweb_ws_sv_bad
                cmpq $2, %rdx
                jne .Lweb_ws_sv_bad
                cmpb $49, (%rax)
                jne .Lweb_ws_sv_bad
                cmpb $51, 1(%rax)
                jne .Lweb_ws_sv_bad
            # (d) Sec-WebSocket-Key não-vazia (<= 200 bytes)
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_ws_n_key(%rip), %rdx
                call kof_web_ws_hdrval
                testq %rax, %rax
                jz .Lweb_ws_sv_bad
                cmpq $0, %rdx
                jle .Lweb_ws_sv_bad
                cmpq $200, %rdx
                jg .Lweb_ws_sv_bad
                movq %rax, %r13
                movq %rdx, %r14
                movq %r13, %rdi
                movq %r14, %rsi
                call kof_web_ws_accept
                movq %rax, %r13
                movq %rdx, %r14
                leaq .Lweb_skb(%rip), %rdi
                leaq .Lweb_ws_head101(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %r15
                xorq %rcx, %rcx
            .Lweb_ws_sv_accept:
                cmpq %r14, %rcx
                jae .Lweb_ws_sv_acc_done
                movb (%r13,%rcx), %al
                movb %al, (%r15,%rcx)
                incq %rcx
                jmp .Lweb_ws_sv_accept
            .Lweb_ws_sv_acc_done:
                addq %rcx, %r15
                movq %r15, %rdi
                leaq .Lweb_ws_tail(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %r15
                movq %rbx, %rdi
                leaq .Lweb_skb(%rip), %rsi
                movq %r15, %rdx
                subq %rsi, %rdx
                call kof_web_ws_write_all
                movq %rbx, .Lweb_ws_fd(%rip)
                movq .Lweb_reqlen(%rip), %rax
                subq .Lweb_reqconsumed(%rip), %rax
                jg .Lweb_ws_sv_left
                xorq %rax, %rax
            .Lweb_ws_sv_left:
                movq %rax, .Lweb_ws_inlen(%rip)
                leaq .Lweb_reqbuf(%rip), %rdx
                addq .Lweb_reqconsumed(%rip), %rdx
                movq %rdx, .Lweb_ws_inptr(%rip)
            .Lweb_ws_sv_loop:
                movq %rbx, %rdi
                leaq .Lweb_ws_hdr(%rip), %rsi
                movq $2, %rdx
                call kof_web_ws_readn
                testq %rax, %rax
                js .Lweb_ws_sv_end
                leaq .Lweb_ws_hdr(%rip), %rdx
                movzbl (%rdx), %eax
                movl %eax, %ecx
                andl $0x80, %ecx
                movq %rcx, .Lweb_ws_fin(%rip)
                movl %eax, %ecx
                andl $0x0F, %ecx
                movq %rcx, .Lweb_ws_op(%rip)
                movzbl 1(%rdx), %eax
                movl %eax, %ecx
                andl $0x80, %ecx
                movq %rcx, .Lweb_ws_masked(%rip)
                movl %eax, %ecx
                andl $0x7F, %ecx
                movq %rcx, .Lweb_ws_plen(%rip)
                cmpq $126, %rcx
                je .Lweb_ws_sv_ext16
                cmpq $127, %rcx
                je .Lweb_ws_sv_ext64
                jmp .Lweb_ws_sv_checks
            .Lweb_ws_sv_ext16:
                movq %rbx, %rdi
                leaq .Lweb_ws_hdr(%rip), %rsi
                movq $2, %rdx
                call kof_web_ws_readn
                testq %rax, %rax
                js .Lweb_ws_sv_end
                leaq .Lweb_ws_hdr(%rip), %rdx
                movzbl (%rdx), %eax
                shll $8, %eax
                movzbl 1(%rdx), %ecx
                orl %ecx, %eax
                movq %rax, .Lweb_ws_plen(%rip)
                jmp .Lweb_ws_sv_checks
            .Lweb_ws_sv_ext64:
                movq %rbx, %rdi
                leaq .Lweb_ws_hdr(%rip), %rsi
                movq $8, %rdx
                call kof_web_ws_readn
                testq %rax, %rax
                js .Lweb_ws_sv_end
                leaq .Lweb_ws_hdr(%rip), %r14
                xorq %rax, %rax
                xorq %rcx, %rcx
            .Lweb_ws_sv_e8:
                cmpq $8, %rcx
                jae .Lweb_ws_sv_e8_done
                shlq $8, %rax
                movzbl (%r14,%rcx), %edx
                orq %rdx, %rax
                incq %rcx
                jmp .Lweb_ws_sv_e8
            .Lweb_ws_sv_e8_done:
                movq %rax, .Lweb_ws_plen(%rip)
            .Lweb_ws_sv_checks:
                cmpq $0, .Lweb_ws_fin(%rip)
                je .Lweb_ws_sv_c1003
                cmpq $0, .Lweb_ws_masked(%rip)
                je .Lweb_ws_sv_c1002
                movq %rbx, %rdi
                leaq .Lweb_ws_mask(%rip), %rsi
                movq $4, %rdx
                call kof_web_ws_readn
                testq %rax, %rax
                js .Lweb_ws_sv_end
                movq .Lweb_ws_plen(%rip), %r13
                cmpq $1048576, %r13
                jg .Lweb_ws_sv_c1009
                testq %r13, %r13
                jle .Lweb_ws_sv_dispatch
                movq %rbx, %rdi
                leaq .Lweb_ws_payload(%rip), %rsi
                movq %r13, %rdx
                call kof_web_ws_readn
                testq %rax, %rax
                js .Lweb_ws_sv_end
                leaq .Lweb_ws_payload(%rip), %rdi
                leaq .Lweb_ws_mask(%rip), %rsi
                xorq %rcx, %rcx
            .Lweb_ws_sv_unmask:
                cmpq %r13, %rcx
                jae .Lweb_ws_sv_dispatch
                movq %rcx, %rax
                andq $3, %rax
                movzbl (%rsi,%rax), %edx
                movzbl (%rdi,%rcx), %eax
                xorl %edx, %eax
                movb %al, (%rdi,%rcx)
                incq %rcx
                jmp .Lweb_ws_sv_unmask
            .Lweb_ws_sv_dispatch:
                movq .Lweb_ws_op(%rip), %rax
                cmpq $9, %rax
                je .Lweb_ws_sv_ping
                cmpq $8, %rax
                je .Lweb_ws_sv_c1000
                cmpq $1, %rax
                je .Lweb_ws_sv_text
                jmp .Lweb_ws_sv_loop
            .Lweb_ws_sv_ping:
                movq $10, %rdi
                leaq .Lweb_ws_payload(%rip), %rsi
                movq .Lweb_ws_plen(%rip), %rdx
                call kof_web_ws_send_frame
                jmp .Lweb_ws_sv_loop
            .Lweb_ws_sv_text:
                movq .Lweb_ws_plen(%rip), %rax
                movq %rax, .Lweb_ws_msglen(%rip)
                testq %r12, %r12
                jz .Lweb_ws_sv_text_done
                movq %r12, %rdi
                xorl %esi, %esi
                movq 8(%rdi), %rax
                movq (%rax), %rax
                call *%rax
            .Lweb_ws_sv_text_done:
                movq $0, .Lweb_ws_msglen(%rip)
                jmp .Lweb_ws_sv_loop
            .Lweb_ws_sv_c1003:
                movq $1003, %rdi
                leaq .Lweb_ws_r1003(%rip), %rsi
                call kof_web_ws_close_frame
                movq .Lweb_ws_plen(%rip), %rsi
                cmpq $0, .Lweb_ws_masked(%rip)
                je .Lweb_ws_sv_c1003_drain
                addq $4, %rsi
            .Lweb_ws_sv_c1003_drain:
                movq %rbx, %rdi
                call kof_web_ws_drain
                jmp .Lweb_ws_sv_end
            .Lweb_ws_sv_c1002:
                movq $1002, %rdi
                leaq .Lweb_ws_r1002(%rip), %rsi
                call kof_web_ws_close_frame
                movq %rbx, %rdi
                movq .Lweb_ws_plen(%rip), %rsi
                call kof_web_ws_drain
                jmp .Lweb_ws_sv_end
            .Lweb_ws_sv_c1009:
                movq $1009, %rdi
                leaq .Lweb_ws_r1009(%rip), %rsi
                call kof_web_ws_close_frame
                jmp .Lweb_ws_sv_end
            .Lweb_ws_sv_c1000:
                movq $1000, %rdi
                leaq .Lweb_ws_r1000(%rip), %rsi
                call kof_web_ws_close_frame
                jmp .Lweb_ws_sv_end
            .Lweb_ws_sv_bad:
                leaq .Lweb_skb(%rip), %rdi
                leaq .Lweb_ws_head400(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %r13
                leaq .Lweb_skb(%rip), %rsi
                movq %r13, %rdx
                subq %rsi, %rdx
                movq %rbx, %rdi
                call kof_web_ws_write_all
            .Lweb_ws_sv_end:
                movq $0, .Lweb_ws_fd(%rip)
                movq $0, .Lweb_ws_msglen(%rip)
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            """;
    }
}
