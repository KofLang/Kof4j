package dev.kof.compiler.nat;

/**
 * known-bugs §1198 — o `http.send(...).status()/.body()` do nativo x86-64 não
 * tinha runtime: o backend emitia os verbos (`kof_http_get/.../status`) mas os
 * símbolos do tipo RESPOSTA — que o JVM tem como `KofRuntime.HttpResponse` —
 * nunca eram emitidos, e o `ld` recusava com "referência não definida" ao usar a
 * forma idiomática.
 *
 * <p>A correção REUSA o cliente HTTP que já existe (nada de um segundo
 * cliente): o handle é <b>duas palavras</b> no heap — {status, corpo} —, o corpo
 * sai de `kof_http_get_headers(url, headers)` (devolve um `KofString` do corpo)
 * e o status de `.Lhttp_last_status`, que o MESMO request acabou de gravar.
 * (Chamar `kof_http_status(url)` outra vez seria um SEGUNDO request cuja
 * resposta — 403 de origem, por exemplo — poderia nem ser a mesma.) O cabeçalho não é exposto pelo núcleo atual, então `header()` devolve
 * a string vazia — e isso fica declarado no ledger, nunca escondido.
 *
 * <p>O primeiro byte do método decide o verbo: 'G' (GET) e 'H' (HEAD) têm
 * verbo próprio; os outros são RECUSADOS com a mensagem nomeada HTTP002 em vez
 * de um handle vazio.
 */
public final class NativeHttpResponse {

    private NativeHttpResponse() {}

    static String source() {
        return """
            # ── §1198: http.send(...) no nativo — handle {status, body} ──────
            .globl kof_http_send_response
            .type kof_http_send_response, @function
            kof_http_send_response:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx          # method (KofString*)
                movq %rsi, %r12          # url (KofString*)
                movq %rcx, %r13          # headers (KofString* | 0)
                movzbl 24(%rbx), %eax    # o primeiro byte do texto do metodo
                cmpb $'G', %al
                je .Lhrs_get
                cmpb $'H', %al
                je .Lhrs_get
                cmpb $'P', %al
                je .Lhrs_post
                cmpb $'D', %al
                je .Lhrs_delete
                leaq .Lhrs_msg_method(%rip), %rdi
                movl $62, %esi
                call kof_string_from_literal
                movq %rax, %rdi
                call kof_throw_string
            .Lhrs_post:
                # POST or PUT or PATCH: the first byte is `P`; the second one
                # (`O`/`U`/`A`) picks the verb. All take the body (rdx) and the
                # headers (rcx through %r13).
                movq %r12, %rdi          # url
                movq %rdx, %rsi          # body
                movq %r13, %rdx          # headers
                cmpb $'U', 25(%rbx)
                je .Lhrs_put
                cmpb $'A', 25(%rbx)
                je .Lhrs_patch
                call kof_http_post_headers
                jmp .Lhrs_done
            .Lhrs_put:
                call kof_http_put_headers
                jmp .Lhrs_done
            .Lhrs_patch:
                call kof_http_patch_headers
                jmp .Lhrs_done
            .Lhrs_delete:
                movq %r12, %rdi          # url
                movq %r13, %rsi          # headers
                call kof_http_delete_headers
                jmp .Lhrs_done
            .Lhrs_get:
                movq %r12, %rdi
                movq %r13, %rsi
                call kof_http_get_headers
            .Lhrs_done:
                movq %rax, %r13          # corpo (KofString*)
                # o status da MESMA request: o core guarda em .Lhttp_last_status e
                # e' ele que vale aqui. Chamar `kof_http_status(url)` de novo faria
                # OUTRA request e devolveria o status dela (MEDIDO 23/11: corpo 200
                # do /me e status 403 da chamada anterior).
                movq .Lhttp_last_status(%rip), %r12
                movq $16, %rdi
                call kof_alloc
                movq %r12, (%rax)
                movq %r13, 8(%rax)
                popq %r13
                popq %r12
                popq %rbx
                ret

            .globl kof_http_response_status
            .type kof_http_response_status, @function
            kof_http_response_status:
                testq %rdi, %rdi
                je .Lhrs_status_zero
                movq (%rdi), %rax
                ret
            .Lhrs_status_zero:
                xorl %eax, %eax
                ret

            .globl kof_http_response_body
            .type kof_http_response_body, @function
            kof_http_response_body:
                testq %rdi, %rdi
                je .Lhrs_body_empty
                movq 8(%rdi), %rax
                ret
            .Lhrs_body_empty:
                leaq .Lhrs_empty_kstr(%rip), %rax
                ret

            .globl kof_http_response_header
            .type kof_http_response_header, @function
            kof_http_response_header:
                # o núcleo atual não guarda o cabeçalho: string VAZIA, declarada
                leaq .Lhrs_empty_kstr(%rip), %rax
                ret

            # #1184: kof_http_response_bytes(rdi=Response?) -> rax = Int[]
            # (os BYTES CRUS do corpo UTF-8 da KofString — o mesmo contrato do
            # File.readBytes(); o modelo é o kof_buffer_bytes).
            .globl kof_http_response_bytes
            .type kof_http_response_bytes, @function
            kof_http_response_bytes:
                testq %rdi, %rdi
                jne .Lhrs_bytes_ok
                xorl %edi, %edi
                movl $4, %esi
                call kof_array_alloc
                ret
            .Lhrs_bytes_ok:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq 8(%rbx), %r12       # a KofString do corpo (UTF-8 cru)
                testq %r12, %r12
                jne .Lhrs_bytes_str
                xorl %edi, %edi
                movl $4, %esi
                call kof_array_alloc
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Lhrs_bytes_str:
                movq 16(%r12), %r13      # byteLen (o corpo é UTF-8 cru)
                movl %r13d, %edi
                movl $4, %esi
                call kof_array_alloc     # Int[byteLen]
                pushq %rax
                leaq 24(%rax), %rdi      # o payload do Int[]
                leaq 24(%r12), %rsi      # os bytes da KofString
                movq $0, %rcx            # i
            .Lhrs_bytes_loop:
                cmpq %r13, %rcx
                jge .Lhrs_bytes_done
                movzbl 24(%r12,%rcx), %edx
                movl %edx, (%rdi,%rcx,4)
                incq %rcx
                jmp .Lhrs_bytes_loop
            .Lhrs_bytes_done:
                popq %rax
                popq %r13
                popq %r12
                popq %rbx
                ret

            .section .rodata
            .Lhrs_msg_method: .asciz "kof.http: no nativo, http.send aceita so' GET e HEAD (HTTP002) — o handle de resposta dos outros verbos nao existe ainda"
            .align 8
            .Lhrs_empty_kstr: .quad 0, 0, 0
            .section .text
            """;
    }
}
