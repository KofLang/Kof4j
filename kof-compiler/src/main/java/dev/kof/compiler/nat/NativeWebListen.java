package dev.kof.compiler.nat;

/**
 * kof.web server x86-64 (WEB002) — listen/bind/accept loop + handle_client
 * (parse method/path, match de rotas, despacho via trampolim, write do body).
 * Extraído de NativeWebRuntime (REFACTOR-500 Fase 8); a concatenação em
 * NativeWebRuntime preserva o assembly injetado byte-a-byte.
 */
public final class NativeWebListen {

    private NativeWebListen() {}

    static String source() {
        return """
            # ------------------------------------------------------------------
            # my_strlen vs Kof-String (Kof Expands tipo String em (char*, len))
            # Calcula uma string C em rdi e devolve rax=ptr; len em rdx.
            # ------------------------------------------------------------------
            # Não sei — uso o que existe: kof_string_to_cstring? Não sei se existe.
            # Build-to-order: apenas retorno o body nochamlot.

            # ------------------------------------------------------------------
            # listen(row_ptr rdi, port_int rsi)
            # Estratégia: criar socket direto; só sem raw syscalls.
            # ------------------------------------------------------------------
            .globl kof_web_listen
            .type kof_web_listen, @function
            kof_web_listen:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                movq %rsi, %r14                  # port (rbx = align16 lixo)
                movl $2, %edi
                movl $1, %esi
                xorl %edx, %edx
                call kof_plat_net_socket                   # SYS_socket
                testq %rax, %rax
                js .Lwl_fail
                movq %rax, %rbx                  # server_fd
                # bind
                subq $16, %rsp
                movw $2, (%rsp)
                movq %r14, %rax
                movzx %ax, %eax
                xchgb %al, %ah                   # htons
                movw %ax, 2(%rsp)
                movl $0, 4(%rsp)                 # 0.0.0.0
                movq $0, 8(%rsp)
                movq %rbx, %rdi
                movq %rsp, %rsi
                movl $16, %edx
                call kof_plat_net_bind                   # SYS_bind
                testq %rax, %rax
                js .Lwl_bf
                addq $16, %rsp
                # listen
                movq %rbx, %rdi
                movl $64, %esi
                call kof_plat_net_listen                   # SYS_listen
            # ---- accept loop ----
            .Lwl_accept:
                movq %rbx, %rdi
                xorl %esi, %esi
                xorl %edx, %edx
                xorl %r10d, %r10d
                call kof_plat_net_accept                   # SYS_accept
                testq %rax, %rax
                js .Lwl_accept
                movq %rax, %r12                  # client_fd
                # §1159 keep-alive: timeout de leitura de 5s no cliente (struct
                # timeval 16B: tv_sec=5, tv_usec=0) — a conexão persistente não
                # pode pendurar o loop de accept; o JVM usa KEEP_ALIVE_IDLE_MS=5s.
                subq $16, %rsp
                movq $5, (%rsp)
                movq $0, 8(%rsp)
                movq %r12, %rdi
                movl $1, %esi                    # SOL_SOCKET
                movl $20, %edx                   # SO_RCVTIMEO (Linux)
                movq %rsp, %r10
                movl $16, %r8d
                call kof_plat_setsockopt
                addq $16, %rsp
                movq %r12, %rdi                  # passa para handle_client
                call kof_web_handle_client
                movq %r12, %rdi
                call kof_plat_close                    # SYS_close
                jmp .Lwl_accept
            .Lwl_bf:
                addq $16, %rsp
            .Lwl_fail:
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # handle_client(rdi = client_fd)
            # Fluxo: lê request → parseia method+path → pesquisa em routes
            # → responde (200 "route-match" se achou, 404 senão).
            # ------------------------------------------------------------------
            .globl kof_web_handle_client
            .type kof_web_handle_client, @function
            kof_web_handle_client:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx                  # fd
            .Lwh_read_loop:
                # §1159 keep-alive: reset per-request state (status, headers,
                # params) before each request on the persistent connection
                movq $0, .Lweb_status_code(%rip)
                movq $0, .Lweb_status_text(%rip)
                movq $0, .Lweb_hdrq_n(%rip)
                movq $0, .Lweb_params_n(%rip)
                movq $0, .Lweb_keepalive(%rip)

                # read
                movq %rbx, %rdi
                leaq .Lweb_reqbuf(%rip), %rsi
                movl $16384, %edx
                call kof_plat_read
                testq %rax, %rax
                jle .Lwh_done                    # EOF / timeout / error -> close
                movq %rax, %r15                  # len total
            .Lwh_parse_start:
                # §1159 pipelining: the parse below consumes .Lweb_reqbuf[0..r15).
                # Leftover bytes from a pipelined request arrive here via
                # .Lwh_done (shifted to the front, r15 = leftover). The length
                # lives in a static too: a Kof handler call may clobber r15.
                movq %r15, .Lweb_reqlen(%rip)
                leaq .Lweb_reqbuf(%rip), %rdi
                movq %r15, %rsi
                call kof_web_hdr_end
                movq %rax, .Lweb_hdrend(%rip)
                leaq .Lweb_reqbuf(%rip), %rdi
                movq %r15, %rsi
                call kof_web_req_consumed
                movq %rax, .Lweb_reqconsumed(%rip)

                # §1159 keep-alive (RFC 9112 §9.3, the JVM/JS contract):
                # HTTP/1.1 persistente a nao ser "Connection: close"; HTTP/1.0
                # so com "Connection: keep-alive". Scan ONLY this request's
                # header block (a pipelined second request has its own headers).
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_n_http11(%rip), %rdx
                call kof_web_has_ci
                testl %eax, %eax
                jz .Lwh_ka_http10
                # HTTP/1.1: keep-alive unless "Connection: close"
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_n_conn(%rip), %rdx
                call kof_web_has_ci
                testl %eax, %eax
                jz .Lwh_ka_yes
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_n_close(%rip), %rdx
                call kof_web_has_ci
                testl %eax, %eax
                jnz .Lwh_ka_no
                jmp .Lwh_ka_yes
            .Lwh_ka_http10:
                leaq .Lweb_reqbuf(%rip), %rdi
                movq .Lweb_hdrend(%rip), %rsi
                leaq .Lweb_n_keepalive(%rip), %rdx
                call kof_web_has_ci
                testl %eax, %eax
                jz .Lwh_ka_no
            .Lwh_ka_yes:
                movq $1, .Lweb_keepalive(%rip)
                jmp .Lwh_ka_done
            .Lwh_ka_no:
                movq $0, .Lweb_keepalive(%rip)
            .Lwh_ka_done:

                # ------- T4: detecta body (apos CRLF CRLF) -------
                # §1159 pipelining: the body ends at the request's consumed
                # length (header_end + Content-Length), not at the end of the
                # buffer — a pipelined second request sits after it.
                leaq .Lweb_reqbuf(%rip), %r8     # cursor
                movq .Lweb_reqconsumed(%rip), %r9
                addq %r8, %r9                    # end of this request
                leaq .Lweb_reqbuf(%rip), %rsi    # scan todas: \r\n\r\n
            .Lwh_bodyseek:
                cmpq %r9, %rsi
                jae .Lwh_nobody
                movb (%rsi), %al
                cmpb $13, %al
                jne .Lwh_seeknext
                movb 1(%rsi), %al
                cmpb $10, %al
                jne .Lwh_seeknext
                movb 2(%rsi), %al
                cmpb $13, %al
                jne .Lwh_seeknext
                movb 3(%rsi), %al
                cmpb $10, %al
                jne .Lwh_seeknext
                # achou body separator: body comeca em rsi+4
                leaq 4(%rsi), %rdi               # body ptr
                movq %r9, %rsi                   # end
                subq %rdi, %rsi                  # body len
                call kof_web_set_body_ctx
                jmp .Lwh_parsedone
            .Lwh_seeknext:
                incq %rsi
                jmp .Lwh_bodyseek
            .Lwh_nobody:
                leaq .Lweb_reqbuf(%rip), %rdi
                xorq %rsi, %rsi
                call kof_web_set_body_ctx
            .Lwh_parsedone:

                # ------- parse METHOD -------
                leaq .Lweb_reqbuf(%rip), %r8     # cursor
                movq %r8, %r9                    # method_start
            .Lwh_m:
                movb (%r8), %al
                cmpb $32, %al                    # ' '
                je .Lwh_m_done
                incq %r8
                jmp .Lwh_m
            .Lwh_m_done:
                movq %r8, %r10                   # method_end
                incq %r8                         # skip space
                # ------- parse PATH -------
                movq %r8, %r11                   # path_start
            .Lwh_p:
                movb (%r8), %al
                cmpb $32, %al
                je .Lwh_p_done
                cmpb $'\\r', %al
                je .Lwh_p_done
                incq %r8
                jmp .Lwh_p
            .Lwh_p_done:
                # §1159 (21/11): o PATH é separado do QUERY STRING — o
                # roteamento casa o path SEM o "?..." (antes, o request
                # "/list?page=2" casava "/list?page=2" e dava 404) e o
                # path() devolve o path sem o query (o contrato do
                # readRequest do JVM: path = fullPath.substring(0, q)).
                # O helper devolve o comprimento do path SEM o query.
                movq %r11, %rdi                  # path chars
                movq %r8, %rsi
                subq %r11, %rsi                  # path len (com o query)
                pushq %r8
                pushq %r9
                pushq %r10
                pushq %r11
                call kof_web_split_query
                popq %r11
                popq %r10
                popq %r9
                popq %r8
                addq %r11, %rax                  # path_end = path_start + len
                movq %rax, %r12

                # r9=method_start r10=method_end r11=path_start r12=path_end

                # ------- lookup -------
                movq .Lweb_nroutes(%rip), %r13   # count
                leaq .Lweb_routes(%rip), %r14    # base
                xorq %rcx, %rcx                  # idx
            .Lwh_loop:
                cmpq %r13, %rcx
                jae .Lwh_404
                # r14 + rcx*32
                movq %rcx, %rax
                imulq $32, %rax, %rax
                leaq (%r14,%rax), %r8            # route[i] (entry)
                # §1159 SSE/WS: rota kind != 0 (SSE=1, WS=2) ignora o método no
                # match (contrato JVM) — o slot method dessas rotas é 0.
                cmpq $0, 24(%r8)
                jne .Lwh_cmdone
                # kof method
                movq 0(%r8), %rdi                # method ptr (kof string)
                # method string é (len14 %rdi, chars @ 24(%rdi))
                movl 16(%rdi), %eax              # kof len
                movq %r10, %rdx                  # method_end
                subq %r9, %rdx                   # method_req_len
                cmpl %eax, %edx
                jne .Lwh_next
                # compara chars
                leaq 24(%rdi), %rsi              # src chars
                leaq 0(%r9), %rdi                # req method chars
                # loop
                xorl %eax, %eax
            .Lwh_cm:
                cmpl %edx, %eax
                jae .Lwh_cmdone
                movb (%rsi,%rax), %r8b
                cmpb (%rdi,%rax), %r8b
                jne .Lwh_next
                incl %eax
                jmp .Lwh_cm
            .Lwh_cmdone:
                # §1159 (20/11): o match do PATH agora é por SEGMENTO (aceita
                # `:name` e captura o valor) — o helper preenche .Lweb_params.
                # r9/r10/r11 (os limites do method/path) e rcx (o índice da
                # rota) sobrevivem ao call: o helper usa-os como scratch.
                movq %rcx, %rax
                imulq $32, %rax, %rax
                leaq (%r14,%rax), %r8
                movq 8(%r8), %rdi                # path pattern kofstr
                movq %r11, %rsi                  # req path chars
                movq %r12, %rdx
                subq %r11, %rdx                  # req path len
                pushq %r9
                pushq %r10
                pushq %r11
                pushq %rcx
                call kof_web_match_path
                popq %rcx
                popq %r11
                popq %r10
                popq %r9
                testl %eax, %eax
                jne .Lwh_cpdone
                jmp .Lwh_next
            .Lwh_cpdone:
                # ------- §1159 (20/11): o CONTEXTO é guardado ANTES do
                # handler rodar: método (r9..r10) e path (r11..r12) para
                # kof_web_method()/kof_web_path(). (Os r9..r12 estão vivos
                # aqui; r13/r14 são os dados do lookup.)
                # o índice da rota (rcx) é REUSADO pelo código abaixo — o
                # pushq o preserva e ALINHA o rsp para o call (SysV).
                pushq %rcx
                movq %r9, %rdi                 # method chars
                movq %r10, %rsi
                subq %r9, %rsi                 # method len
                movq %r11, %rdx                # path chars
                movq %r12, %rcx
                subq %r11, %rcx                # path len
                call kof_web_set_req_ctx
                popq %rcx
                # ------- MATCH: invoca handler via trampolim -------
                # handler obj está em 16(%r14,%rax-slot-atual) — reaponto:
                movq %rcx, %rax
                imulq $32, %rax, %rax
                leaq .Lweb_routes(%rip), %r11
                addq %rax, %r11
                # §1159 SSE/WS (kind 1/2) → serve; handler em 16(%r11)
                cmpq $1, 24(%r11)
                je .Lwh_sse
                cmpq $2, 24(%r11)
                je .Lwh_ws
                movq 16(%r11), %rdi              # handler object
                testq %rdi, %rdi
                jz .Lwh_hello
                movq 8(%rdi), %rax               # vtable
                movq (%rax), %rax                # invoke
                # ABI SysV: call *%rax — precisa rsp alinhado; estamos após 5 pushes+1
                subq $8, %rsp
                call *%rax
                addq $8, %rsp
                # rax = KofString (body)
                testq %rax, %rax
                jz .Lwh_hello                    # null → hello
                movq %rbx, %rdi
                movq %rax, %rsi                  # body ptr (String)
                call kof_web_write_body_response
                jmp .Lwh_done

            # ------- 404 -------
            .Lwh_next:
                incq %rcx
                jmp .Lwh_loop

            # ------- MATCH fallback: responde "hello" se handler null -------
            .Lwh_hello:
                movq %rbx, %rdi
                leaq .Lweb_body_hello_lit(%rip), %rsi
                call kof_web_write_body_response
                jmp .Lwh_done

            # ------- SSE/WS (#1159): handler em 16(%r11) → serve, fecha -------
            .Lwh_sse:
            .Lwh_ws:
                movq %rbx, %rdi
                movq 16(%r11), %rsi
                cmpq $2, 24(%r11)
                je .Lwh_wsc
                call kof_web_sse_serve
                jmp .Lwh_close
            .Lwh_wsc:
                call kof_web_ws_serve
                jmp .Lwh_close

            # ---------------------------------------
            # write_body_response: rdi=client_fd, rsi=KofString(body)
            # Escreve header 200 + Content-Length + CRLF + body
            # ---------------------------------------
            kof_web_write_body_response:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                movq %rdi, %rbx                  # fd
                movq %rsi, %r12                  # body String
                leaq .Lweb_skb(%rip), %r13
                # cabecalho 200 OK (sem literais CRLF aqui no asm-comment)
                leaq .Lweb_h1(%rip), %rsi
                movq %r13, %rdi
                call kof_web_append_cstr
                movq %rax, %r13
                # §1159 (20/11): o status guardado (default 200) — o número
                # vai pelo kof_int_to_string e o texto pelo ponteiro guardado
                # pelo kof_web_status (0 = "OK"/200).
                movq .Lweb_status_code(%rip), %rdi
                testq %rdi, %rdi
                jne .Lwb_st_num
                movl $200, %edi
            .Lwb_st_num:
                call kof_int_to_string
                movl 16(%rax), %edx
                leaq 24(%rax), %rsi
            .Lwb_st_cl:
                movb (%rsi), %cl
                movb %cl, (%r13)
                incq %r13
                incq %rsi
                decl %edx
                jnz .Lwb_st_cl
                movb $32, (%r13); incq %r13
                movq .Lweb_status_text(%rip), %rsi
                testq %rsi, %rsi
                jne .Lwb_st_txt
                leaq .Lweb_st_ok(%rip), %rsi
            .Lwb_st_txt:
                movb (%rsi), %cl
                testb %cl, %cl
                je .Lwb_st_done
                movb %cl, (%r13)
                incq %r13
                incq %rsi
                jmp .Lwb_st_txt
            .Lwb_st_done:
                movb $13, (%r13); incq %r13
                movb $10, (%r13); incq %r13
                # §1159 (20/11): a FILA de headers (setados pelo handler).
                # Sem chamadas dentro do laço: r10/r11 são scratch seguros.
                xorq %r14, %r14
            .Lwb_hdrs:
                cmpq .Lweb_hdrq_n(%rip), %r14
                jae .Lwb_hdrs_done
                movq %r14, %rax
                imulq $32, %rax, %rax
                leaq .Lweb_hdrq(%rip), %r10
                addq %rax, %r10
                # nome (kofstr ptr @0): len @16, chars @24
                movq 0(%r10), %rsi
                movl 16(%rsi), %r11d
                addq $24, %rsi
                xorq %r8, %r8
            .Lwb_hn:
                cmpl %r11d, %r8d
                jae .Lwb_hn_done
                movzbl (%rsi,%r8), %eax
                movb %al, (%r13)
                incq %r13
                incq %r8
                jmp .Lwb_hn
            .Lwb_hn_done:
                movb $58, (%r13); incq %r13
                movb $32, (%r13); incq %r13
                # valor (kofstr ptr @8)
                movq 8(%r10), %rsi
                movl 16(%rsi), %r11d
                addq $24, %rsi
                xorq %r8, %r8
            .Lwb_hv:
                cmpl %r11d, %r8d
                jae .Lwb_hv_done
                movzbl (%rsi,%r8), %eax
                movb %al, (%r13)
                incq %r13
                incq %r8
                jmp .Lwb_hv
            .Lwb_hv_done:
                movb $13, (%r13); incq %r13
                movb $10, (%r13); incq %r13
                incq %r14
                jmp .Lwb_hdrs
            .Lwb_hdrs_done:
                # §1159 keep-alive: a Connection da resposta espelha a request
                leaq .Lweb_hcc(%rip), %rsi
                cmpq $0, .Lweb_keepalive(%rip)
                je .Lwb_conn_ok
                leaq .Lweb_hck(%rip), %rsi
            .Lwb_conn_ok:
                movq %r13, %rdi
                call kof_web_append_cstr
                movq %rax, %r13
                leaq .Lweb_hct(%rip), %rsi
                movq %r13, %rdi
                call kof_web_append_cstr
                movq %rax, %r13
                leaq .Lweb_hnl(%rip), %rsi
                movq %r13, %rdi
                call kof_web_append_cstr
                movq %rax, %r13
                # Content-Length value (kof_int_to_string)
                movl 16(%r12), %edi              # body len (Int32)
                call kof_int_to_string
                # rax=String; append
                movl 16(%rax), %edx              # len deste String
                leaq 24(%rax), %rsi              # chars
            .Lwb_resp_cl:
                movb (%rsi), %cl
                movb %cl, (%r13)
                incq %r13
                incq %rsi
                decl %edx
                jnz .Lwb_resp_cl
                # CRLF CRLF
                movb $13, (%r13); incq %r13
                movb $10, (%r13); incq %r13
                movb $13, (%r13); incq %r13
                movb $10, (%r13); incq %r13
                # Body bytes (len da KofString)
                movl 16(%r12), %r14d             # len
                leaq 24(%r12), %rsi              # chars
                xorq %rdx, %rdx
            .Lwb_body:
                cmpl %edx, %r14d
                jle .Lwb_body_done
                movb (%rsi,%rdx), %cl
                movb %cl, (%r13)
                incq %r13
                incq %rdx
                jmp .Lwb_body
            .Lwb_body_done:
                # write(f, skb, cursor - skb)
                leaq .Lweb_skb(%rip), %rsi
                movq %r13, %rdx
                subq %rsi, %rdx
                movq %rbx, %rdi
                call kof_plat_write                    # SYS_write
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret


            # ------- 404 -------
            .Lwh_404:
                movq %rbx, %rdi
                call kof_web_send_404
            .Lwh_done:
                cmpq $0, .Lweb_keepalive(%rip)
                je .Lwh_close
                # §1159 pipelining: bytes left in .Lweb_reqbuf after the request
                # just served (a second request already read, e.g. HTTP/1.1
                # pipelining) are SHIFTED to the front and parsed without
                # another read; when the buffer is exhausted, read the next one.
                movq .Lweb_reqlen(%rip), %r15
                movq .Lweb_reqconsumed(%rip), %rax
                movq %r15, %rdx
                subq %rax, %rdx                # leftover
                jle .Lwh_read_loop
                # shift the leftover to the front (dest < src: copy forward)
                leaq .Lweb_reqbuf(%rip), %r8
                leaq (%r8,%rax), %r9           # src
                xorq %rcx, %rcx
            .Lwh_shift:
                cmpq %rdx, %rcx
                jae .Lwh_shift_done
                movb (%r9,%rcx), %al
                movb %al, (%r8,%rcx)
                incq %rcx
                jmp .Lwh_shift
            .Lwh_shift_done:
                movq %rdx, %r15                # leftover becomes the read length
                # reset per-request state for the pipelined request
                movq $0, .Lweb_status_code(%rip)
                movq $0, .Lweb_status_text(%rip)
                movq $0, .Lweb_hdrq_n(%rip)
                movq $0, .Lweb_params_n(%rip)
                movq $0, .Lweb_keepalive(%rip)
                jmp .Lwh_parse_start
            .Lwh_close:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            """;
    }
}
