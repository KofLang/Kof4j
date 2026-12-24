package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Issue #1230 — {@code readLine()} on Native x86-64 returned null even with
 * stdin: kof_read_line called kof_plat_read with the buf/len arguments swapped
 * (read(0, 1, &buf) -> EFAULT), and it kept the allocated string in %rcx across
 * kof_memcpy (which clobbers %rcx). Fix: the C arg order (fd, buf, len) and
 * the pointer in callee-saved %r13.
 */
class NativeReadLineE2ETest {

    private static final String PROBE = """
            main() {
                var a = readLine()
                var b = readLine()
                println("a=" + String.valueOf(a))
                println("b=" + String.valueOf(b))
            }
            """;

    private static String run(byte[] stdin, String[] cmd) throws Exception {
        var p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        try (var os = p.getOutputStream()) { os.write(stdin); }
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "process finishes");
        assertEquals(0, p.exitValue(), "clean exit: " + out);
        return out;
    }

    @Test
    void readLineMatchesTheJvmOracle(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld"), "native toolchain absent");
        Files.writeString(dir.resolve("Main.kf"), PROBE, StandardCharsets.UTF_8);
        var driver = new CompilerDriver();
        var nat = driver.compile(dir.resolve("Main.kf"), dir.resolve("n"), Target.NATIVE);
        assertTrue(nat.success(), "native compile: " + nat.diagnostics().getDiagnostics());
        var jvm = driver.compile(dir.resolve("Main.kf"), dir.resolve("j"), Target.JVM);
        assertTrue(jvm.success(), "jvm compile: " + jvm.diagnostics().getDiagnostics());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        byte[] input = "one\ntwo\n".getBytes(StandardCharsets.UTF_8);
        String oracle = run(input, new String[]{java, "-cp", dir.resolve("j").toString(), "Default.Main"});
        String nativeOut = run(input, new String[]{dir.resolve("n/Default/Main").toString()});
        assertEquals(oracle, nativeOut, "native readLine matches the JVM oracle");
        assertEquals("a=one\nb=two", nativeOut);
    }
}
