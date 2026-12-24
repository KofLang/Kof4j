package dev.kof.compiler.runtime;

/**
 * Emissão do ASM das operações kof.time addDays/diffDays em data ISO (STDLIB
 * S7c) do runtime nativo x86. Domínio isolado de RuntimeTime (regra <=500
 * linhas/classe) — reusa .Lkd_valid/.Lkd_epoch emitidos por RuntimeTime no
 * MESMO arquivo .s (mesmo StringBuilder em NativeRuntime).
 */
public final class RuntimeTimeIso {

    private RuntimeTimeIso() {}

    public static void emitTimeIsoFunctions(StringBuilder sb) {
        sb.append("""
            # ── kof.time (STDLIB S7c) — addDays/diffDays em data ISO (x86) ──
            # Reusa a máquina civil do wedge (.Lkd_epoch/.Lkd_valid) + inversa
            # canônica Hinnant (.Lka_civil). String Kof Native: len @16, bytes
            # @24, NUL @24+len (layout kof_string_from_literal). Inválido =>
            # "" (add) / 0 (diff); fora de 1..9999 => "". Paridade byte-idêntica
            # JVM/JS (matriz stdtime2; x86 roda local = prova; harness C 200k
            # fuzz 0 fails). riscv64/aarch64: fatia B própria (TIME002 mantém).

            .Lka_parse2:
                testq %rdi, %rdi
                jz .Lka_p_bad
                cmpl $10, 16(%rdi)
                jne .Lka_p_bad
                cmpb $45, 28(%rdi)
                jne .Lka_p_bad
                cmpb $45, 31(%rdi)
                jne .Lka_p_bad
                xorl %eax, %eax
            .Lka_p_digit:
                cmpl $10, %eax
                jae .Lka_p_num
                cmpb $45, 24(%rdi,%rax)
                je .Lka_p_skipc
                cmpb $47, 24(%rdi,%rax)
                jle .Lka_p_bad
                cmpb $58, 24(%rdi,%rax)
                jge .Lka_p_bad
            .Lka_p_skipc:
                incl %eax
                jmp .Lka_p_digit
            .Lka_p_num:
                xorl %r8d, %r8d
                xorl %ecx, %ecx
            .Lka_p_yl:
                movzbl 24(%rdi,%rcx), %eax
                subl $48, %eax
                imull $10, %r8d, %r8d
                addl %eax, %r8d
                incl %ecx
                cmpl $4, %ecx
                jb .Lka_p_yl
                movl %r8d, 0(%rsi)
                xorl %r8d, %r8d
                movl $5, %ecx
            .Lka_p_ml:
                movzbl 24(%rdi,%rcx), %eax
                subl $48, %eax
                imull $10, %r8d, %r8d
                addl %eax, %r8d
                incl %ecx
                cmpl $7, %ecx
                jb .Lka_p_ml
                movl %r8d, 4(%rsi)
                xorl %r8d, %r8d
                movl $8, %ecx
            .Lka_p_dl:
                movzbl 24(%rdi,%rcx), %eax
                subl $48, %eax
                imull $10, %r8d, %r8d
                addl %eax, %r8d
                incl %ecx
                cmpl $10, %ecx
                jb .Lka_p_dl
                movl %r8d, 8(%rsi)
                movl 0(%rsi), %r8d
                movl 4(%rsi), %r9d
                movl 8(%rsi), %edx
                movl %r8d, %edi
                movl %r9d, %esi
                call .Lkd_valid
                ret
            .Lka_p_bad:
                xorl %eax, %eax
                ret

            .Lka_civil:
                addl $719468, %eax
                xorl %edx, %edx
                movl $146097, %ecx
                divl %ecx
                movl %eax, %r9d
                movl %edx, %r10d
                movl %r10d, %eax
                xorl %edx, %edx
                movl $1460, %ecx
                divl %ecx
                movl %r10d, %r8d
                subl %eax, %r8d
                movl %r10d, %eax
                xorl %edx, %edx
                movl $36524, %ecx
                divl %ecx
                addl %eax, %r8d
                movl %r10d, %eax
                xorl %edx, %edx
                movl $146096, %ecx
                divl %ecx
                subl %eax, %r8d
                movl %r8d, %eax
                xorl %edx, %edx
                movl $365, %ecx
                divl %ecx
                movl %eax, %r8d
                movl %r9d, %edi
                imull $400, %edi, %edi
                addl %r8d, %edi
                movl %r8d, %r11d
                imull $365, %r11d, %r11d
                movl %r8d, %eax
                shrl $2, %eax
                addl %eax, %r11d
                movl %r8d, %eax
                xorl %edx, %edx
                movl $100, %ecx
                divl %ecx
                subl %eax, %r11d
                movl %r10d, %edx
                subl %r11d, %edx
                movl %edx, %esi
                imull $5, %edx, %eax
                addl $2, %eax
                xorl %edx, %edx
                movl $153, %ecx
                divl %ecx
                movl %eax, %r8d
                imull $153, %eax, %eax
                addl $2, %eax
                xorl %edx, %edx
                movl $5, %ecx
                divl %ecx
                movl %esi, %edx
                subl %eax, %edx
                incl %edx
                cmpl $10, %r8d
                jae .Lka_c_late
                addl $3, %r8d
                movl %r8d, %esi
                ret
            .Lka_c_late:
                subl $9, %r8d
                movl %r8d, %esi
                incl %edi
                ret

            .Lka_put4:
                movl %r13d, %eax
                xorl %edx, %edx
                movl $1000, %ecx
                divl %ecx
                addl $48, %eax
                movb %al, (%rdi)
                incq %rdi
                movl %edx, %eax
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
                ret
            .Lka_put2:
                movl %r13d, %eax
                xorl %edx, %edx
                movl $10, %ecx
                divl %ecx
                addl $48, %eax
                movb %al, (%rdi)
                incq %rdi
                addl $48, %edx
                movb %dl, (%rdi)
                incq %rdi
                ret

            .globl kof_time_addDays
            .type kof_time_addDays, @function
            kof_time_addDays:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                subq $48, %rsp
                xorl %r14d, %r14d
                movslq %esi, %r13
                movq %rsp, %rsi
                call .Lka_parse2
                testl %eax, %eax
                jz .Lka_ad_render
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_epoch
                cltq
                addq %r13, %rax
                cmpq $-719162, %rax
                jl .Lka_ad_render
                cmpq $2932896, %rax
                jg .Lka_ad_render
                call .Lka_civil
                movl %edi, 0(%rsp)
                movl %esi, 4(%rsp)
                movl %edx, 8(%rsp)
                movl $1, %r14d
            .Lka_ad_render:
                testl %r14d, %r14d
                jz .Lka_ad_len0
                movl $10, %r12d
                jmp .Lka_ad_alloc
            .Lka_ad_len0:
                xorl %r12d, %r12d
            .Lka_ad_alloc:
                leal 25(%r12), %edi
                call kof_alloc
                movq %rax, %r15
                movl $1, 0(%r15)
                movl $0, 4(%r15)
                movq $0, 8(%r15)
                movl %r12d, 16(%r15)
                movl $0, 20(%r15)
                movb $0, 24(%r15)
                testl %r14d, %r14d
                jz .Lka_ad_done
                leaq 24(%r15), %rdi
                movl 0(%rsp), %r13d
                call .Lka_put4
                movb $45, (%rdi)
                incq %rdi
                movl 4(%rsp), %r13d
                call .Lka_put2
                movb $45, (%rdi)
                incq %rdi
                movl 8(%rsp), %r13d
                call .Lka_put2
                movb $0, (%rdi)
            .Lka_ad_done:
                movq %r15, %rax
                addq $48, %rsp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ── kof.time (STDLIB S7e) — hoje/formato UTC (D-STDLIB) ────────
            # D1: UTC-only — todayIso = data UTC de kof_time_now (epoch
            # millis -> dias via floorDiv 86400000). D4: invalidade => "".
            # D5: isToday = igualdade de String com todayIso. Reusa
            # .Lkd_valid (wedge), .Lka_civil + .Lka_put4/.Lka_put2 (S7c).

            # kof_time_todayIso() -> String "YYYY-MM-DD" (UTC)
            .globl kof_time_todayIso
            .type kof_time_todayIso, @function
            kof_time_todayIso:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                subq $48, %rsp
                call kof_time_now                # rax = epoch millis
                movabsq $86400000, %rcx
                xorl %edx, %edx
                divq %rcx                        # rax = dias (floor, epoch positivo)
                # serial -> y/m/d (entrada em eax; .Lka_civil usa eax)
                movl %eax, %eax
                call .Lka_civil                  # edi=y, esi=m, edx=d
                movl %edi, 0(%rsp)
                movl %esi, 4(%rsp)
                movl %edx, 8(%rsp)
                movl $10, %r12d                  # len "YYYY-MM-DD"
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
                call .Lka_put4
                movb $45, (%rdi)
                incq %rdi
                movl 4(%rsp), %r13d
                call .Lka_put2
                movb $45, (%rdi)
                incq %rdi
                movl 8(%rsp), %r13d
                call .Lka_put2
                movb $0, (%rdi)
                movq %r15, %rax
                addq $48, %rsp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # kof_time_formatDateIso(y,m,d) -> String "YYYY-MM-DD" ou ""
            .globl kof_time_formatDateIso
            .type kof_time_formatDateIso, @function
            kof_time_formatDateIso:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                subq $48, %rsp
                movl %edi, 0(%rsp)
                movl %esi, 4(%rsp)
                movl %edx, 8(%rsp)
                movq %rsp, %rsi                  # não usado por .Lkd_valid; só clareza
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_valid
                testl %eax, %eax
                jz .Lka_fd_len0
                movl $10, %r12d
                jmp .Lka_fd_alloc
            .Lka_fd_len0:
                xorl %r12d, %r12d
            .Lka_fd_alloc:
                leal 25(%r12), %edi
                call kof_alloc
                movq %rax, %r15
                movl $1, 0(%r15)
                movl $0, 4(%r15)
                movq $0, 8(%r15)
                movl %r12d, 16(%r15)
                movl $0, 20(%r15)
                movb $0, 24(%r15)
                testl %r12d, %r12d
                jz .Lka_fd_done
                leaq 24(%r15), %rdi
                movl 0(%rsp), %r13d
                call .Lka_put4
                movb $45, (%rdi)
                incq %rdi
                movl 4(%rsp), %r13d
                call .Lka_put2
                movb $45, (%rdi)
                incq %rdi
                movl 8(%rsp), %r13d
                call .Lka_put2
                movb $0, (%rdi)
            .Lka_fd_done:
                movq %r15, %rax
                addq $48, %rsp
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # kof_time_isToday(y,m,d) -> 0/1 (D5: string-eq com todayIso)
            .globl kof_time_isToday
            .type kof_time_isToday, @function
            kof_time_isToday:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                subq $24, %rsp
                movl %edi, 0(%rsp)
                movl %esi, 4(%rsp)
                movl %edx, 8(%rsp)
                # inválida => 0 (gating D5 — formato só existe p/ data válida)
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_valid
                testl %eax, %eax
                jz .Lka_it_free_no
                call kof_time_todayIso
                movq %rax, %r12                  # today
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call kof_time_formatDateIso
                movq %rax, %r13                  # arg
                # string-eq: mesmo len + bytes iguais (len @16, bytes @24)
                movl 16(%r12), %eax
                cmpl %eax, 16(%r13)
                jne .Lka_it_free_no
                movl %eax, %r14d
                xorl %ecx, %ecx
            .Lka_it_cmp:
                cmpl %r14d, %ecx
                jae .Lka_it_yes
                movzbl 24(%r12,%rcx), %eax
                movzbl 24(%r13,%rcx), %edx
                cmpl %edx, %eax
                jne .Lka_it_free_no
                incl %ecx
                jmp .Lka_it_cmp
            .Lka_it_yes:
                movl $1, %eax
                jmp .Lka_it_done
            .Lka_it_free_no:
                xorl %eax, %eax
            .Lka_it_done:
                addq $24, %rsp
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # kof_time_hoursBetween(y1,m1,d1,h1, y2,m2,d2,h2) -> Int (D3:
            # floor simétrico = truncado a zero; datas inválidas ou hora fora
            # de 0..23 => 0). SysV: y1..h1 em edi/esi/edx/ecx; y2..h2 na
            # stack do caller (entry_rsp+0..12). Reusa .Lkd_valid+.Lkd_epoch.
            .globl kof_time_hoursBetween
            .type kof_time_hoursBetween, @function
            kof_time_hoursBetween:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                subq $32, %rsp                   # 8 slots (y1..h1 + y2..h2)
                # S7f (emit genérico corrigido): args 1-6 em edi/esi/edx/ecx/
                # r8/r9; args 7/8 (d2/h2) na stack do callee: 0/8(%rsp) na
                # ENTRY => 48/56(%rsp) após 4 pushes (32B) + sub 16.
                # y2/m2/d2/h2 vão para slots de pilha LOGO — .Lkd_valid chama
                # kof_time_daysInMonth que clobbera caller-saved (r8-r11,
                # rax/rcx/rdx); nada vivo em regs entre calls (licao B14/x86).
                movl %r8d, 16(%rsp)              # y2 (5º arg)
                movl %r9d, 20(%rsp)              # m2 (6º arg)
                movl 72(%rsp), %r13d
                movl %r13d, 24(%rsp)             # d2 (entry+8: ret addr
                                                 # ocupa entry+0)
                movl 80(%rsp), %r13d
                movl %r13d, 28(%rsp)             # h2 (entry+16)
                movl %edi, 0(%rsp)               # y1
                movl %esi, 4(%rsp)               # m1
                movl %edx, 8(%rsp)               # d1
                movl %ecx, 12(%rsp)              # h1
                # valida hora 1 (data 1 valida abaixo junto do epoch)
                cmpl $0, 12(%rsp)
                jl .Lka_hb0
                cmpl $23, 12(%rsp)
                jg .Lka_hb0
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_valid
                testl %eax, %eax
                jz .Lka_hb0
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_epoch
                movl %eax, %ebx                  # ep1 (y2 livre agora)
                imull $24, %ebx
                addl 12(%rsp), %ebx              # h1 = hours1
                cmpl $0, 28(%rsp)
                jl .Lka_hb0
                cmpl $23, 28(%rsp)
                jg .Lka_hb0
                movl %ebx, 0(%rsp)               # hours1 (reusa slot y1)
                movl %ebx, %r12d                 # hours1 backup
                movl 16(%rsp), %edi              # y2
                movl 20(%rsp), %esi              # m2
                movl 24(%rsp), %edx              # d2
                call .Lkd_valid
                testl %eax, %eax
                jz .Lka_hb0
                movl 16(%rsp), %edi
                movl 20(%rsp), %esi
                movl 24(%rsp), %edx
                call .Lkd_epoch
                imull $24, %eax
                addl 28(%rsp), %eax              # + h2 = hours2
                subl %r12d, %eax                 # hours2 - hours1
                jmp .Lka_hbd
            .Lka_hb0:
                xorl %eax, %eax
            .Lka_hbd:
                addq $32, %rsp
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # kof_time_parseDateIso(rdi=str) -> Int serial (D4: "YYYY-MM-DD"
            # estrito; inválido => 0). Reusa .Lka_parse2 (slot y/m/d) +
            # .Lkd_epoch (wedge). MESMO serial de hoursBetween/daysBetween.
            .globl kof_time_parseDateIso
            .type kof_time_parseDateIso, @function
            kof_time_parseDateIso:
                pushq %rbx
                subq $16, %rsp
                movq %rdi, %rbx
                movq %rsp, %rsi                  # slot y@0/m@4/d@8
                movq %rbx, %rdi
                call .Lka_parse2
                testl %eax, %eax
                jz .Lka_pd0
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_epoch
                jmp .Lka_pdd
            .Lka_pd0:
                xorl %eax, %eax
            .Lka_pdd:
                addq $16, %rsp
                popq %rbx
                ret

            .globl kof_time_diffDays
            .type kof_time_diffDays, @function
            kof_time_diffDays:
                pushq %rbx
                pushq %r12
                pushq %r13
                subq $32, %rsp
                movq %rsi, %r12
                movq %rsp, %rsi
                call .Lka_parse2
                testl %eax, %eax
                jz .Lka_dd0
                movq %r12, %rdi
                leaq 12(%rsp), %rsi
                call .Lka_parse2
                testl %eax, %eax
                jz .Lka_dd0
                movl 0(%rsp), %edi
                movl 4(%rsp), %esi
                movl 8(%rsp), %edx
                call .Lkd_epoch
                movl %eax, %r13d
                movl 12(%rsp), %edi
                movl 16(%rsp), %esi
                movl 20(%rsp), %edx
                call .Lkd_epoch
                subl %r13d, %eax
                jmp .Lka_dd_done
            .Lka_dd0:
                xorl %eax, %eax
            .Lka_dd_done:
                addq $32, %rsp
                popq %r13
                popq %r12
                popq %rbx
                ret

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
