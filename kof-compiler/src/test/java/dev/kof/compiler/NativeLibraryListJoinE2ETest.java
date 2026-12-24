package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Issue #1229 — a LIBRARY-package function calling {@code List<String>.join(sep)}
 * failed to link on Native: the lowered call was emitted as the mangled
 * {@code java_lang_String_kof_list_join} (a STATIC call with a String owner)
 * and the native runtime had no {@code kof_list_join} (nor the prune saw it).
 * Fix: the runtime defines {@code kof_list_join} (box_to_string + concat, JVM
 * parity) and {@code kof_list_*}/{@code kof_string_*} helpers are never
 * mangled with the owner. RED-first: pre-fix the ld failed with
 * {@code undefined reference to java_lang_String_kof_list_join}.
 */
class NativeLibraryListJoinE2ETest {

    private static final String LIB = """
            package p
            String joinWith(List<String> xs, String sep) {
                return xs.join(sep)
            }
            """;

    private static final String MAIN = """
            import p.L
            main() {
                var xs: List<String> = listOf("a", "b")
                println(joinWith(xs, "-"))
            }
            """;

    @Test
    void libraryListJoinLinksAndRunsOnNative(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld"), "native toolchain absent");
        Files.createDirectories(dir.resolve("p"));
        Files.writeString(dir.resolve("p/L.kf"), LIB, StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("Main.kf"), MAIN, StandardCharsets.UTF_8);
        var driver = new CompilerDriver();
        var nat = driver.compile(dir.resolve("Main.kf"), dir.resolve("n"), Target.NATIVE);
        assertTrue(nat.success(), "native compile: " + nat.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(dir.resolve("n/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "process finishes");
        assertEquals(0, p.exitValue(), "clean exit: " + out);
        assertEquals("a-b", out);
    }
}
