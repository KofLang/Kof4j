package dev.kof.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1268 — `kof test src/calc.kf` with a sibling root file:
 * (1) `import lib` now resolves `lib.kf` at the module root (the file import of
 * a single-segment import, the spelling the PKG006 message promised) and the
 * test runs;
 * (2) without the import the compile stays an honest SEM011, and the CLI now
 * prints a note explaining that in single-file mode the file is compiled alone
 * (a sibling .kf is not in scope; use package+import with --module-root).
 */
class CmdTestSingleSegmentImportTest {

    private record Cli(int exit, String out) {}

    private static Cli cli(Path workDir, String... args) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add("dev.kof.cli.Main");
        cmd.addAll(List.of(args));
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(workDir.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(180, TimeUnit.SECONDS), "the CLI must not hang\n" + out);
        return new Cli(p.exitValue(), out);
    }

    private static void writeLib(Path dir) throws Exception {
        Files.createDirectories(dir.resolve("src"));
        Files.writeString(dir.resolve("src/lib.kf"), """
                class Conta {
                    static Int dobro(Int x) {
                        return x * 2
                    }
                }
                """);
    }

    @Test
    void singleSegmentImportWorksWithKofTest(@TempDir Path dir) throws Exception {
        writeLib(dir);
        Files.writeString(dir.resolve("src/calc.kf"), """
                import lib

                Int quatro() {
                    return Conta.dobro(2)
                }

                test "quatro" {
                    assert(quatro() == 4)
                }
                """);
        Cli c = cli(dir, "test", "src/calc.kf");
        assertEquals(0, c.exit(), "import lib resolves src/lib.kf:\n" + c.out());
        assertTrue(c.out().contains("PASS"), "the test must run:\n" + c.out());
    }

    @Test
    void withoutTheImportSem011PrintsTheNote(@TempDir Path dir) throws Exception {
        writeLib(dir);
        Files.writeString(dir.resolve("src/calc.kf"), """
                Int quatro() {
                    return Conta.dobro(2)
                }

                test "quatro" {
                    assert(quatro() == 4)
                }
                """);
        Cli c = cli(dir, "test", "src/calc.kf");
        assertNotEquals(0, c.exit(), "a root sibling without an import is SEM011:\n" + c.out());
        assertTrue(c.out().contains("SEM011"), "SEM011 stays the code:\n" + c.out());
        assertTrue(c.out().contains("note: `kof test <file.kf>` compiles that file alone"),
                "the note must explain the single-file mode:\n" + c.out());
        assertTrue(c.out().contains("--module-root"), "the note names the path forward:\n" + c.out());
    }
}
