package dev.kof.compiler.runtime;
import dev.kof.compiler.NativeRuntime;

/**
 * Emissão do ASM de busca em String (kof_string_contains/startsWith/endsWith/
 * indexOf/lastIndexOf) do runtime nativo. Domínio isolado do NativeRuntime --
 * refactor preserva semântica.
 */
public final class RuntimeStringSearch {

    private RuntimeStringSearch() {}

    public static void emitStringContains(StringBuilder sb) {
        sb.append("""
            .globl kof_string_contains
            .type kof_string_contains, @function
            kof_string_contains:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                movq %rdi, %rbx
                movq %rsi, %r12
                movl 16(%r12), %r13d
                testl %r13d, %r13d
                jz .Lkof_strcontains_found
                movl 16(%rbx), %r14d
                cmpl %r14d, %r13d
                jg .Lkof_strcontains_no
                xorq %rcx, %rcx
            .Lkof_strcontains_outer:
                # #1269: o laço vai até len(hay) - len(needle), não até o fim:
                # com a agulha terminando em NUL (\\^@) a comparação lia o byte
                # terminador do runtime DEPOIS do texto e respondia true
                # (\"ab\".contains(\"b\\0\") = true; JVM false).
                movl %r14d, %r8d
                subl %r13d, %r8d
                cmpl %r8d, %ecx
                jg .Lkof_strcontains_no
                leaq 24(%rbx,%rcx), %rax
                xorq %rdx, %rdx
            .Lkof_strcontains_inner:
                cmpl %r13d, %edx
                jge .Lkof_strcontains_found
                movzbl (%rax,%rdx), %r8d
                movzbl 24(%r12,%rdx), %r9d
                cmpl %r9d, %r8d
                jne .Lkof_strcontains_next
                incq %rdx
                jmp .Lkof_strcontains_inner
            .Lkof_strcontains_next:
                incq %rcx
                jmp .Lkof_strcontains_outer
            .Lkof_strcontains_found:
                movl $1, %eax
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Lkof_strcontains_no:
                xorl %eax, %eax
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }



    public static void emitStringStartsWith(StringBuilder sb) {
        sb.append("""
            .globl kof_string_starts_with
            .type kof_string_starts_with, @function
            kof_string_starts_with:
                pushq %rbx
                pushq %r12
                pushq %r13
                movq %rdi, %rbx
                movq %rsi, %r12
                movl 16(%r12), %r13d
                movl 16(%rbx), %ecx
                cmpl %ecx, %r13d
                jg .Lkof_strstarts_no
                xorq %rcx, %rcx
            .Lkof_strstarts_loop:
                cmpl %r13d, %ecx
                jge .Lkof_strstarts_found
                movzbl 24(%rbx,%rcx), %eax
                cmpb %al, 24(%r12,%rcx)
                jne .Lkof_strstarts_no
                incq %rcx
                jmp .Lkof_strstarts_loop
            .Lkof_strstarts_found:
                movl $1, %eax
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Lkof_strstarts_no:
                xorl %eax, %eax
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }



    public static void emitStringEndsWith(StringBuilder sb) {
        sb.append("""
            .globl kof_string_ends_with
            .type kof_string_ends_with, @function
            kof_string_ends_with:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                movq %rdi, %rbx
                movq %rsi, %r12
                movl 16(%r12), %r13d
                movl 16(%rbx), %r14d
                cmpl %r14d, %r13d
                jg .Lkof_strends_no
                movl %r14d, %ecx
                subl %r13d, %ecx
            .Lkof_strends_loop:
                cmpl %r14d, %ecx
                jge .Lkof_strends_found
                movzbl 24(%rbx,%rcx), %eax
                movl %ecx, %edx
                addl %r13d, %edx
                subl %r14d, %edx
                movzbl 24(%r12,%rdx), %edx
                cmpl %edx, %eax
                jne .Lkof_strends_no
                incq %rcx
                jmp .Lkof_strends_loop
            .Lkof_strends_found:
                movl $1, %eax
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Lkof_strends_no:
                xorl %eax, %eax
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }



    public static void emitStringIndexOf(StringBuilder sb) {
        // #1263: varredura linear em kof_str_find (RuntimeStringFind): o po em
        // bytes e' avancado pelo tamanho do char a cada passo (antes re-walkava
        // a string do inicio a cada candidato -> O(n^2)).
        sb.append("""
            .globl kof_string_index_of
            .type kof_string_index_of, @function
            kof_string_index_of:
                xorl %edx, %edx
                jmp kof_str_find
            """);
    }

    public static void emitStringLastIndexOf(StringBuilder sb) {
        // #1263: varredura linear em kof_str_rfind (RuntimeStringFind) —
        // antes re-walk por candidato (O(n^2)).
        sb.append("""
            .globl kof_string_last_index_of
            .type kof_string_last_index_of, @function
            kof_string_last_index_of:
                movl $0x7FFFFFFF, %edx
                jmp kof_str_rfind
            """);
    }

    // ── §102 (paridade absoluta JVM=JS=X86=ARM=RISC): os helper _indexOf/
    // _lastIndexOf/_startsWith de 1 argumento IGNORAVAM o índice inicial —
    // o roteador empilhava o `from` em %rdx mas só existia a entrada sem-from.
    // `"aXb".indexOf("X",2)` dava 1 no Native (acha desde 0) vs -1 no JVM.
    // Semântica travada no JDK 21 (probe Jdk.java/Jdk3.java, 11/09):
    //   indexOf(s,from):    from<0 → 0; scan começa em max(0,from) units;
    //                       agulha vazia → min(from, total)
    //   lastIndexOf(s,from): from<0 → -1 (vazia: -1); teto = min(from,
    //                       totalH−totalN); vazia → min(from, totalH)
    //   startsWith(s,from):  from<0 → false; from>total → false (vazia com
    //                       from==total → true); from no meio de par astral
    //                       → false, EXCETO agulha vazia
    // Os 3 reusam .Lkof_substr_walk (unidades UTF-16, cut no ecx) e salvam
    // `from` em %rbp ANTES dos walks (walk clobbers %rdx). Cortes de par
    // pulados no scan (needle well-formed nunca casa na 2ª unit — bug 43).
}
