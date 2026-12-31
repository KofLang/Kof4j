package dev.kof.compiler.nat;

/**
 * kof.web server x86-64 (WEB004/#1159) — cripto do handshake WebSocket:
 * SHA-1 (bloco + digest FIPS 180-4), Base64 e o {@code Sec-WebSocket-Accept}
 * (RFC 6455 §1.3: Base64(SHA-1(key + GUID))). Mesmo contrato do host JVM/JS
 * ({@code KofJsWsConnection.acceptKey}).
 */
public final class NativeWebWsCrypto {

    private NativeWebWsCrypto() {}

    static String source() {
        return """
            # =========== Web runtime x86-64: WS crypto (#1159) ===========
            .section .data
            .Lweb_ws_guid:    .asciz "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
            .Lweb_ws_b64tab:  .ascii "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
            .section .bss
            .balign 8
            .Lweb_ws_sha_h:   .space 32
            .Lweb_ws_sha_w:   .space 320
            .Lweb_ws_sha_pad: .space 512
            .Lweb_ws_sha_out: .space 32
            .Lweb_ws_sha_msg: .space 256
            .Lweb_ws_accept:  .space 64
            .section .text

            # ------------------------------------------------------------------
            # kof_web_ws_sha1_block(rdi=h 5x u32 LE, rsi=bloco 64B)
            # W[0..79] em .Lweb_ws_sha_w; as 80 rodadas FIPS 180-4.
            # ------------------------------------------------------------------
            kof_web_ws_sha1_block:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                leaq .Lweb_ws_sha_w(%rip), %r13
                xorq %rcx, %rcx
            .Lweb_ws_sb_load:
                cmpq $16, %rcx
                jae .Lweb_ws_sb_ext_init
                movl (%rsi,%rcx,4), %eax
                bswap %eax
                movl %eax, (%r13,%rcx,4)
                incq %rcx
                jmp .Lweb_ws_sb_load
            .Lweb_ws_sb_ext_init:
                movq $16, %rcx
            .Lweb_ws_sb_ext:
                cmpq $80, %rcx
                jae .Lweb_ws_sb_round_init
                movl -12(%r13,%rcx,4), %eax
                xorl -32(%r13,%rcx,4), %eax
                xorl -56(%r13,%rcx,4), %eax
                xorl -64(%r13,%rcx,4), %eax
                roll $1, %eax
                movl %eax, (%r13,%rcx,4)
                incq %rcx
                jmp .Lweb_ws_sb_ext
            .Lweb_ws_sb_round_init:
                movl 0(%rbx), %r8d
                movl 4(%rbx), %r9d
                movl 8(%rbx), %r10d
                movl 12(%rbx), %r11d
                movl 16(%rbx), %r12d
                xorq %r14, %r14
            .Lweb_ws_sb_round:
                cmpq $80, %r14
                jae .Lweb_ws_sb_store
                cmpq $20, %r14
                jb .Lweb_ws_sb_r0
                cmpq $40, %r14
                jb .Lweb_ws_sb_r1
                cmpq $60, %r14
                jb .Lweb_ws_sb_r2
                movl %r9d, %edx
                xorl %r10d, %edx
                xorl %r11d, %edx
                movl $0xCA62C1D6, %r15d
                jmp .Lweb_ws_sb_mix
            .Lweb_ws_sb_r0:
                movl %r9d, %edx
                andl %r10d, %edx
                movl %r9d, %ecx
                notl %ecx
                andl %r11d, %ecx
                orl %ecx, %edx
                movl $0x5A827999, %r15d
                jmp .Lweb_ws_sb_mix
            .Lweb_ws_sb_r1:
                movl %r9d, %edx
                xorl %r10d, %edx
                xorl %r11d, %edx
                movl $0x6ED9EBA1, %r15d
                jmp .Lweb_ws_sb_mix
            .Lweb_ws_sb_r2:
                movl %r9d, %edx
                andl %r10d, %edx
                movl %r9d, %ecx
                andl %r11d, %ecx
                orl %ecx, %edx
                movl %r10d, %ecx
                andl %r11d, %ecx
                orl %ecx, %edx
                movl $0x8F1BBCDC, %r15d
            .Lweb_ws_sb_mix:
                movl %r8d, %eax
                roll $5, %eax
                addl %edx, %eax
                addl %r12d, %eax
                addl %r15d, %eax
                addl (%r13,%r14,4), %eax
                movl %r11d, %r12d
                movl %r10d, %r11d
                movl %r9d, %r10d
                roll $30, %r10d
                movl %r8d, %r9d
                movl %eax, %r8d
                incq %r14
                jmp .Lweb_ws_sb_round
            .Lweb_ws_sb_store:
                addl %r8d, 0(%rbx)
                addl %r9d, 4(%rbx)
                addl %r10d, 8(%rbx)
                addl %r11d, 12(%rbx)
                addl %r12d, 16(%rbx)
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_sha1(rdi=msg, rsi=len, rdx=out20)
            # Padding: 0x80 + zeros + bitlen 64-bit BE; total=(len+72)&~63.
            # Limite de 512B no pad (msg <= 440B; a chave é limitada a 200).
            # ------------------------------------------------------------------
            kof_web_ws_sha1:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                movq %rsi, %r12
                movq %rdx, %r13
                leaq .Lweb_ws_sha_h(%rip), %rax
                movl $0x67452301, 0(%rax)
                movl $0xEFCDAB89, 4(%rax)
                movl $0x98BADCFE, 8(%rax)
                movl $0x10325476, 12(%rax)
                movl $0xC3D2E1F0, 16(%rax)
                movq %r12, %r14
                addq $72, %r14
                andq $-64, %r14
                leaq .Lweb_ws_sha_pad(%rip), %rdi
                xorq %rcx, %rcx
            .Lweb_ws_sh_zero:
                cmpq %r14, %rcx
                jae .Lweb_ws_sh_copy_init
                movb $0, (%rdi,%rcx)
                incq %rcx
                jmp .Lweb_ws_sh_zero
            .Lweb_ws_sh_copy_init:
                xorq %rcx, %rcx
            .Lweb_ws_sh_copy:
                cmpq %r12, %rcx
                jae .Lweb_ws_sh_copy_done
                movb (%rbx,%rcx), %al
                movb %al, (%rdi,%rcx)
                incq %rcx
                jmp .Lweb_ws_sh_copy
            .Lweb_ws_sh_copy_done:
                movl $0x80, %eax
                movb %al, (%rdi,%r12)
                movq %r12, %rax
                shlq $3, %rax
                bswap %rax
                movq %rax, -8(%rdi,%r14)
                xorq %r15, %r15
            .Lweb_ws_sh_blk:
                cmpq %r14, %r15
                jae .Lweb_ws_sh_out_init
                leaq .Lweb_ws_sha_h(%rip), %rdi
                leaq .Lweb_ws_sha_pad(%rip), %rsi
                addq %r15, %rsi
                call kof_web_ws_sha1_block
                addq $64, %r15
                jmp .Lweb_ws_sh_blk
            .Lweb_ws_sh_out_init:
                leaq .Lweb_ws_sha_h(%rip), %rdi
                xorq %rcx, %rcx
            .Lweb_ws_sh_out:
                cmpq $5, %rcx
                jae .Lweb_ws_sh_done
                movl (%rdi,%rcx,4), %eax
                bswap %eax
                movl %eax, (%r13,%rcx,4)
                incq %rcx
                jmp .Lweb_ws_sh_out
            .Lweb_ws_sh_done:
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_b64(rdi=src, rsi=len, rdx=out) -> rax=outlen
            # ------------------------------------------------------------------
            kof_web_ws_b64:
                pushq %rbx
                pushq %r12
                movq %rdi, %r8
                movq %rsi, %r9
                movq %rdx, %r10
                leaq .Lweb_ws_b64tab(%rip), %rdi
                xorq %rcx, %rcx
                xorq %r11, %r11
            .Lweb_ws_b6_main:
                leaq 3(%rcx), %rax
                cmpq %r9, %rax
                ja .Lweb_ws_b6_tail
                movzbl (%r8,%rcx), %eax
                movzbl 1(%r8,%rcx), %ebx
                movzbl 2(%r8,%rcx), %edx
                movl %eax, %esi
                shrl $2, %esi
                movzbl (%rdi,%rsi), %esi
                movb %sil, (%r10,%r11)
                incq %r11
                movl %eax, %esi
                andl $3, %esi
                shll $4, %esi
                movl %ebx, %r12d
                shrl $4, %r12d
                orl %r12d, %esi
                movzbl (%rdi,%rsi), %esi
                movb %sil, (%r10,%r11)
                incq %r11
                movl %ebx, %esi
                andl $15, %esi
                shll $2, %esi
                movl %edx, %r12d
                shrl $6, %r12d
                orl %r12d, %esi
                movzbl (%rdi,%rsi), %esi
                movb %sil, (%r10,%r11)
                incq %r11
                movl %edx, %esi
                andl $63, %esi
                movzbl (%rdi,%rsi), %esi
                movb %sil, (%r10,%r11)
                incq %r11
                addq $3, %rcx
                jmp .Lweb_ws_b6_main
            .Lweb_ws_b6_tail:
                movq %r9, %rax
                subq %rcx, %rax
                cmpq $1, %rax
                je .Lweb_ws_b6_r1
                cmpq $2, %rax
                je .Lweb_ws_b6_r2
                jmp .Lweb_ws_b6_done
            .Lweb_ws_b6_r1:
                movzbl (%r8,%rcx), %eax
                movl %eax, %esi
                shrl $2, %esi
                movzbl (%rdi,%rsi), %esi
                movb %sil, (%r10,%r11)
                incq %r11
                andl $3, %eax
                shll $4, %eax
                movzbl (%rdi,%rax), %eax
                movb %al, (%r10,%r11)
                incq %r11
                movb $61, (%r10,%r11)
                incq %r11
                movb $61, (%r10,%r11)
                incq %r11
                jmp .Lweb_ws_b6_done
            .Lweb_ws_b6_r2:
                movzbl (%r8,%rcx), %eax
                movzbl 1(%r8,%rcx), %ebx
                movl %eax, %esi
                shrl $2, %esi
                movzbl (%rdi,%rsi), %esi
                movb %sil, (%r10,%r11)
                incq %r11
                andl $3, %eax
                shll $4, %eax
                movl %ebx, %esi
                shrl $4, %esi
                orl %esi, %eax
                movzbl (%rdi,%rax), %eax
                movb %al, (%r10,%r11)
                incq %r11
                andl $15, %ebx
                shll $2, %ebx
                movzbl (%rdi,%rbx), %eax
                movb %al, (%r10,%r11)
                incq %r11
                movb $61, (%r10,%r11)
                incq %r11
            .Lweb_ws_b6_done:
                movq %r11, %rax
                popq %r12
                popq %rbx
                ret

            # ------------------------------------------------------------------
            # kof_web_ws_accept(rdi=key ptr, rsi=keylen) -> rax=accept ptr,
            # rdx=accept len (28). key+len <= 200 (o serve recusa acima).
            # ------------------------------------------------------------------
            kof_web_ws_accept:
                pushq %rbx
                pushq %r12
                pushq %r13
                pushq %r14
                pushq %r15
                movq %rdi, %rbx
                movq %rsi, %r12
                leaq .Lweb_ws_sha_msg(%rip), %r13
                xorq %rcx, %rcx
            .Lweb_ws_ac_copy:
                cmpq %r12, %rcx
                jae .Lweb_ws_ac_guid
                movb (%rbx,%rcx), %al
                movb %al, (%r13,%rcx)
                incq %rcx
                jmp .Lweb_ws_ac_copy
            .Lweb_ws_ac_guid:
                leaq .Lweb_ws_guid(%rip), %rsi
                leaq (%r13,%r12), %rdi
            .Lweb_ws_ac_gloop:
                movzbl (%rsi), %eax
                testb %al, %al
                jz .Lweb_ws_ac_hash
                movb %al, (%rdi)
                incq %rdi
                incq %rsi
                jmp .Lweb_ws_ac_gloop
            .Lweb_ws_ac_hash:
                leaq .Lweb_ws_sha_msg(%rip), %rdi
                leaq 36(%r12), %rsi
                leaq .Lweb_ws_sha_out(%rip), %rdx
                call kof_web_ws_sha1
                leaq .Lweb_ws_sha_out(%rip), %rdi
                movq $20, %rsi
                leaq .Lweb_ws_accept(%rip), %rdx
                call kof_web_ws_b64
                movq %rax, %rdx
                leaq .Lweb_ws_accept(%rip), %rax
                popq %r15
                popq %r14
                popq %r13
                popq %r12
                popq %rbx
                ret

            """;
    }
}
