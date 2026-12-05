package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * known-bugs §1240/§1246, added by the Énois migration lane (05/12) with the
 * measured shapes: a LOCAL `listOf` built inside a helper is a temporary the
 * codegen keeps in a caller-saved register, invisible to the conservative GC
 * while the helper returns. The two shapes below are written so that the
 * native and the JVM results must agree; if the native side reads a freed
 * list, they do not.
 *
 * <p>These are the compiler-only reductions — the app shape (a `RichNode`
 * list built by the parser, then a while loop that reads it) still cannot be
 * reduced here; the measurements live in the plan §224.
 */
class NativeLocalListLivenessTest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private String run(String source, Target target) throws Exception {
        Path src = tmp.resolve("src");
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), source);
        Path out = tmp.resolve("out-" + target);
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, target,
                src.toAbsolutePath().normalize());
        assertTrue(r.success(), "compile failed: " + r.diagnostics().getDiagnostics());
        ProcessBuilder pb = target == Target.NATIVE
                ? new ProcessBuilder(out.resolve("Default/Main").toString())
                : new ProcessBuilder("java", "-cp", out.toString(), "Default.Main");
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.waitFor();
        assertEquals(0, p.exitValue(), "exit " + p.exitValue() + ": " + text);
        return text.trim();
    }

    private void agree(String source) throws Exception {
        String nativeOut = run(source, Target.NATIVE);
        String jvmOut = run(source, Target.JVM);
        assertEquals(jvmOut, nativeOut, "native diverges from the JVM oracle");
    }

    /** §1246 — the second call of a helper that builds a local list must see
     * its OWN list (the JVM answers a=1 b=1). */
    @Test
    void aLocalListSizeIsTheCallsOwn() throws Exception {
        agree("""
                class G {
                    static Int go(String s) {
                        val out = listOf<String>()
                        out.add(s)
                        return out.size()
                    }
                }

                main() {
                    println("a=" + G.go("um"))
                    println("b=" + G.go("dois"))
                }
                """);
    }

    /** §1240 — a list built in main's frame and read in a while loop inside a
     * helper must keep its elements for the whole loop. */
    @Test
    void aListReadInALoopInsideAHelperKeepsItsElements() throws Exception {
        agree("""
                class G {
                    static Int base(List<String> blocks, Int k) {
                        var top = 0
                        var i = 0
                        while (i < k) {
                            top = top + blocks.get(i).length()
                            i = i + 1
                        }
                        return top
                    }
                }

                main() {
                    val xs = listOf<String>("ab", "cde")
                    println("base=" + G.base(xs, 2))
                }
                """);
    }
}