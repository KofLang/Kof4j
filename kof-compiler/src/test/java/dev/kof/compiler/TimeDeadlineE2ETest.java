package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1239 item 4 — cooperative deadline/cancellation tokens in the JVM
 * runtime: {@code time.deadline(ms)} → token; {@code time.deadlineExpired(t)}
 * polls it (false before, true at/after the deadline, true for an unknown or
 * cancelled token); {@code time.deadlineRemaining(t)}; {@code time.cancelDeadline(t)}.
 * A synchronous Kof tool loop polls and yields on its own — no thread interrupt.
 */
class TimeDeadlineE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private String runJvm(Path dir, String name, String source) throws Exception {
        Path src = dir.resolve(name + ".kf");
        Files.writeString(src, source);
        Path out = dir.resolve(name + "-out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), name + " JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        assertEquals(0, p.waitFor(), name + " JVM run: " + o);
        return o;
    }

    @Test
    void deadlineExpiresAndCancelsOnJvm(@TempDir Path dir) throws Exception {
        String out = runJvm(dir, "dl", """
                main() {
                    var d = time.deadline(60)
                    println("before=" + time.deadlineExpired(d))
                    var r = time.deadlineRemaining(d)
                    println("positive=" + (r > 0))
                    time.sleep(100)
                    println("after=" + time.deadlineExpired(d))
                    println("remaining0=" + (time.deadlineRemaining(d) == 0L))

                    var c = time.deadline(60000)
                    println("cancel=" + time.cancelDeadline(c))
                    println("cancelledExpired=" + time.deadlineExpired(c))
                    println("cancelAgain=" + time.cancelDeadline(c))
                    println("unknownExpired=" + time.deadlineExpired("nope"))
                    println("unknownRemaining=" + time.deadlineRemaining("nope"))
                }
                """);
        assertTrue(out.contains("before=false"), out);
        assertTrue(out.contains("positive=true"), out);
        assertTrue(out.contains("after=true"), out);
        assertTrue(out.contains("remaining0=true"), out);
        assertTrue(out.contains("cancel=true"), out);
        assertTrue(out.contains("cancelledExpired=true"), out);
        assertTrue(out.contains("cancelAgain=false"), out);
        assertTrue(out.contains("unknownExpired=true"), out);
        assertTrue(out.contains("unknownRemaining=0"), out);
    }

    @Test
    void aToolLoopCanPollTheDeadlineCooperatively(@TempDir Path dir) throws Exception {
        String out = runJvm(dir, "poll", """
                Int work(String d) {
                    var iterations = 0
                    while (iterations < 1000000) {
                        if (time.deadlineExpired(d)) {
                            return iterations
                        }
                        iterations = iterations + 1
                    }
                    return -1
                }

                main() {
                    var d = time.deadline(30)
                    var spent = work(d)
                    println("stopped=" + (spent >= 0 && spent < 1000000))
                    println("expired=" + time.deadlineExpired(d))
                }
                """);
        assertTrue(out.contains("stopped=true"), "the loop stops on the deadline: " + out);
        assertTrue(out.contains("expired=true"), out);
    }

    @Test
    void theDeadlineFaceIsRefusedHonestlyOnNativeAndJs(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Refuse.kf");
        Files.writeString(src, """
                main() {
                    var d = time.deadline(10)
                    println(time.deadlineExpired(d))
                }
                """);
        CompilationResult nativeRun = driver.compile(src, dir.resolve("native-out"), Target.NATIVE);
        assertFalse(nativeRun.success(), "native must refuse time.deadline");
        assertTrue(nativeRun.diagnostics().getDiagnostics().toString().contains("TIME006"),
                "named TIME006: " + nativeRun.diagnostics().getDiagnostics());
        CompilationResult jsRun = driver.compile(src, dir.resolve("js-out"), Target.JS);
        assertFalse(jsRun.success(), "JS must refuse time.deadline");
        assertTrue(jsRun.diagnostics().getDiagnostics().toString().contains("TIME006"),
                "named TIME006: " + jsRun.diagnostics().getDiagnostics());
    }
}
