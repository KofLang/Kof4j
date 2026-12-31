package dev.kof.runtime;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import javax.net.ssl.SSLContext;

/**
 * Raw-socket HTTP/1.1 transport of the KofJS web server (issue #1158,
 * D-JS-WEB-TLS-WS). Replaces {@code com.sun.net.httpserver.HttpServer} on the
 * JS target because that server cannot perform the RFC 6455 WebSocket upgrade:
 * one listener serves HTTP, SSE and WebSocket on the same port, plain or TLS
 * (an {@link SSLContext} from {@link KofJsWebTls}).
 *
 * <p>GraalJS is thread-confined, so every connection thread only builds a
 * {@link KofJsHttpExchange}, offers it to the JS pump's {@code pending} queue
 * and waits on it; the pump ({@code kofWebServe}) processes one exchange at a
 * time. Upgraded WebSocket connections deliver TEXT/close events through
 * {@code wsEvents} to the same pump.
 */
public final class KofJsWebServer {

    private static final int HEADER_LIMIT = 65536;

    private final ServerSocket serverSocket;
    private final BlockingQueue<Object> pending;
    private final BlockingQueue<Object> wsEvents;

    private KofJsWebServer(ServerSocket serverSocket, BlockingQueue<Object> pending,
            BlockingQueue<Object> wsEvents) {
        this.serverSocket = serverSocket;
        this.pending = pending;
        this.wsEvents = wsEvents;
    }

    /**
     * Binds {@code host:port} and starts the accept loop. {@code sslContext}
     * null = plain HTTP; an {@link SSLContext} wraps the listener in TLS.
     */
    public static KofJsWebServer start(String host, int port, Object sslContext,
            BlockingQueue<Object> pending, BlockingQueue<Object> wsEvents) {
        try {
            ServerSocket ss;
            if (sslContext instanceof SSLContext ctx) {
                ss = ctx.getServerSocketFactory().createServerSocket();
            } else {
                ss = new ServerSocket();
            }
            ss.setReuseAddress(true);
            ss.bind(new InetSocketAddress(InetAddress.getByName(host), port), 64);
            KofJsWebServer server = new KofJsWebServer(ss, pending, wsEvents);
            Thread.startVirtualThread(server::acceptLoop);
            return server;
        } catch (IOException e) {
            throw new RuntimeException("cannot bind " + host + ":" + port + ": " + e.getMessage(), e);
        }
    }

    public void close() {
        try {
            serverSocket.close();
        } catch (IOException ignored) {
        }
    }

    private void acceptLoop() {
        while (!serverSocket.isClosed()) {
            try {
                Socket client = serverSocket.accept();
                Thread.startVirtualThread(() -> handleConnection(client));
            } catch (IOException e) {
                if (serverSocket.isClosed()) return;
            }
        }
    }

    private void handleConnection(Socket client) {
        boolean handedOff = false;
        try {
            client.setSoTimeout(30_000);
            InputStream in = new BufferedInputStream(client.getInputStream());
            OutputStream out = client.getOutputStream();
            ParsedRequest req = readRequest(in);
            if (req == null) return;
            InetSocketAddress remote = (InetSocketAddress) client.getRemoteSocketAddress();
            KofJsHttpExchange exchange = new KofJsHttpExchange(
                    req.method, req.uri, req.headers, req.body, remote, client, in, out);
            if (!pending.offer(exchange)) {
                out.write(("HTTP/1.1 503 Service Unavailable\r\nContent-Length: 0\r\n"
                        + "Connection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                out.flush();
                return;
            }
            exchange.await();
            handedOff = exchange.isDetached();
        } catch (IOException ignored) {
            // client went away (TLS probe, malformed request) — close quietly
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (!handedOff) {
                try {
                    client.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static final class ParsedRequest {
        final String method;
        final URI uri;
        final KofJsHeaders headers;
        final byte[] body;

        ParsedRequest(String method, URI uri, KofJsHeaders headers, byte[] body) {
            this.method = method;
            this.uri = uri;
            this.headers = headers;
            this.body = body;
        }
    }

    private static ParsedRequest readRequest(InputStream in) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int matched = 0;
        while (matched < 4) {
            int b = in.read();
            if (b == -1) return null;
            head.write(b);
            if (head.size() > HEADER_LIMIT) throw new IOException("headers too large");
            matched = (b == (matched % 2 == 0 ? '\r' : '\n')) ? matched + 1 : (b == '\r' ? 1 : 0);
        }
        byte[] seen = head.toByteArray();
        String block = new String(seen, 0, seen.length - 4, StandardCharsets.UTF_8);
        String[] lines = block.split("\r\n");
        String[] parts = lines.length > 0 ? lines[0].split(" ") : new String[0];
        if (parts.length < 2) throw new IOException("malformed request line");
        KofJsHeaders headers = new KofJsHeaders();
        for (int i = 1; i < lines.length; i++) {
            int colon = lines[i].indexOf(':');
            if (colon > 0) {
                headers.add(lines[i].substring(0, colon).trim(),
                        lines[i].substring(colon + 1).trim());
            }
        }
        byte[] body = readBody(in, headers);
        URI uri;
        try {
            uri = URI.create(parts[1]);
        } catch (IllegalArgumentException bad) {
            throw new IOException("bad request target", bad);
        }
        return new ParsedRequest(parts[0], uri, headers, body);
    }

    private static byte[] readBody(InputStream in, KofJsHeaders headers) throws IOException {
        String te = headers.getFirst("transfer-encoding");
        if (te != null && te.toLowerCase(java.util.Locale.ROOT).contains("chunked")) {
            return readChunked(in);
        }
        String cl = headers.getFirst("content-length");
        if (cl == null) return new byte[0];
        int len;
        try {
            len = Integer.parseInt(cl.trim());
        } catch (NumberFormatException e) {
            throw new IOException("bad content-length");
        }
        if (len <= 0) return new byte[0];
        byte[] body = in.readNBytes(len);
        if (body.length != len) throw new IOException("truncated body");
        return body;
    }

    private static byte[] readChunked(InputStream in) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        while (true) {
            String line = readLine(in);
            if (line == null) throw new IOException("truncated chunked body");
            String hex = line.split(";", 2)[0].trim();
            if (hex.isEmpty()) throw new IOException("bad chunk size");
            int size;
            try {
                size = Integer.parseInt(hex, 16);
            } catch (NumberFormatException e) {
                throw new IOException("bad chunk size");
            }
            if (size == 0) {
                String trailer;
                while ((trailer = readLine(in)) != null && !trailer.isEmpty()) {
                    // consume optional trailer headers
                }
                return body.toByteArray();
            }
            byte[] chunk = in.readNBytes(size);
            if (chunk.length != size) throw new IOException("truncated chunk");
            body.write(chunk);
            readLine(in);
        }
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        int prev = 0;
        int b;
        while ((b = in.read()) != -1) {
            if (prev == '\r' && b == '\n') {
                byte[] raw = buf.toByteArray();
                return new String(raw, 0, Math.max(0, raw.length - 1), StandardCharsets.UTF_8);
            }
            buf.write(b);
            prev = b;
        }
        return buf.size() == 0 ? null : buf.toString(StandardCharsets.UTF_8);
    }
}
