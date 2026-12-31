package dev.kof.runtime;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;

/**
 * Exchange facade of the KofJS web server: the methods the JS runtime
 * ({@code JsRuntimeUiWeb}) calls on {@code com.sun.net.httpserver.HttpExchange}
 * (request URI/method/headers/body, response headers, sendResponseHeaders,
 * getResponseBody, remote address) plus the WebSocket upgrade the JDK
 * {@code HttpServer} cannot perform.
 *
 * <p>Every response is framed with {@code Connection: close}: the connection
 * thread closes the socket once {@link #await()} returns. A successful
 * {@link #wsUpgrade(BlockingQueue)} detaches the socket to the
 * {@link KofJsWsConnection} frame loop instead.
 */
public final class KofJsHttpExchange {

    private static final byte[] CRLF = {'\r', '\n'};
    private static final byte[] CHUNK_END = "0\r\n\r\n".getBytes(StandardCharsets.US_ASCII);

    private final String method;
    private final URI uri;
    private final KofJsHeaders requestHeaders;
    private final byte[] body;
    private final InetSocketAddress remote;
    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private final Object outLock = new Object();
    private final CountDownLatch done = new CountDownLatch(1);
    private final KofJsHeaders responseHeaders = new KofJsHeaders();

    private volatile boolean detached;
    private boolean headersSent;
    private boolean chunked;
    private long fixedLen = -1;
    private ResponseBody responseBody;

    KofJsHttpExchange(String method, URI uri, KofJsHeaders requestHeaders, byte[] body,
            InetSocketAddress remote, Socket socket, InputStream in, OutputStream out) {
        this.method = method;
        this.uri = uri;
        this.requestHeaders = requestHeaders;
        this.body = body;
        this.remote = remote;
        this.socket = socket;
        this.in = in;
        this.out = out;
    }

    public URI getRequestURI() {
        return uri;
    }

    public String getRequestMethod() {
        return method;
    }

    public InputStream getRequestBody() {
        return new ByteArrayInputStream(body);
    }

    public KofJsHeaders getRequestHeaders() {
        return requestHeaders;
    }

    public KofJsHeaders getResponseHeaders() {
        return responseHeaders;
    }

    public InetSocketAddress getRemoteAddress() {
        return remote;
    }

    public synchronized void sendResponseHeaders(int code, long len) throws IOException {
        if (headersSent) throw new IOException("response headers already sent");
        headersSent = true;
        chunked = len == 0;
        fixedLen = len;
        StringBuilder sb = new StringBuilder(256);
        String reason = reason(code);
        sb.append("HTTP/1.1 ").append(code).append(reason.isEmpty() ? "" : " " + reason).append("\r\n");
        boolean hasContentLength = false;
        for (String[] h : responseHeaders.snapshot()) {
            if (h[0].equalsIgnoreCase("connection") || h[0].equalsIgnoreCase("transfer-encoding")) continue;
            if (h[0].equalsIgnoreCase("content-length")) hasContentLength = true;
            sb.append(h[0]).append(": ").append(h[1]).append("\r\n");
        }
        if (len > 0) {
            if (!hasContentLength) sb.append("Content-Length: ").append(len).append("\r\n");
        } else if (len == 0) {
            sb.append("Transfer-Encoding: chunked\r\n");
        } else if (!hasContentLength) {
            sb.append("Content-Length: 0\r\n");
        }
        sb.append("Connection: close\r\n");
        sb.append("Date: ").append(ZonedDateTime.now(ZoneOffset.UTC)
                .format(DateTimeFormatter.RFC_1123_DATE_TIME)).append("\r\n\r\n");
        writeRaw(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    public OutputStream getResponseBody() {
        synchronized (this) {
            if (!headersSent) throw new IllegalStateException("headers not sent");
            if (responseBody == null) responseBody = new ResponseBody();
            return responseBody;
        }
    }

    public void close() {
        OutputStream bodyStream;
        synchronized (this) {
            bodyStream = responseBody;
        }
        if (bodyStream != null) {
            try {
                bodyStream.close();
            } catch (IOException ignored) {
            }
        }
        finish();
    }

    /**
     * RFC 6455 upgrade. Invalid handshakes get {@code 400 Bad Request} and
     * {@code null}; a valid handshake writes {@code 101}, detaches the socket
     * to a {@link KofJsWsConnection} frame loop and returns it.
     */
    public KofJsWsConnection wsUpgrade(BlockingQueue<Object> wsEvents) {
        synchronized (this) {
            String key = requestHeaders.getFirst("sec-websocket-key");
            boolean valid = requestHeaders.hasToken("upgrade", "websocket")
                    && requestHeaders.hasToken("connection", "upgrade")
                    && "13".equals(requestHeaders.getFirst("sec-websocket-version"))
                    && key != null && !key.isEmpty();
            if (!valid) {
                try {
                    writeRaw(("HTTP/1.1 400 Bad Request\r\nContent-Length: 0\r\n"
                            + "Connection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                } catch (IOException ignored) {
                }
                finish();
                return null;
            }
            String accept = KofJsWsConnection.acceptKey(key);
            KofJsWsConnection conn = new KofJsWsConnection(socket, in, out, wsEvents);
            try {
                writeRaw(("HTTP/1.1 101 Switching Protocols\r\n"
                        + "Upgrade: websocket\r\n"
                        + "Connection: Upgrade\r\n"
                        + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                finish();
                return null;
            }
            detached = true;
            finish();
            conn.start();
            return conn;
        }
    }

    void await() throws InterruptedException {
        done.await();
    }

    boolean isDetached() {
        return detached;
    }

    private void finish() {
        done.countDown();
    }

    private void writeRaw(byte[] bytes) throws IOException {
        synchronized (outLock) {
            out.write(bytes);
            out.flush();
        }
    }

    private static String reason(int code) {
        return switch (code) {
            case 101 -> "Switching Protocols";
            case 200 -> "OK";
            case 201 -> "Created";
            case 202 -> "Accepted";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            case 413 -> "Payload Too Large";
            case 422 -> "Unprocessable Entity";
            case 429 -> "Too Many Requests";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            default -> "";
        };
    }

    /** Response body: raw bytes for a fixed Content-Length, HTTP chunks for len == 0. */
    private final class ResponseBody extends OutputStream {
        private boolean closed;

        @Override
        public void write(int b) throws IOException {
            write(new byte[]{(byte) b}, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (len <= 0 || closed) return;
            synchronized (outLock) {
                if (chunked) {
                    out.write((Integer.toHexString(len) + "\r\n").getBytes(StandardCharsets.US_ASCII));
                    out.write(b, off, len);
                    out.write(CRLF);
                } else if (fixedLen > 0) {
                    out.write(b, off, len);
                }
            }
        }

        @Override
        public void flush() throws IOException {
            synchronized (outLock) {
                out.flush();
            }
        }

        @Override
        public void close() throws IOException {
            synchronized (outLock) {
                if (closed) return;
                closed = true;
                if (chunked) out.write(CHUNK_END);
                out.flush();
            }
            finish();
        }
    }
}
