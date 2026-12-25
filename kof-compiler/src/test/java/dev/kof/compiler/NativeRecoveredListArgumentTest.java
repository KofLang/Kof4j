package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * known-bugs §1269 / §235 — the Énois migration lane (05/12) traced the app's
 * intermittent native crash (`isBlankBlock(b=1, t=0)`) to a WRONG-TYPED call:
 * `paintWrapped` declares `List<RichNode>` and the app passes a single
 * `RichNode`. Before §229 the checker accepted it; the JVM class then failed
 * verification and the native leaked the record pointer as the list.
 *
 * <p>§229 now DIAGNOSES such a call on both targets — the correct contract,
 * asserted here FIRST. The emit-path assertion that follows is the regression
 * entry point for any compile that reaches the backend with the same wrong
 * call: it is skipped (with a message) while the checker refuses it, and
 * becomes active if the diagnostic is ever bypassed again.
 */
class NativeRecoveredListArgumentTest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SOURCE = """
            record R(String k) { }

            class C {
                static Int n(List<R> xs) {
                    return xs.size()
                }
            }

            main() {
                val a = R("hi")
                println("a=" + C.n(a))
                println("b=" + C.n(listOf<R>(a)))
            }
            """;

    private Path write() throws Exception {
        Path src = tmp.resolve("src");
        Files.createDirectories(src);
        Path main = src.resolve("Main.kf");
        Files.writeString(main, SOURCE, StandardCharsets.UTF_8);
        return main;
    }

    private CompilationResult compile(Target target) throws Exception {
        Path main = write();
        return driver.compileSources(java.util.List.of(main), tmp.resolve("out-" + target), target,
                main.getParent().toAbsolutePath().normalize());
    }

    /** The contract fixed in §229: a record passed where `List<R>` is expected is diagnosed. */
    @Test
    void aWrongTypedListArgumentIsDiagnosed() throws Exception {
        CompilationResult nativeResult = compile(Target.NATIVE);
        CompilationResult jvmResult = compile(Target.JVM);
        boolean nativeDiag = !nativeResult.success()
                && nativeResult.diagnostics().getDiagnostics().toString().contains("SEM014");
        boolean jvmDiag = !jvmResult.success()
                && jvmResult.diagnostics().getDiagnostics().toString().contains("SEM014");
        assertTrue(nativeDiag && jvmDiag,
                "SEM014 on both targets: native success=" + nativeResult.success()
                        + " jvm success=" + jvmResult.success());
    }

    /**
     * If the wrong call ever reached the backend again, the native program must
     * answer the list length (the JVM oracle `n(listOf(a))` is 1) — never a
     * pointer and never a class that fails to load.
     */
    @Test
    void ifTheBackendSeesTheWrongCallItAnswersTheListLength() throws Exception {
        assumeTrue(compile(Target.NATIVE).success(),
                "§229: the checker now refuses `n(a)` — this emit regression test stays dormant while the diagnostic holds");
        Path main = write();
        Path out = tmp.resolve("out-oracle");
        CompilationResult r = driver.compileSources(java.util.List.of(main), out, Target.NATIVE,
                main.getParent().toAbsolutePath().normalize());
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString()).redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        assertEquals(0, p.waitFor(), "native exit: " + text);
        assertTrue(text.contains("a=1"), "`n(a)` must answer the list length 1, got: " + text);
    }
}