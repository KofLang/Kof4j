package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * M-8 (#1135, D-NATIVE-MACOS) — o alvo {@code native.mac} (MACOS_X64) na
 * MATRIZ de alvos, reusando o emissor x86-64 + a tradução Mach-O + o link da
 * libSystem do M-7 face 2.
 *
 * <p><b>O QUE ESTE TESTE PROVA:</b> (1) a matriz expõe o alvo com o perfil
 * macOS IMPLÍCITO (o driver não depende do flag {@code --profile}); (2) o
 * mesmo hello compilado por {@link Target#NATIVE_MACOS} gera um executável
 * Mach-O 64-bit ligado à libSystem — a cadeia do M-8 inteira pelo caminho do
 * TARGET, não do perfil.
 *
 * <p><b>O QUE NÃO PROVA (honesto):</b> a EXECUÇÃO exige um host macOS (o
 * runner M-7); esta frota emite e mede o artefato.
 */
class NativeMacOSTargetE2ETest {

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

    /** A matriz: nome canônico, aliases, backend, arquitetura e combinações. */
    @Test
    void theTargetMatrixExposesNativeMac() {
        assertEquals(Target.NATIVE_MACOS, TargetMatrix.parse("native.mac", null));
        assertEquals(Target.NATIVE_MACOS, TargetMatrix.parse("native.macos", null));
        assertEquals(Target.NATIVE_MACOS, TargetMatrix.parse("macos", null),
                "o alias curto resolve o MESMO alvo");
        assertEquals("native.mac", TargetMatrix.name(Target.NATIVE_MACOS));
        assertTrue(TargetMatrix.isBackend(Target.NATIVE_MACOS),
                "native.mac é um backend real da matriz");
        assertTrue(Target.NATIVE_MACOS.isNative());
        assertEquals("x86_64", Target.NATIVE_MACOS.nativeArch(),
                "o emissor do alvo macOS é o x86-64 (a face arm64 é a linha seguinte)");
        assertTrue(TargetMatrix.supportedCombinations().contains("native.mac+kofjs"));
        assertTrue(TargetMatrix.supportedCombinations().contains("native.mac+script"));
        assertNull(TargetMatrix.parse("native.macwin", null),
                "um valor que NÃO existe continua null (nunca um alvo fantasma)");
        assertNull(TargetMatrix.frontendGapFor("native.mac"),
                "native.mac é um alvo REAL, não um gap de frontend");
    }

    /**
     * O mesmo hello, pelo TARGET {@code native.mac}: o perfil macOS é
     * implícito e o artefato é um Mach-O 64-bit ligado à libSystem.
     */
    @Test
    void theTargetCompilesIntoAMachOExecutable(@TempDir Path tmp) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(machoToolchain() != null,
                "the Mach-O cross-toolchain is absent (scripts/provision-macho-toolchain.sh)");
        Path src = tmp.resolve("hello.kf");
        Files.writeString(src, """
                main() {
                    println("hello native.mac")
                }
                """);
        CompilerDriver driver = new CompilerDriver();
        Path out = tmp.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.NATIVE_MACOS);
        StringBuilder diags = new StringBuilder();
        r.diagnostics().getDiagnostics().forEach(d -> diags.append(d.message()).append("\n"));
        assertTrue(r.success(), () -> "the native.mac target must compile end-to-end:\n" + diags);
        Path bin = out.resolve("Default").resolve("Main");
        assertTrue(Files.isRegularFile(bin), "the artifact is written: " + bin);
        byte[] bytes = Files.readAllBytes(bin);
        assertTrue(bytes.length > 1024, "the Mach-O executable is not empty (" + bytes.length + " bytes)");
        assertEquals(0xCF, bytes[0] & 0xFF, "MH_MAGIC_64 (little-endian byte 0)");
        assertEquals(0xFA, bytes[1] & 0xFF, "MH_MAGIC_64 (byte 1)");
        assertEquals(0xED, bytes[2] & 0xFF, "MH_MAGIC_64 (byte 2)");
        assertEquals(0xFE, bytes[3] & 0xFF, "MH_MAGIC_64 (byte 3)");
        String raw = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(raw.contains("/usr/lib/libSystem.B.dylib"),
                "the executable links against libSystem");
        assertTrue(raw.contains("_kof_plat_exit_group"),
                "the Kof runtime seam is IN the artifact");
    }

    /**
     * M-6 (#1135): a face de FFI não existe no perfil macOS — o `.so` do
     * `extern` não está na libSystem e a linha de link do Mach-O não o
     * carrega, então o zig responderia "undefined symbol" cru. O perfil
     * RECUSA PELO NOME (NATIVE006), nomeando a etapa M-6. A recusa dispara
     * ANTES do toolchain (não exige zig).
     *
     * <p>(A face de DB é recusada ANTES, na camada de capacidade:
     * {@code db.connect ... (DB001)} — as duas recusas são nomeadas e
     * nenhuma deixa o link cru aparecer.)
     */
    @Test
    void theFfiFaceIsRefusedByNameOnTheMacTarget(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("ffi.kf");
        Files.writeString(src, """
                extern "libm.so.6" cos(Double x): Double

                main() {
                    println(cos(0.0))
                }
                """);
        CompilerDriver driver = new CompilerDriver();
        CompilationResult r = driver.compile(src, tmp.resolve("out"), Target.NATIVE_MACOS);
        StringBuilder diags = new StringBuilder();
        r.diagnostics().getDiagnostics().forEach(d -> diags.append(d.message()).append("\n"));
        assertTrue(!r.success(), () -> "a face de FFI nao pode linkar no Mach-O: " + diags);
        assertTrue(diags.toString().contains("NATIVE006"),
                () -> "a recusa NOMEADA NATIVE006: " + diags);
        assertTrue(diags.toString().contains("#1135"),
                () -> "a recusa nomeia a etapa do plano: " + diags);
        assertTrue(!diags.toString().contains("undefined symbol"),
                () -> "nunca o erro CRU do linker: " + diags);
    }
}