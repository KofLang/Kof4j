package dev.kof.compiler.runtime;

/**
 * #1263 — busca linear em String (walk UTF-16 INCREMENTAL).
 *
 * Antes: `kof_string_index_of`/`last_index_of` (e os pares com `from`)
 * re-walkavam a string do INICIO a cada posicao candidata (`.Lkof_substr_walk`
 * por candidato) → O(n²); o repro de 65536 letras levava ~1.8 s.
 *
 * Aqui o offset em bytes da unidade i e' mantido em %r8d e AVANCADO pelo
 * tamanho do char em cada passo (1/2/3 bytes = 1 unidade; 4 bytes = 2
 * unidades, com o flag %r9d de "corte" na 2a metade — mesma semantica do walk).
 * A comparacao usa os bytes crus da agulha a partir de %r8d, como antes.
 */
public final class RuntimeStringFind {

    private RuntimeStringFind() {}

    public static void emitStrFind(StringBuilder sb) {
        sb.append("""
            # kof_str_find(rdi=hay, rsi=needle, edx=from) -> eax=indice (unit) ou -1
            .globl kof_str_find
            .type kof_str_find, @function
            kof_str_find:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                pushq %rbp
                movq %rdi, %rbx             # hay
                movq %rsi, %r12             # needle
                movl %edx, %ebp             # i = from
                testl %ebp, %ebp
                jge .Lkf_from_ok
                xorl %ebp, %ebp
            .Lkf_from_ok:
                movq %rbx, %rdi
                movl $0x7FFFFFFF, %esi
                call .Lkof_substr_walk
                movl %edx, %r13d            # totalH
                cmpl %r13d, %ebp
                jle .Lkf_clamped
                movl %r13d, %ebp
            .Lkf_clamped:
                movq %r12, %rdi
                movl $0x7FFFFFFF, %esi
                call .Lkof_substr_walk
                movl %edx, %r14d            # totalN
                movl %eax, %r15d            # lenBytes da needle
                testl %r14d, %r14d
                jz .Lkf_found               # agulha vazia -> i (clampado)
                cmpl %r13d, %r14d
                jg .Lkf_notfound
                movq %rbx, %rdi
                movl %ebp, %esi
                call .Lkof_substr_walk
                movl %eax, %r8d             # po (byte offset da unidade i)
                movl %ecx, %r9d             # cut (2a metade de par astral)
                testl %r9d, %r9d
                jz .Lkf_loop
                addl $4, %r8d               # corte: po = inicio do PROX char
            .Lkf_loop:
                movl %r13d, %eax
                subl %r14d, %eax
                cmpl %eax, %ebp
                jg .Lkf_notfound
                testl %r9d, %r9d
                jnz .Lkf_step_cut
                xorl %ecx, %ecx             # j
            .Lkf_cmp:
                cmpl %r15d, %ecx
                jge .Lkf_found
                movl %r8d, %edx
                addl %ecx, %edx
                movzbl 24(%rbx,%rdx), %eax
                movzbl 24(%r12,%rcx), %edx
                cmpl %edx, %eax
                jne .Lkf_step
                incl %ecx
                jmp .Lkf_cmp
            .Lkf_step:
                movzbl 24(%rbx,%r8), %eax
                movl %eax, %edx
                andb $0x80, %dl
                jz .Lkf_s1
                movl %eax, %edx
                andb $0xE0, %dl
                cmpb $0xC0, %dl
                je .Lkf_s2
                movl %eax, %edx
                andb $0xF0, %dl
                cmpb $0xE0, %dl
                je .Lkf_s3
                addl $4, %r8d
                incl %ebp
                movl $1, %r9d
                jmp .Lkf_loop
            .Lkf_s1:
                incl %r8d
                incl %ebp
                jmp .Lkf_loop
            .Lkf_s2:
                addl $2, %r8d
                incl %ebp
                jmp .Lkf_loop
            .Lkf_s3:
                addl $3, %r8d
                incl %ebp
                jmp .Lkf_loop
            .Lkf_step_cut:
                incl %ebp
                xorl %r9d, %r9d
                jmp .Lkf_loop
            .Lkf_found:
                movl %ebp, %eax
                jmp .Lkf_ret
            .Lkf_notfound:
                movl $-1, %eax
            .Lkf_ret:
                popq %rbp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }

    public static void emitStrRFind(StringBuilder sb) {
        sb.append("""
            # kof_str_rfind(rdi=hay, rsi=needle, edx=maxStart) -> eax=ultimo
            # indice de inicio <= maxStart ou -1 (varredura linear p/ frente
            # guardando o ultimo match — #1263).
            .globl kof_str_rfind
            .type kof_str_rfind, @function
            kof_str_rfind:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                pushq %rbp
                subq $8, %rsp
                movq %rdi, %rbx             # hay
                movq %rsi, %r12             # needle
                movl %edx, (%rsp)           # maxStart
                movq %rbx, %rdi
                movl $0x7FFFFFFF, %esi
                call .Lkof_substr_walk
                movl %edx, %r13d            # totalH
                movq %r12, %rdi
                movl $0x7FFFFFFF, %esi
                call .Lkof_substr_walk
                movl %edx, %r14d            # totalN
                movl %eax, %r15d            # lenBytes da needle
                movl (%rsp), %r10d          # maxStart
                testl %r14d, %r14d
                jz .Lr_found_empty
                cmpl %r13d, %r14d
                jg .Lr_notfound
                cmpl %r13d, %r10d
                jle .Lr_ms_ok
                movl %r13d, %r10d
            .Lr_ms_ok:
                movl %r13d, %eax
                subl %r14d, %eax            # totalH - totalN
                cmpl %eax, %r10d
                jle .Lr_lim_ok
                movl %eax, %r10d
            .Lr_lim_ok:
                testl %r10d, %r10d
                js .Lr_notfound
                xorl %ebp, %ebp             # i
                xorl %r8d, %r8d             # po
                xorl %r9d, %r9d             # cut
                movl $-1, %r11d             # last
            .Lr_loop:
                cmpl %r10d, %ebp
                jg .Lr_done
                testl %r9d, %r9d
                jnz .Lr_step_cut
                xorl %ecx, %ecx
            .Lr_cmp:
                cmpl %r15d, %ecx
                jge .Lr_match
                movl %r8d, %edx
                addl %ecx, %edx
                movzbl 24(%rbx,%rdx), %eax
                movzbl 24(%r12,%rcx), %edx
                cmpl %edx, %eax
                jne .Lr_step
                incl %ecx
                jmp .Lr_cmp
            .Lr_match:
                movl %ebp, %r11d
            .Lr_step:
                movzbl 24(%rbx,%r8), %eax
                movl %eax, %edx
                andb $0x80, %dl
                jz .Lr_s1
                movl %eax, %edx
                andb $0xE0, %dl
                cmpb $0xC0, %dl
                je .Lr_s2
                movl %eax, %edx
                andb $0xF0, %dl
                cmpb $0xE0, %dl
                je .Lr_s3
                addl $4, %r8d
                incl %ebp
                movl $1, %r9d
                jmp .Lr_loop
            .Lr_s1:
                incl %r8d
                incl %ebp
                jmp .Lr_loop
            .Lr_s2:
                addl $2, %r8d
                incl %ebp
                jmp .Lr_loop
            .Lr_s3:
                addl $3, %r8d
                incl %ebp
                jmp .Lr_loop
            .Lr_step_cut:
                incl %ebp
                xorl %r9d, %r9d
                jmp .Lr_loop
            .Lr_done:
                movl %r11d, %eax
                jmp .Lr_ret
            .Lr_found_empty:
                movl (%rsp), %eax           # min(maxStart, totalH)
                cmpl %r13d, %eax
                jle .Lr_ret
                movl %r13d, %eax
                jmp .Lr_ret
            .Lr_notfound:
                movl $-1, %eax
            .Lr_ret:
                addq $8, %rsp
                popq %rbp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }
}
