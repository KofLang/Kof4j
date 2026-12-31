package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * §1213 — CLOSED 31/12 AS NOT-A-NATIVE-BUG: {@code s.charAt(i) == "x"} (Char
 * vs a ONE-character String literal) is FALSE on EVERY target (JVM included)
 * — the language {@code ==} rule for mismatched kinds, not a backend defect.
 * The working forms are the char literal {@code '\"'} and the Char==Char
 * loop; this test pins all three faces and native output == JVM oracle.
 */
class NativeOneCharLiteralE2ETest {

    private static final String PROGRAM = """
            main() {
                val s = "ab\\"cd"
                val viaLiteral = s.charAt(2) == "\\""
                val viaCharLit = s.charAt(2) == '"'
                var viaLoop = false
                val q = "\\"x"
                var i = 0
                while (i < q.length()) {
                    if (q.charAt(i) == s.charAt(2)) { viaLoop = true }
                    i = i + 1
                }
                println("viaLiteral=" + viaLiteral)
                println("viaCharLit=" + viaCharLit)
                println("viaLoop=" + viaLoop)
                val campo = "{\\"name\\":\\"x\\"}"
                println("indexOf=" + campo.indexOf("\\":\\""))
                println("classe=" + "}".charAt(0))
            }
            """;

    @Test
    void theCharLiteralMatchesOnEveryTargetAndTheStringLiteralDoesNot(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, PROGRAM);
        CompilerDriver driver = new CompilerDriver();
        CompilationResult r = driver.compile(src, dir.resolve("out"), Target.NATIVE);
        assertTrue(r.success(), () -> r.diagnostics().getDiagnostics().toString());
        Process p = new ProcessBuilder(dir.resolve("out/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(120, java.util.concurrent.TimeUnit.SECONDS), "o programa termina");

        CompilationResult rj = driver.compile(src, dir.resolve("out-jvm"), Target.JVM);
        assertTrue(rj.success(), () -> rj.diagnostics().getDiagnostics().toString());
        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process pj = new ProcessBuilder(javaBin, "-cp", dir.resolve("out-jvm").toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String jvmOut = new String(pj.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(pj.waitFor(120, java.util.concurrent.TimeUnit.SECONDS), "o or\u00e1culo JVM termina");

        assertEquals(jvmOut, out, "native == JVM oracle");
        assertTrue(out.contains("viaLiteral=false"), "Char == String literal \u00e9 falso no JVM tamb\u00e9m: " + out);
        assertTrue(out.contains("viaCharLit=true"), "o literal de char casa: " + out);
        assertTrue(out.contains("viaLoop=true"), "o loop acha a aspa: " + out);
        assertTrue(out.contains("indexOf=6"), "o indexOf de varios caracteres acha o campo (posicao 6): " + out);
        assertTrue(out.contains("classe=}"), "charAt de uma string de um caractere: " + out);
        printlnMask(out);
    }

    private static void printlnMask(String out) {
        System.out.println(out);
    }
}
