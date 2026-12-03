package dev.kof.compiler.nat;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * M-7 (#1135, D-NATIVE-MACOS): o toolchain Mach-O disponível NESTE host.
 *
 * <p>Há dois caminhos, e o perfil macOS escolhe um deles para montar+linkar
 * (nunca um binário ELF renomeado):
 *
 * <ul>
 *   <li><b>Host Apple:</b> o {@code as}/{@code ld} do Xcode falam Mach-O
 *       nativamente — a linha de link é a da libSystem ({@code -lSystem
 *       -arch x86_64 -syslibroot <sdk>}).</li>
 *   <li><b>Host não-Apple:</b> o cross-toolchain do zig
 *       ({@code scripts/provision-macho-toolchain.sh}) traz um assembler E um
 *       linker Mach-O de verdade; o {@code zig cc -target x86_64-macos-none}
 *       monta e linka contra os stubs da libSystem que ele mesmo carrega
 *       (medido: o executável importa {@code _write}/{@code _mmap} de
 *       {@code /usr/lib/libSystem.B.dylib}). O RUN continua exigindo o
 *       macos-14 (o M-7 runner) — este host prova a cadeia de ferramentas e o
 *       formato do artefato.</li>
 * </ul>
 */
final class NativeMachoToolchain {

    private NativeMachoToolchain() {}

    /** O host é Apple? (aí o toolchain do sistema fala Mach-O). Delega à fonte
     *  única em {@link NativeProfile#isAppleHost()}. */
    static boolean hostIsApple() {
        return NativeProfile.isAppleHost();
    }

    /**
     * O {@code zig} do cross-toolchain, se instalado: {@code KOF_MACHO_HOME}
     * explícito ou o diretório do provisionamento
     * ({@code ~/.local/share/kof-macho/bin/zig}). Devolve {@code null} quando
     * não há — o chamador então mantém a recusa NOMEADA (nunca um link cego).
     */
    static Path zig() {
        String home = System.getenv("KOF_MACHO_HOME");
        if (home != null && !home.isBlank()) {
            Path p = Path.of(home, "bin", "zig");
            if (Files.isExecutable(p)) return p;
        }
        Path p = Path.of(System.getProperty("user.home", ""),
                ".local", "share", "kof-macho", "bin", "zig");
        return Files.isExecutable(p) ? p : null;
    }
}