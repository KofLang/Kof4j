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
 * Issue #1237: native {@code String.charAt(i)} walked UTF-8 from the start on
 * every call, so a full scan was O(n²) (~100x slower than JVM on 20k chars;
 * kof-mind's 271k book took 31 s). The string header has a reserved 4-byte
 * field at offset 20 (zeroed by {@code kof_alloc}); charAt now caches an ASCII
 * flag there (0 = unknown, 1 = ASCII, 2 = non-ASCII): an ASCII string (and most
 * text is ASCII) answers charAt(i) in O(1) after one scan, and the flag is
 * written 0→1/2 only (idempotent, benign race). Non-ASCII strings keep the
 * UTF-16 code-unit walk (correct astral/UTF-8 parity with JVM).
 */
class NativeCharAtFastE2ETest implements NativeToolchainAssumptions {

    private final CompilerDriver driver = new CompilerDriver();

    private record Run(String output, int exitCode) {}

    private Run run(Path tmp, String name, Target target, String source) throws Exception {
        Path src = tmp.resolve(name + ".kf");
        Files.writeString(src, source);
        Path out = tmp.resolve(name + "-out");
        CompilationResult r = driver.compile(src, out, target);
        assertTrue(r.success(), name + " compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString())
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        boolean ended = p.waitFor(60, TimeUnit.SECONDS);
        if (!ended) p.destroyForcibly();
        assertTrue(ended, name + " must terminate; output so far:\n" + text);
        return new Run(text, p.exitValue());
    }

    private String runJvm(Path tmp, String name, String source) throws Exception {
        Path src = tmp.resolve(name + ".kf");
        Files.writeString(src, source);
        Path out = tmp.resolve(name + "-jvm");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), name + " JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), "JVM exit, output:\n" + text);
        return text.trim();
    }

    private static final String CODEPOINTS = """
            main() {
                var a = "a😀b"
                println("a0=" + (a.charAt(0) as Int) + " a1=" + (a.charAt(1) as Int)
                        + " a2=" + (a.charAt(2) as Int) + " len=" + a.length())
                var e = "héllo"
                println("e0=" + (e.charAt(0) as Int) + " e1=" + (e.charAt(1) as Int)
                        + " e2=" + (e.charAt(2) as Int) + " len=" + e.length())
                var s = "abcde"
                println("s=" + (s.charAt(0) as Int) + "," + (s.charAt(4) as Int))
            }
            """;

    @Test
    void asciiAndUnicodeCodepointsMatchJvmOnNativeX86(@TempDir Path tmp) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        String oracle = runJvm(tmp, "c1237j", CODEPOINTS);
        Run nativeRun = run(tmp, "c1237x", Target.NATIVE, CODEPOINTS);
        assertEquals(0, nativeRun.exitCode(), nativeRun.output());
        assertEquals(oracle, nativeRun.output().trim(), "native x86 must match the JVM oracle");
    }

    @Test
    void fullScanOfALargeAsciiStringIsFast(@TempDir Path tmp) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        String source = """
                main() {
                    var big = ""
                    var k = 0
                    while (k < 1000) {
                        big += "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789"
                        k = k + 1
                    }
                    var n = big.length()
                    var t0 = time.now()
                    var i = 0
                    var acc = 0
                    while (i < n) { acc = acc + big.charAt(i); i = i + 1 }
                    var dt = time.now() - t0
                    println("n=" + n + " acc=" + acc + " ms=" + dt)
                }
                """;
        // The old O(n²) walk took ~5 s here; the JVM oracle gives the expected value.
        String oracle = runJvm(tmp, "c1237sj", source);
        Run nativeRun = run(tmp, "c1237s", Target.NATIVE, source);
        assertEquals(0, nativeRun.exitCode(), nativeRun.output());
        String nativeLine = nativeRun.output().replaceAll("ms=\\d+", "ms=X").trim();
        String oracleLine = oracle.replaceAll("ms=\\d+", "ms=X").trim();
        assertEquals(oracleLine, nativeLine, "value must match the JVM oracle");
        long ms = Long.parseLong(nativeRun.output().replaceAll(".*ms=(\\d+).*", "$1").trim());
        assertTrue(ms < 2000, "a 100k ASCII full scan must be O(n) (was ~5 s O(n²)); took " + ms + " ms");
    }

    @Test
    void charAtMatchesJvmOnRiscv64AndAarch64UnderQemu(@TempDir Path tmp) throws Exception {
        String oracle = runJvm(tmp, "c1237cj", CODEPOINTS);
        for (String arch : new String[] {"riscv64", "aarch64"}) {
            assumeTrue(NativeRiscv64E2ETest.hasToolchain(arch), arch + " toolchain/qemu ausente");
            Target target = arch.equals("riscv64") ? Target.NATIVE_RISCV64 : Target.NATIVE_AARCH64;
            Path src = tmp.resolve("c1237" + arch + ".kf");
            Files.writeString(src, CODEPOINTS);
            Path out = tmp.resolve("c1237-" + arch);
            CompilationResult r = driver.compile(src, out, target);
            assertTrue(r.success(), arch + " compile: " + r.diagnostics().getDiagnostics());
            String outText = NativeRiscv64E2ETest.runQemu(arch, out.resolve("Default").resolve("Main")).trim();
            assertEquals(oracle, outText, arch + " charAt must match the JVM oracle");
        }
    }
}
