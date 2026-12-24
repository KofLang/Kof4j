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
 * Issue #1231 — {@code main(args: List<String>)} on Native x86-64: the args
 * slot was overwritten with an empty {@code kof_list_new}, so {@code args.size}
 * was 0 even with command-line arguments (the JVM delivers them). The
 * NativeMainArgs entry also built an ARRAY layout (elements inline at +24)
 * while {@code kof_list_get} expects a LIST layout (pointer at +24).
 *
 * <p>Fix: the entry builds a List layout when the declared main takes
 * {@code List<String>}, and the lowerer no longer overwrites the args slot.
 * RED-first: pre-fix the native binary printed n=0 / segfaulted on args[0].
 */
class NativeMainArgsListE2ETest {

    private static final String PROBE = """
            main(args: List<String>) {
                println("n=" + String.valueOf(args.size))
                var i = 0
                while (i < args.size) {
                    println("a" + i + "=" + args.get(i))
                    i = i + 1
                }
            }
            """;

    private static String run(String[] command) throws Exception {
        var p = new ProcessBuilder(command).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes()).strip();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "process finishes");
        assertEquals(0, p.exitValue(), "clean exit: " + out);
        return out;
    }

    @Test
    void listArgsMatchTheJvmOracle(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld"), "native toolchain absent");
        Files.writeString(dir.resolve("Main.kf"), PROBE, StandardCharsets.UTF_8);
        var driver = new CompilerDriver();
        var nat = driver.compile(dir.resolve("Main.kf"), dir.resolve("n"), Target.NATIVE);
        assertTrue(nat.success(), "native compile: " + nat.diagnostics().getDiagnostics());
        var jvm = driver.compile(dir.resolve("Main.kf"), dir.resolve("j"), Target.JVM);
        assertTrue(jvm.success(), "jvm compile: " + jvm.diagnostics().getDiagnostics());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String oracle = run(new String[]{java, "-cp", dir.resolve("j").toString(),
                "Default.Main", "alpha", "beta"});
        String nativeOut = run(new String[]{dir.resolve("n/Default/Main").toString(), "alpha", "beta"});
        assertEquals(oracle, nativeOut, "List<String> args match the JVM oracle");
        assertEquals("n=2\na0=alpha\na1=beta", nativeOut);
    }
}
