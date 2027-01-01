package dev.kof.compiler.jvm;

/**
 * Fragmento do source do KofRuntime gerado — HPACK do servidor gRPC do kof.web
 * (B4/#1163): encoder literal sem Huffman/dynamic table (as respostas) e o
 * decoder completo para o que o peer de referencia envia (indice estatico e
 * dinamico, literal com/sem indexacao, strings Huffman RFC 7541).
 */
public final class JvmWebGrpcHpack {

    private JvmWebGrpcHpack() {}

    static String source() {
        return """
                // ── HPACK (B4/#1163): literal encoder + decoder (dynamic + Huffman) ──

                // ── HPACK literal encoder (no Huffman, no dynamic table) ────────────

                private static void kof_hpack_write_int(java.io.ByteArrayOutputStream out, int v,
                                                        int prefixBits, int mask) {
                    int max = (1 << prefixBits) - 1;
                    if (v < max) {
                        out.write(mask | v);
                        return;
                    }
                    out.write(mask | max);
                    int rest = v - max;
                    while (rest >= 128) {
                        out.write((rest & 0x7F) | 0x80);
                        rest >>= 7;
                    }
                    out.write(rest);
                }

                private static void kof_hpack_write_str(java.io.ByteArrayOutputStream out, String s) {
                    byte[] raw = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    kof_hpack_write_int(out, raw.length, 7, 0x00);
                    out.write(raw, 0, raw.length);
                }

                private static int kof_hpack_name_index(String name) {
                    if (name.equals(":status")) return 8;
                    if (name.equals("content-type")) return 31;
                    return 0;
                }

                private static byte[] kof_hpack_encode(java.util.List<String> names,
                                                       java.util.List<String> values) {
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                    for (int i = 0; i < names.size(); i++) {
                        String name = names.get(i);
                        String value = values.get(i);
                        if (name.equals(":status") && value.equals("200")) {
                            out.write(0x88);
                            continue;
                        }
                        int idx = kof_hpack_name_index(name);
                        kof_hpack_write_int(out, idx, 4, 0x00);
                        if (idx == 0) kof_hpack_write_str(out, name);
                        kof_hpack_write_str(out, value);
                    }
                    return out.toByteArray();
                }

                // ── HPACK decoder (indexed, literal, dynamic table, Huffman) ────────

                private static String kof_hpack_static_name(int idx) {
                    return switch (idx) {
                        case 1 -> ":authority";
                        case 2, 3 -> ":method";
                        case 4, 5 -> ":path";
                        case 6, 7 -> ":scheme";
                        case 8, 9, 10, 11, 12, 13, 14 -> ":status";
                        case 15 -> "accept-charset";
                        case 16 -> "accept-encoding";
                        case 17 -> "accept-language";
                        case 18 -> "accept-ranges";
                        case 19 -> "accept";
                        case 20 -> "access-control-allow-origin";
                        case 21 -> "age";
                        case 22 -> "allow";
                        case 23 -> "authorization";
                        case 24 -> "cache-control";
                        case 25 -> "content-disposition";
                        case 26 -> "content-encoding";
                        case 27 -> "content-language";
                        case 28 -> "content-length";
                        case 29 -> "content-location";
                        case 30 -> "content-range";
                        case 31 -> "content-type";
                        case 32 -> "cookie";
                        case 33 -> "date";
                        case 34 -> "etag";
                        case 35 -> "expect";
                        case 36 -> "expires";
                        case 37 -> "from";
                        case 38 -> "host";
                        case 39 -> "if-match";
                        case 40 -> "if-modified-since";
                        case 41 -> "if-none-match";
                        case 42 -> "if-range";
                        case 43 -> "if-unmodified-since";
                        case 44 -> "last-modified";
                        case 45 -> "link";
                        case 46 -> "location";
                        case 47 -> "max-forwards";
                        case 48 -> "proxy-authenticate";
                        case 49 -> "proxy-authorization";
                        case 50 -> "range";
                        case 51 -> "referer";
                        case 52 -> "refresh";
                        case 53 -> "retry-after";
                        case 54 -> "server";
                        case 55 -> "set-cookie";
                        case 56 -> "strict-transport-security";
                        case 57 -> "transfer-encoding";
                        case 58 -> "user-agent";
                        case 59 -> "vary";
                        case 60 -> "via";
                        case 61 -> "www-authenticate";
                        default -> throw new IllegalArgumentException("GRPC004: unknown HPACK static index " + idx);
                    };
                }

                private static String kof_hpack_static_value(int idx) {
                    return switch (idx) {
                        case 2 -> "GET";
                        case 3 -> "POST";
                        case 4 -> "/";
                        case 5 -> "/index.html";
                        case 6 -> "http";
                        case 7 -> "https";
                        case 8 -> "200";
                        case 9 -> "204";
                        case 10 -> "206";
                        case 11 -> "304";
                        case 12 -> "400";
                        case 13 -> "404";
                        case 14 -> "500";
                        case 16 -> "gzip, deflate";
                        default -> "";
                    };
                }

                    private static final int[] KOF_HUFF_CODES = {8184, 8388568, 268435426, 268435427, 268435428, 268435429, 268435430, 268435431, 268435432, 16777194, 1073741820, 268435433, 
                            268435434, 1073741821, 268435435, 268435436, 268435437, 268435438, 268435439, 268435440, 268435441, 268435442, 1073741822, 268435443, 
                            268435444, 268435445, 268435446, 268435447, 268435448, 268435449, 268435450, 268435451, 20, 1016, 1017, 4090, 
                            8185, 21, 248, 2042, 1018, 1019, 249, 2043, 250, 22, 23, 24, 
                            0, 1, 2, 25, 26, 27, 28, 29, 30, 31, 92, 251, 
                            32764, 32, 4091, 1020, 8186, 33, 93, 94, 95, 96, 97, 98, 
                            99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 
                            111, 112, 113, 114, 252, 115, 253, 8187, 524272, 8188, 16380, 34, 
                            32765, 3, 35, 4, 36, 5, 37, 38, 39, 6, 116, 117, 
                            40, 41, 42, 7, 43, 118, 44, 8, 9, 45, 119, 120, 
                            121, 122, 123, 32766, 2044, 16381, 8189, 268435452, 1048550, 4194258, 1048551, 1048552, 
                            4194259, 4194260, 4194261, 8388569, 4194262, 8388570, 8388571, 8388572, 8388573, 8388574, 16777195, 8388575, 
                            16777196, 16777197, 4194263, 8388576, 16777198, 8388577, 8388578, 8388579, 8388580, 2097116, 4194264, 8388581, 
                            4194265, 8388582, 8388583, 16777199, 4194266, 2097117, 1048553, 4194267, 4194268, 8388584, 8388585, 2097118, 
                            8388586, 4194269, 4194270, 16777200, 2097119, 4194271, 8388587, 8388588, 2097120, 2097121, 4194272, 2097122, 
                            8388589, 4194273, 8388590, 8388591, 1048554, 4194274, 4194275, 4194276, 8388592, 4194277, 4194278, 8388593, 
                            67108832, 67108833, 1048555, 524273, 4194279, 8388594, 4194280, 33554412, 67108834, 67108835, 67108836, 134217694, 
                            134217695, 67108837, 16777201, 33554413, 524274, 2097123, 67108838, 134217696, 134217697, 67108839, 134217698, 16777202, 
                            2097124, 2097125, 67108840, 67108841, 268435453, 134217699, 134217700, 134217701, 1048556, 16777203, 1048557, 2097126, 
                            4194281, 2097127, 2097128, 8388595, 4194282, 4194283, 33554414, 33554415, 16777204, 16777205, 67108842, 8388596, 
                            67108843, 134217702, 67108844, 67108845, 134217703, 134217704, 134217705, 134217706, 134217707, 268435454, 134217708, 134217709, 
                            134217710, 134217711, 134217712, 67108846, 1073741823};

                    private static final int[] KOF_HUFF_LENS = {13, 23, 28, 28, 28, 28, 28, 28, 28, 24, 30, 28, 
                            28, 30, 28, 28, 28, 28, 28, 28, 28, 28, 30, 28, 
                            28, 28, 28, 28, 28, 28, 28, 28, 6, 10, 10, 12, 
                            13, 6, 8, 11, 10, 10, 8, 11, 8, 6, 6, 6, 
                            5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 8, 
                            15, 6, 12, 10, 13, 6, 7, 7, 7, 7, 7, 7, 
                            7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 
                            7, 7, 7, 7, 8, 7, 8, 13, 19, 13, 14, 6, 
                            15, 5, 6, 5, 6, 5, 6, 6, 6, 5, 7, 7, 
                            6, 6, 6, 5, 6, 7, 6, 5, 5, 6, 7, 7, 
                            7, 7, 7, 15, 11, 14, 13, 28, 20, 22, 20, 20, 
                            22, 22, 22, 23, 22, 23, 23, 23, 23, 23, 24, 23, 
                            24, 24, 22, 23, 24, 23, 23, 23, 23, 21, 22, 23, 
                            22, 23, 23, 24, 22, 21, 20, 22, 22, 23, 23, 21, 
                            23, 22, 22, 24, 21, 22, 23, 23, 21, 21, 22, 21, 
                            23, 22, 23, 23, 20, 22, 22, 22, 23, 22, 22, 23, 
                            26, 26, 20, 19, 22, 23, 22, 25, 26, 26, 26, 27, 
                            27, 26, 24, 25, 19, 21, 26, 27, 27, 26, 27, 24, 
                            21, 21, 26, 26, 28, 27, 27, 27, 20, 24, 20, 21, 
                            22, 21, 21, 23, 22, 22, 25, 25, 24, 24, 26, 23, 
                            26, 27, 26, 26, 27, 27, 27, 27, 27, 28, 27, 27, 
                            27, 27, 27, 26, 30};

                private static volatile java.util.Map<Long, Integer> KOF_HUFF_TABLE;

                private static java.util.Map<Long, Integer> kof_hpack_table() {
                    java.util.Map<Long, Integer> t = KOF_HUFF_TABLE;
                    if (t != null) return t;
                    java.util.Map<Long, Integer> built = new java.util.HashMap<>(512);
                    for (int i = 0; i < KOF_HUFF_CODES.length; i++) {
                        built.put((((long) KOF_HUFF_LENS[i]) << 32) | (KOF_HUFF_CODES[i] & 0xFFFFFFFFL), i);
                    }
                    KOF_HUFF_TABLE = built;
                    return built;
                }

                private static String kof_huff_decode(byte[] raw, int start, int end) {
                    java.util.Map<Long, Integer> table = kof_hpack_table();
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                    int code = 0;
                    int len = 0;
                    for (int i = start; i < end; i++) {
                        int b = raw[i] & 0xFF;
                        for (int bit = 7; bit >= 0; bit--) {
                            code = (code << 1) | ((b >> bit) & 1);
                            len++;
                            if (len > 30) throw new IllegalArgumentException("GRPC004: invalid HPACK Huffman code");
                            Integer sym = table.get((((long) len) << 32) | (code & 0xFFFFFFFFL));
                            if (sym != null) {
                                if (sym == 256) throw new IllegalArgumentException("GRPC004: unexpected HPACK Huffman EOS");
                                out.write(sym);
                                code = 0;
                                len = 0;
                            }
                        }
                    }
                    if (len > 0) {
                        if (len > 7) throw new IllegalArgumentException("GRPC004: invalid HPACK Huffman padding");
                        int padMask = (1 << len) - 1;
                        if (code != padMask) throw new IllegalArgumentException("GRPC004: invalid HPACK Huffman padding");
                    }
                    return new String(out.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
                }

                private static int[] kof_hpack_decode_int(byte[] raw, int pos, int prefixBits) {
                    int max = (1 << prefixBits) - 1;
                    int v = raw[pos] & max;
                    int p = pos + 1;
                    if (v < max) return new int[]{v, p};
                    int shift = 0;
                    while (true) {
                        if (p >= raw.length) throw new IllegalArgumentException("GRPC004: truncated HPACK integer");
                        int b = raw[p++] & 0xFF;
                        v += (b & 0x7F) << shift;
                        shift += 7;
                        if ((b & 0x80) == 0) break;
                        if (shift > 28) throw new IllegalArgumentException("GRPC004: HPACK integer too large");
                    }
                    return new int[]{v, p};
                }

                private static String kof_hpack_decode_str(byte[] raw, int[] posRef) {
                    int pos = posRef[0];
                    boolean huff = (raw[pos] & 0x80) != 0;
                    int[] r = kof_hpack_decode_int(raw, pos, 7);
                    int len = r[0];
                    int start = r[1];
                    int end = start + len;
                    if (end > raw.length) throw new IllegalArgumentException("GRPC004: truncated HPACK string");
                    posRef[0] = end;
                    if (!huff) return new String(raw, start, len, java.nio.charset.StandardCharsets.UTF_8);
                    return kof_huff_decode(raw, start, end);
                }

                private static String[] kof_hpack_lookup(int idx, java.util.List<String[]> dyn) {
                    if (idx <= 0) throw new IllegalArgumentException("GRPC004: invalid HPACK index 0");
                    if (idx <= 61) return new String[]{kof_hpack_static_name(idx), kof_hpack_static_value(idx)};
                    int di = idx - 62;
                    if (di < 0 || di >= dyn.size()) {
                        throw new IllegalArgumentException("GRPC004: HPACK dynamic index out of range " + idx);
                    }
                    return dyn.get(di);
                }

                private static void kof_hpack_evict(java.util.List<String[]> dyn, int[] sizeRef, int max) {
                    while (sizeRef[0] > max && !dyn.isEmpty()) {
                        String[] ev = dyn.remove(dyn.size() - 1);
                        sizeRef[0] -= 32 + ev[0].getBytes(java.nio.charset.StandardCharsets.UTF_8).length
                                + ev[1].getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                    }
                }

                private static java.util.List<String[]> kof_hpack_decode(byte[] raw, java.util.List<String[]> dyn,
                                                                         int[] sizeRef, int[] maxRef) {
                    java.util.List<String[]> fields = new java.util.ArrayList<>();
                    int pos = 0;
                    while (pos < raw.length) {
                        int b = raw[pos] & 0xFF;
                        if ((b & 0x80) != 0) {
                            int[] r = kof_hpack_decode_int(raw, pos, 7);
                            pos = r[1];
                            String[] pair = kof_hpack_lookup(r[0], dyn);
                            fields.add(new String[]{pair[0], pair[1]});
                        } else if ((b & 0x40) != 0) {
                            int[] r = kof_hpack_decode_int(raw, pos, 6);
                            pos = r[1];
                            String name;
                            if (r[0] == 0) {
                                int[] pr = new int[]{pos};
                                name = kof_hpack_decode_str(raw, pr);
                                pos = pr[0];
                            } else {
                                name = kof_hpack_lookup(r[0], dyn)[0];
                            }
                            int[] pr2 = new int[]{pos};
                            String value = kof_hpack_decode_str(raw, pr2);
                            pos = pr2[0];
                            fields.add(new String[]{name, value});
                            dyn.add(0, new String[]{name, value});
                            sizeRef[0] += 32 + name.getBytes(java.nio.charset.StandardCharsets.UTF_8).length
                                    + value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                            kof_hpack_evict(dyn, sizeRef, maxRef[0]);
                        } else if ((b & 0x20) != 0) {
                            int[] r = kof_hpack_decode_int(raw, pos, 5);
                            pos = r[1];
                            maxRef[0] = r[0];
                            kof_hpack_evict(dyn, sizeRef, maxRef[0]);
                        } else {
                            int[] r = kof_hpack_decode_int(raw, pos, 4);
                            pos = r[1];
                            String name;
                            if (r[0] == 0) {
                                int[] pr = new int[]{pos};
                                name = kof_hpack_decode_str(raw, pr);
                                pos = pr[0];
                            } else {
                                name = kof_hpack_lookup(r[0], dyn)[0];
                            }
                            int[] pr2 = new int[]{pos};
                            String value = kof_hpack_decode_str(raw, pr2);
                            pos = pr2[0];
                            fields.add(new String[]{name, value});
                        }
                    }
                    return fields;
                }


                """;
    }
}
