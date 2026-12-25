package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1232 — on the JVM, print("prompt> ") before readLine() did not flush
 * before the read, so the prompt was lost from stdout when stdin already had
 * data. kof_read_line now flushes System.out before the read.
 */
class JvmPrintFlushBeforeReadLineE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    @Test
    void printBeforeReadLineShowsThePrompt(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, """
                main() {
                    print("prompt> ")
                    var l = readLine()
                    println("got:" + String.valueOf(l))
                }
                """, StandardCharsets.UTF_8);
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "JVM compile: " + r.diagnostics().getDiagnostics());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process p = new ProcessBuilder(java, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        try (OutputStream os = p.getOutputStream()) {
            os.write("hello\n".getBytes(StandardCharsets.UTF_8));
        }
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), "process finishes");
        assertEquals(0, p.exitValue(), "clean exit: " + o);
        assertEquals("prompt> got:hello", o.replace("\r\n", "\n").strip());
    }
}
