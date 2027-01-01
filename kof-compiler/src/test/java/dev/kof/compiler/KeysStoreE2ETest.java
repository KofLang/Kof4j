package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D-KEYS-STORE-0101 (universal platform 5.2, maintainer order 01/01/2027):
 * the {@code keys.*} namespace — generate/derive/rotate/store/load as opaque
 * {@code KeyHandle}s backed by JCA (SecureRandom, HKDF-SHA256 via HmacSHA256,
 * PKCS12 KeyStore). Raw key bytes never reach the guest; JVM/Android only,
 * every other target refuses with SECN008.
 */
class KeysStoreE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    @TempDir Path tmp;

    @Test
    void keysGenerateDeriveRotateStoreLoadOnJvm() throws Exception {
        Path store = tmp.resolve("keys-store.p12");
        Path src = tmp.resolve("Main.kf");
        Files.writeString(src, """
                main() {
                    var k = keys.generate(32)
                    var h = crypto.hmacSha256(k, "data")
                    println(h.length)
                    var d1 = keys.derive(k, "info", 32)
                    var d2 = keys.derive(k, "info", 32)
                    var d3 = keys.derive(k, "other", 32)
                    println(crypto.hmacSha256(d1, "m") == crypto.hmacSha256(d2, "m"))
                    println(crypto.hmacSha256(d1, "m") == crypto.hmacSha256(d3, "m"))
                    var stored = keys.store(k, "%s", "main", "changeit")
                    println(stored)
                    var loaded = keys.load("%s", "main", "changeit")
                    println(crypto.hmacSha256(loaded, "msg") == crypto.hmacSha256(k, "msg"))
                    var rotated = k.rotate()
                    println(crypto.hmacSha256(rotated, "msg").length)
                    try {
                        crypto.hmacSha256(k, "msg")
                    } catch (String e) {
                        println(e.contains("SECN010"))
                    }
                    try {
                        keys.generate(0)
                    } catch (String e) {
                        println(e.contains("SECN016"))
                    }
                    try {
                        keys.derive(rotated, "i", 0)
                    } catch (String e) {
                        println(e.contains("SECN016"))
                    }
                }
                """.replace("%s", store.toString()));
        Path out = tmp.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "keys.* compile: " + r.diagnostics().getDiagnostics());
        var stdout = new ByteArrayOutputStream();
        var old = System.out;
        try {
            System.setOut(new java.io.PrintStream(stdout, true, StandardCharsets.UTF_8));
            try (var loader = new URLClassLoader(new java.net.URL[]{out.toUri().toURL()},
                    getClass().getClassLoader())) {
                Class.forName("Default.Main", true, loader)
                        .getMethod("main", String[].class).invoke(null, (Object) new String[0]);
            }
        } finally {
            System.setOut(old);
        }
        String expected = String.join("\n",
                "64", "true", "false", "true", "true", "64", "true", "true", "true");
        assertEquals(expected, stdout.toString(StandardCharsets.UTF_8).strip());
        assertTrue(Files.isRegularFile(store), "PKCS12 keystore written");
    }

    @Test
    void keysAreJvmOnlySecn008() throws Exception {
        Path src = tmp.resolve("Gap.kf");
        Files.writeString(src, """
                main() {
                    println(keys.generate(32))
                }
                """);
        for (Target t : new Target[]{Target.JS, Target.NATIVE, Target.NATIVE_RISCV64,
                Target.NATIVE_AARCH64}) {
            CompilationResult r = driver.compile(src, tmp.resolve("out-" + t), t);
            assertFalse(r.success(), t + " must refuse keys.* (SECN008)");
            String diags = r.diagnostics().getDiagnostics().toString();
            assertTrue(diags.contains("SECN008"), t + " expected SECN008: " + diags);
        }
    }
}
