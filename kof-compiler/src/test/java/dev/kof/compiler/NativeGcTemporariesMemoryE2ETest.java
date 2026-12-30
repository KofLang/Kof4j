package dev.kof.compiler;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1256 / #1265 — the native x86-64 heap must stay FLAT when a loop only
 * allocates unreachable garbage: the old pacing triggered the next collection
 * only after the arena itself grew another 1 MiB, so the free list (full after
 * a collection) was consumed without the arena moving and then 1 MiB of bump
 * had to happen before the next collection — the arena grew ~1 MiB per
 * collection in a temporaries-only program. The pacing now counts BYTES
 * ALLOCATED since the last collection (reuse included).
 *
 * <p>Measured (8M iterations of the literal loop, /proc VmHWM): 30+ MB before
 * the fix, ~5.6 MB after. The test reads the child's VmHWM while it sleeps at
 * the end (Linux /proc; guarded by an assumption).
 */
class NativeGcTemporariesMemoryE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static boolean isLinux() {
        return System.getProperty("os.name", "").toLowerCase().contains("linux");
    }

    /** Reads VmHWM (kB) from /proc/<pid>/status. */
    private static long peakRssKb(long pid) throws IOException {
        for (String line : Files.readAllLines(Path.of("/proc/" + pid + "/status"))) {
            if (line.startsWith("VmHWM:")) {
                String[] parts = line.trim().split("\\s+");
                return Long.parseLong(parts[1]);
            }
        }
        throw new IOException("VmHWM not found in /proc/" + pid + "/status");
    }

    private void assertFlatMemory(Path tempDir, String name, String kof, long maxKb)
            throws IOException {
        Path dir = tempDir.resolve(name);
        Files.createDirectories(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, kof);
        Path outDir = dir.resolve("out");
        CompilationResult result = driver.compile(src, outDir, Target.NATIVE);
        assertTrue(result.success(), "compile: " + result.diagnostics().getDiagnostics());
        Path bin = outDir.resolve("Default/Main");
        Process p = new ProcessBuilder(bin.toString()).redirectErrorStream(true).start();
        try {
            BufferedReader rd = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
            // the program prints its result line(s), then the "done" marker, then sleeps
            String line = null;
            for (int i = 0; i < 8; i++) {
                line = rd.readLine();
                if ("done".equals(line)) break;
            }
            assertEquals("done", line, "marker line");
            long hwm = peakRssKb(p.pid());
            assertTrue(hwm < maxKb, name + ": VmHWM " + hwm + " kB must stay below "
                    + maxKb + " kB (the heap grows ~1 MiB per collection otherwise)");
        } finally {
            p.destroyForcibly();
        }
    }

    @Test
    void stringLiteralInLoopKeepsMemoryFlat(@TempDir Path tempDir) throws IOException {
        Assumptions.assumeTrue(isLinux(), "reads VmHWM from /proc (Linux only)");
        assertFlatMemory(tempDir, "literal-loop", """
                main() {
                    var l = listOf<String>()
                    l.add("x")
                    var i = 0
                    while (i < 8000000) {
                        l.set(0, " ")
                        i = i + 1
                    }
                    println("done")
                    time.sleep(3000)
                }
                """, 15000);
    }

    @Test
    void temporariesOnlyLoopKeepsMemoryFlat(@TempDir Path tempDir) throws IOException {
        Assumptions.assumeTrue(isLinux(), "reads VmHWM from /proc (Linux only)");
        assertFlatMemory(tempDir, "temp-loop", """
                main() {
                    var acc = 0
                    var i = 0
                    while (i < 4000000) {
                        var s = "t" + i
                        acc = acc + s.length()
                        i = i + 1
                    }
                    println(acc)
                    println("done")
                    time.sleep(3000)
                }
                """, 15000);
    }
}
