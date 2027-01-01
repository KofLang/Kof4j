package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static dev.kof.compiler.TlsTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * A6/#1159: SNI, mutual TLS and reloadTls on the KofJS web server — the
 * KofJsWebServer per-connection handshake (KofJsTlsSocket) over the state
 * installed by KofJsWebTls. Mirrors the JVM scenarios: the certificate is
 * selected from the ClientHello SNI, an unknown hostname is refused (never
 * the default cert), mTLS requires a CA-signed client certificate, reloadTls
 * swaps atomically (a failure keeps the old cert and reports WEB007).
 */
class KofWebTlsJsAdvancedE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static Path findJsEntry(Path dir) throws IOException {
        try (var s = Files.walk(dir)) {
            var opt = s.filter(p -> p.getFileName().toString().equals("Default.mjs")).findFirst();
            if (opt.isPresent()) return opt.get();
        }
        try (var s = Files.walk(dir)) {
            return s.filter(p -> p.toString().endsWith(".mjs"))
                    .findFirst().orElseThrow(() -> new IOException("no .mjs in " + dir));
        }
    }

    private void startJsServer(Path outDir, int port, String threadName) throws Exception {
        java.io.ByteArrayOutputStream serverErr = new java.io.ByteArrayOutputStream();
        Thread serverThread = new Thread(() -> {
            try {
                dev.kof.runtime.KofJsRunner.run(findJsEntry(outDir),
                        java.io.OutputStream.nullOutputStream(),
                        java.io.InputStream.nullInputStream(), serverErr);
            } catch (Exception ignored) {
            }
        }, threadName);
        serverThread.setDaemon(true);
        serverThread.start();
        boolean listening = TestServerFixture.awaitTrue(100, 100, () -> {
            try (Socket s = new Socket("127.0.0.1", port)) {
                s.setSoTimeout(200);
                return true;
            } catch (Exception e) {
                return false;
            }
        });
        assertTrue(listening, "server TLS JS não abriu a porta " + port
                + " | stderr: " + serverErr.toString(StandardCharsets.UTF_8));
    }

    private Path compileJs(Path tempDir, String source) throws Exception {
        Path src = tempDir.resolve("App.kf");
        Files.writeString(src, source);
        Path out = tempDir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.JS);
        assertTrue(r.success(), "JS compile: " + r.diagnostics().getDiagnostics());
        return out;
    }

    private void runJsServer(Path tempDir, int port, String source, String tag) throws Exception {
        Path out = compileJs(tempDir, source);
        startJsServer(out, port, "kof-web-js-" + tag + "-" + port);
    }

    // ── SNI ─────────────────────────────────────────────────────────────

    private void startSni(Path tempDir, int port, String extraRoutes,
                          String aHost, PemPair a, String bHost, PemPair b) throws Exception {
        String source = "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello SNI JS\" }\n"
                + extraRoutes + "\n"
                + "    app.listenSecure(" + port + ", listOf(\n"
                + "        secureHost(\"" + aHost + "\", \"" + kofLiteral(a.certPem()) + "\", \""
                + kofLiteral(a.keyPem()) + "\"),\n"
                + "        secureHost(\"" + bHost + "\", \"" + kofLiteral(b.certPem()) + "\", \""
                + kofLiteral(b.keyPem()) + "\")\n"
                + "    ))\n"
                + "}\n";
        runJsServer(tempDir, port, source, "sni");
    }

    @Test
    void sniSelectsTheCertificatePerHostnameOnJs(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "a", "alpha.test");
        PemPair b = generatePemFor(tempDir, "b", "beta.test");
        assertNotEquals(fingerprintOf(tempDir, a), fingerprintOf(tempDir, b), "two distinct certs");
        int port = freePort();
        startSni(tempDir, port, "", "alpha.test", a, "beta.test", b);
        assertEquals(fingerprintOf(tempDir, a), servedFingerprint(port, "alpha.test"),
                "alpha.test must be served alpha's certificate");
        assertEquals(fingerprintOf(tempDir, b), servedFingerprint(port, "beta.test"),
                "beta.test must be served beta's certificate");
        String r = httpsRequest(port, "GET /hello HTTP/1.1\r\nHost: alpha.test\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), r);
        assertEquals("Hello SNI JS", bodyOf(r).trim(), r);
    }

    @Test
    void sniUnknownHostnameIsRefusedOnJs(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "a", "alpha.test");
        PemPair b = generatePemFor(tempDir, "b", "beta.test");
        int port = freePort();
        startSni(tempDir, port, "", "alpha.test", a, "beta.test", b);
        assertThrows(Exception.class, () -> servedFingerprint(port, "gamma.test"),
                "an unknown SNI hostname must be REFUSED, never served a default cert");
    }

    @Test
    void sniNoHostnameGetsTheFirstCertificate(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "a", "alpha.test");
        PemPair b = generatePemFor(tempDir, "b", "beta.test");
        int port = freePort();
        startSni(tempDir, port, "", "alpha.test", a, "beta.test", b);
        assertEquals(fingerprintOf(tempDir, a), servedFingerprint(port, null),
                "a client without SNI gets the FIRST configured certificate (documented default)");
    }

    // ── mTLS ────────────────────────────────────────────────────────────

    private String getWith(javax.net.ssl.SSLSocketFactory factory, int port) throws Exception {
        try (Socket s = factory.createSocket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            out.write(("GET /hello HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            return new String(s.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void mtlsServesClientsWithAValidCertificateAndRefusesTheRestOnJs(@TempDir Path tempDir) throws Exception {
        MtlsPemSupport.Mtls m = MtlsPemSupport.build(tempDir.resolve("pems"));
        int port = freePort();
        String src = "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello JS mTLS\" }\n"
                + "    app.listenSecureMtls(" + port + ", \""
                + TlsTestSupport.kofLiteral(m.serverCertPem()) + "\", \""
                + TlsTestSupport.kofLiteral(m.serverKeyPem()) + "\", \""
                + TlsTestSupport.kofLiteral(m.clientCaPem()) + "\")\n"
                + "}\n";
        runJsServer(tempDir, port, src, "mtls");
        String ok = getWith(m.clientContext().getSocketFactory(), port);
        assertTrue(ok.contains("200") && ok.contains("Hello JS mTLS"),
                "a client with a CA-signed cert is served: " + ok);

        javax.net.ssl.SSLSocketFactory noCert = TlsTrustAllSupport.insecureFactory();
        String refused;
        try {
            refused = getWith(noCert, port);
        } catch (Exception e) {
            refused = ""; // a handshake failure is the expected refusal
        }
        assertFalse(refused.contains("Hello JS mTLS"),
                "a client without a client certificate must never be served: " + refused);
    }

    // ── reloadTls (atomic swap + WEB007 failure) ────────────────────────

    private javax.net.ssl.SSLSocket openTlsConnection(int port) throws Exception {
        javax.net.ssl.SSLSocketFactory factory = TlsTrustAllSupport.insecureFactory();
        Socket plain = new Socket("127.0.0.1", port);
        javax.net.ssl.SSLSocket socket =
                (javax.net.ssl.SSLSocket) factory.createSocket(plain, "127.0.0.1", port, true);
        socket.setSoTimeout(5000);
        socket.startHandshake();
        return socket;
    }

    @Test
    void reloadSwapsTheCertificateAtomicallyOnJs(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "a", "alpha.test");
        PemPair b = generatePemFor(tempDir, "b", "beta.test");
        int port = freePort();
        String src = "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello PEM JS\" }\n"
                + "    app.post(\"/reload\") { app.reloadTls(\""
                + kofLiteral(b.certPem()) + "\", \"" + kofLiteral(b.keyPem())
                + "\"); return \"reloaded\" }\n"
                + "    app.listenSecure(" + port + ", \"" + kofLiteral(a.certPem())
                + "\", \"" + kofLiteral(a.keyPem()) + "\")\n"
                + "}\n";
        runJsServer(tempDir, port, src, "reload");
        javax.net.ssl.SSLSocket oldConn = openTlsConnection(port);
        assertEquals(fingerprintOf(tempDir, a), servedFingerprint(port, null), "before reload: A");
        String r = httpsRequest(port, "POST /reload HTTP/1.1\r\nHost: x\r\nContent-Length: 0\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), "reload: " + r);
        assertEquals("reloaded", bodyOf(r).trim(), r);
        assertEquals(fingerprintOf(tempDir, b), servedFingerprint(port, null),
                "after reload: NEW connections must present B");
        oldConn.getOutputStream().write("GET /hello HTTP/1.1\r\nHost: x\r\n\r\n"
                .getBytes(StandardCharsets.UTF_8));
        oldConn.getOutputStream().flush();
        byte[] buf = new byte[4096];
        int n = oldConn.getInputStream().read(buf);
        String resp = new String(buf, 0, Math.max(n, 0), StandardCharsets.UTF_8);
        assertTrue(resp.startsWith("HTTP/1.1 200"), "in-flight connection must still complete: " + resp);
        oldConn.close();
    }

    @Test
    void reloadFailureKeepsServingAndReportsOnJs(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "a", "alpha.test");
        int port = freePort();
        String src = "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello PEM JS\" }\n"
                + "    app.get(\"/reload-bad\") {\n"
                + "        var out = \"ok\"\n"
                + "        try { app.reloadTls(\"not-a-pem\", \"not-a-key\") }\n"
                + "        catch (String e) { out = \"caught: \" + e }\n"
                + "        return out\n"
                + "    }\n"
                + "    app.listenSecure(" + port + ", \"" + kofLiteral(a.certPem())
                + "\", \"" + kofLiteral(a.keyPem()) + "\")\n"
                + "}\n";
        runJsServer(tempDir, port, src, "reload-bad");
        String r = httpsRequest(port, "GET /reload-bad HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), "the route catches the failure: " + r);
        assertTrue(bodyOf(r).contains("WEB007"), "the failure REPORTS a named diagnostic: " + bodyOf(r));
        assertEquals(fingerprintOf(tempDir, a), servedFingerprint(port, null),
                "a failed reload must keep serving the OLD certificate");
    }

    @Test
    void sniReloadSwapsTheWholeMapOnJs(@TempDir Path tempDir) throws Exception {
        PemPair a = generatePemFor(tempDir, "a", "alpha.test");
        PemPair b = generatePemFor(tempDir, "b", "beta.test");
        PemPair c = generatePemFor(tempDir, "c", "charlie.test");
        int port = freePort();
        String reloadRoute = "    app.post(\"/reload\") { app.reloadTls(listOf(\n"
                + "        secureHost(\"charlie.test\", \"" + kofLiteral(c.certPem())
                + "\", \"" + kofLiteral(c.keyPem()) + "\")\n"
                + "    )); return \"reloaded\" }";
        startSni(tempDir, port, reloadRoute, "alpha.test", a, "beta.test", b);
        assertEquals(fingerprintOf(tempDir, a), servedFingerprint(port, "alpha.test"));
        assertEquals(fingerprintOf(tempDir, b), servedFingerprint(port, "beta.test"));
        String r = httpsRequest(port, "POST /reload HTTP/1.1\r\nHost: x\r\nContent-Length: 0\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), "sni reload: " + r);
        assertEquals("reloaded", bodyOf(r).trim(), r);
        assertEquals(fingerprintOf(tempDir, c), servedFingerprint(port, "charlie.test"),
                "the SNI map is swapped whole: charlie now served");
        assertThrows(Exception.class, () -> servedFingerprint(port, "alpha.test"),
                "a host removed by the reload is refused");
    }
}
