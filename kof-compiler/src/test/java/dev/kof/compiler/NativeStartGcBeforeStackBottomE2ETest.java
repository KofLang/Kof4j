package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Issue #1220 — the Native x86-64 _start read argv (allocating -> possible GC
 * collection) BEFORE recording kof_main_stack_bottom, so kof_gc_mark scanned
 * rsp..rsp+4096 with bottom==0 and SIGSEGVed when the stack top was < 4 KiB
 * away (deterministic under `setarch x86_64 -R` with an empty environment).
 * Fix: record the bottom before the argv read (non-freestanding), after the
 * stack swap for freestanding.
 */
class NativeStartGcBeforeStackBottomE2ETest {

    @Test
    void trivialProgramSurvivesEmptyEnvNoAslr(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld"), "native toolchain absent");
        assumeTrue(Files.isExecutable(Path.of("/usr/bin/setarch")), "setarch absent");
        Files.writeString(dir.resolve("Main.kf"), "main() {\n    println(5)\n}\n", StandardCharsets.UTF_8);
        var driver = new CompilerDriver();
        var nat = driver.compile(dir.resolve("Main.kf"), dir.resolve("n"), Target.NATIVE);
        assertTrue(nat.success(), "native compile: " + nat.diagnostics().getDiagnostics());
        for (int i = 0; i < 3; i++) {
            ProcessBuilder pb = new ProcessBuilder(List.of("/usr/bin/setarch", "x86_64", "-R",
                    dir.resolve("n/Default/Main").toString()));
            pb.environment().clear();
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            assertTrue(p.waitFor(60, TimeUnit.SECONDS), "process finishes");
            assertEquals(0, p.exitValue(), "clean exit (no SIGSEGV before main): " + out);
            assertEquals("5", out);
        }
    }
}
