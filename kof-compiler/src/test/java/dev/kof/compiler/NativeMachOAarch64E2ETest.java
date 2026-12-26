package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * M-7 arm64 (#1135, D-NATIVE-MACOS) — a TRADUÇÃO do texto aarch64 (o runtime
 * cross + o programa) para o dialeto Mach-O arm64.
 *
 * <p><b>O QUE ESTE TESTE PROVA:</b> o texto REAL que o alvo {@code native.arm}
 * emite — 196 KB, o runtime cross inteiro + o hello — atravessa o tradutor e o
 * assembler Mach-O arm64 de verdade (o {@code zig cc -target
 * aarch64-macos-none}) aceita o objeto inteiro (MH_MAGIC_64, cputype ARM64).
 *
 * <p><b>AS LACUNAS QUE A MEDIÇÃO ACHOU (e esta fatia fecha):</b> (1) os
 * REGISTRADORES aarch64 não têm o {@code %} do x86 — o scanner os tratava como
 * símbolo e os prefixava ("sub _sp, _sp, #16"); (2) os CONDITION CODES
 * ({@code cset x10, eq}) idem ("_eq"); (3) o {@code adrp}/{@code :lo12:} do
 * ELF não existe no Mach-O — o símbolo do {@code adrp} leva {@code @PAGE} e o
 * do {@code add … :lo12:} leva {@code @PAGEOFF}; (4) o {@code .arch} GNU e a
 * linha de debug {@code .loc} são descartados (a arquitetura vem do
 * {@code -target}).
 *
 * <p><b>O QUE NÃO PROVA (honesto):</b> o LINK e o RUN do arm64 macOS — o
 * runtime ainda fala {@code svc} (a costura arm64 é a próxima linha) e o run
 * exige o runner macos-14 (M-7). Esta fatia é a TRADUÇÃO/MONTAGEM.
 */
class NativeMachOAarch64E2ETest {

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

    /**
     * O runtime aarch64 + hello, traduzido, é ASSEMBLADO pelo assembler Mach-O
     * arm64 de verdade (o objeto é MH_MAGIC_64 com cputype ARM64).
     */
    @Test
    void theAarch64TextTranslatesAndAssemblesAsMachO(@TempDir Path tmp) throws Exception {
        Path zig = machoToolchain();
        org.junit.jupiter.api.Assumptions.assumeTrue(zig != null,
                "the Mach-O cross-toolchain is absent (scripts/provision-macho-toolchain.sh)");
        Path src = tmp.resolve("hello.kf");
        Files.writeString(src, """
                main() {
                    println("hello arm64 macho")
                }
                """);
        String priorKeep = System.getProperty("KOF_KEEP_ASM");
        System.setProperty("KOF_KEEP_ASM", "1");
        Path out = tmp.resolve("out");
        String elfText;
        try {
            CompilationResult r = new CompilerDriver().compile(src, out, Target.NATIVE_AARCH64);
            StringBuilder diags = new StringBuilder();
            r.diagnostics().getDiagnostics().forEach(d -> diags.append(d.message()).append("\n"));
            assertTrue(r.success(), () -> "the aarch64 target must emit its text:\n" + diags);
            elfText = Files.readString(out.resolve("Default").resolve("Main.s"));
        } finally {
            if (priorKeep == null) System.clearProperty("KOF_KEEP_ASM");
            else System.setProperty("KOF_KEEP_ASM", priorKeep);
        }
        assertTrue(elfText.contains("svc"), "the cross text speaks the Linux ABI (svc) — the seam row");
        String macho = dev.kof.compiler.nat.NativeMachO.translate(elfText);
        // as lacunas medidas, agora fechadas no TEXTO:
        assertFalse(macho.contains(".arch"), "o .arch GNU é descartado (a arquitetura vem do -target)");
        assertFalse(macho.contains(".loc "), "a linha de debug .loc é descartada");
        assertTrue(macho.contains("@PAGE"), "o adrp leva @PAGE");
        assertTrue(macho.contains("@PAGEOFF"), "o add :lo12: vira @PAGEOFF");
        assertFalse(macho.matches("(?s).*\\b(sub|add|str|ldr|mov|adrp)\\s+_sp\\b.*"),
                "nenhum registrador aarch64 é prefixado");
        Path asm = tmp.resolve("arm64.machine.s");
        Files.writeString(asm, macho);
        Path obj = tmp.resolve("arm64.o");
        ProcessBuilder pb = new ProcessBuilder(zig.toString(), "cc",
                "-target", "aarch64-macos-none", "-c", asm.toString(), "-o", obj.toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = new String(p.getInputStream().readAllBytes());
        assertEquals(0, p.waitFor(), "the aarch64 Mach-O assembler must accept the text:\n" + output);
        byte[] bytes = Files.readAllBytes(obj);
        // MH_MAGIC_64 = FE ED FA CF little-endian (cf fa ed fe) e
        // cputype ARM64 = 0x0100000C (little-endian: 0c 00 00 01)
        assertEquals(0xCF, bytes[0] & 0xFF, "MH_MAGIC_64");
        assertEquals(0xFA, bytes[1] & 0xFF, "MH_MAGIC_64");
        assertEquals(0x0C, bytes[4] & 0xFF, "cputype ARM64");
        assertEquals(0x00, bytes[5] & 0xFF, "cputype ARM64");
        assertEquals(0x01, bytes[7] & 0xFF, "CPU_ARCH_ABI64 (0x01000000)");
    }
}