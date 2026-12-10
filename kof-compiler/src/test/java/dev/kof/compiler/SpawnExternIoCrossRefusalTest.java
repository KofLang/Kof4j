package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * known-bugs §1288 (issue #1172, o conserto (c)): um extern chamado de um
 * WORKER do `spawn` nos alvos cruz (riscv64/aarch64) é RECUSADO em
 * compile-time com CONC0xx — o caminho de IO do glibc rodando
 * concorrentemente em dois workers de clone cru com TCBs feitos à mão é o
 * corruptor de heap MEDIDO (§1282-§1286). O MESMO programa compila no
 * NATIVE x86-64 (o spawn/extern lá é thread-safe — a corrupção é
 * cross-only). O RED do conserto: o programa compila hoje no cruz e
 * pendura/corrompe no runtime.
 */
class SpawnExternIoCrossRefusalTest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String KOF = """
            extern "%s" barrier_mark(Int n): Int

            main() {
                var h = spawn {
                    barrier_mark(1)
                }
                var r = await h
                println(r)
            }
            """;

    private Path writeSource(String dir, String so) throws Exception {
        Path src = tmp.resolve(dir);
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), KOF.formatted(so));
        return src;
    }

    @Test
    void externInSpawnWorkerIsRefusedOnRiscv64() throws Exception {
        Path src = writeSource("src-rv", "/tmp/d1172/stub/host-rv.so");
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
        Path src = writeSource("src-ar", "/tmp/d1172/stub/host-ar.so");
        Path out = tmp.resolve("out-ar");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE_AARCH64,
                src.toAbsolutePath().normalize());
        assertFalse(r.success(),
                "the extern-in-spawn-worker call must be refused on aarch64 (CONC0xx)");
        assertTrue(r.diagnostics().getDiagnostics().toString().contains("CONC0xx"));
    }

    @Test
    void sameProgramStillCompilesOnNativeX86() throws Exception {
        Path src = writeSource("src-x86", "/tmp/d1172/stub/host.so");
        Path out = tmp.resolve("out-x86");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE,
                src.toAbsolutePath().normalize());
        assertTrue(r.success(),
                "the x86-64 spawn/extern face is thread-safe — the restriction is"
                        + " cross-only; got: " + r.diagnostics().getDiagnostics());
    }

    @Test
    void externInMainIsStillAllowedOnCross() throws Exception {
        Path src = tmp.resolve("src-main");
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), """
                extern "/tmp/d1172/stub/host-rv.so" barrier_mark(Int n): Int

                main() {
                    println(barrier_mark(1))
                }
                """);
        Path out = tmp.resolve("out-main");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE_RISCV64,
                src.toAbsolutePath().normalize());
        assertTrue(r.success(),
                "an extern called from MAIN on the cross is the supported path; got: "
                        + r.diagnostics().getDiagnostics());
    }
}
