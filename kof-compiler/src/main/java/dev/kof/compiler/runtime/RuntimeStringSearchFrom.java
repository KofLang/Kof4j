package dev.kof.compiler.runtime;

/**
 * Versões com índice inicial (§102) da busca em String: indexOf/lastIndexOf/
 * startsWith com o 2º parâmetro `from` respeitado em CODE UNITS UTF-16 com as
 * clampagens do JDK (from<0, from>totalH, needle vazia, corte de par astral).
 * Separado de RuntimeStringSearch (regra ≤500) — mesma classe de bug (o
 * helper de aridade 1 ignorava o 2º arg que o roteador já empilhava).
 */
public final class RuntimeStringSearchFrom {

    private RuntimeStringSearchFrom() {}

    public static void emitStringIndexOf2(StringBuilder sb) {
        // #1263: varredura linear em kof_str_find (RuntimeStringFind); o
        // helper ja clampa from<0->0 e from>totalH->totalH (JVM).
        sb.append("""
            .globl kof_string_index_of2
            .type kof_string_index_of2, @function
            kof_string_index_of2:
                jmp kof_str_find
            """);
    }

    public static void emitStringLastIndexOf2(StringBuilder sb) {
        // #1263: varredura linear em kof_str_rfind (RuntimeStringFind) —
        // from<0 -> -1 (JVM); from>totalH clampado dentro do helper.
        sb.append("""
            .globl kof_string_last_index_of2
            .type kof_string_last_index_of2, @function
            kof_string_last_index_of2:
                testl %edx, %edx
                js .Lli2_neg
                jmp kof_str_rfind
            .Lli2_neg:
                movl $-1, %eax
                ret
            """);
    }

    public static void emitStringStartsWith2(StringBuilder sb) {
        // §102: startsWith(needle, from) em CODE UNITS UTF-16 com as clampagens
        // do JDK: from<0 -> false; from>totalH -> false; needle vazia -> true
        // (se from<=totalH); corte de par -> false (walk ecx=1); resto é a
        // comparação de BYTES da needle a partir do byteOffset devolvido pelo
        // walk (needle well-formed nunca casa cortando par — bug 43).
        sb.append("""
            .globl kof_string_starts_with2
            .type kof_string_starts_with2, @function
            kof_string_starts_with2:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                movq %rdi, %rbx
                movq %rsi, %r12
                movl %edx, %r13d                  # from (crú)
                testl %r13d, %r13d
                jns .Ls2_fromok
                xorl %eax, %eax                   # from < 0 -> false
                jmp .Ls2_ret
            .Ls2_fromok:
                movq %rbx, %rdi
                movl $0x7FFFFFFF, %esi
                call .Lkof_substr_walk
                movl %edx, %r14d                  # totalH
                cmpl %r14d, %r13d
                jg .Ls2_false                     # from > totalH
                movq %r12, %rdi
                movl $0x7FFFFFFF, %esi
                call .Lkof_substr_walk
                movl %edx, %r8d                   # totalN
                testl %r8d, %r8d
                jnz .Ls2_nonempty
                movl $1, %eax                     # needle vazia -> true
                jmp .Ls2_ret
            .Ls2_nonempty:
                movq %rbx, %rdi
                movl %r13d, %esi                  # alvo: byteOffset de 'from'
                call .Lkof_substr_walk
                testl %ecx, %ecx
                jne .Ls2_false                    # corte de par astral
                movl %eax, %r9d                   # byteOffset
                movl 16(%rbx), %ecx
                movl 16(%r12), %edx               # lenBytes da needle
                addl %r9d, %edx
                cmpl %ecx, %edx
                ja .Ls2_false                     # não cabe
                xorl %edx, %edx
            .Ls2_cmp:
                cmpl 16(%r12), %edx
                jge .Ls2_true
                movzbl 24(%rbx,%r9), %eax
                movzbl 24(%r12,%rdx), %esi
                cmpl %esi, %eax
                jne .Ls2_false
                incq %r9
                incl %edx
                jmp .Ls2_cmp
            .Ls2_true:
                movl $1, %eax
                jmp .Ls2_ret
            .Ls2_false:
                xorl %eax, %eax
            .Ls2_ret:
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }
}
