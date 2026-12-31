package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1261 — {@code time.collect()} on Native with a spawn task in flight must
 * honour the same gate as the automatic collector: once a spawn has been made
 * ({@code kof_spawn_count != 0}) the worker stacks are NOT roots (C-04,
 * docs/spec/memory-safety.md) — a manual collection would free data a running
 * task still uses. The repro (issue): the spawn task builds a 300-string list,
 * main calls {@code time.collect()} then builds 3000 strings; with the bug the
 * task's list became main's list (freed + reused blocks), rc=0 and no error.
 */
class NativeGcCollectWithSpawnE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String PROGRAM = """
            List<String> build() {
                var parts = listOf<String>()
                var i = 0
                while (i < 300) {
                    parts.add("trabalho-" + i)
                    i = i + 1
                }
                time.sleep(300)
                return parts
            }

            main() {
                var job = spawn build()
                time.sleep(100)
                time.collect()
                var other = listOf<String>()
                var i = 0
                while (i < 3000) {
                    other.add("principal-" + i)
                    i = i + 1
                }
                var parts = await job
                println(parts.size() + " itens")
                println(parts.get(0))
                println(parts.get(299))
            }
            """;

    private static final String EXPECTED = "300 itens\ntrabalho-0\ntrabalho-299";

    @Test
    void timeCollectWithSpawnInFlightDoesNotFreeLiveTaskData(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, PROGRAM);
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.NATIVE);
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        Path bin = out.resolve("Default/Main");
        Process p = new ProcessBuilder(bin.toString()).redirectErrorStream(true).start();
        boolean done = p.waitFor(30, TimeUnit.SECONDS);
        if (!done) p.destroyForcibly();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(done, "native process timed out");
        assertEquals(0, p.exitValue(), "exit, output: " + text);
        assertEquals(EXPECTED, text, "the spawn task's list must stay intact across time.collect()");
    }
}
