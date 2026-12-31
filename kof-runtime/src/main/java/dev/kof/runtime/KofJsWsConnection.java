package dev.kof.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One upgraded WebSocket connection of the KofJS server (RFC 6455 frame codec).
 * Mirrors the JVM {@code kof_web_ws_handshake} frame loop: the connection thread
 * answers PING/PONG/CLOSE and protocol errors itself, and hands TEXT messages
 * to the single-threaded JS pump through the events queue.
 */
public final class KofJsWsConnection {

    private static final int CLOSE_TOO_BIG = 1009;
    private static final int CLOSE_PROTOCOL_ERROR = 1002;
    private static final int CLOSE_UNSUPPORTED = 1003;
    private static final long MAX_FRAME_BYTES = 1L << 20;
    private static final int IDLE_MS = 300_000;
    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final AtomicInteger SEQ = new AtomicInteger();

    private final int id = SEQ.incrementAndGet();
    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private final BlockingQueue<Object> events;
    private final AtomicBoolean open = new AtomicBoolean(true);

    KofJsWsConnection(Socket socket, InputStream in, OutputStream out,
            BlockingQueue<Object> events) {
        this.socket = socket;
        this.in = in;
        this.out = out;
        this.events = events;
    }

    public int getId() {
        return id;
    }

    static String acceptKey(String key) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] digest = sha1.digest((key + GUID).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-1 unavailable", e);
        }
    }

    void start() {
        Thread.startVirtualThread(this::frameLoop);
    }

    public void sendText(String text) {
        if (!open.get()) return;
        write(encode(0x1, text.getBytes(StandardCharsets.UTF_8)));
    }

    public void close(int code, String reason) {
        byte[] reasonBytes = reason == null ? new byte[0] : reason.getBytes(StandardCharsets.UTF_8);
        byte[] payload = new byte[2 + reasonBytes.length];
        payload[0] = (byte) ((code >> 8) & 0xFF);
        payload[1] = (byte) (code & 0xFF);
        System.arraycopy(reasonBytes, 0, payload, 2, reasonBytes.length);
        write(encode(0x8, payload));
    }

    private void frameLoop() {
        try {
            socket.setSoTimeout(IDLE_MS);
            while (true) {
                byte[] head = new byte[2];
                if (!readFully(head, 2)) return;
                boolean fin = (head[0] & 0x80) != 0;
                int op = head[0] & 0x0F;
                boolean masked = (head[1] & 0x80) != 0;
                long plen = head[1] & 0x7F;
                if (plen == 126) {
                    byte[] ext = new byte[2];
                    if (!readFully(ext, 2)) return;
                    plen = ((long) (ext[0] & 0xFF) << 8) | (ext[1] & 0xFF);
                } else if (plen == 127) {
                    byte[] ext = new byte[8];
                    if (!readFully(ext, 8)) return;
                    plen = 0;
                    for (int i = 0; i < 8; i++) plen = (plen << 8) | (ext[i] & 0xFF);
                }
                if (!fin) {
                    close(CLOSE_UNSUPPORTED, "fragmented frames not supported");
                    return;
                }
                byte[] mask = new byte[4];
                if (masked) {
                    if (!readFully(mask, 4)) return;
                } else {
                    close(CLOSE_PROTOCOL_ERROR, "client frame must be masked");
                    return;
                }
                if (plen > MAX_FRAME_BYTES) {
                    close(CLOSE_TOO_BIG, "frame too large");
                    return;
                }
                byte[] payload = new byte[(int) plen];
                if (plen > 0) {
                    if (!readFully(payload, (int) plen)) return;
                    for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
                }
                if (op == 0x9) {
                    write(encode(0xA, payload));
                } else if (op == 0xA) {
                    // PONG: ignored
                } else if (op == 0x8) {
                    close(1000, "");
                    return;
                } else if (op == 0x1) {
                    String text = new String(payload, StandardCharsets.UTF_8);
                    events.offer(new KofJsWsEvent(this, text));
                }
            }
        } catch (IOException eof) {
            // idle timeout or client gone
        } finally {
            open.set(false);
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            events.offer(new KofJsWsEvent(this, null));
        }
    }

    private boolean readFully(byte[] buf, int len) throws IOException {
        int off = 0;
        while (off < len) {
            int n = in.read(buf, off, len - off);
            if (n < 0) return false;
            off += n;
        }
        return true;
    }

    private static byte[] encode(int opcode, byte[] payload) {
        int len = payload.length;
        byte[] frame;
        int off;
        if (len < 126) {
            frame = new byte[2 + len];
            frame[1] = (byte) len;
            off = 2;
        } else if (len <= 0xFFFF) {
            frame = new byte[4 + len];
            frame[1] = (byte) 126;
            frame[2] = (byte) ((len >> 8) & 0xFF);
            frame[3] = (byte) (len & 0xFF);
            off = 4;
        } else {
            frame = new byte[10 + len];
            frame[1] = (byte) 127;
            for (int i = 0; i < 8; i++) {
                frame[2 + i] = (byte) ((long) len >> (56 - i * 8));
            }
            off = 10;
        }
        frame[0] = (byte) (0x80 | (opcode & 0x0F));
        System.arraycopy(payload, 0, frame, off, len);
        return frame;
    }

    private synchronized void write(byte[] bytes) {
        try {
            out.write(bytes);
            out.flush();
        } catch (IOException ignored) {
            // client gone; the frame loop sees the close on the next read
        }
    }
}
