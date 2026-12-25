package dev.kof.compiler.runtime;

/**
 * `kof_io_write_text_bytes` do runtime nativo x86-64 (§1273): o braço de
 * TEXTO do `File.writeBytes(text)` — cada código de caractere é codificado em
 * UTF-8 (os mesmos bytes do `Files.writeString(..., UTF_8)` do JVM), então
 * `writeBytes(text)` é byte a byte igual a `writeText(text)`. O braço `Int[]`
 * (`RuntimeIo3.kof_io_write_bytes`) não muda: lá o argumento é um array de
 * 4 bytes por elemento.
 */
public final class RuntimeIoTextBytes {

    private RuntimeIoTextBytes() {}

    public static void emit(StringBuilder sb) {
        sb.append("""
            # kof_io_write_text_bytes(path@rdi, text@rsi) -> Bool
            # The TEXT arm of writeBytes: the character codes are encoded as
            # UTF-8 (the JVM writes Files.writeString(..., UTF_8)), so
            # file.writeBytes(text) is file.writeText(text) byte for byte.
            .globl kof_io_write_text_bytes
            .type kof_io_write_text_bytes, @function
            kof_io_write_text_bytes:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                movq %rsi, %r12
                movl 16(%r12), %r13d       # chars
                leal 16(%r13), %edi
                leal (%rdi,%r13,4), %edi   # worst case 4 bytes/char + header
                call kof_alloc
                movq %rax, %r14            # out buffer
                xorq %r8, %r8              # char index
                xorq %r9, %r9              # byte count
            .Lio_wtb_enc:
                cmpq %r13, %r8
                jge .Lio_wtb_open
                movzbl 24(%r12,%r8), %eax
                movl %eax, %r10d
                shrl $8, %r10d
                testl %r10d, %r10d
                jnz .Lio_wtb_hi             # printable ASCII is 0..127
                movb %al, (%r14,%r9)
                incq %r9
                jmp .Lio_wtb_next
            .Lio_wtb_hi:
                movl %eax, %r10d
                cmpl $0x80, %r10d
                jb .Lio_wtb_ascii
                cmpl $0x800, %r10d
                jb .Lio_wtb_two
                movl %r10d, %r11d
                shrl $12, %r11d
                orl $0xe0, %r11d
                movb %r11b, (%r14,%r9)
                movl %r10d, %r11d
                shrl $6, %r11d
                andl $0x3f, %r11d
                orl $0x80, %r11d
                movb %r11b, 1(%r14,%r9)
                movl %r10d, %r11d
                andl $0x3f, %r11d
                orl $0x80, %r11d
                movb %r11b, 2(%r14,%r9)
                addq $3, %r9
                jmp .Lio_wtb_next
            .Lio_wtb_two:
                movl %r10d, %r11d
                shrl $6, %r11d
                orl $0xc0, %r11d
                movb %r11b, (%r14,%r9)
                movl %r10d, %r11d
                andl $0x3f, %r11d
                orl $0x80, %r11d
                movb %r11b, 1(%r14,%r9)
                addq $2, %r9
                jmp .Lio_wtb_next
            .Lio_wtb_ascii:
                movb %al, (%r14,%r9)
                incq %r9
            .Lio_wtb_next:
                incq %r8
                jmp .Lio_wtb_enc
            .Lio_wtb_open:
                movq $-100, %rdi
                leaq 24(%rbx), %rsi
                movq $577, %rdx
                movq $420, %r10
                call kof_plat_openat
                testq %rax, %rax
                js .Lio_wtb_err
                movq %rax, %r15
                movq %r15, %rdi
                movq %r14, %rsi
                movq %r9, %rdx
                call kof_plat_write
                movq %r15, %rdi
                call kof_plat_close
                movq $1, %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret
            .Lio_wtb_err:
                xorl %eax, %eax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            """);
    }
}
