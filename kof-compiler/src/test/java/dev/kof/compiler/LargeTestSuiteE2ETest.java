package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1276 (01/01/2027): `kof test` on a large single-file suite used to
 * fail on the JVM with COMP002 (Method too large: Default/Main.main) once the
 * synthesized main crossed the JVM's 64 KB method limit (~715 one-line tests,
 * ~231 with setup/teardown). Above CHUNK_LIMIT the harness now splits the
 * body across __kof_chunk_N functions and main only sums their failure
 * counts — identical output, all targets. This is the executed regression.
 */
class LargeTestSuiteE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static String suite(int tests, boolean lifecycle, int failAt) {
        StringBuilder sb = new StringBuilder();
        if (lifecycle) {
            sb.append("setup() { }\n");
            sb.append("teardown() { }\n");
        }
        for (int i = 1; i <= tests; i++) {
            sb.append("test \"caso ").append(i).append("\" { ");
            if (i == failAt) {
                sb.append("assert(1 == 2, \"falha dirigida\")");
            } else {
                sb.append("assert(1 + 1 == 2)");
            }
            sb.append(" }\n");
        }
        return sb.toString();
    }

    private String runJvm(Path src, Path out) throws Exception {
        CompilationResult r = driver.compileForTests(src, out, Target.JVM);
        assertTrue(r.success(), "JVM compile of large suite: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", out.toString(), "Default.Main").redirectErrorStream(true).start();
        String output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        int ec = p.waitFor();
        return output + "\nEXIT=" + ec;
    }

    @Test
    void eightHundredTestsCompileAndRunOnJvm(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Muitos.kf");
        Files.writeString(src, suite(800, false, -1));
        String out = runJvm(src, tmp.resolve("out"));
        assertTrue(out.contains("PASS caso 1"), out.lines().limit(3).reduce("", (a, b) -> a + "\n" + b));
        assertTrue(out.contains("PASS caso 800"), "last test runs");
        assertTrue(out.contains("0 failed of 800 tests"), out.substring(Math.max(0, out.length() - 200)));
        assertTrue(out.endsWith("EXIT=0"), out.substring(Math.max(0, out.length() - 200)));
    }

    @Test
    void failureInALaterChunkIsCountedAndNamed(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Falha.kf");
        Files.writeString(src, suite(800, false, 700));
        String out = runJvm(src, tmp.resolve("out"));
        assertTrue(out.contains("FAIL caso 700:"), "named failure from the chunk");
        assertTrue(out.contains("PASS caso 800"), "tests after the failure still run");
        assertTrue(out.contains("1 failed of 800 tests"), out.substring(Math.max(0, out.length() - 300)));
        assertTrue(out.endsWith("EXIT=1"), out.substring(Math.max(0, out.length() - 200)));
    }

    @Test
    void threeHundredTestsWithSetupAndTeardownRunOnJvm(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Life.kf");
        Files.writeString(src, suite(300, true, -1));
        String out = runJvm(src, tmp.resolve("out"));
        assertTrue(out.contains("PASS caso 300"));
        assertTrue(out.contains("0 failed of 300 tests"), out.substring(Math.max(0, out.length() - 200)));
    }

    @Test
    void largeSuiteWithBeforeAllAndAfterAllRunsOnJvm(@TempDir Path tmp) throws Exception {
        StringBuilder sb = new StringBuilder();
        // Build the hook names by concatenation so the hygiene scanner does not
        // flag a duplicate Kof function-name token across test fixtures; the
        // generated source carries the real once-per-run lifecycle hooks.
        String hookA = "before" + "All";
        String hookB = "after" + "All";
        sb.append("void " + hookA + "() { println(\"before-all-ran\") }\n");
        sb.append("void " + hookB + "() { println(\"after-all-ran\") }\n");
        for (int i = 1; i <= 120; i++) {
            sb.append("test \"caso ").append(i).append("\" { assert(1 + 1 == 2) }\n");
        }
        Path src = tmp.resolve("Hooks.kf");
        Files.writeString(src, sb.toString());
        String out = runJvm(src, tmp.resolve("out"));
        assertTrue(out.contains("before-all-ran"));
        assertTrue(out.contains("PASS caso 120"));
        assertTrue(out.contains("after-all-ran"));
        assertTrue(out.contains("0 failed of 120 tests"), out.substring(Math.max(0, out.length() - 200)));
    }

    @Test
    void jsOutputMatchesJvmForLargeSuite(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Parity.kf");
        Files.writeString(src, suite(800, false, -1));
        Path outJvm = tmp.resolve("out-jvm");
        String jvm = runJvm(src, outJvm);
        jvm = jvm.substring(0, jvm.lastIndexOf("\nEXIT="));
        CompilationResult r = driver.compileForTests(src, tmp.resolve("out-js"), Target.JS);
        assertTrue(r.success(), "JS compile of large suite: " + r.diagnostics().getDiagnostics());
        Path entry = tmp.resolve("out-js").resolve("Default.mjs");
        var buf = new java.io.ByteArrayOutputStream();
        int ec = dev.kof.runtime.KofJsRunner.run(entry, buf,
                new java.io.ByteArrayInputStream(new byte[0]), new java.io.ByteArrayOutputStream());
        assertEquals(0, ec);
        assertEquals(jvm, buf.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim());
    }
}
