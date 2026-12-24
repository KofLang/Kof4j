package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1233 — for (var x in List&lt;Double&gt;) + a helper that reassigns a
 * Double inside an if — the JVM backend allocated the loop variable as a
 * single slot, so the next local of the body landed on the double's second
 * slot (`top` in the frame -> VerifyError: Bad local variable type at dload).
 *
 * <p>Root cause: the for-in lowering did `int varIdx = localIdx++;` without the
 * 2-slot width of a category-2 (Double/Long) loop variable. The normal
 * `var` declaration already advances by `TypeMetrics.isDoubleWidth`; the for-in
 * now does the same.
 *
 * <p>RED-first: pre-fix the program fails to load on the JVM (VerifyError);
 * post-fix it runs and prints the expected value.
 */
class ForInDoubleSlotE2ETest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SOURCE = """
            Double evalScale(Double sc) {
                var c = sc * 2.0
                if (sc > 0.0) {
                    c = c + 1.0
                }
                return c
            }

            main() {
                var scales = listOf(0.0, 0.25, 0.5, 0.75, 1.0)
                var best = 0.0
                var bestDev = -1.0
                for (var sc in scales) {
                    var dev = evalScale(sc)
                    if (dev > bestDev) {
                        bestDev = dev
                        best = sc
                    }
                }
                println("BEST " + String.valueOf(best) + " DEV " + String.valueOf(bestDev))
            }
            """;

    @Test
    void forInOverListDoubleRunsOnJvm() throws Exception {
        Path file = tmp.resolve("ForInDoubleSlot/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        Path out = tmp.resolve("out-forin-double");
        CompilationResult r = driver.compile(file, out, Target.JVM);
        assertTrue(r.success(), () -> "JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
                "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertEquals(0, p.waitFor(), () -> "JVM run failed (VerifyError?): " + o);
        assertEquals("BEST 1.0 DEV 3.0", o);
    }

    @Test
    void forInOverListDoubleRunsOnScript() throws Exception {
        Path file = tmp.resolve("ForInDoubleSlotScript/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        KofInterpreter.Result i = driver.interpret(java.util.List.of(file),
                file.getParent(), new String[0]);
        assertEquals(0, i.exitCode(), () -> "script: " + i.stdout() + " " + i.stderr());
        assertEquals("BEST 1.0 DEV 3.0", i.stdout().trim());
    }
}
