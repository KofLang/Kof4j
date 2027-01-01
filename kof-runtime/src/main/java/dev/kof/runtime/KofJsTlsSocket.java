package dev.kof.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLEngineResult;

/**
 * TLS over an accepted raw socket for the KofJS web server (SNI + mTLS,
 * A6/#1159): the Java-side port of the JVM runtime's {@code KofTlsSocket}.
 *
 * <p>The first TLS record is read (and replayed) so the ClientHello's SNI
 * hostname selects the certificate context BEFORE the handshake; the
 * {@link SSLEngine} then runs over the raw socket and the plaintext streams
 * are exposed through this Socket. An unknown SNI hostname is refused by the
 * caller ({@link KofJsWebTls}), never served the default certificate.
 */
final class KofJsTlsSocket extends Socket {

    private final Socket raw;
    private final InputStream netIn;
    private final SSLEngine engine;
    private final ByteBuffer net;
    private final ByteBuffer app;
    private final InputStream plainIn;
    private final OutputStream plainOut;

    KofJsTlsSocket(Socket raw, byte[] replayed, SSLContext ctx, boolean needClientAuth)
            throws Exception {
        this.raw = raw;
        this.netIn = new java.io.SequenceInputStream(
                new java.io.ByteArrayInputStream(replayed), raw.getInputStream());
        this.engine = ctx.createSSLEngine();
        this.engine.setUseClientMode(false);
        this.engine.setNeedClientAuth(needClientAuth);
        this.net = ByteBuffer.allocate(engine.getSession().getPacketBufferSize() * 2);
        this.app = ByteBuffer.allocate(engine.getSession().getApplicationBufferSize());
        this.net.limit(0); // READ mode: no bytes yet
        this.engine.beginHandshake();
        handshake();
        if (needClientAuth) this.engine.getSession().getPeerCertificates();
        this.plainIn = new TlsInput();
        this.plainOut = new TlsOutput();
    }

    /** Reads the first TLS record (5-byte header + its body); null on EOF. */
    static byte[] readFirstRecord(Socket raw) throws IOException {
        InputStream in = raw.getInputStream();
        byte[] hdr = new byte[5];
        int got = 0;
        while (got < 5) {
            int r = in.read(hdr, got, 5 - got);
            if (r < 0) return null;
            got += r;
        }
        int recLen = ((hdr[3] & 0xff) << 8) | (hdr[4] & 0xff);
        byte[] head = new byte[5 + recLen];
        System.arraycopy(hdr, 0, head, 0, 5);
        got = 0;
        while (got < recLen) {
            int r = in.read(head, 5 + got, recLen - got);
            if (r < 0) return null;
            got += r;
        }
        return head;
    }

    /**
     * Extracts the server_name from a TLS ClientHello record. Returns null
     * when the client sent no SNI; malformed records also return null and
     * the caller drops the connection.
     */
    static String sniHost(byte[] head) {
        try {
            // record(5) + handshake type(1) + handshake len(3) +
            // client_version(2) + random(32)
            int p = 5 + 1 + 3 + 2 + 32;
            if (p >= head.length) return null;
            int sidLen = head[p] & 0xff;
            p += 1 + sidLen;
            if (p + 2 > head.length) return null;
            int csLen = ((head[p] & 0xff) << 8) | (head[p + 1] & 0xff);
            p += 2 + csLen;
            if (p >= head.length) return null;
            int cmLen = head[p] & 0xff;
            p += 1 + cmLen;
            if (p + 2 > head.length) return null;
            int extLen = ((head[p] & 0xff) << 8) | (head[p + 1] & 0xff);
            p += 2;
            int end = Math.min(head.length, p + extLen);
            while (p + 4 <= end) {
                int type = ((head[p] & 0xff) << 8) | (head[p + 1] & 0xff);
                int len = ((head[p + 2] & 0xff) << 8) | (head[p + 3] & 0xff);
                p += 4;
                if (p + len > end) return null;
                if (type == 0x0000 && len >= 5) { // server_name
                    int listLen = ((head[p] & 0xff) << 8) | (head[p + 1] & 0xff);
                    int q = p + 2;
                    int listEnd = Math.min(end, q + listLen);
                    while (q + 3 <= listEnd) {
                        int nameType = head[q] & 0xff;
                        int nameLen = ((head[q + 1] & 0xff) << 8) | (head[q + 2] & 0xff);
                        q += 3;
                        if (q + nameLen > listEnd) return null;
                        if (nameType == 0) {
                            return new String(head, q, nameLen, StandardCharsets.US_ASCII);
                        }
                        q += nameLen;
                    }
                }
                p += len;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private void handshake() throws Exception {
        ByteBuffer out = ByteBuffer.allocate(engine.getSession().getPacketBufferSize());
        SSLEngineResult.HandshakeStatus hs = engine.getHandshakeStatus();
        while (hs != SSLEngineResult.HandshakeStatus.FINISHED
                && hs != SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING) {
            switch (hs) {
                case NEED_TASK -> {
                    Runnable t;
                    while ((t = engine.getDelegatedTask()) != null) {
                        t.run();
                    }
                }
                case NEED_WRAP -> {
                    out.clear();
                    engine.wrap(ByteBuffer.allocate(0), out);
                    out.flip();
                    raw.getOutputStream().write(out.array(), 0, out.limit());
                    raw.getOutputStream().flush();
                }
                case NEED_UNWRAP -> {
                    if (!net.hasRemaining()) fillNet();
                    app.clear();
                    engine.unwrap(net, app);
                    app.flip();
                }
                default -> { }
            }
            hs = engine.getHandshakeStatus();
        }
    }

    private void fillNet() throws IOException {
        net.compact();
        int rd = netIn.read(net.array(), net.position(), net.remaining());
        if (rd < 0) throw new java.io.EOFException("TLS peer closed");
        net.position(net.position() + rd);
        net.flip();
    }

    private final class TlsInput extends InputStream {
        @Override public int read() throws IOException {
            byte[] one = new byte[1];
            int n = read(one, 0, 1);
            return n <= 0 ? -1 : (one[0] & 0xff);
        }

        @Override public int read(byte[] b, int off, int len) throws IOException {
            while (true) {
                if (app.hasRemaining()) {
                    int n = Math.min(len, app.remaining());
                    app.get(b, off, n);
                    return n;
                }
                if (!net.hasRemaining()) fillNet();
                app.clear();
                SSLEngineResult r = engine.unwrap(net, app);
                app.flip();
                if (r.getStatus() == SSLEngineResult.Status.CLOSED) return -1;
                if (app.hasRemaining()) {
                    int n = Math.min(len, app.remaining());
                    app.get(b, off, n);
                    return n;
                }
            }
        }
    }

    private final class TlsOutput extends OutputStream {
        @Override public void write(int b) throws IOException {
            write(new byte[]{(byte) b}, 0, 1);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            ByteBuffer src = ByteBuffer.wrap(b, off, len);
            ByteBuffer out = ByteBuffer.allocate(engine.getSession().getPacketBufferSize());
            while (src.hasRemaining()) {
                out.clear();
                engine.wrap(src, out);
                out.flip();
                raw.getOutputStream().write(out.array(), 0, out.limit());
            }
            raw.getOutputStream().flush();
        }
    }

    @Override public InputStream getInputStream() { return plainIn; }
    @Override public OutputStream getOutputStream() { return plainOut; }
    @Override public InetAddress getInetAddress() { return raw.getInetAddress(); }
    @Override public int getPort() { return raw.getPort(); }
    @Override public boolean isConnected() { return raw.isConnected(); }
    @Override public void setSoTimeout(int ms) throws java.net.SocketException { raw.setSoTimeout(ms); }
    @Override public int getSoTimeout() throws java.net.SocketException { return raw.getSoTimeout(); }
    @Override public void close() throws IOException { raw.close(); }
    @Override public boolean isClosed() { return raw.isClosed(); }
}
