package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * §1210 — CLOSED 31/12: a call to an OVERLOADED static method (same arity,
 * Int/Int vs String/String) used to be emitted without the signature tag and
 * the native link failed (undefined `Classe_m`). Re-measured at 1.0.0-RC-1 the
 * native binary links and runs; this pins native output == JVM oracle.
 */
class NativeStaticOverloadE2ETest {

    private static final String PROGRAM = """
            class Duas {
                static Int soma(Int a, Int b) { return a + b }
                static String soma(String a, String b) { return a + b }
            }
            main() {
                println(Duas.soma(2, 3))
                println(Duas.soma("a", "b"))
            }
            """;

    @Test
    void staticOverloadsLinkAndMatchTheJvmOracleOnNative(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, PROGRAM);
        CompilerDriver driver = new CompilerDriver();

        CompilationResult r = driver.compile(src, dir.resolve("out"), Target.NATIVE);
        assertTrue(r.success(), () -> r.diagnostics().getDiagnostics().toString());
        Process p = new ProcessBuilder(dir.resolve("out/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "o programa termina");
        assertEquals("5\nab", out, "native static overload output");

        CompilationResult rj = driver.compile(src, dir.resolve("out-jvm"), Target.JVM);
        assertTrue(rj.success(), () -> rj.diagnostics().getDiagnostics().toString());
        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process pj = new ProcessBuilder(javaBin, "-cp", dir.resolve("out-jvm").toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String jvmOut = new String(pj.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(pj.waitFor(120, TimeUnit.SECONDS), "o or\u00e1culo JVM termina");
        assertEquals(jvmOut, out, "native == JVM oracle");
    }
}
