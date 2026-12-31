package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * #1158 (D-JS-WEB-TLS-WS): WebSocket on the KofJS server — RFC 6455 handshake
 * and frame codec over {@code KofJsWebServer}/{@code KofJsWsConnection}, plus
 * the {@code app.ws} route and {@code wsMessage()}/{@code wsSend()} context fns
 * dispatched by the single-threaded JS pump.
 */
class KofWebWsJsE2ETest extends WsFrameSupport {

    private final CompilerDriver driver = new CompilerDriver();
    private Thread serverThread;

    private static final String VALID_HEADERS = "Upgrade: websocket\r\n"
            + "Connection: Upgrade\r\n"
            + "Sec-WebSocket-Version: 13\r\n"
            + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n";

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

    private int startServer(Path tempDir, String kofSource) throws Exception {
        int port = freePort();
        Path sourceFile = tempDir.resolve("App.kf");
        Files.writeString(sourceFile, kofSource.replace("PORT", String.valueOf(port)));
        Path outDir = tempDir.resolve("out-" + System.nanoTime());
        CompilationResult result = driver.compile(sourceFile, outDir, Target.JS);
        assertTrue(result.success(), "JS compilation should succeed: "
                + result.diagnostics().getDiagnostics());
        Path entry = findJsEntry(outDir);
        java.io.ByteArrayOutputStream serverErr = new java.io.ByteArrayOutputStream();
        serverThread = new Thread(() -> {
            try {
                dev.kof.runtime.KofJsRunner.run(entry,
                        java.io.OutputStream.nullOutputStream(),
                        InputStream.nullInputStream(), serverErr);
            } catch (Exception ignored) {
            }
        }, "kof-ws-js-" + port);
        serverThread.setDaemon(true);
        serverThread.start();
        boolean listening = TestServerFixture.awaitPort(port, 100, 100);
        assertTrue(listening, "JS server did not open port " + port
                + " | stderr: " + serverErr.toString(StandardCharsets.UTF_8));
        return port;
    }

    private int freePort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0)) {
            return probe.getLocalPort();
        }
    }

    private String request(int port, String raw) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write(raw.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return TestServerFixture.readResponse(socket.getInputStream());
        }
    }

    private static final class WsResponse implements AutoCloseable {
        private final Socket socket;
        private final String status;
        private final List<String> headers;
        private final BufferedReader reader;

        WsResponse(Socket socket, String status, List<String> headers, BufferedReader reader) {
            this.socket = socket;
            this.status = status;
            this.headers = headers;
            this.reader = reader;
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

        @Override
        public void close() throws IOException {
            reader.close();
            socket.close();
        }
    }

    private WsResponse handshake(int port, String extraHeaders) throws IOException {
        return handshakePath(port, "/ws", extraHeaders);
    }

    private WsResponse handshakePath(int port, String path, String extraHeaders) throws IOException {
        Socket socket = new Socket("127.0.0.1", port);
        socket.setSoTimeout(5000);
        OutputStream out = socket.getOutputStream();
        out.write(("GET " + path + " HTTP/1.1\r\nHost: x\r\n"
                + extraHeaders
                + "\r\n").getBytes(StandardCharsets.UTF_8));
        out.flush();
        BufferedReader in = new BufferedReader(new InputStreamReader(
                socket.getInputStream(), StandardCharsets.UTF_8));
        String status = in.readLine();
        List<String> headers = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            headers.add(line);
        }
        return new WsResponse(socket, status, headers, in);
    }

    private String wsApp() {
        return """
                main() {
                    var app = web.app()
                    app.ws("/ws") { return "x" }
                    app.listen(PORT)
                }
                """;
    }

    private static void writeOversizedFrameHeader(OutputStream out) throws IOException {
        byte[] frame = new byte[14];
        frame[0] = (byte) 0x82;
        frame[1] = (byte) (0x80 | 127);
        long len = (1L << 20) + 1;
        for (int i = 0; i < 8; i++) {
            frame[2 + i] = (byte) ((len >> (56 - i * 8)) & 0xFF);
        }
        System.arraycopy(MASK, 0, frame, 10, 4);
        out.write(frame);
        out.flush();
    }

    private static byte[] readServerFrame(InputStream in) throws IOException {
        byte[] header = new byte[10];
        readFully(in, header, 0, 2);
        long len = header[1] & 0x7F;
        int headerLen = 2;
        if (len == 126) {
            readFully(in, header, 2, 2);
            len = ((header[2] & 0xFF) << 8) | (header[3] & 0xFF);
            headerLen = 4;
        } else if (len == 127) {
            readFully(in, header, 2, 8);
            len = 0;
            for (int i = 0; i < 8; i++) {
                len = (len << 8) | (header[2 + i] & 0xFF);
            }
            headerLen = 10;
        }
        byte[] payload = new byte[(int) len];
        readFully(in, payload, 0, payload.length);
        byte[] frame = new byte[headerLen + payload.length];
        System.arraycopy(header, 0, frame, 0, headerLen);
        System.arraycopy(payload, 0, frame, headerLen, payload.length);
        return frame;
    }

    private static byte[] framePayload(byte[] frame) {
        long len = frame[1] & 0x7F;
        int offset;
        if (len == 126) {
            len = ((frame[2] & 0xFF) << 8) | (frame[3] & 0xFF);
            offset = 4;
        } else if (len == 127) {
            len = 0;
            for (int i = 0; i < 8; i++) {
                len = (len << 8) | (frame[2 + i] & 0xFF);
            }
            offset = 10;
        } else {
            offset = 2;
        }
        return Arrays.copyOfRange(frame, offset, offset + (int) len);
    }

    private static int closeCode(byte[] payload) {
        return ((payload[0] & 0xFF) << 8) | (payload[1] & 0xFF);
    }

    @Test
    void handshake_101_with_correct_accept_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        try (WsResponse response = handshake(port, VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", response.status);
            assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=",
                    response.header("Sec-WebSocket-Accept"));
        }
    }

    @Test
    void handshake_rejects_missing_key_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        String response = request(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + "Upgrade: websocket\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "\r\n");
        assertTrue(response.startsWith("HTTP/1.1 400 Bad Request"), response);
    }

    @Test
    void handshake_rejects_old_version_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        String response = request(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + VALID_HEADERS.replace("Version: 13", "Version: 8")
                + "\r\n");
        assertTrue(response.startsWith("HTTP/1.1 400 Bad Request"), response);
    }

    @Test
    void handshake_rejects_no_upgrade_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        String response = request(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n"
                + "\r\n");
        assertTrue(response.startsWith("HTTP/1.1 400 Bad Request"), response);
    }

    @Test
    void handshake_rejects_no_connection_upgrade_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        String response = request(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + "Upgrade: websocket\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n"
                + "\r\n");
        assertTrue(response.startsWith("HTTP/1.1 400 Bad Request"), response);
    }

    @Test
    void handshake_keeps_socket_open_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        try (WsResponse response = handshake(port, VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", response.status);
            response.socket.setSoTimeout(300);
            assertThrows(java.net.SocketTimeoutException.class,
                    () -> response.socket.getInputStream().read());
            assertTrue(serverThread.isAlive());
            assertFalse(response.socket.isClosed());
        }
    }

    @Test
    void handshake_accepts_comma_separated_connection_tokens_on_js(@TempDir Path tempDir) throws Exception {
        String headers = "Upgrade: websocket\r\n"
                + "Connection: keep-alive, Upgrade\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n";
        int port = startServer(tempDir, wsApp());
        try (WsResponse response = handshake(port, headers)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", response.status);
            assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", response.header("Sec-WebSocket-Accept"));
        }
    }

    @Test
    void handshake_alongside_http_and_sse_on_js(@TempDir Path tempDir) throws Exception {
        String app = """
                main() {
                    var app = web.app()
                    app.get("/hello") { return "Hello WS" }
                    app.sse("/events") { sse.send("hello") }
                    app.ws("/ws") { return "x" }
                    app.listen(PORT)
                }
                """;
        int port = startServer(tempDir, app);
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            socket.getOutputStream().write("GET /hello HTTP/1.1\r\nHost: x\r\n\r\n"
                    .getBytes(StandardCharsets.UTF_8));
            socket.getOutputStream().flush();
            String http = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(http.startsWith("HTTP/1.1 200 OK"), http);
            assertTrue(http.contains("Hello WS"), http);
        }
        String sse = request(port, "GET /events HTTP/1.1\r\nHost: x\r\n"
                + "Accept: text/event-stream\r\n\r\n");
        assertTrue(sse.startsWith("HTTP/1.1 200 OK"), sse);
        assertTrue(sse.contains("data: hello"), sse);
        try (WsResponse ws = handshake(port, VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", ws.status);
            assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=",
                    ws.header("Sec-WebSocket-Accept"));
        }
    }

    @Test
    void ws_ping_pong_e2e_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        try (WsResponse response = handshake(port, VALID_HEADERS)) {
            byte[] payload = "pong-me".getBytes(StandardCharsets.UTF_8);
            writeMaskedFrame(response.socket.getOutputStream(), 0x9, payload);
            byte[] frame = readServerFrame(response.socket.getInputStream());
            assertEquals(0x8A, frame[0] & 0xFF);
            assertEquals(0, frame[1] & 0x80);
            assertArrayEquals(payload, framePayload(frame));
        }
    }

    @Test
    void ws_close_e2e_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        try (WsResponse response = handshake(port, VALID_HEADERS)) {
            byte[] close = {0x03, (byte) 0xE8};
            writeMaskedFrame(response.socket.getOutputStream(), 0x8, close);
            byte[] frame = readServerFrame(response.socket.getInputStream());
            assertEquals(0x88, frame[0] & 0xFF);
            assertEquals(0, frame[1] & 0x80);
            assertEquals(1000, closeCode(framePayload(frame)));
            assertEquals(-1, response.socket.getInputStream().read());
        }
    }

    @Test
    void ws_rejects_oversized_frame_e2e_on_js(@TempDir Path tempDir) throws Exception {
        int port = startServer(tempDir, wsApp());
        try (WsResponse response = handshake(port, VALID_HEADERS)) {
            writeOversizedFrameHeader(response.socket.getOutputStream());
            byte[] frame = readServerFrame(response.socket.getInputStream());
            assertEquals(0x88, frame[0] & 0xFF);
            assertEquals(0, frame[1] & 0x80);
            assertEquals(1009, closeCode(framePayload(frame)));
        }
    }

    @Test
    void ws_text_echo_roundtrip_via_handler(@TempDir Path tempDir) throws Exception {
        String app = """
                main() {
                    var app = web.app()
                    app.ws("/ws") {
                        wsSend("echo:" + wsMessage())
                    }
                    app.listen(PORT)
                }
                """;
        int port = startServer(tempDir, app);
        try (WsResponse response = handshake(port, VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", response.status);
            writeMaskedFrame(response.socket.getOutputStream(), 0x1,
                    "hello".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("echo:hello".getBytes(StandardCharsets.UTF_8),
                    framePayload(readServerFrame(response.socket.getInputStream())));
            writeMaskedFrame(response.socket.getOutputStream(), 0x1,
                    "world".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("echo:world".getBytes(StandardCharsets.UTF_8),
                    framePayload(readServerFrame(response.socket.getInputStream())));
        }
    }

    @Test
    void ws_handler_keeps_the_request_context(@TempDir Path tempDir) throws Exception {
        String app = """
                main() {
                    var app = web.app()
                    app.ws("/rooms/:room") {
                        wsSend("room=" + param("room") + ":" + wsMessage())
                    }
                    app.listen(PORT)
                }
                """;
        int port = startServer(tempDir, app);
        try (WsResponse response = handshakePath(port, "/rooms/42", VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", response.status);
            writeMaskedFrame(response.socket.getOutputStream(), 0x1,
                    "hi".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("room=42:hi".getBytes(StandardCharsets.UTF_8),
                    framePayload(readServerFrame(response.socket.getInputStream())));
        }
    }
}
