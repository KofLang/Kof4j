package dev.kof.runtime;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;
import org.graalvm.polyglot.proxy.ProxyExecutable;

/**
 * A14 (#1159): the KofJS media host bridge for the Video and Mic faces —
 * the video container metadata reader (MP4/MOV {@code mvhd} scan, ISO-BMFF
 * box sizes incl. the 64-bit largesize and size==0 forms) and the microphone
 * capture over {@code javax.sound.sampled}. Mirrors the JVM runtime
 * byte-for-byte; {@link KofJsMediaBridge} owns the handle tables.
 */
final class KofJsMediaVideoBridge {

    private KofJsMediaVideoBridge() {}

    private static final class VideoFile {
        final byte[] data;
        final String format;
        final String path;
        final int durationMs;

        VideoFile(byte[] data, String format, String path, int durationMs) {
            this.data = data;
            this.format = format;
            this.path = path;
            this.durationMs = durationMs;
        }
    }

    private static final ConcurrentHashMap<Integer, VideoFile> VIDEOS = new ConcurrentHashMap<>();
    private static final AtomicInteger SEQ = new AtomicInteger();

    static void install(Map<String, Object> platform) {
        platform.put("media_video_open", (ProxyExecutable) a -> videoOpen(str(a, 0)));
        platform.put("media_video_path", (ProxyExecutable) a -> videoGet(num(a, 0)).path);
        platform.put("media_video_size", (ProxyExecutable) a -> videoGet(num(a, 0)).data.length);
        platform.put("media_video_format", (ProxyExecutable) a -> videoGet(num(a, 0)).format);
        platform.put("media_video_duration_ms", (ProxyExecutable) a -> videoGet(num(a, 0)).durationMs);
        platform.put("media_video_bytes", (ProxyExecutable) a -> {
            byte[] d = videoGet(num(a, 0)).data;
            int[] out = new int[d.length];
            for (int i = 0; i < d.length; i++) out[i] = d[i];
            return out;
        });
        platform.put("media_video_close", (ProxyExecutable) a -> {
            VIDEOS.remove(num(a, 0));
            return 0;
        });
        platform.put("media_mic_list", (ProxyExecutable) a -> {
            ArrayList<String> out = new ArrayList<>();
            for (javax.sound.sampled.Mixer.Info m : AudioSystem.getMixerInfo()) {
                out.add(m.getName());
            }
            return out;
        });
        platform.put("media_mic_record", (ProxyExecutable) a -> micRecord(num(a, 0)));
    }

    private static String str(org.graalvm.polyglot.Value[] a, int i) {
        return KofJsMediaBridge.str(a, i);
    }

    private static int num(org.graalvm.polyglot.Value[] a, int i) {
        return KofJsMediaBridge.num(a, i);
    }

    private static int videoOpen(String path) {
        try {
            Path p = KofJsMediaBridge.resolve(path);
            if (!Files.isRegularFile(p)) {
                throw new RuntimeException("file not found: " + path);
            }
            byte[] data = Files.readAllBytes(p);
            int id = SEQ.incrementAndGet();
            VIDEOS.put(id, new VideoFile(data, videoFormat(p.getFileName().toString()),
                    path, mp4DurationMs(data)));
            return id;
        } catch (java.io.IOException e) {
            throw new RuntimeException("Video.open failed: " + e.getMessage(), e);
        }
    }

    private static String videoFormat(String fileName) {
        String n = fileName == null ? "" : fileName.toLowerCase();
        int dot = n.lastIndexOf('.');
        if (dot < 0) return "mp4";
        String ext = n.substring(dot + 1);
        if (ext.equals("mpeg") || ext.equals("mpg")) return "mpeg";
        return ext;
    }

    private static VideoFile videoGet(int id) {
        VideoFile v = VIDEOS.get(id);
        if (v == null) throw new IllegalStateException("invalid video: " + id);
        return v;
    }

    private static long boxSize(byte[] b, int pos, long limit) {
        long size = be32(b, pos) & 0xFFFFFFFFL;
        if (size == 1) {
            if (pos + 16 > limit) return -1;
            long large = 0;
            for (int i = 0; i < 8; i++) large = (large << 8) | (b[pos + 8 + i] & 0xFFL);
            return large;
        }
        if (size == 0) return limit - pos;
        return size;
    }

    /** MP4/MOV duration in ms from the first moov/mvhd (v0/v1). */
    static int mp4DurationMs(byte[] b) {
        long size = b.length;
        long pos = 0;
        while (pos + 8 <= size) {
            long boxSize = boxSize(b, (int) pos, size);
            if (boxSize < 8) break;
            String type = new String(b, (int) pos + 4, 4,
                    java.nio.charset.StandardCharsets.ISO_8859_1);
            if ("moov".equals(type)) {
                return mp4MvhdDuration(b, (int) pos + 8, (int) (pos + boxSize));
            }
            pos += boxSize;
        }
        return 0;
    }

    private static int mp4MvhdDuration(byte[] b, int from, int to) {
        int pos = from;
        while (pos + 8 <= to) {
            long boxSize = boxSize(b, pos, to);
            if (boxSize < 8) break;
            String type = new String(b, pos + 4, 4,
                    java.nio.charset.StandardCharsets.ISO_8859_1);
            if ("mvhd".equals(type)) {
                int version = b[pos + 8] & 0xFF;
                if (version == 1) {
                    if (pos + 40 > to) break;
                    long duration = ((long) (b[pos + 32] & 0xFF) << 56)
                            | ((long) (b[pos + 33] & 0xFF) << 48)
                            | ((long) (b[pos + 34] & 0xFF) << 40)
                            | ((long) (b[pos + 35] & 0xFF) << 32)
                            | ((long) be32(b, pos + 36));
                    int timescale = be32(b, pos + 28);
                    return timescale > 0 ? (int) Math.min(Integer.MAX_VALUE,
                            duration * 1000L / timescale) : 0;
                }
                if (pos + 28 > to) break;
                long duration = be32(b, pos + 24);
                int timescale = be32(b, pos + 20);
                return timescale > 0 ? (int) Math.min(Integer.MAX_VALUE,
                        duration * 1000L / timescale) : 0;
            }
            pos += (int) boxSize;
        }
        return 0;
    }

    private static int be32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF);
    }

    // ── Mic (javax.sound.sampled; MEDIA003 when no hardware) ─────────────

    private static AudioFormat micFormat() {
        return new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                16000, 16, 1, 2, 16000.0f, true);
    }

    private static int micRecord(int seconds) {
        try {
            return micRecordImpl(seconds);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("MEDIA003")) throw e;
            throw new RuntimeException("microphone unavailable (MEDIA003): " + e.getMessage(), e);
        } catch (Throwable e) {
            throw new RuntimeException("microphone unavailable (MEDIA003): " + e, e);
        }
    }

    private static int micRecordImpl(int seconds) {
        AudioFormat fmt = micFormat();
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, fmt);
        try {
            if (!AudioSystem.isLineSupported(info)) {
                throw new RuntimeException(
                        "no microphone available in this environment (MEDIA003)");
            }
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("sem microfone")) throw e;
            throw new RuntimeException(
                    "no microphone available in this environment (MEDIA003)", e);
        }
        int total = 16000 * Math.max(1, seconds) * 2;
        byte[] buf = new byte[total];
        int read = 0;
        try (var line = (TargetDataLine) AudioSystem.getLine(info)) {
            line.open(fmt);
            line.start();
            while (read < buf.length) {
                int n = line.read(buf, read, Math.min(2048, buf.length - read));
                if (n <= 0) break;
                read += n;
            }
            line.stop();
        } catch (LineUnavailableException e) {
            throw new RuntimeException("microphone unavailable (MEDIA003): " + e.getMessage(), e);
        }
        byte[] pcm = new byte[read];
        System.arraycopy(buf, 0, pcm, 0, read);
        return KofJsMediaBridge.audioStore(new KofJsMediaBridge.AudioData(pcm, 16000, 1));
    }
}
