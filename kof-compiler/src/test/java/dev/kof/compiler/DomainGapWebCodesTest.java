package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Web-route cross-target gap pins, split out of {@code DomainGapCodesTest}
 * (30/12, §1159) to keep the pin file under the 500-line gate. The x86-64
 * native host implements SSE/WS handler-scoped; the cross targets
 * riscv64/aarch64 keep WEB003 (SSE) and WEB004 (WS) at compile-time.
 */
class DomainGapWebCodesTest extends DomainGapPrograms {
    private final CompilerDriver driver = new CompilerDriver();

    @Test
    void webSseOnCrossNativeIsWeb003(@TempDir Path tmp) throws Exception {
        // §1159 (30/12): SSE handler-scoped landed on x86-64; cross keeps WEB003.
        String src = """
            main() {
                val app = web.app()
                app.sse("/events") { sse.send("x") }
            }
            """;
        assertGap(tmp, Target.NATIVE_RISCV64, "WEB003", src);
        assertGap(tmp, Target.NATIVE_AARCH64, "WEB003", src);
    }

    @Test
    void webWsOnCrossNativeIsWeb004(@TempDir Path tmp) throws Exception {
        // #1158 (D-JS-WEB-TLS-WS): o JS implementa ws. §1159 (30/12): o Native
        // x86-64 também (NativeWebWs, rota kind=2); o cross segue WEB004.
        String src = """
            main() {
                val app = web.app()
                app.ws("/chat") { return "x" }
            }
            """;
        Path file = tmp.resolve("Main-" + System.nanoTime() + ".kf");
        Files.writeString(file, src);
        CompilationResult js = driver.compile(file, tmp.resolve("out-ws-js"), Target.JS);
        assertTrue(js.success(), "JS implements app.ws (#1158): " + js.diagnostics().getDiagnostics());
        CompilationResult nativeX86 = driver.compile(file, tmp.resolve("out-ws-native"), Target.NATIVE);
        assertTrue(nativeX86.success(),
                "Native x86-64 implements app.ws (§1159): " + nativeX86.diagnostics().getDiagnostics());
        assertGap(tmp, Target.NATIVE_RISCV64, "WEB004", src);
        assertGap(tmp, Target.NATIVE_AARCH64, "WEB004", src);
    }

    private void assertGap(Path tmp, Target target, String code, String source)
            throws java.io.IOException {
        Path file = tmp.resolve("Main-" + System.nanoTime() + ".kf");
        Files.writeString(file, source);
        CompilationResult result = driver.compile(file, tmp.resolve("out-" + System.nanoTime()), target);
        assertFalse(result.success(), target + " should refuse the call (" + code + ")");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains(code),
                "expected " + code + " for " + target + ", got: " + diags);
    }
}
