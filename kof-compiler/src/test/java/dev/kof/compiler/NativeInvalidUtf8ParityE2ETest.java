package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1267 — invalid UTF-8 must behave like the JVM on the native x86-64 target:
 * (1) {@code readFile} returns null for a file that is not valid UTF-8 (the
 * JVM's Files.readString is strict) — before, native returned a String with
 * the raw bytes (length miscounted, contains/indexOf disagreed, substring
 * read past the end);
 * (2) an {@code extern} returning {@code String} decodes leniently with
 * U+FFFD replacement (the JVM's new String(bytes, UTF_8)) — before, the bytes
 * were copied raw.
 */
class NativeInvalidUtf8ParityE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static String run(Path dir, String name, String src, Target target,
                              byte[] file, String envName, String envValue) throws Exception {
        Path d = dir.resolve(name);
        Files.createDirectories(d);
        if (file != null) {
            Files.write(d.resolve("dados.txt"), file);
        }
        Path kf = d.resolve("Main.kf");
        Files.writeString(kf, src);
        Path out = d.resolve("out");
        CompilationResult r = new CompilerDriver().compile(kf, out, target);
        assertTrue(r.success(), "compile " + target + ": " + r.diagnostics().getDiagnostics());
        ProcessBuilder pb;
        if (target == Target.JVM) {
            pb = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                    "-cp", out.toString(), "Default.Main");
        } else {
            pb = new ProcessBuilder(out.resolve("Default/Main").toString());
        }
        pb.directory(d.toFile());
        pb.redirectErrorStream(true);
        if (envName != null) {
            pb.environment().put(envName, envValue);
        }
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), "timeout " + target);
        assertEquals(0, p.exitValue(), "exit " + target + ": " + text);
        return text;
    }

    private static final String READFILE = """
            main() {
                var s = readFile("dados.txt")
                if (s != null) {
                    println("length " + s.length())
                    println("contains " + s.contains("bc") + ", indexOf " + s.indexOf("bc"))
                } else {
                    println("null")
                }
            }
            """;

    @Test
    void readFileWithInvalidUtf8ReturnsNullLikeJvm(@TempDir Path dir) throws Exception {
        byte[][] invalid = {
                {'a', (byte) 0xE2, 'b', 'c'},   // a\342bc
                {'x', 'y', (byte) 0xE2},        // xy\342 (truncated)
                {'x', 'y', (byte) 0xF0},        // xy\360 (truncated astral)
        };
        for (int i = 0; i < invalid.length; i++) {
            String oracle = run(dir, "o" + i, READFILE, Target.JVM, invalid[i], null, null);
            assertEquals("null", oracle, "JVM oracle must return null");
            String nat = run(dir, "n" + i, READFILE, Target.NATIVE, invalid[i], null, null);
            assertEquals(oracle, nat, "native readFile must match the JVM (case " + i + ")");
        }
    }

    @Test
    void readFileValidUtf8StillWorks(@TempDir Path dir) throws Exception {
        byte[] valid = "ok bc".getBytes(StandardCharsets.UTF_8);
        String oracle = run(dir, "ov", READFILE, Target.JVM, valid, null, null);
        assertEquals("length 5\ncontains true, indexOf 3", oracle);
        assertEquals(oracle, run(dir, "nv", READFILE, Target.NATIVE, valid, null, null));
    }

    private static final String EXTERN = """
            extern "libc.so.6" getenv(String name): String

            main() {
                var v = getenv("KOF_INVALID_UTF8")
                if (v != null) {
                    println(v.length())
                    println(v.contains("bc"))
                    println(v.indexOf("bc"))
                } else {
                    println("null")
                }
            }
            """;

    /** Runs the program via bash so the env var carries the RAW invalid bytes
     *  (a Java String cannot carry them through ProcessBuilder env). */
    private static String runExternRawEnv(Path dir, String name, Target target) throws Exception {
        Path d = dir.resolve(name);
        Files.createDirectories(d);
        Path kf = d.resolve("Main.kf");
        Files.writeString(kf, EXTERN);
        Path out = d.resolve("out");
        CompilationResult r = new CompilerDriver().compile(kf, out, target);
        assertTrue(r.success(), "compile " + target + ": " + r.diagnostics().getDiagnostics());
        String cmd = target == Target.JVM
                ? "'" + Path.of(System.getProperty("java.home"), "bin", "java") + "' --enable-native-access=ALL-UNNAMED -cp '" + out + "' Default.Main"
                : "'" + out.resolve("Default/Main") + "'";
        ProcessBuilder pb = new ProcessBuilder("bash", "-c",
                "KOF_INVALID_UTF8=$'a\\342bc' exec " + cmd);
        pb.directory(d.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), "timeout " + target);
        assertEquals(0, p.exitValue(), "exit " + target + ": " + text);
        return text;
    }

    @Test
    void externStringReturnDecodesInvalidUtf8AsReplacementLikeJvm(@TempDir Path dir) throws Exception {
        String oracle = runExternRawEnv(dir, "oe", Target.JVM);
        assertEquals("4\ntrue\n2", oracle, "JVM oracle: U+FFFD replacement (length 4, indexOf 2)");
        assertEquals(oracle, runExternRawEnv(dir, "ne", Target.NATIVE));
    }
}
