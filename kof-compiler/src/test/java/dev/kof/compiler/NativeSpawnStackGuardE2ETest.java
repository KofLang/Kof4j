package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Issue #1219: on native x86-64 every {@code spawn} worker triggered the stack
 * guard (STACK001) because the single global {@code kof_stack_limit}
 * (main bottom − 4MB) sits ABOVE the pthread worker stacks, so the first Kof
 * function of a worker jumped to the handler. The trampoline now records a
 * per-thread floor in TLS and the prologue prefers it; the handler exits with
 * {@code exit_group} (not {@code exit}) so a real overflow in a worker is not
 * a silently dead thread with {@code await == 0}.
 */
class NativeSpawnStackGuardE2ETest implements NativeToolchainAssumptions {

    private record Run(String output, int exitCode) {}

    private final CompilerDriver driver = new CompilerDriver();

    private Run runNative(Path tmp, String name, String source) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        Path src = tmp.resolve(name + ".kf");
        Files.writeString(src, source);
        Path out = tmp.resolve(name + "-out");
        CompilationResult r = driver.compile(src, out, Target.NATIVE);
        assertTrue(r.success(), name + " compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString())
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        boolean ended = p.waitFor(30, TimeUnit.SECONDS);
        if (!ended) p.destroyForcibly();
        assertTrue(ended, name + " must terminate; output so far:\n" + text);
        return new Run(text, p.exitValue());
    }

    @Test
    void spawnWorkerAwaitYieldsTheRealValue(@TempDir Path tmp) throws Exception {
        Run run = runNative(tmp, "s1219a", """
                main() {
                    val r = spawn { return 2 + 3 }
                    println(await r)
                }
                """);
        assertEquals(0, run.exitCode(), "no STACK001, rc=0; got:\n" + run.output());
        assertEquals("5", run.output().trim());
    }

    @Test
    void twoConcurrentWorkersBothReturnTheirValue(@TempDir Path tmp) throws Exception {
        Run run = runNative(tmp, "s1219b", """
                main() {
                    val a = spawn { return 7 }
                    val b = spawn { return 9 }
                    println("A=" + await a + " B=" + await b)
                }
                """);
        assertEquals(0, run.exitCode(), "no STACK001, rc=0; got:\n" + run.output());
        assertEquals("A=7 B=9", run.output().trim());
    }

    @Test
    void aRealOverflowInAWorkerExitsTheProcessWithStack001(@TempDir Path tmp) throws Exception {
        Run run = runNative(tmp, "s1219c", """
                Int r(Int n) { return r(n + 1) }

                main() {
                    val w = spawn { return r(0) }
                    println("await=" + await w)
                }
                """);
        assertTrue(run.output().contains("STACK001"),
                "a worker overflow must print STACK001; got:\n" + run.output());
        assertEquals(1, run.exitCode(),
                "a worker overflow must end the process (exit_group, rc=1), "
                        + "not a dead thread with await=0; got:\n" + run.output());
    }
}
