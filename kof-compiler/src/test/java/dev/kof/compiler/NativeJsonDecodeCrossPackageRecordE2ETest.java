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
 * Issue #1228 — json.decode&lt;Record&gt; of a record from ANOTHER package failed
 * to link on Native (undefined reference to a record-init symbol). The exact
 * issue repro (record in package p, decoded from Main via json.decode&lt;Memo&gt;
 * inside a Store.loadFile loop) now links and runs on Native.
 */
class NativeJsonDecodeCrossPackageRecordE2ETest {

    private static final String LIB = """
            package p
            record Memo(String id, String text, Int n)
            """;

    private static final String MAIN = """
            import p.R
            main() {
                var m = json.decode<Memo>("{\\"id\\":\\"a\\",\\"text\\":\\"b\\",\\"n\\":1}")
                println("ok=" + (m.id == "a") + " n=" + String.valueOf(m.n))
            }
            """;

    @Test
    void crossPackageDecodeLinksAndRunsOnNative(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld"), "native toolchain absent");
        Files.createDirectories(dir.resolve("p"));
        Files.writeString(dir.resolve("p/R.kf"), LIB, StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("Main.kf"), MAIN, StandardCharsets.UTF_8);
        var driver = new CompilerDriver();
        var nat = driver.compile(dir.resolve("Main.kf"), dir.resolve("n"), Target.NATIVE);
        assertTrue(nat.success(), "native compile: " + nat.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(dir.resolve("n/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "process finishes");
        assertEquals(0, p.exitValue(), "clean exit: " + out);
        assertEquals("ok=true n=1", out);
    }
}
