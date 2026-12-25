package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1217 — json.decode into a record field typed {@code Object}:
 * {@code Box(Object value)} with {@code {"value": 1}} answered JSN006
 * "expected an array but the payload is a number" on the JVM. Root cause:
 * {@code kof_json_bind} treated {@code Object.class} as a List target
 * ({@code Object.class.isAssignableFrom(ArrayList.class)} is true).
 *
 * <p>An {@code Object} slot accepts any JSON value as-is (number, string,
 * bool, array, object). RED-first: pre-fix the JVM threw JSN006; post-fix
 * prints the value on JVM and Script.
 */
class JsonDecodeObjectFieldE2ETest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SOURCE = """
            record Box(Object value)

            main() {
                println(json.decode<Box>("{\\"value\\": 1}").value)
                println(json.decode<Box>("{\\"value\\": \\"s\\"}").value)
                println(json.decode<Box>("{\\"value\\": true}").value)
            }
            """;

    @Test
    void objectFieldDecodesOnJvm() throws Exception {
        Path file = tmp.resolve("JsonObjectField/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        Path out = tmp.resolve("out-json-object");
        CompilationResult r = driver.compile(file, out, Target.JVM);
        assertTrue(r.success(), () -> "JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
                "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertEquals(0, p.waitFor(), () -> "JVM run failed: " + o);
        assertEquals("1\ns\ntrue", o);
    }

    @Test
    void objectFieldDecodesOnScript() throws Exception {
        Path file = tmp.resolve("JsonObjectFieldScript/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        KofInterpreter.Result i = driver.interpret(java.util.List.of(file),
                file.getParent(), new String[0]);
        assertEquals(0, i.exitCode(), () -> "script: " + i.stdout() + " " + i.stderr());
        assertEquals("1\ns\ntrue", i.stdout().trim());
    }
}
