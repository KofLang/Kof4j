package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * known-bugs §1288 (issue #1172, the fix (c); hermetic per issue #1222): an
 * extern called from a spawn WORKER on the cross targets (riscv64/aarch64) is
 * REFUSED at compile time with CONC0xx — the glibc IO path running concurrently
 * in two raw-clone workers with hand-built TCBs is the measured heap corruptor
 * (§1282-§1286). The SAME program is allowed and runs on native x86-64, and an
 * extern called from MAIN is allowed and runs on the cross.
 *
 * <p>#1222: the positive controls bind the extern to the target sysroot libc
 * ({@code extern "libc.so.6" abs(Int x): Int}) — no fixture .so under /tmp — and
 * RUN the binary (natively for x86-64, through qemu for the cross), asserting
 * the output, not just the compilation.
 */
class SpawnExternIoCrossRefusalTest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String WORKER_ABS = """
            extern "libc.so.6" abs(Int x): Int

            main() {
                var h = spawn {
                    return abs(-5)
                }
                var r = await h
                println(r)
            }
            """;

    private static final String MAIN_ABS = """
            extern "libc.so.6" abs(Int x): Int

            main() {
                println(abs(-5))
            }
            """;

    private Path writeSource(String dir, String name, String kof) throws Exception {
        Path src = tmp.resolve(dir);
        Files.createDirectories(src);
        Files.writeString(src.resolve(name), kof);
        return src;
    }

    @Test
    void externInSpawnWorkerIsRefusedOnRiscv64() throws Exception {
        Path src = writeSource("src-rv", "Main.kf", WORKER_ABS);
        Path out = tmp.resolve("out-rv");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE_RISCV64,
                src.toAbsolutePath().normalize());
        assertFalse(r.success(),
                "the extern-in-spawn-worker call must be refused on riscv64 (CONC0xx)");
        String diags = r.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("CONC0xx"), "the diagnostic must be CONC0xx: " + diags);
        assertTrue(diags.contains("spawn worker"),
                "the message must name the spawn-worker restriction: " + diags);
    }

    @Test
    void externInSpawnWorkerIsRefusedOnAarch64() throws Exception {
        Path src = writeSource("src-ar", "Main.kf", WORKER_ABS);
        Path out = tmp.resolve("out-ar");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE_AARCH64,
                src.toAbsolutePath().normalize());
        assertFalse(r.success(),
                "the extern-in-spawn-worker call must be refused on aarch64 (CONC0xx)");
        assertTrue(r.diagnostics().getDiagnostics().toString().contains("CONC0xx"));
    }

    @Test
    void spawnWorkerExternCompilesAndRunsOnNativeX86() throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        Path src = writeSource("src-x86", "Main.kf", WORKER_ABS);
        Path out = tmp.resolve("out-x86");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE,
                src.toAbsolutePath().normalize());
        assertTrue(r.success(),
                "the x86-64 spawn/extern face is thread-safe — the restriction is"
                        + " cross-only; got: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString())
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        boolean ended = p.waitFor(30, TimeUnit.SECONDS);
        if (!ended) p.destroyForcibly();
        assertTrue(ended, "the x86-64 binary must terminate:\n" + text);
        assertEquals(0, p.exitValue(), "x86-64 exit, output:\n" + text);
        assertEquals("5", text.trim(), "abs(-5) in a spawn worker on x86-64");
    }

    @Test
    void externInMainIsStillAllowedAndRunsOnCross() throws Exception {
        for (String arch : new String[] {"riscv64", "aarch64"}) {
            assumeTrue(NativeRiscv64E2ETest.hasToolchain(arch), arch + " toolchain/qemu ausente");
            Target target = arch.equals("riscv64") ? Target.NATIVE_RISCV64 : Target.NATIVE_AARCH64;
            Path src = writeSource("src-main-" + arch, "Main.kf", MAIN_ABS);
            Path out = tmp.resolve("out-main-" + arch);
            CompilationResult r = driver.compileSources(
                    java.util.List.of(src.resolve("Main.kf")), out, target,
                    src.toAbsolutePath().normalize());
            assertTrue(r.success(),
                    "an extern called from MAIN on the cross is the supported path; got: "
                            + r.diagnostics().getDiagnostics());
            String text = NativeRiscv64E2ETest.runQemu(arch, out.resolve("Default").resolve("Main"));
            assertEquals("5", text.trim(), arch + " main extern abs(-5)");
        }
    }
}
