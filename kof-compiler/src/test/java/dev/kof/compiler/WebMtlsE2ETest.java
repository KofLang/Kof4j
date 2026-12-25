package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1239 item 2 — mutual TLS on the JVM web server: the additive
 * {@code app.listenSecureMtls(port, certPem, keyPem, clientCaPem)} (and the
 * host-bound overload) requires a client certificate signed by the configured
 * CA. A client with a valid cert gets the response; a client without one fails
 * the handshake (never served). Also proves the host overload binds 127.0.0.1.
 */
class WebMtlsE2ETest extends ServerProcessSupport {

    private static final String JAVA_BIN = Path.of(
            System.getProperty("java.home"), "bin", "java").toString();

    private final CompilerDriver driver = new CompilerDriver();

    private static int freePort() throws IOException {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    private String get(javax.net.ssl.SSLSocketFactory factory, int port) throws Exception {
        try (Socket s = factory.createSocket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            out.write(("GET /hello HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            return new String(s.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void awaitPort(int port) throws Exception {
        long deadline = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < deadline) {
            try (Socket s = new Socket("127.0.0.1", port)) {
                return;
            } catch (IOException e) {
                if (serverProcess != null && !serverProcess.isAlive()) {
                    String err = new String(serverProcess.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    throw new IllegalStateException("server exited before binding " + port + ":\n" + err);
                }
                Thread.sleep(100);
            }
        }
        throw new IllegalStateException("server did not bind " + port);
    }

    @Test
    void mtlsServesClientsWithAValidCertificateAndRefusesTheRest(@TempDir Path tmp) throws Exception {
        MtlsPemSupport.Mtls m = MtlsPemSupport.build(tmp.resolve("pems"));
        int port = freePort();
        Path src = tmp.resolve("App.kf");
        Files.writeString(src, """
                main() {
                    var app = web.app()
                    app.get("/hello") { return "Hello mTLS" }
                    app.listenSecureMtls(PORT, "CERT", "KEY", "CA")
                }
                """.replace("PORT", String.valueOf(port))
                .replace("\"CERT\"", "\"" + MtlsPemSupport.kofLiteral(m.serverCertPem()) + "\"")
                .replace("\"KEY\"", "\"" + MtlsPemSupport.kofLiteral(m.serverKeyPem()) + "\"")
                .replace("\"CA\"", "\"" + MtlsPemSupport.kofLiteral(m.clientCaPem()) + "\""));
        Path out = tmp.resolve("classes");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "mTLS compile: " + r.diagnostics().getDiagnostics());
        serverProcess = new ProcessBuilder(JAVA_BIN, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        awaitPort(port);

        String ok = get(m.clientContext().getSocketFactory(), port);
        assertTrue(ok.contains("200") && ok.contains("Hello mTLS"),
                "a client with a CA-signed cert is served: " + ok);

        // a plain (no client cert) TLS client must be refused: the handshake
        // fails and the server closes — never the handler's response
        javax.net.ssl.SSLSocketFactory noCert = TlsTrustAllSupport.insecureFactory();
        String refused;
        try {
            refused = get(noCert, port);
        } catch (Exception e) {
            refused = "";  // a handshake failure is the expected refusal
        }
        assertTrue(!refused.contains("Hello mTLS"),
                "a client without a client certificate must never be served: " + refused);
    }

    @Test
    void mtlsHostOverloadBindsLoopback(@TempDir Path tmp) throws Exception {
        MtlsPemSupport.Mtls m = MtlsPemSupport.build(tmp.resolve("pems2"));
        int port = freePort();
        Path src = tmp.resolve("App.kf");
        Files.writeString(src, """
                main() {
                    var app = web.app()
                    app.get("/hello") { return "Hello mTLS host" }
                    app.listenSecureMtls("127.0.0.1", PORT, "CERT", "KEY", "CA")
                }
                """.replace("PORT", String.valueOf(port))
                .replace("\"CERT\"", "\"" + MtlsPemSupport.kofLiteral(m.serverCertPem()) + "\"")
                .replace("\"KEY\"", "\"" + MtlsPemSupport.kofLiteral(m.serverKeyPem()) + "\"")
                .replace("\"CA\"", "\"" + MtlsPemSupport.kofLiteral(m.clientCaPem()) + "\""));
        Path out = tmp.resolve("classes2");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "mTLS host compile: " + r.diagnostics().getDiagnostics());
        serverProcess = new ProcessBuilder(JAVA_BIN, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        awaitPort(port);
        String ok = get(m.clientContext().getSocketFactory(), port);
        assertTrue(ok.contains("Hello mTLS host"), "loopback mTLS host server answers: " + ok);
    }

    @Test
    void mtlsIsRefusedHonestlyOnNative(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("N.kf");
        Files.writeString(src, """
                main() {
                    var app = web.app()
                    app.listenSecureMtls(8443, "c", "k", "ca")
                }
                """);
        CompilationResult r = driver.compile(src, tmp.resolve("native"), Target.NATIVE);
        assertTrue(!r.success() && r.diagnostics().getDiagnostics().toString().contains("WEB002"),
                "Native refuses listenSecureMtls with WEB002: " + r.diagnostics().getDiagnostics());
    }
}
