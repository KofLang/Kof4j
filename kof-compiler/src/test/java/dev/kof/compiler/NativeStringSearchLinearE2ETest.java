package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * #1263 — native {@code indexOf}/{@code lastIndexOf} (1-arg and with {@code from})
 * were quadratic: every candidate position re-walked the string from the start
 * ({@code .Lkof_substr_walk} per candidate). They now share a linear
 * incremental scan ({@code kof_str_find}/{@code kof_str_rfind}, RuntimeStringFind).
 *
 * <p>Two faces: (1) semantic parity with the JVM oracle (UTF-16 code units,
 * astral pairs, from clamping, empty needle), (2) the issue's timing shape —
 * a 256 KiB haystack with no match finishes fast whereas the old O(n²) walk
 * took tens of seconds (RED-first proof by {@link Timeout}).
 */
class NativeStringSearchLinearE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static String run(Path dir, String name, String src, Target target) throws Exception {
        Path d = dir.resolve(name);
        Files.createDirectories(d);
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
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "timeout " + target);
        assertEquals(0, p.exitValue(), "exit " + target + ": " + text);
        return text;
    }

    private static final String PARITY = """
            main() {
                var s = "a😀b😀c"
                println(s.indexOf("😀"))
                println(s.indexOf("😀", 2))
                println(s.indexOf("😀", 1))
                println(s.indexOf("b"))
                println(s.indexOf("b", 4))
                println(s.indexOf("b", -3))
                println(s.indexOf("x"))
                println(s.indexOf(""))
                println(s.indexOf("", 99))
                println(s.lastIndexOf("😀"))
                println(s.lastIndexOf("😀", 2))
                println(s.lastIndexOf("😀", 1))
                println(s.lastIndexOf("b"))
                println(s.lastIndexOf("b", 0))
                println(s.lastIndexOf(""))
                println(s.lastIndexOf("", 2))
                println(s.lastIndexOf("x"))
                println(s.lastIndexOf("x", -1))
                println("goiaba".indexOf("ba"))
                println("goiaba".lastIndexOf("a"))
                println("goiaba".indexOf("ba", 3))
                println("goiaba".lastIndexOf("a", 3))
            }
            """;

    @Test
    void searchSemanticsMatchTheJvmOracle(@TempDir Path dir) throws Exception {
        String oracle = run(dir, "oracle", PARITY, Target.JVM);
        String nativeOut = run(dir, "native", PARITY, Target.NATIVE);
        assertEquals(oracle, nativeOut, "native search must match the JVM oracle");
    }

    @Test
    @Timeout(30)
    void largeHaystackWithNoMatchFinishesLinear(@TempDir Path dir) throws Exception {
        // 256 KiB of 'a' (built by doubling), no "zz" anywhere: the old
        // per-candidate re-walk took tens of seconds (65536 was ~1.8s per call
        // measured in the issue); the linear scan answers in milliseconds.
        String src = """
                main() {
                    var s = "a"
                    while (s.length() < 262144) {
                        s = s + s
                    }
                    println(s.length())
                    println(s.indexOf("zz"))
                    println(s.indexOf("zz", 1))
                    println(s.lastIndexOf("zz"))
                    println(s.contains("zz"))
                }
                """;
        String out = run(dir, "big", src, Target.NATIVE);
        assertEquals("262144\n-1\n-1\n-1\nfalse", out);
    }
}
