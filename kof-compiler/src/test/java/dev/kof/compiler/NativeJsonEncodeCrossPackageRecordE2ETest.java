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
 * Issue #1240 — json.encode(record) of a record declared in ANOTHER package
 * returned "{}" on Native (the JVM encodes the fields): classFieldsOrdered
 * compared the package-qualified name (other.Foo) with the simple declaration
 * name (Foo) and matched nothing. Fix: match the simple name AND the package
 * from declarationPackages.
 */
class NativeJsonEncodeCrossPackageRecordE2ETest {

    private static final String LIB = """
            package other
            record Foo(String name, Int n)
            """;
    private static final String MAIN = """
            import other.*
            record Local(String a, Int b)
            main() {
                var f = Foo("x", 3)
                var l = Local("y", 4)
                println("FOO=" + json.encode(f))
                println("LOCAL=" + json.encode(l))
            }
            """;

    @Test
    void crossPackageRecordEncodesOnNative(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld"), "native toolchain absent");
        Files.createDirectories(dir.resolve("src/other"));
        Files.writeString(dir.resolve("src/other/Lib.kf"), LIB, StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("src/Main.kf"), MAIN, StandardCharsets.UTF_8);
        var driver = new CompilerDriver();
        var nat = driver.compileSources(java.util.List.of(dir.resolve("src/Main.kf"),
                dir.resolve("src/other/Lib.kf")), dir.resolve("n"), Target.NATIVE,
                dir.resolve("src"));
        assertTrue(nat.success(), "native compile: " + nat.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(dir.resolve("n/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "process finishes");
        assertEquals(0, p.exitValue(), "clean exit: " + out);
        assertEquals("FOO={\"name\":\"x\",\"n\":3}\nLOCAL={\"a\":\"y\",\"b\":4}", out);
    }
}
