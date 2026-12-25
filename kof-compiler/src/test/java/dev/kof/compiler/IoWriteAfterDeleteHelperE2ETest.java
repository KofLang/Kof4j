package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1226: a helper that recreates the directory and deletes a data file
 * ({@code Directory(...).createDirectories(); File(...).delete()}) — the write
 * or append that follows must persist on disk, readable by an equivalent path
 * and present after the program exits. Measured on the current tip: it does
 * (JVM and native x86-64); the reported shape no longer reproduces. This test
 * pins the contract on both targets.
 */
class IoWriteAfterDeleteHelperE2ETest {

    private static final String SOURCE = """
            record MemY(String path)

            MemY mkY(String d) {
                Directory("/tmp/io1226-helper/" + d).createDirectories()
                File("/tmp/io1226-helper/" + d + "/memory.jsonl").delete()
                return MemY("/tmp/io1226-helper/" + d)
            }

            main() {
                var s = mkY("r1")
                var p = "/tmp/io1226-helper/r1/memory.jsonl"
                var q = "/tmp/io1226-helper/r1/./memory.jsonl"
                println("w1=" + File(p).appendText("linha\\n"))
                println("E=" + File(p).exists() + "|" + File(q).exists())
                println("R=" + File(p).readText() + "|" + File(q).readText())
                println("w2=" + File(q).writeText("outra\\n"))
                println("R2=" + File(p).readText())
            }
            """;

    private final CompilerDriver driver = new CompilerDriver();

    private String run(Path tmp, Target target) throws Exception {
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, SOURCE);
        Path out = tmp.resolve("out-" + target);
        CompilationResult r = driver.compile(src, out, target);
        assertTrue(r.success(), target + " compile: " + r.diagnostics().getDiagnostics());
        ProcessBuilder pb = target == Target.JVM
                ? new ProcessBuilder("java", "-cp", out.toString(), "Default.Main")
                : new ProcessBuilder(out.resolve("Default/Main").toString());
        pb.redirectErrorStream(true);
        Process proc = pb.start();
        String text = new String(proc.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, proc.waitFor(), target + " exit, output:\n" + text);
        return text.trim();
    }

    private void assertContract(Path tmp, Target target) throws Exception {
        Path dir = Path.of("/tmp/io1226-helper");
        if (Files.isDirectory(dir)) {
            try (var w = Files.walk(dir)) {
                w.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
        String output = run(tmp, target);
        assertTrue(output.contains("E=true|true"), target + " exists via both paths:\n" + output);
        assertTrue(output.contains("R=linha\n|linha"), target + " append persisted:\n" + output);
        assertTrue(output.contains("R2=outra"), target + " write persisted:\n" + output);
        Path disk = dir.resolve("r1/memory.jsonl");
        assertTrue(Files.exists(disk), target + " file must be on disk: " + disk);
        assertEquals("outra\n", Files.readString(disk), target + " on-disk contents");
    }

    @Test
    void writeAfterDeleteHelperPersistsOnJvm(@TempDir Path tmp) throws Exception {
        assertContract(tmp, Target.JVM);
    }

    @Test
    void writeAfterDeleteHelperPersistsOnNativeX86(@TempDir Path tmp) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(
                NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        assertContract(tmp, Target.NATIVE);
    }
}
