package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * M-7 (#1135, D-NATIVE-MACOS) — o PERFIL macOS compila um programa Kof
 * INTEIRO num executável Mach-O de verdade, NESTE host, pelo caminho normal
 * do driver ({@code NativeBackend} → {@code NativeLinkPolicy} →
 * {@code NativeAssembler}).
 *
 * <p><b>O QUE ESTE TESTE PROVA (e o que não):</b> o texto do programa (não
 * mais um stub) atravessa o tradutor Mach-O e o cross-toolchain do zig monta
 * E linka o artefato contra a libSystem — o executável é MH_MAGIC_64 e importa
 * de {@code /usr/lib/libSystem.B.dylib}. A EXECUÇÃO continua exigindo o host
 * macos-14 (o runner M-7): este teste mede a cadeia de ferramentas e o
 * formato, não o comportamento em runtime.
 *
 * <p><b>OS DOIS BLOQUEIOS QUE ESTA FATIA FECHOU (medidos no texto real):</b>
 * o {@code _end} (o topo da varredura de raízes estáticas do GC) não existia
 * no Mach-O — não há linker script; agora é um símbolo real no fim da
 * {@code __DATA,__bss}, seguido de 8 bytes de sentinela (o assembler exige o
 * símbolo DENTRO da seção: "symbol _end not attached to any (sub)section");
 * e o entry: o Mach-O linka contra o {@code _main} que o dyld chama (ABI C),
 * não o {@code _start} cru do ELF — o perfil emite {@code main} com
 * {@code %edi=argc}/{@code %rsi=argv} e normaliza o {@code %rsp}
 * ({@code andq $-16}) para repetir a invariante de alinhamento do entry
 * Linux.
 *
 * <p><b>RED-FIRST:</b> na árvore anterior o mesmo build falha em NATIVE004
 * ("o perfil macOS exige o toolchain macOS ... este host nao o tem") — o
 * perfil só emitia o texto; este teste exige o ARTEFATO.
 */
class NativeMacOSProgramLinkE2ETest {

    private static Path machoToolchain() {
        String home = System.getenv("KOF_MACHO_HOME");
        List<Path> candidates = new ArrayList<>();
        if (home != null && !home.isBlank()) {
            candidates.add(Path.of(home, "bin", "zig"));
        }
        candidates.add(Path.of(System.getProperty("user.home", ""),
                ".local", "share", "kof-macho", "bin", "zig"));
        for (Path p : candidates) {
            if (Files.isExecutable(p)) return p;
        }
        return null;
    }

    private static String diags(CompilationResult r) {
        StringBuilder sb = new StringBuilder();
        r.diagnostics().getDiagnostics().forEach(d -> sb.append(d.message()).append("\n"));
        return sb.toString();
    }

    /**
     * Um programa Kof hello compilado com {@code --profile macos} vira um
     * executável Mach-O 64-bit ligado à libSystem.
     */
    @Test
    void aKofProgramCompilesIntoAMachOExecutable(@TempDir Path tmp) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(machoToolchain() != null,
                "the Mach-O cross-toolchain is absent (scripts/provision-macho-toolchain.sh)");
        Path src = tmp.resolve("hello.kf");
        Files.writeString(src, """
                main() {
                    println("hello macos")
                }
                """);
        CompilerDriver driver = new CompilerDriver();
        // Restore the static profile after the compile (it leaks to the next
        // test in the same JVM otherwise — the host-profile tests read it).
        dev.kof.compiler.nat.NativeProfile previous =
                dev.kof.compiler.nat.NativeProfile.active;
        driver.setNativeProfile(dev.kof.compiler.nat.NativeProfile.of("macos"));
        Path out = tmp.resolve("out");
        CompilationResult r;
        try {
            r = driver.compile(src, out, Target.NATIVE);
        } finally {
            dev.kof.compiler.nat.NativeProfile.active = previous;
        }
        assertTrue(r.success(), () -> "the macOS profile must compile end-to-end:\n" + diags(r));
        Path bin = out.resolve("Default").resolve("Main");
        assertTrue(Files.isRegularFile(bin), "the artifact is written: " + bin);
        byte[] bytes = Files.readAllBytes(bin);
        assertTrue(bytes.length > 1024, "the Mach-O executable is not empty (" + bytes.length + " bytes)");
        // MH_MAGIC_64 = FE ED FA CF (little-endian: cf fa ed fe)
        assertEquals(0xCF, bytes[0] & 0xFF, "the artifact is a Mach-O 64-bit executable (magic[0])");
        assertEquals(0xFA, bytes[1] & 0xFF, "the artifact is a Mach-O 64-bit executable (magic[1])");
        assertEquals(0xED, bytes[2] & 0xFF, "the artifact is a Mach-O 64-bit executable (magic[2])");
        assertEquals(0xFE, bytes[3] & 0xFF, "the artifact is a Mach-O 64-bit executable (magic[3])");
        // o link é CONTRA a libSystem (um Mach-O dinâmico de verdade, não um
        // objeto renomeado).
        String raw = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(raw.contains("/usr/lib/libSystem.B.dylib"),
                "the executable links against libSystem");
        assertTrue(raw.contains("_kof_plat_exit_group"),
                "the Kof runtime seam is IN the artifact (the program text, not a stub)");
    }
}