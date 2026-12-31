package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1159 — app.ws on the native x86-64 kof.web server (WEB004): route
 * kind=2, RFC 6455 handshake (101 + Sec-WebSocket-Accept / 400), and the
 * KofJsWsConnection frame contract — PING->PONG, CLOSE->1000, TEXT reaches
 * the handler via wsMessage()/wsSend(), and the 1003/1002/1009 refusals.
 */
class NativeWebWsE2ETest extends WsFrameSupport {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String VALID_HEADERS = "Upgrade: websocket\r\n"
            + "Connection: Upgrade\r\n"
            + "Sec-WebSocket-Version: 13\r\n"
            + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n";

    private static final String SERVER = """
            main() {
                var app = web.app()
                app.get("/hello") { return "Hello WS" }
                app.sse("/events") { sse.send("hello") }
                app.ws("/ws") { wsSend("echo:" + wsMessage()) }
                app.ws("/plain") { return "x" }
                app.ws("/rooms/:room") { wsSend("room=" + param("room") + ":" + wsMessage()) }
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

    private static final class WsConn implements AutoCloseable {
        final Socket socket;
        final String status;
        final List<String> headers;

        WsConn(Socket socket, String status, List<String> headers) {
            this.socket = socket;
            this.status = status;
            this.headers = headers;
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
            socket.close();
        }
    }

    private WsConn handshakePath(int port, String path, String extraHeaders) throws IOException {
        Socket socket = new Socket("127.0.0.1", port);
        socket.setSoTimeout(5000);
        OutputStream out = socket.getOutputStream();
        out.write(("GET " + path + " HTTP/1.1\r\nHost: x\r\n" + extraHeaders + "\r\n")
                .getBytes(StandardCharsets.UTF_8));
        out.flush();
        BufferedReader in = new BufferedReader(new InputStreamReader(
                socket.getInputStream(), StandardCharsets.UTF_8));
        String status = in.readLine();
        List<String> headers = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            headers.add(line);
        }
        return new WsConn(socket, status, headers);
    }

    private String rawRequest(int port, String raw) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write(raw.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return TestServerFixture.readResponse(socket.getInputStream());
        }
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

    private static byte[] payloadOf(byte[] frame) {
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

    private static int serverCloseCode(byte[] payload) {
        return ((payload[0] & 0xFF) << 8) | (payload[1] & 0xFF);
    }

    private static void sendOversizedFrameHeader(OutputStream out) throws IOException {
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

    @Test
    void handshake_101_with_correct_accept_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", c.status);
            assertEquals("websocket", c.header("Upgrade"));
            assertEquals("Upgrade", c.header("Connection"));
            assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", c.header("Sec-WebSocket-Accept"));
        }
    }

    @Test
    void handshake_accepts_comma_separated_connection_tokens_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        String headers = "Upgrade: websocket\r\n"
                + "Connection: keep-alive, Upgrade\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n";
        try (WsConn c = handshakePath(port, "/ws", headers)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", c.status);
            assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", c.header("Sec-WebSocket-Accept"));
        }
    }

    @Test
    void handshake_rejects_bad_requests_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        String missingKey = rawRequest(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + "Upgrade: websocket\r\nConnection: Upgrade\r\n"
                + "Sec-WebSocket-Version: 13\r\n\r\n");
        assertTrue(missingKey.startsWith("HTTP/1.1 400 Bad Request"), missingKey);
        String oldVersion = rawRequest(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + VALID_HEADERS.replace("Version: 13", "Version: 8") + "\r\n");
        assertTrue(oldVersion.startsWith("HTTP/1.1 400 Bad Request"), oldVersion);
        String noUpgrade = rawRequest(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + "Connection: Upgrade\r\nSec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n\r\n");
        assertTrue(noUpgrade.startsWith("HTTP/1.1 400 Bad Request"), noUpgrade);
        String noConn = rawRequest(port, "GET /ws HTTP/1.1\r\nHost: x\r\n"
                + "Upgrade: websocket\r\nSec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n\r\n");
        assertTrue(noConn.startsWith("HTTP/1.1 400 Bad Request"), noConn);
        String wrongPath = rawRequest(port, "GET /nope HTTP/1.1\r\nHost: x\r\n"
                + VALID_HEADERS + "\r\n");
        assertTrue(wrongPath.startsWith("HTTP/1.1 404 Not Found"), wrongPath);
    }

    @Test
    void handshake_keeps_socket_open_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", c.status);
            c.socket.setSoTimeout(300);
            assertThrows(java.net.SocketTimeoutException.class,
                    () -> c.socket.getInputStream().read());
            assertTrue(serverProcess.isAlive());
        }
    }

    @Test
    void handshake_alongside_http_and_sse_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            socket.getOutputStream().write("GET /hello HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n"
                    .getBytes(StandardCharsets.UTF_8));
            socket.getOutputStream().flush();
            String http = new String(TestServerFixture.readResponseBytes(socket.getInputStream()),
                    StandardCharsets.UTF_8);
            assertTrue(http.contains("200"), http);
            assertTrue(http.contains("Hello WS"), http);
        }
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            socket.getOutputStream().write("GET /events HTTP/1.1\r\nHost: x\r\nAccept: text/event-stream\r\n\r\n"
                    .getBytes(StandardCharsets.UTF_8));
            socket.getOutputStream().flush();
            String sse = new String(TestServerFixture.readResponseBytes(socket.getInputStream()),
                    StandardCharsets.UTF_8);
            assertTrue(sse.contains("text/event-stream"), sse);
            assertTrue(sse.contains("data: hello"), sse);
        }
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", c.status);
            assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", c.header("Sec-WebSocket-Accept"));
        }
    }

    @Test
    void ws_ping_pong_e2e_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            byte[] payload = "pong-me".getBytes(StandardCharsets.UTF_8);
            writeMaskedFrame(c.socket.getOutputStream(), 0x9, payload);
            byte[] frame = readServerFrame(c.socket.getInputStream());
            assertEquals(0x8A, frame[0] & 0xFF);
            assertEquals(0, frame[1] & 0x80);
            assertArrayEquals(payload, payloadOf(frame));
        }
    }

    @Test
    void ws_close_e2e_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            byte[] close = {0x03, (byte) 0xE8};
            writeMaskedFrame(c.socket.getOutputStream(), 0x8, close);
            byte[] frame = readServerFrame(c.socket.getInputStream());
            assertEquals(0x88, frame[0] & 0xFF);
            assertEquals(0, frame[1] & 0x80);
            assertEquals(1000, serverCloseCode(payloadOf(frame)));
            assertEquals(-1, c.socket.getInputStream().read());
        }
    }

    @Test
    void ws_rejects_oversized_frame_e2e_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            sendOversizedFrameHeader(c.socket.getOutputStream());
            byte[] frame = readServerFrame(c.socket.getInputStream());
            assertEquals(0x88, frame[0] & 0xFF);
            assertEquals(0, frame[1] & 0x80);
            assertEquals(1009, serverCloseCode(payloadOf(frame)));
        }
    }

    @Test
    void ws_rejects_fragmented_and_unmasked_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            // fin=0, masked, len=2, payload "hi"
            byte[] frag = {0x01, (byte) (0x80 | 0x02), MASK[0], MASK[1], MASK[2], MASK[3],
                    (byte) ('h' ^ MASK[0]), (byte) ('i' ^ MASK[1])};
            c.socket.getOutputStream().write(frag);
            c.socket.getOutputStream().flush();
            byte[] frame = readServerFrame(c.socket.getInputStream());
            assertEquals(0x88, frame[0] & 0xFF);
            assertEquals(1003, serverCloseCode(payloadOf(frame)));
        }
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            byte[] unmasked = {(byte) 0x81, 0x02, 'h', 'i'};
            c.socket.getOutputStream().write(unmasked);
            c.socket.getOutputStream().flush();
            byte[] frame = readServerFrame(c.socket.getInputStream());
            assertEquals(0x88, frame[0] & 0xFF);
            assertEquals(1002, serverCloseCode(payloadOf(frame)));
        }
    }

    @Test
    void ws_text_echo_roundtrip_via_handler_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", c.status);
            writeMaskedFrame(c.socket.getOutputStream(), 0x1,
                    "hello".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("echo:hello".getBytes(StandardCharsets.UTF_8),
                    payloadOf(readServerFrame(c.socket.getInputStream())));
            writeMaskedFrame(c.socket.getOutputStream(), 0x1,
                    "world".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("echo:world".getBytes(StandardCharsets.UTF_8),
                    payloadOf(readServerFrame(c.socket.getInputStream())));
        }
    }

    @Test
    void ws_binary_and_pong_are_ignored_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            writeMaskedFrame(c.socket.getOutputStream(), 0xA, new byte[] {1, 2, 3});
            writeMaskedFrame(c.socket.getOutputStream(), 0x2, new byte[] {9, 8});
            writeMaskedFrame(c.socket.getOutputStream(), 0x1,
                    "ping-after-ignored".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("echo:ping-after-ignored".getBytes(StandardCharsets.UTF_8),
                    payloadOf(readServerFrame(c.socket.getInputStream())));
        }
    }

    @Test
    void ws_handler_keeps_the_request_context_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/rooms/42", VALID_HEADERS)) {
            assertEquals("HTTP/1.1 101 Switching Protocols", c.status);
            writeMaskedFrame(c.socket.getOutputStream(), 0x1,
                    "hi".getBytes(StandardCharsets.UTF_8));
            assertArrayEquals("room=42:hi".getBytes(StandardCharsets.UTF_8),
                    payloadOf(readServerFrame(c.socket.getInputStream())));
        }
    }

    @Test
    void ws_empty_text_frame_reaches_handler_on_native(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            writeMaskedFrame(c.socket.getOutputStream(), 0x1, new byte[0]);
            assertArrayEquals("echo:".getBytes(StandardCharsets.UTF_8),
                    payloadOf(readServerFrame(c.socket.getInputStream())));
        }
    }

    @Test
    void httpRouteStillServedAfterWsSessionOnNative(@TempDir Path dir) throws Exception {
        int port = start(dir);
        try (WsConn c = handshakePath(port, "/ws", VALID_HEADERS)) {
            byte[] close = {0x03, (byte) 0xE8};
            writeMaskedFrame(c.socket.getOutputStream(), 0x8, close);
            readServerFrame(c.socket.getInputStream());
        }
        String http = rawRequest(port, "GET /hello HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n");
        assertTrue(http.contains("200"), http);
        assertTrue(http.contains("Hello WS"), http);
    }
}
