package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1224 — {@code http.get(u)} with a narrowed {@code String?} local:
 * the type checker resolves the call on the narrowed {@code String}, but the
 * lowering re-inferred the argument as {@code Nullable(String)} and
 * {@code KofHttp.staticCall} returned null -> no op emitted, the
 * {@code var g = http.get(u)} became a bare StoreLocal -> COMP001 frame crash.
 *
 * <p>Fix: the http lowerer prefers the semantic type cache (the narrowed
 * type) when present. RED-first: pre-fix the build crashes with COMP001;
 * post-fix it compiles.
 */
class HttpNarrowedNullableArgE2ETest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SOURCE = """
            String hrun(Map<String, String> p) {
                var u = p.get("u")
                if (u == null) {
                    return "sem u"
                }
                var b = u
                var g = http.get(u)
                return b
            }
            main() { println("ok") }
            """;

    @Test
    void httpGetWithNarrowedNullableStringCompilesOnJvm() throws Exception {
        Path file = tmp.resolve("HttpNarrowed/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, SOURCE);
        CompilationResult r = driver.compile(file, tmp.resolve("out-http-narrowed"), Target.JVM);
        assertTrue(r.success(), () -> "JVM compile: " + r.diagnostics().getDiagnostics());
    }
}
