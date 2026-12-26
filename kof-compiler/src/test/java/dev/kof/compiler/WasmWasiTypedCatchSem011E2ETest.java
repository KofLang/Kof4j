package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * D-WASI-T3-SEM011 (maintainer 25/12, issue #1155): the typed non-String
 * catch is a FRONTEND rule on the WASI target — the §243 Kof exception is
 * String and WASI has no JDK Throwable, so `catch (Exception e)` is refused
 * with SEM011 (the contract error), never with the WASM002 backend subset
 * message the lowering used to emit. Other targets keep the typed-catch
 * interop face (JVM measured in the same test).
 */
class WasmWasiTypedCatchSem011E2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String TYPED = """
            main() {
                try {
                    throw "boom"
                } catch (RuntimeException e) {
                    println("caught")
                }
            }
            """;

    @Test
    void typedNonStringCatchIsRefusedWithSem011OnWasi(@TempDir Path dir) throws IOException {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, TYPED);
        CompilationResult r = driver.compile(src, dir.resolve("out-wasi"), Target.WASI);
        assertFalse(r.success(), "typed non-String catch must be refused on WASI");
        String diags = r.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM011"), "frontend rule, not WASM002: " + diags);
        assertTrue(diags.contains("RuntimeException"), "names the offending type: " + diags);
        assertFalse(diags.contains("WASM002"), "never the backend subset message: " + diags);
    }

    @Test
    void stringCatchStaysGreenOnWasi(@TempDir Path dir) throws IOException {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, """
                main() {
                    try {
                        throw "boom"
                    } catch (String e) {
                        println("caught: " + e)
                    }
                }
                """);
        CompilationResult r = driver.compile(src, dir.resolve("out-wasi"), Target.WASI);
        assertTrue(r.success(), "the canonical String catch still compiles: "
                + r.diagnostics().getDiagnostics());
    }

    @Test
    void jvmKeepsTheTypedCatchInteropFace(@TempDir Path dir) throws IOException {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, TYPED);
        CompilationResult r = driver.compile(src, dir.resolve("out-jvm"), Target.JVM);
        assertTrue(r.success(), "JVM still accepts the typed throwable catch: "
                + r.diagnostics().getDiagnostics());
    }
}
