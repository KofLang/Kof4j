package dev.kof.compiler.runtime;

/**
 * #1236 (TIME005) — {@code kof_time_formatInstantIso(millis)} no runtime
 * nativo x86-64, extraído de {@link RuntimeTimeIso} pelo gate 500 (o arquivo
 * cruzou 600 linhas). Formata o instante UTC "YYYY-MM-DDTHH:MM:SS.mmmZ" a
 * partir dos milissegundos (reusa .Lka_civil/.Lka_put4/.Lka_put2 de
 * RuntimeTimeIso). Tem que ser emitido DEPOIS de RuntimeTimeIso (os helpers
 * .Lka_* vivem lá).
 */
public final class RuntimeTimeInstantIso {

    private RuntimeTimeInstantIso() {}

    public static void emit(StringBuilder sb) {
        sb.append("""
            # #1236 (TIME005): kof_time_formatInstantIso(millis) -> String
            # "YYYY-MM-DDTHH:MM:SS.mmmZ" (UTC, ISO-8601, byte-a-byte com o JVM).
            # Reusa .Lka_civil/.Lka_put4/.Lka_put2 de todayIso/formatDateIso.
            .globl kof_time_formatInstantIso
            .type kof_time_formatInstantIso, @function
            kof_time_formatInstantIso:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                subq $64, %rsp
                movq %rdi, %rax
                cqto
                movq $86400000, %rcx
                idivq %rcx                  # rax=q (trunc), rdx=rem
                testq %rdx, %rdx
                jns .Lfi_pos
                addq %rcx, %rdx
                decq %rax
            .Lfi_pos:
                # rax = epochDay (floor), rdx = msOfDay [0, 86400000)
                movq %rdx, %r14             # msOfDay
                movl %eax, %eax
                call .Lka_civil             # edi=y, esi=m, edx=d
                movl %edi, 0(%rsp)
                movl %esi, 4(%rsp)
                movl %edx, 8(%rsp)
                movl $24, %r12d             # len "YYYY-MM-DDTHH:MM:SS.mmmZ"
                leal 25(%r12), %edi
                call kof_alloc
                movq %rax, %r15
                movl $1, 0(%r15)
                movl $0, 4(%r15)
                movq $0, 8(%r15)
                movl %r12d, 16(%r15)
                movl $0, 20(%r15)
                movb $0, 24(%r15)
                leaq 24(%r15), %rdi
                movl 0(%rsp), %r13d
                call .Lka_put4              # YYYY
                movb $45, (%rdi)            # '-'
                incq %rdi
                movl 4(%rsp), %r13d
                call .Lka_put2              # MM
                movb $45, (%rdi)
                incq %rdi
                movl 8(%rsp), %r13d
                call .Lka_put2              # DD
                movb $84, (%rdi)            # 'T'
                incq %rdi
                # hh = msOfDay / 3600000
                movq %r14, %r13
                movq $3600000, %rcx
                movq %r13, %rax
                xorl %edx, %edx
                divq %rcx
                movl %eax, %r13d
                call .Lka_put2              # HH
                movb $58, (%rdi)            # ':'
                incq %rdi
                # mm = (msOfDay / 60000) % 60
                movq %r14, %rax
                xorl %edx, %edx
                movq $60000, %rcx
                divq %rcx
                xorl %edx, %edx
                movq $60, %rcx
                divq %rcx                   # rdx = mm
                movl %edx, %r13d
                call .Lka_put2              # MM
                movb $58, (%rdi)            # ':'
                incq %rdi
                # ss = (msOfDay / 1000) % 60
                movq %r14, %rax
                xorl %edx, %edx
                movq $1000, %rcx
                divq %rcx
                xorl %edx, %edx
                movq $60, %rcx
                divq %rcx                   # rdx = ss
                movl %edx, %r13d
                call .Lka_put2              # SS
                movb $46, (%rdi)            # '.'
                incq %rdi
                # mmm = msOfDay % 1000 (3 digits)
                movq %r14, %rax
                xorl %edx, %edx
                movq $1000, %rcx
                divq %rcx                   # rdx = ms
                movl %edx, %r13d
                movl %r13d, %eax
                xorl %edx, %edx
                movl $100, %ecx
                divl %ecx
                addl $48, %eax
                movb %al, (%rdi)
                incq %rdi
                movl %edx, %eax
                xorl %edx, %edx
                movl $10, %ecx
                divl %ecx
                addl $48, %eax
                movb %al, (%rdi)
                incq %rdi
                addl $48, %edx
                movb %dl, (%rdi)
                incq %rdi
                movb $90, (%rdi)            # 'Z'
                incq %rdi
                movb $0, (%rdi)
                movq %r15, %rax
                addq $64, %rsp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
        """);
    }
}
