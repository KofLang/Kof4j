package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * known-bugs §1269, UPDATE 5 — found by the Énois migration lane (05/12).
 *
 * <p>A static call whose argument is NOT assignable to the declared parameter
 * type (`List<Node>` receiving a `Node`) compiles WITHOUT a diagnostic. The
 * consequences are target-dependent and both wrong: the native call answers
 * garbage (`blocks.size()` of a record) and the JVM build produces a class the
 * launcher refuses ("JavaFX runtime components are missing").
 *
 * <p>RED-FIRST shape: this test asserts the CONTRACT (a type mismatch is
 * diagnosed at compile time). It is expected to FAIL on the current tree —
 * the defect is the missing diagnostic — and turns green when the checker
 * rejects the call (the native garbage and the broken JVM class both
 * disappear with it).
 */
class NativeWrongArgumentTypeDiagnosticTest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String MISMATCH = """
            record Node(String kind) { }

            class C {
                static Int three(List<Node> blocks, Int x, Int y) {
                    return blocks.size()
                }
            }

            main() {
                var n = Node("hi")
                println("a=" + C.three(n, 0, 20))
            }
            """;

    private CompilationResult compile(Target target) throws Exception {
        Path src = tmp.resolve("src-" + target);
        Files.createDirectories(src);
        Path main = src.resolve("Main.kf");
        Files.writeString(main, MISMATCH, StandardCharsets.UTF_8);
        return driver.compileSources(java.util.List.of(main), tmp.resolve("out-" + target),
                target, src.toAbsolutePath().normalize());
    }

    @Test
    void aRecordPassedWhereAListIsExpectedIsDiagnosed() throws Exception {
        CompilationResult nativeResult = compile(Target.NATIVE);
        CompilationResult jvmResult = compile(Target.JVM);
        boolean diagnosed = !nativeResult.success() || !jvmResult.success();
        String nativeDiag = nativeResult.success() ? "" : nativeResult.diagnostics().getDiagnostics().toString();
        assertTrue(diagnosed,
                "SEM: `three(n, 0, 20)` passes a `Node` for `List<Node>` and neither target reports it "
                        + "(native success=" + nativeResult.success() + " jvm success=" + jvmResult.success()
                        + " native diag=" + nativeDiag + ")");
    }

    @Test
    void aTypeMismatchIsNeverSilentlyAcceptedOnBothTargets() throws Exception {
        CompilationResult nativeResult = compile(Target.NATIVE);
        CompilationResult jvmResult = compile(Target.JVM);
        assertFalse(nativeResult.success() && jvmResult.success(),
                "both targets accept a wrong argument type without a diagnostic");
    }
}