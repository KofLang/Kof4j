package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1239 item 5 — durable / NOFOLLOW kof.io faces on the JVM runtime:
 * {@code File.writeTextDurable(content)} (temp CREATE_NEW + fsync + atomic
 * rename + parent-dir fsync), {@code File.fsync()} and
 * {@code File.readTextNoFollow()} (a symlink is never followed: null/false).
 * The native and JS targets refuse them with the named NAT006 / IOJS001.
 */
class IoDurableE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private String runJvm(Path dir, String name, String source) throws Exception {
        Path src = dir.resolve(name + ".kf");
        Files.writeString(src, source);
        Path out = dir.resolve(name + "-out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), name + " JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        assertEquals(0, p.waitFor(), name + " JVM run: " + o);
        return o;
    }

    @Test
    void writeTextDurablePersistsAndFsyncWorks(@TempDir Path dir) throws Exception {
        String target = dir.resolve("durable.txt").toString().replace("\\", "\\\\");
        String out = runJvm(dir, "dur", """
                main() {
                    var f = File("%s")
                    println("w=" + f.writeTextDurable("conteudo duravel"))
                    println("r=" + f.readText())
                    println("fsync=" + f.fsync())
                    println("nofollow=" + File("%s").readTextNoFollow())
                    println("nofollowMissing=" + File("%s").readTextNoFollow())
                }
                """.formatted(target, target, dir.resolve("missing.txt").toString()));
        assertTrue(out.contains("w=true"), out);
        assertTrue(out.contains("r=conteudo duravel"), out);
        assertTrue(out.contains("fsync=true"), out);
        assertTrue(out.contains("nofollow=conteudo duravel"), out);
        assertTrue(out.contains("nofollowMissing=null"), out);
        assertEquals("conteudo duravel", Files.readString(Path.of(target)), "on disk after exit");
    }

    @Test
    void nofollowFacesRefuseASymlink(@TempDir Path dir) throws Exception {
        Path real = dir.resolve("real.txt");
        Files.writeString(real, "real-content");
        Path link = dir.resolve("link.txt");
        Files.createSymbolicLink(link, real);
        String out = runJvm(dir, "sym", """
                main() {
                    var l = File("%s")
                    println("nofollow=" + l.readTextNoFollow())
                    println("fsyncLink=" + l.fsync())
                    println("w=" + l.writeTextDurable("via-durable"))
                    println("after=" + l.readTextNoFollow())
                }
                """.formatted(link.toString()));
        assertTrue(out.contains("nofollow=null"), "readTextNoFollow must not follow a symlink: " + out);
        assertTrue(out.contains("fsyncLink=false"), "fsync NOFOLLOW refuses a symlink: " + out);
        assertTrue(out.contains("w=true"), "atomic rename replaces the link itself: " + out);
        assertTrue(out.contains("after=via-durable"), "the link path is now a regular file: " + out);
        assertEquals("via-durable", Files.readString(link), "the link path is a fresh regular file");
        assertEquals("real-content", Files.readString(real), "the symlink target was not overwritten");
    }

    @Test
    void theDurableFacesAreRefusedHonestlyOnNativeAndJs(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Refuse.kf");
        Files.writeString(src, """
                main() {
                    println(File("/tmp/x").writeTextDurable("a"))
                }
                """);
        CompilationResult nativeRun = driver.compile(src, dir.resolve("native-out"), Target.NATIVE);
        assertFalse(nativeRun.success(), "native must refuse writeTextDurable");
        assertTrue(nativeRun.diagnostics().getDiagnostics().toString().contains("NAT006"),
                "named NAT006: " + nativeRun.diagnostics().getDiagnostics());
        CompilationResult jsRun = driver.compile(src, dir.resolve("js-out"), Target.JS);
        assertFalse(jsRun.success(), "JS must refuse writeTextDurable");
        assertTrue(jsRun.diagnostics().getDiagnostics().toString().contains("IOJS001"),
                "named IOJS001: " + jsRun.diagnostics().getDiagnostics());
    }
}
