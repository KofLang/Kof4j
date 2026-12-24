package dev.kof.compiler.runtime;

/**
 * §K93 (#1239-family): lenient UTF-8 decode for BYTES that enter a Kof String
 * from outside (the native HTTP response body). The JVM decodes the body with
 * UTF-8 replacement (malformed bytes -> U+FFFD, one per invalid byte —
 * CharsetDecoder REPLACE); the native runtime stored the raw bytes, and
 * kof_string_length/charAt walked them as if they were valid UTF-8 (a byte
 * >= 0x80 "eats" its neighbours: a 1000-byte body measured 741 units).
 *
 * <p>{@code kof_string_from_utf8(ptr, len)} validates the bytes and writes a
 * NEW KofString where every invalid byte is replaced by U+FFFD (EF BF BD, 1
 * UTF-16 unit), exactly like the JVM decoder; valid UTF-8 passes through
 * byte-for-byte (same allocation path as kof_string_from_literal).
 */
public final class RuntimeStringUtf8Lenient {

    private RuntimeStringUtf8Lenient() {}

    public static void emitStringFromUtf8(StringBuilder sb) {
        sb.append("""
            .section .rodata
            .Lkof_fffd: .byte 0xEF, 0xBF, 0xBD
            .section .text
            .globl kof_string_from_utf8
            .type kof_string_from_utf8, @function
            # rdi = buf, esi = len -> rax = KofString* (lenient UTF-8 decode)
            kof_string_from_utf8:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx                 # src
                movl %esi, %r12d                # in len
                # ── pass 1: out length (valid bytes verbatim, invalid -> 3B U+FFFD)
                xorq %r13, %r13                 # outLen
                xorq %r14, %r14                 # i
            .Lu8_scan:
                cmpl %r12d, %r14d
                jge .Lu8_scan_done
                movzbl (%rbx,%r14), %eax        # b0
                cmpb $0x80, %al
                jb .Lu8_v1                      # ASCII
                cmpb $0xC2, %al
                jb .Lu8_bad                     # continuation / C0/C1 / overlong
                cmpb $0xDF, %al
                jbe .Lu8_try2
                cmpb $0xE0, %al
                jb .Lu8_bad
                cmpb $0xEF, %al
                jbe .Lu8_try3
                cmpb $0xF0, %al
                jb .Lu8_bad
                cmpb $0xF4, %al
                jbe .Lu8_try4
                jmp .Lu8_bad
            .Lu8_try2:
                leal 1(%r14), %ecx
                cmpl %r12d, %ecx
                jge .Lu8_bad
                movzbl 1(%rbx,%r14), %edx
                andl $0xC0, %edx
                cmpb $0x80, %dl
                jne .Lu8_bad
                addq $2, %r13
                addl $2, %r14d
                jmp .Lu8_scan
            .Lu8_try3:
                leal 2(%r14), %ecx
                cmpl %r12d, %ecx
                jge .Lu8_bad
                movzbl 1(%rbx,%r14), %edx
                movzbl 2(%rbx,%r14), %r15d
                andl $0xC0, %r15d
                cmpb $0x80, %r15b
                jne .Lu8_bad
                cmpb $0xE0, %al
                jne .Lu8_3_not_e0
                andl $0xE0, %edx
                cmpb $0xA0, %dl
                jne .Lu8_bad                    # E0: A0..BF
                jmp .Lu8_ok3
            .Lu8_3_not_e0:
                cmpb $0xED, %al
                jne .Lu8_3_plain
                andl $0xE0, %edx
                cmpb $0x80, %dl
                jne .Lu8_bad                    # ED: 80..9F (no surrogates)
                jmp .Lu8_ok3
            .Lu8_3_plain:
                andl $0xC0, %edx
                cmpb $0x80, %dl
                jne .Lu8_bad
            .Lu8_ok3:
                addq $3, %r13
                addl $3, %r14d
                jmp .Lu8_scan
            .Lu8_try4:
                leal 3(%r14), %ecx
                cmpl %r12d, %ecx
                jge .Lu8_bad
                movzbl 1(%rbx,%r14), %edx
                movzbl 2(%rbx,%r14), %r15d
                movzbl 3(%rbx,%r14), %ecx
                andl $0xC0, %r15d
                cmpb $0x80, %r15b
                jne .Lu8_bad
                andl $0xC0, %ecx
                cmpb $0x80, %cl
                jne .Lu8_bad
                cmpb $0xF0, %al
                jne .Lu8_4_not_f0
                andl $0xF0, %edx
                cmpb $0x90, %dl
                jne .Lu8_bad                    # F0: 90..BF
                jmp .Lu8_ok4
            .Lu8_4_not_f0:
                cmpb $0xF4, %al
                jne .Lu8_4_plain
                andl $0xF0, %edx
                cmpb $0x80, %dl
                jne .Lu8_bad                    # F4: 80..8F
                jmp .Lu8_ok4
            .Lu8_4_plain:
                andl $0xC0, %edx
                cmpb $0x80, %dl
                jne .Lu8_bad
            .Lu8_ok4:
                addq $4, %r13
                addl $4, %r14d
                jmp .Lu8_scan
            .Lu8_v1:
                addq $1, %r13
                addl $1, %r14d
                jmp .Lu8_scan
            .Lu8_bad:
                addq $3, %r13                   # U+FFFD
                addl $1, %r14d
                jmp .Lu8_scan
            .Lu8_scan_done:
                # ── allocate 24 + outLen + 1 and build pass 2
                leal 25(%r13), %edi
                call kof_alloc
                movq %rax, %r15                 # dst KofString*
                movl $1, 0(%r15)
                movl $0, 4(%r15)
                movq $0, 8(%r15)
                movl %r13d, 16(%r15)
                movl $0, 20(%r15)
                xorq %r14, %r14                 # i
                xorq %r13, %r13                 # o (out offset)
            .Lu8_emit:
                cmpl %r12d, %r14d
                jge .Lu8_emit_done
                movzbl (%rbx,%r14), %eax
                cmpb $0x80, %al
                jb .Lu8_emit1
                cmpb $0xC2, %al
                jb .Lu8_emit_bad
                cmpb $0xDF, %al
                jbe .Lu8_emit_try2
                cmpb $0xE0, %al
                jb .Lu8_emit_bad
                cmpb $0xEF, %al
                jbe .Lu8_emit_try3
                cmpb $0xF0, %al
                jb .Lu8_emit_bad
                cmpb $0xF4, %al
                jbe .Lu8_emit_try4
                jmp .Lu8_emit_bad
            .Lu8_emit_try2:
                leal 1(%r14), %ecx
                cmpl %r12d, %ecx
                jge .Lu8_emit_bad
                movzbl 1(%rbx,%r14), %edx
                andl $0xC0, %edx
                cmpb $0x80, %dl
                jne .Lu8_emit_bad
                movb %al, 24(%r15,%r13)
                movzbl 1(%rbx,%r14), %edx
                movb %dl, 25(%r15,%r13)
                addq $2, %r13
                addl $2, %r14d
                jmp .Lu8_emit
            .Lu8_emit_try3:
                leal 2(%r14), %ecx
                cmpl %r12d, %ecx
                jge .Lu8_emit_bad
                movzbl 1(%rbx,%r14), %edx
                movzbl 2(%rbx,%r14), %r8d
                andl $0xC0, %r8d
                cmpb $0x80, %r8b
                jne .Lu8_emit_bad
                cmpb $0xE0, %al
                jne .Lu8_emit3_not_e0
                andl $0xE0, %edx
                cmpb $0xA0, %dl
                jne .Lu8_emit_bad
                jmp .Lu8_emit_ok3
            .Lu8_emit3_not_e0:
                cmpb $0xED, %al
                jne .Lu8_emit3_plain
                andl $0xE0, %edx
                cmpb $0x80, %dl
                jne .Lu8_emit_bad
                jmp .Lu8_emit_ok3
            .Lu8_emit3_plain:
                andl $0xC0, %edx
                cmpb $0x80, %dl
                jne .Lu8_emit_bad
            .Lu8_emit_ok3:
                movb %al, 24(%r15,%r13)
                movzbl 1(%rbx,%r14), %edx
                movb %dl, 25(%r15,%r13)
                movzbl 2(%rbx,%r14), %edx
                movb %dl, 26(%r15,%r13)
                addq $3, %r13
                addl $3, %r14d
                jmp .Lu8_emit
            .Lu8_emit_try4:
                leal 3(%r14), %ecx
                cmpl %r12d, %ecx
                jge .Lu8_emit_bad
                movzbl 1(%rbx,%r14), %edx
                movzbl 2(%rbx,%r14), %r8d
                movzbl 3(%rbx,%r14), %ecx
                andl $0xC0, %r8d
                cmpb $0x80, %r8b
                jne .Lu8_emit_bad
                andl $0xC0, %ecx
                cmpb $0x80, %cl
                jne .Lu8_emit_bad
                cmpb $0xF0, %al
                jne .Lu8_emit4_not_f0
                andl $0xF0, %edx
                cmpb $0x90, %dl
                jne .Lu8_emit_bad
                jmp .Lu8_emit_ok4
            .Lu8_emit4_not_f0:
                cmpb $0xF4, %al
                jne .Lu8_emit4_plain
                andl $0xF0, %edx
                cmpb $0x80, %dl
                jne .Lu8_emit_bad
                jmp .Lu8_emit_ok4
            .Lu8_emit4_plain:
                andl $0xC0, %edx
                cmpb $0x80, %dl
                jne .Lu8_emit_bad
            .Lu8_emit_ok4:
                movb %al, 24(%r15,%r13)
                movzbl 1(%rbx,%r14), %edx
                movb %dl, 25(%r15,%r13)
                movzbl 2(%rbx,%r14), %edx
                movb %dl, 26(%r15,%r13)
                movzbl 3(%rbx,%r14), %edx
                movb %dl, 27(%r15,%r13)
                addq $4, %r13
                addl $4, %r14d
                jmp .Lu8_emit
            .Lu8_emit1:
                movb %al, 24(%r15,%r13)
                incq %r13
                incl %r14d
                jmp .Lu8_emit
            .Lu8_emit_bad:
                movzbl .Lkof_fffd(%rip), %edx
                movb %dl, 24(%r15,%r13)
                movzbl .Lkof_fffd+1(%rip), %edx
                movb %dl, 25(%r15,%r13)
                movzbl .Lkof_fffd+2(%rip), %edx
                movb %dl, 26(%r15,%r13)
                addq $3, %r13
                incl %r14d
                jmp .Lu8_emit
            .Lu8_emit_done:
                movb $0, 24(%r15,%r13)
                movq %r15, %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            """);
    }
}
