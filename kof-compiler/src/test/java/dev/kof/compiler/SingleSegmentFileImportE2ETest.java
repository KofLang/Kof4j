package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1268 — a single-segment import (`import lib`) now resolves the FILE
 * `lib.kf` at the module root: the PKG006 message always promised "lib/ or
 * lib.kf under the root" and the import-path EBNF admits a bare identifier;
 * only the dotted spelling (`import a.b.C`) used to look for a file.
 *
 * <p>The control pins the boundary that remains true: without the import the
 * sibling root file is NOT in scope (`kof test arquivo.kf` compiles the file
 * alone — SEM011), and the dotted directory form keeps working.
 */
class SingleSegmentFileImportE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String LIB = """
            class Conta {
                static Int dobro(Int x) {
                    return x * 2
                }
            }
            """;

    private static final String CALC = """
            import lib

            Int quatro() {
                return Conta.dobro(2)
            }

            main() {
                println(quatro())
            }
            """;

    private String runJvm(Path out) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process p = new ProcessBuilder(java, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertEquals(0, p.waitFor(), "JVM exit: " + text);
        return text;
    }

    @Test
    void singleSegmentImportResolvesTheRootFile(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("src");
        Files.createDirectories(src);
        Files.writeString(src.resolve("lib.kf"), LIB);
        Files.writeString(src.resolve("calc.kf"), CALC);
        Path out = dir.resolve("out");
        CompilationResult r = driver.compileForTests(src.resolve("calc.kf"), out,
                Target.JVM, src);
        assertTrue(r.success(), "import lib resolves lib.kf at the root: "
                + r.diagnostics().getDiagnostics());
        assertEquals("4", runJvm(out));
    }

    @Test
    void withoutTheImportTheRootSiblingIsNotInScope(@TempDir Path dir) throws Exception {
        // #1268 case 1: kof test compiles the file alone; the root sibling
        // enters only through the import (honest SEM011 otherwise).
        Path src = dir.resolve("src");
        Files.createDirectories(src);
        Files.writeString(src.resolve("lib.kf"), LIB);
        Files.writeString(src.resolve("calc.kf"), """
                Int quatro() {
                    return Conta.dobro(2)
                }
                """);
        CompilationResult r = driver.compileForTests(src.resolve("calc.kf"),
                dir.resolve("out"), Target.JVM, src);
        assertFalse(r.success(), "a root sibling without an import stays SEM011");
        assertTrue(r.diagnostics().getDiagnostics().toString().contains("SEM011"),
                "SEM011: " + r.diagnostics().getDiagnostics());
    }

    @Test
    void dottedDirectoryImportKeepsWorking(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("src");
        Files.createDirectories(src.resolve("lib"));
        Files.writeString(src.resolve("lib/Conta.kf"), "package lib\n\n" + LIB);
        Files.writeString(src.resolve("calc.kf"), """
                import lib.Conta

                main() {
                    println(Conta.dobro(2))
                }
                """);
        CompilationResult r = driver.compileForTests(src.resolve("calc.kf"),
                dir.resolve("out"), Target.JVM, src);
        assertTrue(r.success(), "dotted package import unchanged: "
                + r.diagnostics().getDiagnostics());
    }
}
