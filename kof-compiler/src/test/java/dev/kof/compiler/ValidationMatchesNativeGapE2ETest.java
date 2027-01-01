package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * §979 / MISSÃO 1.0 A13 (01/01/2027) — {@code validation.matches} on NATIVE.
 *
 * <p>§979 made the native target REFUSE the regex form with {@code VAL001}
 * because the asm {@code kof_validation_matches} was a literal substring
 * search while the JVM/JS contract is regex {@code find}. A13 landed the
 * pure-Kof regex engine: the native (and JS) lowering now routes
 * {@code kof_validation_matches} to {@code kofRegexValidationMatches} — find
 * semantics with the JVM's malformed-pattern -> false contract — and VAL001 is
 * retired. This test pins the compile gates (regex literal, dynamic pattern
 * and plain literal all compile on NATIVE) and that the JVM/Script/JS contract
 * is unchanged; the value parity across every target lives in
 * {@link StringRegexE2ETest}.
 */
class ValidationMatchesNativeGapE2ETest extends JvmRunSupport {

    private static final String REGEX_SRC = """
            main() {
                println(validation.matches("abc", "[a-c]+"))
            }
            """;

    private static final String LITERAL_SRC = """
            main() {
                println(validation.matches("abc", "b"))
                println(validation.matches("abc", "zzz"))
            }
            """;

    private static final String DYNAMIC_SRC = """
            Bool check(String pattern) {
                return validation.matches("abc", pattern)
            }
            main() {
                println(check("b"))
            }
            """;

    @Test
    void aRegexPatternCompilesOnNativeNow(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, REGEX_SRC);
        CompilationResult r = new CompilerDriver().compile(src, tmp.resolve("out"), Target.NATIVE);
        assertTrue(r.success(), "A13: the regex form must compile on native now: "
                + r.diagnostics().getDiagnostics());
        String diags = r.diagnostics().getDiagnostics().toString();
        assertTrue(!diags.contains("VAL001"), "VAL001 retired: " + diags);
    }

    @Test
    void aDynamicPatternCompilesOnNativeNow(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, DYNAMIC_SRC);
        CompilationResult r = new CompilerDriver().compile(src, tmp.resolve("out"), Target.NATIVE);
        assertTrue(r.success(), "A13: a dynamic pattern must compile on native now: "
                + r.diagnostics().getDiagnostics());
    }

    @Test
    void aPlainLiteralPatternStillWorksOnNative(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, LITERAL_SRC);
        CompilationResult r = new CompilerDriver().compile(src, tmp.resolve("out"), Target.NATIVE);
        assertTrue(r.success(), "a metacharacter-free literal keeps the existing native capability: "
                + r.diagnostics().getDiagnostics());
    }

    @Test
    void theRegexContractIsUnchangedOnJvmScriptAndJs(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, REGEX_SRC);
        for (Target t : new Target[]{Target.JVM, Target.JS}) {
            CompilationResult r = new CompilerDriver().compile(src, tmp.resolve("out-" + t), t);
            assertTrue(r.success(), t + " must keep the regex contract: " + r.diagnostics().getDiagnostics());
        }
        // SCRIPT emits no artifacts (COMP003 by design) — its face is the
        // interpreter, which must also answer the regex contract.
        KofInterpreter.Result script = new CompilerDriver().interpret(List.of(src), tmp, new String[0]);
        assertEquals("true", script.stdout().trim(), "Script must keep the regex contract");
    }

    @Test
    void theJvmOracleAnswersTheRegexContract(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, REGEX_SRC);
        Path out = tmp.resolve("jvm");
        CompilationResult r = new CompilerDriver().compile(src, out, Target.JVM);
        assertTrue(r.success(), () -> "JVM compile: " + r.diagnostics().getDiagnostics());
        String got = runJvmMain(out);
        assertEquals("true", got.trim(), "the JVM oracle: [a-c]+ finds a match in abc");
    }
}
