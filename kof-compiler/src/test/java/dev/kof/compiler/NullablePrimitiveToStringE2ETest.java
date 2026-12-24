package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1218 — {@code toString()} on a narrowed {@code Int?} after
 * {@code if (x != null)}: the receiver slot is BOXED (Nullable(primitive),
 * #278), but the lowering treated the narrowed inner type as a raw primitive
 * and emitted {@code Integer.valueOf(int)} over an {@code Integer} on the
 * stack -> JVM VerifyError (Bad type on operand stack at invokestatic).
 *
 * <p>Root cause: {@code ExpressionInstanceCallLowerer}'s primitive
 * {@code toString} branch called {@code boxPrimitive(recvType)} without
 * checking whether the receiver expression's own type was a boxed
 * Nullable(primitive).
 *
 * <p>RED-first: pre-fix the class fails to load on the JVM; post-fix prints
 * the value on JVM and Script.
 */
class NullablePrimitiveToStringE2ETest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SOURCE = """
            main() {
                Int? a = 3
                if (a != null) { println(a.toString()) }
                Long? b = 7
                if (b != null) { println(b.toString()) }
                Double? c = 2.5
                if (c != null) { println(c.toString()) }
                Int d = 9
                println(d.toString())
            }
            """;

    @Test
    void nullablePrimitiveToStringRunsOnJvm() throws Exception {
        Path file = tmp.resolve("NullableToString/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        Path out = tmp.resolve("out-nullable-tostring");
        CompilationResult r = driver.compile(file, out, Target.JVM);
        assertTrue(r.success(), () -> "JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
                "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertEquals(0, p.waitFor(), () -> "JVM run failed: " + o);
        assertEquals("3\n7\n2.5\n9", o);
    }

    @Test
    void nullablePrimitiveToStringRunsOnScript() throws Exception {
        Path file = tmp.resolve("NullableToStringScript/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        KofInterpreter.Result i = driver.interpret(java.util.List.of(file),
                file.getParent(), new String[0]);
        assertEquals(0, i.exitCode(), () -> "script: " + i.stdout() + " " + i.stderr());
        assertEquals("3\n7\n2.5\n9", i.stdout().trim());
    }
}
