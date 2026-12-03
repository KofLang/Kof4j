package dev.kof.compiler.runtime;

/**
 * M-2/M-6 (#1135, D-NATIVE-MACOS): os corpos LINUX da família NET da costura
 * — os sockets crus que o core do {@code kof.http}, o {@code kof.net} e o
 * servidor web faziam direto.
 *
 * <p>O contrato é o do SYSCALL (os sítios só trocam "movl $N, %eax; syscall"
 * por "call") — no Darwin a família fala a libSystem (RuntimePlatMacosNet).
 */
public final class RuntimePlatNet {

    private RuntimePlatNet() {}

    /** Os corpos Linux da família NET. */
    public static void emitNet(StringBuilder sb) {
        sb.append("""
            .globl kof_plat_net_socket
            .type kof_plat_net_socket, @function
            kof_plat_net_socket:
                movq $41, %rax           # socket(domain, type, proto)
                syscall
                ret

            .globl kof_plat_net_connect
            .type kof_plat_net_connect, @function
            kof_plat_net_connect:
                movq $42, %rax           # connect(fd, addr, len)
                syscall
                ret

            .globl kof_plat_net_bind
            .type kof_plat_net_bind, @function
            kof_plat_net_bind:
                movq $49, %rax           # bind(fd, addr, len)
                syscall
                ret

            .globl kof_plat_net_listen
            .type kof_plat_net_listen, @function
            kof_plat_net_listen:
                movq $50, %rax           # listen(fd, backlog)
                syscall
                ret

            .globl kof_plat_net_accept
            .type kof_plat_net_accept, @function
            kof_plat_net_accept:
                movq $43, %rax           # accept(fd, addr, lenp)
                syscall
                ret

            .globl kof_plat_net_send
            .type kof_plat_net_send, @function
            kof_plat_net_send:
                movq $44, %rax           # sendto(fd, buf, len, flags, 0, 0)
                syscall
                ret

            .globl kof_plat_net_recv
            .type kof_plat_net_recv, @function
            kof_plat_net_recv:
                # recvfrom(fd=%rdi, buf=%rsi, len=%rdx, flags=%r10, addr=%r8, alen=%r9)
                movq $45, %rax
                syscall
                ret

            .globl kof_plat_setsockopt
            .type kof_plat_setsockopt, @function
            kof_plat_setsockopt:
                # setsockopt(fd=%rdi, level=%rsi, opt=%rdx, val=%r10, len=%r8)
                movq $54, %rax
                syscall
                ret
            """);
    }
}
