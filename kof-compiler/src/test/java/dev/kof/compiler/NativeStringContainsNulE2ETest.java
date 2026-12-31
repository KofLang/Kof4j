package dev.kof.compiler;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1269 — native `String.contains` with a needle ending in NUL (`\^@`):
 * the outer loop went to the last byte of the haystack instead of
 * `hayLen - needleLen`, so the comparison read the runtime's NUL terminator
 * AFTER the text and answered true for text that is not there
 * (`"ab".contains("b\0")` → true; JVM false, indexOf -1).
 *
 * Golden = the JVM oracle of the same source (the same rope of cases also
 * pins the boundaries: needle == haystack, needle > haystack, empty needle,
 * haystack empty, and the terminating-NUL face). Cross (riscv64/aarch64) is
 * included with the honest toolchain assumption.
 */
class NativeStringContainsNulE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String PROGRAM = """
            main() {
                println("" + "ab".contains("b\\0"))
                println("" + "ab".indexOf("b\\0"))
                println("" + "ab".contains("b"))
                println("" + "ab".contains("ab"))
                println("" + "ab".contains("abc"))
                println("" + "ab".contains(""))
                println("" + "".contains(""))
                println("" + "".contains("a"))
                println("" + "banana".contains("an"))
                println("" + "banana".contains("na"))
                println("" + "banana".contains("anana"))
                println("" + "banana".contains("bananax"))
                println("" + "abc".contains("c\\0"))
                println("" + "abc".contains("abc\\0"))
            }
            """;

    private static String runJvm(Path tmp, String source) throws Exception {
        Path src = tmp.resolve("jvm").resolve("Main.kf");
        Files.createDirectories(src.getParent());
        Files.writeString(src, source);
        CompilerDriver d = new CompilerDriver();
        Path out = tmp.resolve("jvm").resolve("out");
        CompilationResult r = d.compile(src, out, Target.JVM);
        assertTrue(r.success(), "JVM compile: " + r.diagnostics().getDiagnostics());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process p = new ProcessBuilder(java, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String outText = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertEquals(0, p.waitFor(), "JVM exit: " + outText);
        return outText;
    }

    private String runNative(Path tmp, String source, Target target) throws IOException {
        Path dir = tmp.resolve("nat-" + target.name());
        Files.createDirectories(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, source);
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, target);
        assertTrue(r.success(), "compile " + target + ": " + r.diagnostics().getDiagnostics());
        Path bin = out.resolve("Default/Main");
        assertTrue(Files.exists(bin), "binary should exist");
        ProcessBuilder pb = new ProcessBuilder(bin.toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        int ec;
        try {
            ec = p.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted", e);
        }
        assertEquals(0, ec, "exit code " + target + ", output: " + text);
        return text;
    }

    private static boolean has(String... cmds) {
        for (String c : cmds) {
            try {
                Process p = new ProcessBuilder("sh", "-c", "command -v " + c)
                        .redirectErrorStream(true).start();
                if (p.waitFor() != 0) return false;
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    private String runCross(Path tmp, String source, String qemu, String archFlag) throws IOException {
        Path dir = tmp.resolve("cross-" + archFlag);
        Files.createDirectories(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, source);
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.valueOf(archFlag));
        assertTrue(r.success(), "compile " + archFlag + ": " + r.diagnostics().getDiagnostics());
        Path bin = out.resolve("Default/Main");
        ProcessBuilder pb = NativeRiscv64E2ETest.qemu(qemu.substring(5), bin);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        int ec;
        try {
            ec = p.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted", e);
        }
        assertEquals(0, ec, "exit code " + archFlag + ", output: " + text);
        return text;
    }

    @Test
    void containsWithNulNeedleMatchesJvmOracleOnX86(@TempDir Path tmp) throws Exception {
        String oracle = runJvm(tmp, PROGRAM);
        // the JVM oracle itself: the terminating-NUL needle does not match
        assertEquals("false\n-1\ntrue\ntrue\nfalse\ntrue\ntrue\nfalse\n"
                + "true\ntrue\ntrue\nfalse\nfalse\nfalse", oracle,
                "JVM oracle expected values");
        assertEquals(oracle, runNative(tmp, PROGRAM, Target.NATIVE));
    }

    @Test
    void containsWithNulNeedleMatchesJvmOracleOnRiscv64(@TempDir Path tmp) throws Exception {
        Assumptions.assumeTrue(
                has("riscv64-linux-gnu-as", "riscv64-linux-gnu-ld", "qemu-riscv64"),
                "cross toolchain riscv64 + qemu ausente — pulando (NATIVE002)");
        assertEquals(runJvm(tmp, PROGRAM),
                runCross(tmp, PROGRAM, "qemu-riscv64", "NATIVE_RISCV64"));
    }

    @Test
    void containsWithNulNeedleMatchesJvmOracleOnAarch64(@TempDir Path tmp) throws Exception {
        Assumptions.assumeTrue(
                has("aarch64-linux-gnu-as", "aarch64-linux-gnu-ld", "qemu-aarch64"),
                "cross toolchain aarch64 + qemu ausente — pulando (NATIVE002)");
        assertEquals(runJvm(tmp, PROGRAM),
                runCross(tmp, PROGRAM, "qemu-aarch64", "NATIVE_AARCH64"));
    }
}
