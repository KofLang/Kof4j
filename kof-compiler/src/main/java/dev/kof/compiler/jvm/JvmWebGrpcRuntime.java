package dev.kof.compiler.jvm;

/**
 * Fragmento do source do KofRuntime gerado — servidor gRPC h2c do kof.web
 * (B4/#1163): {@code app.grpc(service, handler)} sobre o mesmo listener TCP
 * do app (deteccao do preface HTTP/2 antes do parser HTTP/1.1). Unary +
 * server streaming; responde trailers grpc-status 0, UNIMPLEMENTED (12) para
 * servico desconhecido e INTERNAL (13) para String lancada pelo handler.
 */
public final class JvmWebGrpcRuntime {

    private JvmWebGrpcRuntime() {}

    static String source() {
        return """

                // ── kof.web gRPC (B4/#1163): h2c server on the same app listener ─────

                public record GrpcRoute(String service, Object handler) {}

                private static final java.util.concurrent.ConcurrentHashMap<String, java.util.List<GrpcRoute>> KOF_WEB_GRPC_ROUTES =
                        new java.util.concurrent.ConcurrentHashMap<>();

                public static void kof_web_grpc_route(String appId, String service, Object handler) {
                    kof_web_app(appId);
                    if (handler == null) throw new IllegalArgumentException("grpc handler is null");
                    if (service == null) throw new IllegalArgumentException("grpc service is null");
                    String norm = service.startsWith("/") ? service.substring(1) : service;
                    if (norm.isEmpty()) throw new IllegalArgumentException("grpc service is empty");
                    KOF_WEB_GRPC_ROUTES.computeIfAbsent(appId, k -> new java.util.concurrent.CopyOnWriteArrayList<>())
                            .add(new GrpcRoute(norm, handler));
                }

                private static final byte[] KOF_H2_PREFACE =
                        "PRI * HTTP/2.0\\r\\n\\r\\nSM\\r\\n\\r\\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII);

                /** Reads the HTTP/2 client preface incrementally. Returns true when all 24
                 *  preface bytes arrived; a diverging HTTP/1.1 request is pushed back. */
                private static boolean kof_h2_preface(java.io.PushbackInputStream pin) throws java.io.IOException {
                    byte[] got = new byte[KOF_H2_PREFACE.length];
                    int n = 0;
                    while (n < got.length) {
                        int b = pin.read();
                        if (b < 0) {
                            pin.unread(got, 0, n);
                            return false;
                        }
                        got[n] = (byte) b;
                        if (got[n] != KOF_H2_PREFACE[n]) {
                            pin.unread(got, 0, n + 1);
                            return false;
                        }
                        n++;
                    }
                    return true;
                }

                private static boolean kof_read_fully(java.io.InputStream in, byte[] buf) throws java.io.IOException {
                    int off = 0;
                    while (off < buf.length) {
                        int n = in.read(buf, off, buf.length - off);
                        if (n < 0) return false;
                        off += n;
                    }
                    return true;
                }

                private static byte[] kof_h2_frame_bytes(int type, int flags, int stream, byte[] payload) {
                    byte[] out = new byte[9 + payload.length];
                    out[0] = (byte) ((payload.length >> 16) & 0xFF);
                    out[1] = (byte) ((payload.length >> 8) & 0xFF);
                    out[2] = (byte) (payload.length & 0xFF);
                    out[3] = (byte) type;
                    out[4] = (byte) flags;
                    out[5] = (byte) ((stream >> 24) & 0xFF);
                    out[6] = (byte) ((stream >> 16) & 0xFF);
                    out[7] = (byte) ((stream >> 8) & 0xFF);
                    out[8] = (byte) (stream & 0xFF);
                    System.arraycopy(payload, 0, out, 9, payload.length);
                    return out;
                }

                private static void kof_h2_send(java.io.OutputStream out, int type, int flags, int stream,
                                                byte[] payload) throws java.io.IOException {
                    out.write(kof_h2_frame_bytes(type, flags, stream, payload));
                    out.flush();
                }

                // ── gRPC response helpers ───────────────────────────────────────────

                private static final char[] KOF_HEX = "0123456789ABCDEF".toCharArray();

                private static String kof_grpc_percent_encode(String s) {
                    byte[] raw = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    StringBuilder sb = new StringBuilder();
                    for (byte b : raw) {
                        int v = b & 0xFF;
                        if (v >= 0x20 && v <= 0x7E && v != '%') {
                            sb.append((char) v);
                        } else {
                            sb.append('%');
                            sb.append(KOF_HEX[v >> 4]);
                            sb.append(KOF_HEX[v & 0xF]);
                        }
                    }
                    return sb.toString();
                }

                private static void kof_grpc_trailers_only(java.io.OutputStream out, int stream, int status,
                                                           String message) throws java.io.IOException {
                    java.util.List<String> names = new java.util.ArrayList<>();
                    java.util.List<String> values = new java.util.ArrayList<>();
                    names.add(":status");
                    values.add("200");
                    names.add("content-type");
                    values.add("application/grpc");
                    names.add("grpc-status");
                    values.add(String.valueOf(status));
                    if (message != null && !message.isEmpty()) {
                        names.add("grpc-message");
                        values.add(kof_grpc_percent_encode(message));
                    }
                    kof_h2_send(out, 0x1, 0x5, stream, kof_hpack_encode(names, values));
                }

                private static java.util.List<?> kof_grpc_invoke(Object handler, String path, byte[] message)
                        throws Exception {
                    for (java.lang.reflect.Method m : handler.getClass().getMethods()) {
                        if (!m.getName().equals("invoke") || m.getParameterCount() != 2) continue;
                        Class<?>[] pts = m.getParameterTypes();
                        if (!pts[0].isAssignableFrom(String.class) || !pts[1].isAssignableFrom(byte[].class)) continue;
                        Object r = m.invoke(handler, path, message);
                        if (r == null) return java.util.Collections.emptyList();
                        if (!(r instanceof java.util.List<?>)) {
                            throw new IllegalStateException("grpc handler returned "
                                    + r.getClass().getName() + ", expected List<Byte[]>");
                        }
                        return (java.util.List<?>) r;
                    }
                    throw new IllegalStateException("grpc handler has no invoke(String, Byte[]) method");
                }

                private static byte[] kof_grpc_message_bytes(Object m) {
                    if (m == null) return new byte[0];
                    if (m instanceof byte[] b) return b;
                    if (m instanceof Byte[] ba) {
                        byte[] out = new byte[ba.length];
                        for (int i = 0; i < ba.length; i++) out[i] = ba[i];
                        return out;
                    }
                    throw new IllegalStateException("grpc handler returned a non-Byte[] message: "
                            + m.getClass().getName());
                }

                private static final int KOF_GRPC_MAX_FRAME = 8 * 1024 * 1024;
                private static final int KOF_GRPC_MAX_MESSAGE = 16 * 1024 * 1024;

                /** Serves h2c gRPC after the 24-byte preface was consumed. One call per
                 *  connection; unary + server streaming; unknown service/method answers
                 *  UNIMPLEMENTED (12), handler throws answer INTERNAL (13). */
                private static void kof_grpc_serve(WebApp app, java.net.Socket client,
                                                   java.io.InputStream in) throws Exception {
                    java.io.OutputStream out = client.getOutputStream();
                    java.util.List<GrpcRoute> routes = KOF_WEB_GRPC_ROUTES.get(app.id);
                    kof_h2_send(out, 0x4, 0, 0, new byte[0]);
                    if (routes == null || routes.isEmpty()) {
                        byte[] goaway = new byte[8];
                        goaway[7] = 0x0d;
                        kof_h2_send(out, 0x7, 0, 0, goaway);
                        return;
                    }
                    java.util.List<String[]> dyn = new java.util.ArrayList<>();
                    int[] dynSize = new int[]{0};
                    int[] maxDynamic = new int[]{4096};
                    int stream = 0;
                    String path = "";
                    java.io.ByteArrayOutputStream reqBuf = new java.io.ByteArrayOutputStream();
                    boolean requestDone = false;
                    int guard = 0;
                    byte[] hdr = new byte[9];
                    while (!requestDone && guard < 8192) {
                        guard++;
                        if (!kof_read_fully(in, hdr)) return;
                        int len = ((hdr[0] & 0xFF) << 16) | ((hdr[1] & 0xFF) << 8) | (hdr[2] & 0xFF);
                        int type = hdr[3] & 0xFF;
                        int flags = hdr[4] & 0xFF;
                        int sid = (((hdr[5] & 0xFF) << 24) | ((hdr[6] & 0xFF) << 16)
                                | ((hdr[7] & 0xFF) << 8) | (hdr[8] & 0xFF)) & 0x7FFFFFFF;
                        if (len > KOF_GRPC_MAX_FRAME) {
                            throw new java.io.IOException("h2 frame too large: " + len);
                        }
                        byte[] payload = new byte[len];
                        if (len > 0 && !kof_read_fully(in, payload)) return;
                        if (type == 0x4) {
                            if ((flags & 0x1) == 0) kof_h2_send(out, 0x4, 0x1, 0, new byte[0]);
                        } else if (type == 0x6) {
                            if ((flags & 0x1) == 0) kof_h2_send(out, 0x6, 0x1, 0, payload);
                        } else if (type == 0x1) {
                            int off = 0;
                            int end = payload.length;
                            if ((flags & 0x8) != 0) {
                                int pad = payload[0] & 0xFF;
                                off = 1;
                                end -= pad;
                            }
                            if ((flags & 0x20) != 0) off += 5;
                            if (end < off) end = off;
                            byte[] block = java.util.Arrays.copyOfRange(payload, off, end);
                            java.util.List<String[]> headers = kof_hpack_decode(block, dyn, dynSize, maxDynamic);
                            if (stream == 0) stream = sid;
                            for (String[] h : headers) {
                                if (":path".equals(h[0])) path = h[1];
                            }
                            if ((flags & 0x1) != 0) requestDone = true;
                        } else if (type == 0x0) {
                            int off = 0;
                            int end = payload.length;
                            if ((flags & 0x8) != 0) {
                                off = 1 + (payload[0] & 0xFF);
                            }
                            if (end < off) end = off;
                            if (stream == 0) stream = sid;
                            if (sid == stream && end > off) {
                                if (reqBuf.size() + (end - off) > KOF_GRPC_MAX_MESSAGE) {
                                    throw new java.io.IOException("grpc request exceeds " + KOF_GRPC_MAX_MESSAGE + " bytes");
                                }
                                reqBuf.write(payload, off, end - off);
                            }
                            if ((flags & 0x1) != 0) requestDone = true;
                        } else if (type == 0x3) {
                            return;
                        } else if (type == 0x7) {
                            return;
                        }
                    }
                    if (stream == 0) return;
                    String callPath = path;
                    int q = callPath.indexOf('?');
                    if (q >= 0) callPath = callPath.substring(0, q);
                    String normPath = callPath.startsWith("/") ? callPath.substring(1) : callPath;
                    int slash = normPath.indexOf('/');
                    String service = slash < 0 ? normPath : normPath.substring(0, slash);
                    GrpcRoute matched = null;
                    for (GrpcRoute r : routes) {
                        if (r.service.equals(service) || r.service.equals(normPath)) {
                            matched = r;
                            break;
                        }
                    }
                    if (matched == null) {
                        kof_grpc_trailers_only(out, stream, 12, "unimplemented: " + callPath);
                        return;
                    }
                    byte[] raw = reqBuf.toByteArray();
                    byte[] request = new byte[0];
                    if (raw.length > 0) {
                        if (raw.length < 5) {
                            kof_grpc_trailers_only(out, stream, 13, "GRPC003: truncated gRPC frame");
                            return;
                        }
                        if ((raw[0] & 0xFF) != 0) {
                            kof_grpc_trailers_only(out, stream, 13, "GRPC002: compressed gRPC messages are not supported");
                            return;
                        }
                        int mlen = ((raw[1] & 0xFF) << 24) | ((raw[2] & 0xFF) << 16)
                                | ((raw[3] & 0xFF) << 8) | (raw[4] & 0xFF);
                        if (raw.length - 5 < mlen) {
                            kof_grpc_trailers_only(out, stream, 13, "GRPC003: truncated gRPC frame");
                            return;
                        }
                        request = java.util.Arrays.copyOfRange(raw, 5, 5 + mlen);
                    }
                    java.util.List<?> messages;
                    try {
                        messages = kof_grpc_invoke(matched.handler, callPath, request);
                    } catch (Throwable t) {
                        Throwable root = t;
                        while (root instanceof java.lang.reflect.InvocationTargetException && root.getCause() != null) {
                            root = root.getCause();
                        }
                        String msg = root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
                        kof_grpc_trailers_only(out, stream, 13, msg);
                        return;
                    }
                    java.util.List<String> hn = new java.util.ArrayList<>();
                    java.util.List<String> hv = new java.util.ArrayList<>();
                    hn.add(":status");
                    hv.add("200");
                    hn.add("content-type");
                    hv.add("application/grpc");
                    kof_h2_send(out, 0x1, 0x4, stream, kof_hpack_encode(hn, hv));
                    if (messages != null) {
                        for (Object item : messages) {
                            byte[] msg = kof_grpc_message_bytes(item);
                            byte[] framed = new byte[5 + msg.length];
                            framed[0] = 0;
                            framed[1] = (byte) ((msg.length >> 24) & 0xFF);
                            framed[2] = (byte) ((msg.length >> 16) & 0xFF);
                            framed[3] = (byte) ((msg.length >> 8) & 0xFF);
                            framed[4] = (byte) (msg.length & 0xFF);
                            System.arraycopy(msg, 0, framed, 5, msg.length);
                            kof_h2_send(out, 0x0, 0, stream, framed);
                        }
                    }
                    kof_h2_send(out, 0x1, 0x5, stream, kof_hpack_encode(
                            java.util.List.of("grpc-status"), java.util.List.of("0")));
                }


                """;
    }
}
