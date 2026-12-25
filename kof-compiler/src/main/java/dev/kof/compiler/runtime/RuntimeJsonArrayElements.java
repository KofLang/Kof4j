package dev.kof.compiler.runtime;

/**
 * Emissão do ASM x86-64 dos primitivos de ARRAY do decode JSON:
 * `kof_json_array_len(json) -> Int` (quantos elementos no array top-level)
 * e `kof_json_array_elem(json, i) -> KofString` (o TEXTO CRU do elemento i,
 * balanceado — objetos/colchetes/strings aninhados contam; NULL quando o
 * índice está fora do alcance). Consumidos pelo laço do lowerer para o
 * `json.decode<List<Record>>` nativo (#1181, a fatia residual): cada texto
 * cru alimenta o MESMO decode inline de record (NewObject+find_value+ctor).
 */
public final class RuntimeJsonArrayElements {

    private RuntimeJsonArrayElements() {}

    public static void emit(StringBuilder sb) {
        sb.append("""
            # ---- #1181: primitivos de array p/ o decode de List<Record> ----
            # json: KofString* (len@16, data@24). O walk rastreia depth de
            # {[/] e strings (com escape); elementos separam por ',' no
            # depth 0. Elemento = o texto cru (sem trim de frente, com trim
            # de cauda) entre o separador e o fim.
            .globl kof_json_array_len
            .type kof_json_array_len, @function
            kof_json_array_len:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx          # json
                movl 16(%rbx), %r15d     # len
                leaq 24(%rbx), %r12      # data
                leaq (%r12,%r15), %r13   # end
                movq %r12, %r14          # cur
                xorq %rcx, %rcx          # depth
                xorq %r8, %r8            # in_str
                xorq %r9, %r9            # count
                xorq %r10, %r10          # started
            .Ljal_skip:
                cmpq %r13, %r14
                jae .Ljal_zero
                movzbl (%r14), %eax
                cmpb $32, %al
                je .Ljal_adv
                cmpb $9, %al
                je .Ljal_adv
                cmpb $10, %al
                je .Ljal_adv
                cmpb $13, %al
                je .Ljal_adv
                cmpb $91, %al
                jne .Ljal_zero           # nao '[' -> nao e' array
                incq %r14
            .Ljal_loop:
                cmpq %r13, %r14
                jae .Ljal_zero
                movzbl (%r14), %eax
                testq %r8, %r8
                jnz .Ljal_instr
                cmpb $34, %al
                je .Ljal_opstr
                cmpb $123, %al           # '{'
                je .Ljal_open
                cmpb $91, %al            # '['
                je .Ljal_open
                cmpb $125, %al           # '}'
                je .Ljal_close
                cmpb $93, %al            # ']'
                je .Ljal_end
                cmpb $44, %al            # ','
                je .Ljal_sep
                testq %rcx, %rcx
                jnz .Ljal_adv            # char dentro de elemento aninhado
                movl $1, %r10d           # content: started
                jmp .Ljal_adv
            .Ljal_open:
                testq %rcx, %rcx
                jnz .Ljal_open2
                movl $1, %r10d          # '{'/'[' na profundidade 0: elemento aberto
            .Ljal_open2:
                incq %rcx
                jmp .Ljal_adv
            .Ljal_close:
                decq %rcx
                jmp .Ljal_adv
            .Ljal_sep:
                testq %rcx, %rcx
                jnz .Ljal_adv
                testq %r10, %r10
                jz .Ljal_sepnext
                incq %r9                 # count++
                xorq %r10, %r10
            .Ljal_sepnext:
                jmp .Ljal_adv
            .Ljal_end:
                testq %rcx, %rcx
                jnz .Ljal_close          # ']' aninhado
                testq %r10, %r10
                jz .Ljal_done
                incq %r9
            .Ljal_done:
                movq %r9, %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Ljal_zero:
                xorq %rax, %rax
                jmp .Ljal_done
            .Ljal_opstr:
                testq %rcx, %rcx
                jnz .Ljal_opstr2
                movl $1, %r10d          # '"' na profundidade 0: elemento aberto
            .Ljal_opstr2:
                movl $1, %r8d
                jmp .Ljal_adv
            .Ljal_instr:
                cmpb $92, %al            # escape dentro de string
                je .Ljal_esc
                cmpb $34, %al
                je .Ljal_clstr
                jmp .Ljal_adv
            .Ljal_esc:
                addq $2, %r14
                jmp .Ljal_loop
            .Ljal_clstr:
                xorq %r8, %r8
                jmp .Ljal_adv
            .Ljal_adv:
                incq %r14
                jmp .Ljal_loop

            # kof_json_array_elem(json@rdi, i@rsi) -> KofString* (texto cru do
            # elemento i; rax=0 fora do alcance). Consumido pelo laço do
            # lowerer: cada elemento alimenta o decode inline de record.
            .globl kof_json_array_elem
            .type kof_json_array_elem, @function
            kof_json_array_elem:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx          # json
                movq %rsi, %r15          # target i
                movl 16(%rbx), %r10d     # len
                leaq 24(%rbx), %r12      # data
                leaq (%r12,%r10), %r13   # end
                movq %r12, %r14          # cur
                xorq %rcx, %rcx          # depth
                xorq %r8, %r8            # in_str
                xorq %r9, %r9            # elem idx
                xorq %r10, %r10          # start offset (0 = nenhum ainda)
            .Ljae_skip:                  # pula ws + '[' (o mesmo skip do len)
                cmpq %r13, %r14
                jae .Ljae_out
                movzbl (%r14), %eax
                cmpb $32, %al
                je .Ljae_skipadv
                cmpb $9, %al
                je .Ljae_skipadv
                cmpb $10, %al
                je .Ljae_skipadv
                cmpb $13, %al
                je .Ljae_skipadv
                cmpb $91, %al
                jne .Ljae_out            # nao '[' -> nao e' array
                incq %r14
                jmp .Ljae_loop
            .Ljae_skipadv:
                incq %r14
                jmp .Ljae_skip
            .Ljae_loop:
                cmpq %r13, %r14
                jae .Ljae_out
                movzbl (%r14), %eax
                testq %r8, %r8
                jnz .Ljae_instr
                cmpb $34, %al
                je .Ljae_opstr
                cmpb $123, %al           # '{'
                je .Ljae_open
                cmpb $91, %al            # '['
                je .Ljae_open
                cmpb $125, %al           # '}'
                je .Ljae_close
                cmpb $93, %al            # ']'
                je .Ljae_end
                cmpb $44, %al            # ','
                je .Ljae_sep
                testq %rcx, %rcx
                jnz .Ljae_adv
                testq %r10, %r10
                jnz .Ljae_adv
                movq %r14, %r10          # primeiro content do elemento
                jmp .Ljae_adv
            .Ljae_open:
                testq %r10, %r10
                jnz .Ljae_open2
                movq %r14, %r10          # o '{'/'[' abre o elemento
            .Ljae_open2:
                incq %rcx
                jmp .Ljae_adv
            .Ljae_close:
                decq %rcx
                jmp .Ljae_adv
            .Ljae_sep:
                testq %rcx, %rcx
                jnz .Ljae_adv
                cmpq %r15, %r9
                je .Ljae_emit            # este e' o elemento pedido
                incq %r9
                xorq %r10, %r10
                jmp .Ljae_adv
            .Ljae_end:
                testq %rcx, %rcx
                jnz .Ljae_close
                cmpq %r15, %r9
                je .Ljae_emit
            .Ljae_out:
                xorq %rax, %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Ljae_opstr:
                testq %r10, %r10
                jnz .Ljae_opstr2
                movq %r14, %r10
            .Ljae_opstr2:
                movl $1, %r8d
                jmp .Ljae_adv
            .Ljae_instr:
                cmpb $92, %al
                je .Ljae_esc
                cmpb $34, %al
                je .Ljae_clstr
                jmp .Ljae_adv
            .Ljae_esc:
                addq $2, %r14
                jmp .Ljae_loop
            .Ljae_clstr:
                xorq %r8, %r8
                jmp .Ljae_adv
            .Ljae_adv:
                incq %r14
                jmp .Ljae_loop
            .Ljae_emit:
                movq %r14, %rsi          # fim (exclusivo) — r10 e r14 sao
                subq %r10, %rsi          # PONTEIROS: len bruto = fim - start
            .Ljae_trim:
                testq %rsi, %rsi
                jz .Ljae_mk
                movzbl -1(%r10,%rsi), %eax   # data[start+len-1]
                cmpb $32, %al
                je .Ljae_trimdec
                cmpb $9, %al
                je .Ljae_trimdec
                cmpb $10, %al
                je .Ljae_trimdec
                cmpb $13, %al
                je .Ljae_trimdec
                jmp .Ljae_mk
            .Ljae_trimdec:
                decq %rsi
                jmp .Ljae_trim
            .Ljae_mk:
                # mkstr local (o .Ljf_mkstr do Utils e' label de arquivo)
                pushq %r9
                pushq %rsi               # len
                pushq %r10               # start (ponteiro) cruza o kof_alloc
                leaq 25(%rsi), %rdi
                call kof_alloc
                movq %rax, %rdx          # dst
                popq %r10
                popq %rsi                # len
                popq %r9
                movl $1, 0(%rdx)
                movl $0, 4(%rdx)
                movq $0, 8(%rdx)
                movl %esi, 16(%rdx)
                movl $0, 20(%rdx)
                xorq %rcx, %rcx
            .Ljae_cpy:
                cmpq %rsi, %rcx
                jge .Ljae_nul
                movzbl (%r10,%rcx), %eax        # data[start + rcx]
                movb %al, 24(%rdx,%rcx)
                incq %rcx
                jmp .Ljae_cpy
            .Ljae_nul:
                movb $0, 24(%rdx,%rsi)
                movq %rdx, %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }
}
