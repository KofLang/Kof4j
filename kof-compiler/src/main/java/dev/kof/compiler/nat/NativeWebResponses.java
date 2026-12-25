package dev.kof.compiler.nat;

/**
 * kof.web server x86-64 (WEB002) — helpers de resposta: crlf, append_cstr,
 * 200 route-match, 404 Not Found + literais finais.
 * Extraído de NativeWebRuntime (REFACTOR-500 Fase 8); a concatenação em
 * NativeWebRuntime preserva o assembly injetado byte-a-byte.
 */
public final class NativeWebResponses {

    private NativeWebResponses() {}

    static String source() {
        return """
            # ------------------------------------------------------------------
            # §1159 keep-alive: os literais/flag da conexão persistente
            # ------------------------------------------------------------------
            .section .data
            .Lweb_hck: .asciz "Connection: keep-alive\\r\\n"
            .Lweb_n_http11: .asciz "HTTP/1.1"
            .Lweb_n_http10: .asciz "HTTP/1.0"
            .Lweb_n_conn: .asciz "connection:"
            .Lweb_n_close: .asciz "close"
            .Lweb_n_keepalive: .asciz "keep-alive"
            .Lweb_n_clen: .asciz "content-length:"
            .section .bss
            .balign 8
            .Lweb_keepalive:  .quad 0
            .Lweb_reqlen:     .quad 0
            .Lweb_hdrend:     .quad 0
            .Lweb_reqconsumed: .quad 0
            .section .text
            # ------------------------------------------------------------------
            # helpers send (rdi = client_fd)
            # ------------------------------------------------------------------
            # grava CRLF e retorna cursor+2 (além de rdi)
            _kof_web_crlf:
                movb $13, (%rdi)
                incq %rdi
                movb $10, (%rdi)
                incq %rdi
                ret

            # copia cstr (rsi) para dst (rdi) byte a byte; retorna fim do dst
            kof_web_append_cstr:
            .Lwa:
                movzbl (%rsi), %eax
                testb %al, %al
                jz .Lwadone
                movb %al, (%rdi)
                incq %rdi
                incq %rsi
                jmp .Lwa
            .Lwadone:
                movq %rdi, %rax
                ret

            # 200 route-match: escreve resposta com "route-match"
            kof_web_send_match:
                pushq %rbx
                movq %rdi, %rbx
                leaq .Lweb_skb(%rip), %rdi
                leaq .Lweb_h1(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_ok(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_hct(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_hcc(%rip), %rsi
                cmpq $0, .Lweb_keepalive(%rip)
                je .Lwsm_conn_ok
                leaq .Lweb_hck(%rip), %rsi
            .Lwsm_conn_ok:
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_hnl(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                # Content-Length: 11
                movb $'1', (%rdi)
                incq %rdi
                movb $'1', (%rdi)
                incq %rdi
                call _kof_web_crlf
                call _kof_web_crlf      # header-end LF+LF
                # body
                leaq .Lweb_body_ok(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                # write(f, skb, cursor - skb)
                leaq .Lweb_skb(%rip), %rsi
                movq %rdi, %rdx
                subq %rsi, %rdx
                movq %rbx, %rdi
                call kof_plat_write                    # SYS_write
                popq %rbx
                ret

            # 404 Not Found (corpo curto)
            kof_web_send_404:
                pushq %rbx
                movq %rdi, %rbx
                leaq .Lweb_skb(%rip), %rdi
                leaq .Lweb_h1(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_nf(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_hcc(%rip), %rsi
                cmpq $0, .Lweb_keepalive(%rip)
                je .Lw404_conn_ok
                leaq .Lweb_hck(%rip), %rsi
            .Lw404_conn_ok:
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_hnl(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                # Content-Length: 9
                movb $'9', (%rdi)
                incq %rdi
                call _kof_web_crlf
                call _kof_web_crlf
                # body "Not Found"
                leaq .Lweb_nfbody(%rip), %rsi
                call kof_web_append_cstr
                movq %rax, %rdi
                leaq .Lweb_skb(%rip), %rsi
                movq %rdi, %rdx
                subq %rsi, %rdx
                movq %rbx, %rdi
                call kof_plat_write
                popq %rbx
                ret

            .section .data
            .Lweb_nfbody: .asciz "Not Found"
            .Lweb_body_hello_lit: .asciz "hello"
            .section .text

            # ------------------------------------------------------------------
            # §1159: kof_web_has_ci(rdi=buf, rsi=len, rdx=needle_cstr) -> eax
            # busca substring SEM distincao de caixa ASCII (o contrato do JVM:
            # headers comparados em minusculas). 1 = achou, 0 = nao.
            # ------------------------------------------------------------------
            .globl kof_web_has_ci
            .type kof_web_has_ci, @function
            kof_web_has_ci:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx                  # buf
                movq %rsi, %r12                  # len
                movq %rdx, %r13                  # needle
                xorq %r14, %r14                  # nlen
            .Lhci_nlen:
                cmpb $0, (%r13,%r14)
                je .Lhci_nlen_done
                incq %r14
                jmp .Lhci_nlen
            .Lhci_nlen_done:
                testq %r14, %r14
                jz .Lhci_no
                cmpq %r12, %r14
                ja .Lhci_no
                xorq %r15, %r15                  # i
            .Lhci_scan:
                movq %r12, %rax
                subq %r14, %rax                  # len - nlen
                cmpq %rax, %r15
                ja .Lhci_no
                xorq %rcx, %rcx                  # j
            .Lhci_cmp:
                cmpq %r14, %rcx
                jae .Lhci_yes
                leaq (%rbx,%r15), %r8
                movzbl (%r8,%rcx), %eax
                orl $0x20, %eax                  # ASCII lower
                movzbl (%r13,%rcx), %edx
                orl $0x20, %edx
                cmpl %edx, %eax
                jne .Lhci_next
                incq %rcx
                jmp .Lhci_cmp
            .Lhci_next:
                incq %r15
                jmp .Lhci_scan
            .Lhci_yes:
                movl $1, %eax
                jmp .Lhci_ret
            .Lhci_no:
                xorl %eax, %eax
            .Lhci_ret:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # §1159 pipelining: kof_web_hdr_end(rdi=buf, rsi=len) -> rax
            # Fim do CABECALHO da primeira request (indice do CRLFCRLF + 4);
            # len quando nao ha separador (request parcial/nao enquadrada).
            # ------------------------------------------------------------------
            .globl kof_web_hdr_end
            .type kof_web_hdr_end, @function
            kof_web_hdr_end:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq %rsi, %r12
                xorq %r13, %r13
            .Lhe_seek:
                leaq 4(%r13), %rax
                cmpq %r12, %rax
                ja .Lhe_none
                cmpb $13, (%rbx,%r13)
                jne .Lhe_next
                cmpb $10, 1(%rbx,%r13)
                jne .Lhe_next
                cmpb $13, 2(%rbx,%r13)
                jne .Lhe_next
                cmpb $10, 3(%rbx,%r13)
                jne .Lhe_next
                leaq 4(%r13), %rax
                jmp .Lhe_ret
            .Lhe_next:
                incq %r13
                jmp .Lhe_seek
            .Lhe_none:
                movq %r12, %rax
            .Lhe_ret:
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # §1159 pipelining: kof_web_req_consumed(rdi=buf, rsi=len) -> rax
            # Quantos bytes de .Lweb_reqbuf UMA request ocupa: ate o fim do
            # cabecalho (CRLFCRLF) mais o Content-Length (quando ha corpo).
            # Sem CRLFCRLF -> devolve len (sem enquadramento, nada a pipelinar).
            # Content-Length maior que o buffer -> devolve len (corpo parcial).
            # ------------------------------------------------------------------
            .globl kof_web_req_consumed
            .type kof_web_req_consumed, @function
            kof_web_req_consumed:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx                  # buf
                movq %rsi, %r12                  # len
                xorq %r13, %r13                  # i
            .Lrc_seek:
                leaq 4(%r13), %rax
                cmpq %r12, %rax
                ja .Lrc_none                     # less than 4 bytes left
                cmpb $13, (%rbx,%r13)
                jne .Lrc_nseek
                cmpb $10, 1(%rbx,%r13)
                jne .Lrc_nseek
                cmpb $13, 2(%rbx,%r13)
                jne .Lrc_nseek
                cmpb $10, 3(%rbx,%r13)
                jne .Lrc_nseek
                # separator at r13 -> header_end = r13+4
                leaq 4(%r13), %r14
                # locate "content-length:" in the header bytes [0, r13)
                # (reuse the case-insensitive search over the header slice)
                movq %rbx, %rdi
                movq %r13, %rsi
                leaq .Lweb_n_clen(%rip), %rdx
                call kof_web_has_ci
                testl %eax, %eax
                jz .Lrc_ret_hdr
                # find the offset again to read the digits right after it
                # (simple rescan: locate the needle in the header slice)
                movq %rbx, %rdi
                movq %r13, %rsi
                leaq .Lweb_n_clen(%rip), %rdx
                call kof_web_needle_pos
                testq %rax, %rax
                js .Lrc_ret_hdr
                # rax = offset of the needle; skip past it (needle len 15)
                addq $15, %rax
                xorq %r15, %r15                  # cl = 0
            .Lrc_skips:
                cmpq %r13, %rax
                jae .Lrc_skipd
                movzbl (%rbx,%rax), %ecx
                cmpb $32, %cl
                je .Lrc_skip1
                cmpb $9, %cl
                je .Lrc_skip1
                jmp .Lrc_skipd
            .Lrc_skip1:
                incq %rax
                jmp .Lrc_skips
            .Lrc_skipd:
                # parse digits until CR/LF/space
            .Lrc_dig:
                cmpq %r13, %rax
                jae .Lrc_digd
                movzbl (%rbx,%rax), %ecx
                subl $48, %ecx
                cmpl $9, %ecx
                ja .Lrc_digd
                imulq $10, %r15, %r15
                addq %rcx, %r15
                incq %rax
                jmp .Lrc_dig
            .Lrc_digd:
                # consumed = header_end + cl; if > len -> len (partial)
                leaq (%r14,%r15), %rax
                cmpq %r12, %rax
                ja .Lrc_none
                jmp .Lrc_ret
            .Lrc_ret_hdr:
                movq %r14, %rax
                jmp .Lrc_ret
            .Lrc_none:
                movq %r12, %rax
            .Lrc_ret:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Lrc_nseek:
                incq %r13
                jmp .Lrc_seek

            # ------------------------------------------------------------------
            # §1159: kof_web_needle_pos(rdi=buf, rsi=len, rdx=needle_cstr) -> rax
            # offset da primeira ocorrencia case-insensitive; -1 se nao achou.
            # ------------------------------------------------------------------
            .globl kof_web_needle_pos
            .type kof_web_needle_pos, @function
            kof_web_needle_pos:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx                  # buf
                movq %rsi, %r12                  # len
                movq %rdx, %r13                  # needle
                xorq %r14, %r14                  # nlen
            .Lnp_nlen:
                cmpb $0, (%r13,%r14)
                je .Lnp_nlen_done
                incq %r14
                jmp .Lnp_nlen
            .Lnp_nlen_done:
                testq %r14, %r14
                jz .Lnp_no
                cmpq %r12, %r14
                ja .Lnp_no
                xorq %r15, %r15                  # i
            .Lnp_scan:
                movq %r12, %rax
                subq %r14, %rax
                cmpq %rax, %r15
                ja .Lnp_no
                xorq %rcx, %rcx                  # j
            .Lnp_cmp:
                cmpq %r14, %rcx
                jae .Lnp_yes
                leaq (%rbx,%r15), %r8
                movzbl (%r8,%rcx), %eax
                orl $0x20, %eax
                movzbl (%r13,%rcx), %edx
                orl $0x20, %edx
                cmpl %edx, %eax
                jne .Lnp_next
                incq %rcx
                jmp .Lnp_cmp
            .Lnp_next:
                incq %r15
                jmp .Lnp_scan
            .Lnp_yes:
                movq %r15, %rax
                jmp .Lnp_ret
            .Lnp_no:
                movq $-1, %rax
            .Lnp_ret:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            """;
    }
}
