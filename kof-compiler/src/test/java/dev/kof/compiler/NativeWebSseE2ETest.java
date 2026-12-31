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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1159 — app.sse on the native x86-64 kof.web server: route kind=1
 * (method ignored in the match, the JVM RouteKind contract), 200
 * text/event-stream head, handler-scoped `sse.send` / `sse.event` / `sse()`
 * frames and the open state of the connection (close/isOpen).
 */
class NativeWebSseE2ETest extends ServerProcessSupport {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String SERVER = """
            main() {
                var app = web.app()
                app.get("/hello") { return "Hello SSE" }
                app.sse("/events") {
                    sse.send("hello")
                }
                app.sse("/named") {
                    sse.event("tick", "hello")
                }
                app.sse("/multi") {
                    sse.send("one")
                    sse.send("two")
                    sse.send("three")
                }
                app.sse("/lines") {
                    sse.send("line1\\nline2")
                }
                app.sse("/query") {
                    sse.send("client-" + query("client"))
                }
                app.sse("/state") {
                    if (sse.isOpen()) {
                        sse.send("open")
                    }
                    sse.close()
                    if (sse.isOpen()) {
                        sse.send("still")
                    } else {
                        sse.send("closed")
                    }
                }
                app.sse("/fn") {
                    sse("via-fn")
                }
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

    private static final class SseClient implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader in;
        final String status;
        final List<String> headers;

        SseClient(int port, String method, String pathAndQuery) throws IOException {
            socket = new Socket("127.0.0.1", port);
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write((method + " " + pathAndQuery + " HTTP/1.1\r\n"
                    + "Host: 127.0.0.1\r\n"
                    + "Accept: text/event-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
            in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
            status = in.readLine();
            headers = new ArrayList<>();
            String line;
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                headers.add(line);
            }
        }

        String header(String name) {
            for (String line : headers) {
                int colon = line.indexOf(':');
                if (colon > 0 && line.substring(0, colon).trim().equalsIgnoreCase(name)) {
                    return line.substring(colon + 1).trim();
                }
            }
            return null;
        }

        String readEvent() throws IOException {
            StringBuilder frame = new StringBuilder();
            while (true) {
                String line = in.readLine();
                if (line == null) {
                    throw new IOException("SSE stream closed before event terminator");
                }
                if (line.isEmpty()) return frame.toString();
                if (frame.length() > 0) frame.append('\n');
                frame.append(line);
            }
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }

    private SseClient connect(int port, String pathAndQuery) throws IOException {
        return new SseClient(port, "GET", pathAndQuery);
    }

    private void assertSseHeaders(SseClient client) {
        assertEquals("HTTP/1.1 200 OK", client.status);
        assertEquals("text/event-stream", client.header("Content-Type"));
        assertEquals("no-cache", client.header("Cache-Control"));
        assertEquals("keep-alive", client.header("Connection"));
        assertEquals("no", client.header("X-Accel-Buffering"));
    }

    @Test
    void sseRoutesServeFramesAndHeaders(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (SseClient c = connect(port, "/events")) {
            assertSseHeaders(c);
            assertEquals("data: hello", c.readEvent());
        }
        try (SseClient c = connect(port, "/named")) {
            assertSseHeaders(c);
            assertEquals("event: tick\ndata: hello", c.readEvent());
        }
        try (SseClient c = connect(port, "/multi")) {
            assertSseHeaders(c);
            assertEquals("data: one", c.readEvent());
            assertEquals("data: two", c.readEvent());
            assertEquals("data: three", c.readEvent());
        }
        try (SseClient c = connect(port, "/lines")) {
            assertSseHeaders(c);
            assertEquals("data: line1\ndata: line2", c.readEvent());
        }
        try (SseClient c = connect(port, "/fn")) {
            assertSseHeaders(c);
            assertEquals("data: via-fn", c.readEvent());
        }
    }

    @Test
    void sseRouteMatchesAnyMethodAndKeepsQueryContext(@TempDir Path dir) throws Exception {
        int port = start(dir);
        // JVM RouteKind contract: an SSE route ignores the request method.
        try (SseClient c = new SseClient(port, "POST", "/events")) {
            assertSseHeaders(c);
            assertEquals("data: hello", c.readEvent());
        }
        try (SseClient c = connect(port, "/query?client=7")) {
            assertSseHeaders(c);
            assertEquals("data: client-7", c.readEvent());
        }
    }

    @Test
    void sseCloseStopsFramesAndIsOpenFlips(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (SseClient c = connect(port, "/state")) {
            assertSseHeaders(c);
            // isOpen() true before close → first frame; after close() the
            // second send is a no-op (the JVM SseConnection contract).
            assertEquals("data: open", c.readEvent());
            assertNull(c.in.readLine(), "closed stream emits no further frame");
        }
    }

    @Test
    void httpRouteStillServedAfterSseConnection(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (SseClient c = connect(port, "/events")) {
            assertSseHeaders(c);
            assertEquals("data: hello", c.readEvent());
        }
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10000);
            OutputStream out = s.getOutputStream();
            out.write("GET /hello HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n"
                    .getBytes(StandardCharsets.UTF_8));
            out.flush();
            String r = new String(TestServerFixture.readResponseBytes(s.getInputStream()),
                    StandardCharsets.UTF_8);
            assertTrue(r.contains("200"), r);
            assertTrue(r.contains("Hello SSE"), r);
        }
    }
}
