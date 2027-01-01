package dev.kof.runtime;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import org.graalvm.polyglot.Value;
import org.graalvm.polyglot.proxy.ProxyExecutable;

/**
 * A14 (#1159): the KofJS media host bridge — image and audio faces of
 * {@code kof.media} on the JS target, delegating to the SAME host JDK
 * facilities as the JVM runtime ({@code javax.imageio} for images, the WAV
 * codec for audio). The generated JS runtime ({@code JsRuntimeMedia}) calls
 * these through {@code kof_platform.media_*}.
 *
 * <p>The handle model mirrors the JVM runtime: opaque Int ids in a process
 * map; relative paths resolve against {@code kof.root} (or the working
 * directory), like the JVM runtime's {@code kof_media_resolve}. Video and
 * microphone live in {@link KofJsMediaVideoBridge}.
 */
final class KofJsMediaBridge {

    private KofJsMediaBridge() {}

    static final class AudioData {
        final byte[] pcm;
        final int sampleRate;
        final int channels;

        AudioData(byte[] pcm, int sampleRate, int channels) {
            this.pcm = pcm;
            this.sampleRate = sampleRate;
            this.channels = channels;
        }

        int durationMs() {
            if (sampleRate <= 0 || channels <= 0) return 0;
            long frames = pcm.length / (2L * channels);
            return (int) (frames * 1000L / sampleRate);
        }
    }

    static final class ImageFile {
        final BufferedImage image;
        final String format;
        final String path;

        ImageFile(BufferedImage image, String format, String path) {
            this.image = image;
            this.format = format;
            this.path = path;
        }
    }

    private static final ConcurrentHashMap<Integer, ImageFile> IMAGES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, AudioData> AUDIO = new ConcurrentHashMap<>();
    private static final AtomicInteger SEQ = new AtomicInteger();

    static void install(Map<String, Object> platform) {
        platform.put("media_image_open", (ProxyExecutable) a -> imageOpen(str(a, 0)));
        platform.put("media_image_width", (ProxyExecutable) a -> imageGet(num(a, 0)).image.getWidth());
        platform.put("media_image_height", (ProxyExecutable) a -> imageGet(num(a, 0)).image.getHeight());
        platform.put("media_image_format", (ProxyExecutable) a -> imageGet(num(a, 0)).format);
        platform.put("media_image_save", (ProxyExecutable) a ->
                imageSaveFmt(num(a, 0), str(a, 1), formatOf(Path.of(str(a, 1)).getFileName().toString())));
        platform.put("media_image_save_fmt", (ProxyExecutable) a ->
                imageSaveFmt(num(a, 0), str(a, 1), str(a, 2)));
        platform.put("media_image_data_uri", (ProxyExecutable) a -> imageDataUri(num(a, 0)));
        platform.put("media_image_bytes", (ProxyExecutable) a ->
                imageBytesFmt(num(a, 0), imageGet(num(a, 0)).format));
        platform.put("media_image_bytes_fmt", (ProxyExecutable) a -> imageBytesFmt(num(a, 0), str(a, 1)));
        platform.put("media_image_close", (ProxyExecutable) a -> {
            IMAGES.remove(num(a, 0));
            return 0;
        });
        platform.put("media_audio_open_wav", (ProxyExecutable) a -> audioOpenWav(str(a, 0)));
        platform.put("media_audio_sample_rate", (ProxyExecutable) a -> audioGet(num(a, 0)).sampleRate);
        platform.put("media_audio_duration_ms", (ProxyExecutable) a -> audioGet(num(a, 0)).durationMs());
        platform.put("media_audio_save_wav", (ProxyExecutable) a -> audioSaveWav(num(a, 0), str(a, 1)));
        platform.put("media_audio_pcm_bytes", (ProxyExecutable) a -> {
            byte[] pcm = audioGet(num(a, 0)).pcm;
            int[] out = new int[pcm.length];
            for (int i = 0; i < pcm.length; i++) out[i] = pcm[i];
            return out;
        });
    }

    static String str(Value[] a, int i) {
        return a[i] == null || a[i].isNull() ? null : a[i].asString();
    }

    static int num(Value[] a, int i) {
        return (int) a[i].asDouble();
    }

    static String root() {
        String root = System.getProperty("kof.root");
        return root == null || root.isBlank()
                ? System.getProperty("user.dir", ".") : root;
    }

    static Path resolve(String p) {
        Path path = Path.of(p);
        if (path.isAbsolute()) return path.toAbsolutePath().normalize();
        return Path.of(root()).toAbsolutePath().normalize().resolve(p).normalize();
    }

    static String formatOf(String fileName) {
        String n = fileName == null ? "" : fileName.toLowerCase();
        int dot = n.lastIndexOf('.');
        if (dot < 0) return "png";
        String ext = n.substring(dot + 1);
        if (ext.equals("jpg") || ext.equals("jpeg")) return "jpeg";
        if (ext.equals("gif")) return "gif";
        if (ext.equals("bmp")) return "bmp";
        if (ext.equals("webp")) return "webp";
        return "png";
    }

    // ── Image ────────────────────────────────────────────────────────────

    private static int imageOpen(String path) {
        try {
            Path p = resolve(path);
            if (!Files.isRegularFile(p)) {
                throw new RuntimeException("file not found: " + path);
            }
            BufferedImage img = ImageIO.read(p.toFile());
            if (img == null) {
                throw new RuntimeException("unsupported image format: " + path);
            }
            int id = SEQ.incrementAndGet();
            IMAGES.put(id, new ImageFile(img, formatOf(p.getFileName().toString()), path));
            return id;
        } catch (java.io.IOException e) {
            throw new RuntimeException("Image.open failed: " + e.getMessage(), e);
        }
    }

    private static ImageFile imageGet(int id) {
        ImageFile f = IMAGES.get(id);
        if (f == null) throw new IllegalStateException("invalid image: " + id);
        return f;
    }

    private static int imageSaveFmt(int id, String path, String fmt) {
        try {
            Path p = resolve(path);
            if (p.getParent() != null) Files.createDirectories(p.getParent());
            boolean ok = ImageIO.write(imageGet(id).image, fmt, p.toFile());
            if (!ok) throw new RuntimeException("no writer for format '" + fmt + "'");
            return 1;
        } catch (java.io.IOException e) {
            throw new RuntimeException("Image.save failed: " + e.getMessage(), e);
        }
    }

    private static String imageDataUri(int id) {
        try {
            ImageFile f = imageGet(id);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            if (!ImageIO.write(f.image, f.format, bos)) {
                throw new RuntimeException("no writer for format '" + f.format + "'");
            }
            return "data:image/" + f.format + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (java.io.IOException e) {
            throw new RuntimeException("Image.dataUri failed: " + e.getMessage(), e);
        }
    }

    private static int[] imageBytesFmt(int id, String fmt) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            if (!ImageIO.write(imageGet(id).image, fmt, bos)) {
                throw new RuntimeException("no writer for format '" + fmt + "'");
            }
            byte[] b = bos.toByteArray();
            int[] out = new int[b.length];
            for (int i = 0; i < b.length; i++) out[i] = b[i];
            return out;
        } catch (java.io.IOException e) {
            throw new RuntimeException("Image.bytes failed: " + e.getMessage(), e);
        }
    }

    // ── Audio (WAV PCM 16-bit) ───────────────────────────────────────────

    private static int audioOpenWav(String path) {
        try {
            return audioStore(readWav(resolve(path)));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Audio.openWav failed: " + e.getMessage(), e);
        }
    }

    static int audioStore(AudioData a) {
        int id = SEQ.incrementAndGet();
        AUDIO.put(id, a);
        return id;
    }

    private static AudioData audioGet(int id) {
        AudioData a = AUDIO.get(id);
        if (a == null) throw new IllegalStateException("invalid audio: " + id);
        return a;
    }

    private static int audioSaveWav(int id, String path) {
        try {
            Path p = resolve(path);
            if (p.getParent() != null) Files.createDirectories(p.getParent());
            Files.write(p, writeWav(audioGet(id)));
            return 1;
        } catch (java.io.IOException e) {
            throw new RuntimeException("Audio.saveWav failed: " + e.getMessage(), e);
        }
    }

    private static int le16(byte[] b, int off) {
        return (b[off] & 0xFF) | (b[off + 1] & 0xFF) << 8;
    }

    private static int le32(byte[] b, int off) {
        return (b[off] & 0xFF) | (b[off + 1] & 0xFF) << 8
                | (b[off + 2] & 0xFF) << 16 | (b[off + 3] & 0xFF) << 24;
    }

    /** Reads a RIFF/WAVE PCM 16-bit file; other codecs refuse honestly. */
    private static AudioData readWav(Path p) throws java.io.IOException {
        byte[] all = Files.readAllBytes(p);
        if (all.length < 12
                || all[0] != 'R' || all[1] != 'I' || all[2] != 'F' || all[3] != 'F'
                || all[8] != 'W' || all[9] != 'A' || all[10] != 'V' || all[11] != 'E') {
            throw new RuntimeException("not a WAV RIFF: " + p);
        }
        int channels = 0, sampleRate = 0, bits = 0;
        byte[] data = null;
        int pos = 12;
        while (pos + 8 <= all.length) {
            String cid = new String(all, pos, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
            int size = le32(all, pos + 4);
            int body = pos + 8;
            if (body + size > all.length) break;
            if ("fmt ".equals(cid)) {
                int audioFormat = le16(all, body);
                channels = le16(all, body + 2);
                sampleRate = le32(all, body + 4);
                bits = le16(all, body + 14);
                if (audioFormat != 1) {
                    throw new RuntimeException("unsupported WAV: codec " + audioFormat + " (needs PCM 1)");
                }
            } else if ("data".equals(cid)) {
                data = new byte[size];
                System.arraycopy(all, body, data, 0, size);
            }
            pos = body + size + (size & 1);
        }
        if (data == null || sampleRate <= 0 || bits != 16) {
            throw new RuntimeException("unsupported WAV: needs PCM 16-bit (bits=" + bits + ")");
        }
        return new AudioData(data, sampleRate, channels);
    }

    private static byte[] writeWav(AudioData a) {
        byte[] pcm = a.pcm;
        int ch = a.channels, rate = a.sampleRate;
        int byteRate = rate * ch * 2;
        int blockAlign = ch * 2;
        byte[] out = new byte[44 + pcm.length];
        out[0] = 'R'; out[1] = 'I'; out[2] = 'F'; out[3] = 'F';
        putLe32(out, 4, 36 + pcm.length);
        out[8] = 'W'; out[9] = 'A'; out[10] = 'V'; out[11] = 'E';
        out[12] = 'f'; out[13] = 'm'; out[14] = 't'; out[15] = ' ';
        putLe32(out, 16, 16);
        putLe16(out, 20, 1);
        putLe16(out, 22, ch);
        putLe32(out, 24, rate);
        putLe32(out, 28, byteRate);
        putLe16(out, 32, blockAlign);
        putLe16(out, 34, 16);
        out[36] = 'd'; out[37] = 'a'; out[38] = 't'; out[39] = 'a';
        putLe32(out, 40, pcm.length);
        System.arraycopy(pcm, 0, out, 44, pcm.length);
        return out;
    }

    private static void putLe16(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >> 8) & 0xFF);
    }

    private static void putLe32(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >> 8) & 0xFF);
        b[off + 2] = (byte) ((v >> 16) & 0xFF);
        b[off + 3] = (byte) ((v >> 24) & 0xFF);
    }
}
