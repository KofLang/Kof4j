package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static dev.kof.compiler.TlsTestSupport.*;

/**
 * D-JS-WEB-TLS-WS (maintainer 25/12, issue #1158): TLS on the KofJS web
 * server — {@code app.listenSecure(port)} (self-signed, via keytool like the
 * JVM) and {@code app.listenSecure(port, certPem, keyPem)} (the user's own
 * PKCS#8 PEM pair). The KofJS server is now the raw-socket
 * {@code dev.kof.runtime.KofJsWebServer} over the same main-thread pump;
 * the SSLContext builders live in {@code dev.kof.runtime.KofJsWebTls}.
 */
class KofWebTlsJsE2ETest {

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

    private void startJs(Path outDir, int port, String threadName) throws Exception {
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
            try (javax.net.ssl.SSLSocket probe = (javax.net.ssl.SSLSocket)
                    TlsTrustAllSupport.insecureFactory().createSocket("localhost", port)) {
                probe.setSoTimeout(200);
                probe.startHandshake();
                return true;
            }
        });
        assertTrue(listening, "server TLS JS não abriu a porta " + port
                + " | stderr: " + serverErr.toString(StandardCharsets.UTF_8));
    }

    private String httpsRequest(int port, String raw) throws IOException {
        try (javax.net.ssl.SSLSocket socket = (javax.net.ssl.SSLSocket)
                TlsTrustAllSupport.insecureFactory().createSocket("localhost", port)) {
            socket.setSoTimeout(5000);
            socket.startHandshake();
            OutputStream out = socket.getOutputStream();
            out.write(raw.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return TestServerFixture.readResponse(socket.getInputStream());
        }
    }

    private static String bodyOf(String rawResponse) {
        int idx = rawResponse.indexOf("\r\n\r\n");
        return idx >= 0 ? rawResponse.substring(idx + 4) : rawResponse;
    }

    @Test
    void selfSignedListenSecureServesHttps(@TempDir Path tempDir) throws Exception {
        int port = freePort();
        Path source = tempDir.resolve("App.kf");
        Files.writeString(source, """
                main() {
                    var app = web.app()
                    app.get("/hello") { return "Hello JS TLS" }
                    app.listenSecure(PORT)
                }
                """.replace("PORT", String.valueOf(port)));
        Path outDir = tempDir.resolve("out");
        CompilationResult result = driver.compile(source, outDir, Target.JS);
        assertTrue(result.success(), "compilação JS TLS deve suceder: "
                + result.diagnostics().getDiagnostics());
        startJs(outDir, port, "kof-web-js-tls");
        String r = httpsRequest(port, "GET /hello HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), r);
        assertEquals("Hello JS TLS", bodyOf(r).trim(), r);
    }

    @Test
    void ownPemListenSecureServesHttps(@TempDir Path tempDir) throws Exception {
        PemPair pem = generatePem(tempDir);
        int port = freePort();
        Path source = tempDir.resolve("App.kf");
        Files.writeString(source, "main() {\n"
                + "    var app = web.app()\n"
                + "    app.get(\"/hello\") { return \"Hello JS PEM\" }\n"
                + "    app.listenSecure(" + port + ", \""
                + kofLiteral(pem.certPem()) + "\", \"" + kofLiteral(pem.keyPem()) + "\")\n"
                + "}\n");
        Path outDir = tempDir.resolve("out");
        CompilationResult result = driver.compile(source, outDir, Target.JS);
        assertTrue(result.success(), "compilação JS PEM TLS deve suceder: "
                + result.diagnostics().getDiagnostics());
        startJs(outDir, port, "kof-web-js-tls-pem");
        String r = httpsRequest(port, "GET /hello HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), r);
        assertEquals("Hello JS PEM", bodyOf(r).trim(), r);
    }
}
