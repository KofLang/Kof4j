package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1239 item 3 — a per-app body limit on the JVM web runtime:
 * {@code app.configure("maxBodyBytes", n)} refuses a request whose
 * Content-Length exceeds n with {@code 413 Payload Too Large} and closes the
 * connection WITHOUT reading the body into memory. Without the limit (0,
 * the default) the previous behavior is unchanged.
 */
class WebBodyLimitE2ETest extends ServerProcessSupport {

    private static final String JAVA_BIN = Path.of(
            System.getProperty("java.home"), "bin", "java").toString();

    private final CompilerDriver driver = new CompilerDriver();

    private static int freePort() throws java.io.IOException {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    private String post(int port, String body) throws Exception {
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            byte[] b = body.getBytes(StandardCharsets.UTF_8);
            OutputStream out = s.getOutputStream();
            out.write(("POST /echo HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n"
                    + "Content-Length: " + b.length + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
            out.write(b);
            out.flush();
            return new String(s.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void awaitPort(int port) throws Exception {
        long deadline = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < deadline) {
            try (Socket s = new Socket("127.0.0.1", port)) {
                return;
            } catch (java.io.IOException e) {
                Thread.sleep(100);
            }
        }
        throw new IllegalStateException("server did not bind " + port);
    }

    private void start(Path tmp, String configureLine) throws Exception {
        int port = freePort();
        Path src = tmp.resolve("App.kf");
        Files.writeString(src, """
                main() {
                    var app = web.app()
                    app.post("/echo") { return "len=" + body().length }
                    CONFIGURE
                    app.listen(PORT)
                }
                """.replace("CONFIGURE", configureLine).replace("PORT", String.valueOf(port)));
        Path out = tmp.resolve("classes");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        serverProcess = new ProcessBuilder(JAVA_BIN, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        awaitPort(port);
        currentPort = port;
    }

    private int currentPort;

    @Test
    void bodyOverTheLimitIsRefusedWith413(@TempDir Path tmp) throws Exception {
        start(tmp, "app.configure(\"maxBodyBytes\", 64)");
        String ok = post(currentPort, "x".repeat(10));
        assertTrue(ok.contains("200") && ok.contains("len=10"), "small body accepted: " + ok);

        String refused = post(currentPort, "y".repeat(200));
        assertTrue(refused.contains("413 Payload Too Large"),
                "a body over the limit gets 413: " + refused);
    }

    @Test
    void withoutTheLimitTheOldBehaviorIsUnchanged(@TempDir Path tmp) throws Exception {
        start(tmp, "");
        String ok = post(currentPort, "z".repeat(20000));
        assertTrue(ok.contains("200") && ok.contains("len=20000"),
                "without maxBodyBytes a 20k body is still accepted: " + ok);
    }
}
