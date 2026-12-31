package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static dev.kof.compiler.TlsTestSupport.*;

/**
 * #1239: host-bound {@code listenSecure(host, port, ...)} — additive
 * loopback/interface bind for self-signed, PEM and SNI TLS, plus the Native
 * WEB002 gap and the SEM025 wrong-type diagnostic.
 */
class KofWebTlsHostBindTest extends ServerProcessSupport {

    private static final String JAVA_BIN = Path.of(
            System.getProperty("java.home"), "bin", "java").toString();

    private final CompilerDriver driver = new CompilerDriver();

    // ── #1239: host-bound listenSecure(host, port, ...) — additive loopback/interface bind ──

    @Test
    void listenSecureHostSelfSignedBindsLoopback(@TempDir Path tempDir) throws Exception {
        int port = freePort();
        Path source = tempDir.resolve("HostTls.kf");
        Files.writeString(source, """
                main() {
                    var app = web.app()
                    app.get("/hello") { return "Hello TLS host" }
                    app.listenSecure("127.0.0.1", PORT)
                }
                """.replace("PORT", String.valueOf(port)));
        Path outDir = tempDir.resolve("host_tls_classes");
        CompilationResult result = driver.compile(source, outDir, Target.JVM);
        assertTrue(result.success(), "host TLS compilation should succeed: "
                + result.diagnostics().getDiagnostics());
        ProcessBuilder pb = new ProcessBuilder(JAVA_BIN, "-cp", outDir.toString(), "Default.Main");
        pb.redirectErrorStream(true);
        serverProcess = pb.start();
        TestServerFixture.await(serverProcess, port, 60, 100, () -> {
            javax.net.ssl.SSLSocketFactory factory = TlsTrustAllSupport.insecureFactory();
            try (javax.net.ssl.SSLSocket probe =
                         (javax.net.ssl.SSLSocket) factory.createSocket("127.0.0.1", port)) {
                probe.setSoTimeout(300);
                probe.startHandshake();
                return true;
            }
        });
        String r = httpsRequestTo("127.0.0.1", port, "GET /hello HTTP/1.1\r\nHost: 127.0.0.1\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200 OK"), r);
        assertEquals("Hello TLS host", bodyOf(r).trim(), r);
        assertNotReachableFromOtherInterfaces(port);
    }

    @Test
    void listenSecureHostPemBindsLoopback(@TempDir Path tempDir) throws Exception {
        PemPair pem = generatePem(tempDir);
        int port = freePort();
        Path source = tempDir.resolve("HostPem.kf");
        Files.writeString(source, "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello PEM host\" }\n"
                + "    app.listenSecure(\"127.0.0.1\", " + port + ", \""
                + kofLiteral(pem.certPem()) + "\", \"" + kofLiteral(pem.keyPem()) + "\")\n"
                + "}\n");
        Path outDir = tempDir.resolve("host_pem_classes");
        CompilationResult result = driver.compile(source, outDir, Target.JVM);
        assertTrue(result.success(), "host PEM TLS compilation should succeed: "
                + result.diagnostics().getDiagnostics());
        ProcessBuilder pb = new ProcessBuilder(JAVA_BIN, "-cp", outDir.toString(), "Default.Main");
        pb.redirectErrorStream(true);
        serverProcess = pb.start();
        TestServerFixture.await(serverProcess, port, 60, 100, () -> {
            try {
                servedFingerprint(port, null);
                return true;
            } catch (Exception e) {
                return false;
            }
        });
        String r = httpsRequestTo("127.0.0.1", port, "GET /hello HTTP/1.1\r\nHost: 127.0.0.1\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200 OK"), r);
        assertEquals("Hello PEM host", bodyOf(r).trim(), r);
        assertNotReachableFromOtherInterfaces(port);
    }

    @Test
    void listenSecureHostSniBindsLoopback(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "ha", "alpha.test");
        PemPair b = generatePemFor(tempDir, "hb", "beta.test");
        int port = freePort();
        Path source = tempDir.resolve("HostSni.kf");
        Files.writeString(source, "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello SNI host\" }\n"
                + "    app.listenSecure(\"127.0.0.1\", " + port + ", listOf(\n"
                + "        secureHost(\"alpha.test\", \"" + kofLiteral(a.certPem())
                + "\", \"" + kofLiteral(a.keyPem()) + "\"),\n"
                + "        secureHost(\"beta.test\", \"" + kofLiteral(b.certPem())
                + "\", \"" + kofLiteral(b.keyPem()) + "\")\n"
                + "    ))\n"
                + "}\n");
        Path outDir = tempDir.resolve("host_sni_classes");
        CompilationResult result = driver.compile(source, outDir, Target.JVM);
        assertTrue(result.success(), "host SNI TLS compilation should succeed: "
                + result.diagnostics().getDiagnostics());
        ProcessBuilder pb = new ProcessBuilder(JAVA_BIN, "-cp", outDir.toString(), "Default.Main");
        pb.redirectErrorStream(true);
        serverProcess = pb.start();
        TestServerFixture.await(serverProcess, port, 60, 100, () -> {
            try {
                servedFingerprint(port, null);
                return true;
            } catch (Exception e) {
                return false;
            }
        });
        assertEquals(fingerprintOf(tempDir, a), servedFingerprint(port, "alpha.test"),
                "host SNI must serve alpha's certificate");
        assertEquals(fingerprintOf(tempDir, b), servedFingerprint(port, "beta.test"),
                "host SNI must serve beta's certificate");
        assertThrows(Exception.class, () -> servedFingerprint(port, "gamma.test"),
                "host SNI must still refuse unknown hostnames");
        assertNotReachableFromOtherInterfaces(port);
    }

    @Test
    void listenSecureHostNativeRefusedAndWrongTypeSem025(@TempDir Path tempDir) throws Exception {
        Path nativeSrc = tempDir.resolve("HostNative.kf");
        Files.writeString(nativeSrc, """
                main() {
                    var app = web.app()
                    app.listenSecure("127.0.0.1", 8443)
                }
                """);
        CompilationResult nativeResult = driver.compile(nativeSrc, tempDir.resolve("out_native"), Target.NATIVE);
        assertFalse(nativeResult.success(), "Native host TLS should report gap");
        assertTrue(nativeResult.diagnostics().getDiagnostics().stream()
                        .anyMatch(d -> d.code().equals("WEB002")),
                "expected WEB002, got: " + nativeResult.diagnostics().getDiagnostics());

        Path badSrc = tempDir.resolve("BadHost.kf");
        Files.writeString(badSrc, """
                main() {
                    var app = web.app()
                    app.listenSecure(8080, 8081)
                }
                """);
        CompilationResult bad = driver.compile(badSrc, tempDir.resolve("out_bad"), Target.JVM);
        assertFalse(bad.success(), "listenSecure(Int, Int) must not compile");
        assertTrue(bad.diagnostics().getDiagnostics().stream()
                        .anyMatch(d -> d.code().equals("SEM025")),
                "expected SEM025, got: " + bad.diagnostics().getDiagnostics());
    }
}
