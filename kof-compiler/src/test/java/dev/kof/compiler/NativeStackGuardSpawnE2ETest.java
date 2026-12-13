package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Issue #1219 (known-bugs §1300): the §1292 stack guard on native x86-64
 * compared every function's rsp against ONE floor derived from the MAIN
 * stack. A spawn worker's stack (pthread_create, mmap) lies far below it, so
 * the guard fired on the first Kof function of every worker, and the
 * handler's exit(60) ended only that thread: await read 0 and the process
 * exited 0. The guard is now a window (floor - 4MB, floor] and the handler
 * ends the whole process with exit_group.
 *
 * The child gets an 8 KiB padding variable in its environment, which keeps
 * the initial rsp away from the top of the stack mapping: the separate #1220
 * (_start runs the GC before recording the stack bottom) stays out of these
 * measurements.
 */
class NativeStackGuardSpawnE2ETest {

    @TempDir
    Path tmp;

    private record Run(int exitCode, String output) {}

    private static boolean linuxX86() {
        String os = System.getProperty("os.name", "").toLowerCase();
        String arch = System.getProperty("os.arch", "");
        return os.contains("linux") && (arch.equals("amd64") || arch.equals("x86_64"));
    }

    private Run compileAndRun(String name, String kof) throws Exception {
        Path src = tmp.resolve(name);
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), kof);
        Path out = tmp.resolve(name + "-out");
        CompilationResult r = new CompilerDriver().compileSources(List.of(src.resolve("Main.kf")), out,
                Target.NATIVE, src.toAbsolutePath().normalize());
        assertTrue(r.success(), name + " must compile: " + r.diagnostics().getDiagnostics());
        Path log = tmp.resolve(name + ".log");
        ProcessBuilder pb = new ProcessBuilder(out.resolve("Default/Main").toString());
        pb.environment().put("KOF_REPRO_PAD", "x".repeat(8192));
        pb.redirectErrorStream(true);
        pb.redirectOutput(log.toFile());
        Process p = pb.start();
        boolean done = p.waitFor(30, TimeUnit.SECONDS);
        if (!done) {
            p.destroyForcibly();
            p.waitFor(10, TimeUnit.SECONDS);
        }
        String output = Files.readString(log, StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        assertTrue(done, name + " must finish within 30s; output so far: " + output);
        return new Run(p.exitValue(), output);
    }

    private void assertPrintsFive(String name, String kof) throws Exception {
        assumeTrue(linuxX86(), "native x86-64 Linux only");
        Run run = compileAndRun(name, kof);
        assertFalse(run.output().contains("STACK001"), "no stack overflow happens here; got: " + run.output());
        assertEquals(0, run.exitCode(), "exit code; output: " + run.output());
        assertEquals("5", run.output());
    }

    @Test
    void spawnBlockReturnsItsValue() throws Exception {
        assertPrintsFive("block", """
                main() {
                    val r = spawn { return 2 + 3 }
                    println(await r)
                }
                """);
    }

    @Test
    void spawnNamedFunctionReturnsItsValue() throws Exception {
        assertPrintsFive("named", """
                Int five() {
                    return 5
                }
                main() {
                    val r = spawn five()
                    println(await r)
                }
                """);
    }

    @Test
    void deepFiniteRecursionInsideAWorkerIsNotAnOverflow() throws Exception {
        assumeTrue(linuxX86(), "native x86-64 Linux only");
        Run run = compileAndRun("deep", """
                Int depth(Int n) {
                    if (n == 0) {
                        return 0
                    }
                    return 1 + depth(n - 1)
                }
                main() {
                    val r = spawn depth(5000)
                    println(await r)
                }
                """);
        assertFalse(run.output().contains("STACK001"), "a 5000-deep recursion fits a worker stack; got: "
                + run.output());
        assertEquals(0, run.exitCode(), "exit code; output: " + run.output());
        assertEquals("5000", run.output());
    }

    @Test
    void mainOverflowEndsTheProcessEvenWithAWorkerAlive() throws Exception {
        assumeTrue(linuxX86(), "native x86-64 Linux only");
        Run run = compileAndRun("mainOverflow", """
                Int r(Int n) {
                    return r(n + 1)
                }
                main() {
                    val c = channel<Int>()
                    spawn {
                        var v = c.receive()
                        println(v)
                    }
                    println("v=" + r(0))
                }
                """);
        assertTrue(run.output().contains("STACK001"), "the main overflow is still named; got: " + run.output());
        assertEquals(1, run.exitCode(), "STACK001 ends the whole process with 1, even with a blocked worker; got: "
                + run.output());
    }
}
