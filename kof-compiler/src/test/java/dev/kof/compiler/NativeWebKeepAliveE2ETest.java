package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1159 — keep-alive on the native x86-64 kof.web server: the connection
 * stays open for the next request when the client asks for it (RFC 9112 §9.3,
 * the same contract as JVM/JS): HTTP/1.1 is persistent unless
 * "Connection: close"; HTTP/1.0 only with "Connection: keep-alive"; the
 * response mirrors the request's Connection header. A read timeout (5s) keeps
 * an idle persistent client from stalling the accept loop.
 */
class NativeWebKeepAliveE2ETest extends ServerProcessSupport {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SERVER = """
            main() {
                var app = web.app()
                app.get("/a") { return "A" }
                app.get("/b") { return "B" }
                app.post("/echo") { return "got: " + body() }
                app.listen(PORT)
            }
            """;

    private int start(Path dir) throws Exception {
        int port;
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) { port = s.getLocalPort(); }
        Path src = dir.resolve("App.kf");
        Files.writeString(src, SERVER.replace("PORT", String.valueOf(port)));
        CompilationResult r = driver.compile(src, dir.resolve("classes"), Target.NATIVE);
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        serverProcess = new ProcessBuilder(dir.resolve("classes/Default/Main").toString())
                .redirectErrorStream(true).start();
        TestServerFixture.awaitListening(serverProcess, port, 100, 50);
        return port;
    }

    /** Reads one response (headers + Content-Length body) from the stream. */
    private static String readResponse(BufferedReader in) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        int cl = 0;
        while ((line = in.readLine()) != null) {
            sb.append(line).append("\n");
            if (line.toLowerCase().startsWith("content-length:")) {
                cl = Integer.parseInt(line.substring(line.indexOf(':') + 1).trim());
            }
            if (line.isEmpty()) break;
        }
        char[] body = new char[cl];
        int got = 0;
        while (got < cl) {
            int n = in.read(body, got, cl - got);
            if (n < 0) break;
            got += n;
        }
        sb.append(new String(body, 0, got));
        return sb.toString();
    }

    @Test
    void twoRequestsOnOnePersistentConnection(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            out.write("GET /a HTTP/1.1\r\nHost: x\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r1 = readResponse(in);
            assertTrue(r1.contains("200"), "first response: " + r1);
            assertTrue(r1.toLowerCase().contains("connection: keep-alive"),
                    "HTTP/1.1 without Connection: close is persistent: " + r1);
            assertTrue(r1.endsWith("A"), "first body: " + r1);

            out.write("GET /b HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r2 = readResponse(in);
            assertTrue(r2.contains("200"), "second response on the SAME connection: " + r2);
            assertTrue(r2.toLowerCase().contains("connection: close"),
                    "Connection: close is mirrored: " + r2);
            assertTrue(r2.endsWith("B"), "second body: " + r2);
        }
    }

    @Test
    void http10WithoutKeepAliveClosesAnd404StaysPersistent(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            out.write("GET /a HTTP/1.0\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r = readResponse(in);
            assertTrue(r.toLowerCase().contains("connection: close"),
                    "HTTP/1.0 without keep-alive closes: " + r);
        }
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            out.write("GET /nope HTTP/1.1\r\nHost: x\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r1 = readResponse(in);
            assertTrue(r1.contains("404"), "missing route: " + r1);
            assertTrue(r1.toLowerCase().contains("connection: keep-alive"),
                    "a 404 on HTTP/1.1 also stays persistent: " + r1);
            out.write("GET /b HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r2 = readResponse(in);
            assertTrue(r2.contains("200") && r2.endsWith("B"),
                    "the next request is served on the same connection: " + r2);
        }
    }

    @Test
    void pipelinedRequestsInOneWriteAreServedInOrder(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            // Both requests in ONE write: the server reads them together and must
            // serve the second from the leftover of the same read.
            String both = "GET /a HTTP/1.1\r\nHost: x\r\n\r\n"
                    + "GET /b HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n";
            out.write(both.getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r1 = readResponse(in);
            String r2 = readResponse(in);
            assertTrue(r1.contains("200") && r1.endsWith("A"),
                    "first pipelined response: " + r1);
            assertTrue(r2.contains("200") && r2.endsWith("B"),
                    "second pipelined response: " + r2);
        }
    }

    @Test
    void pipelinedPostWithBodyThenGet(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            String body = "hello";
            String both = "POST /echo HTTP/1.1\r\nHost: x\r\nContent-Length: " + body.length() + "\r\n\r\n"
                    + body
                    + "GET /b HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n";
            out.write(both.getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r1 = readResponse(in);
            String r2 = readResponse(in);
            assertTrue(r1.contains("200") && r1.endsWith("got: hello"),
                    "the POST body ends at Content-Length, not at the next request: " + r1);
            assertTrue(r2.contains("200") && r2.endsWith("B"),
                    "the GET after the POST body is served: " + r2);
        }
    }
}
