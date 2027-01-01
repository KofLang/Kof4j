package dev.kof.runtime;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.graalvm.polyglot.proxy.ProxyExecutable;

/**
 * A14 (#1159): host support for {@code app.serveDir} on the KofJS web server.
 * Resolves the request into a confined file under the configured directory
 * (traversal blocked by normalize + startsWith, same as the JVM runtime),
 * reports the content type and size, and reads the requested inclusive
 * byte range. The JS pump ({@code JsRuntimeUiWeb}) applies the HTTP framing
 * and Range semantics (206/416) exactly like the JVM dispatch.
 */
final class KofJsServeDirBridge {

    private KofJsServeDirBridge() {}

    static void install(Map<String, Object> platform) {
        platform.put("static_meta", (ProxyExecutable) a -> staticMeta(
                a[0].isNull() ? null : a[0].asString(),
                a[1].isNull() ? null : a[1].asString()));
        platform.put("static_read", (ProxyExecutable) a -> {
            String base = a[0].isNull() ? null : a[0].asString();
            String rel = a[1].isNull() ? null : a[1].asString();
            long start = (long) a[2].asDouble();
            long end = (long) a[3].asDouble();
            return staticRead(base, rel, start, end);
        });
    }

    private static Path confined(String base, String rel) {
        if (base == null || rel == null) return null;
        try {
            Path dir = KofJsMediaBridge.resolve(base);
            Path f = dir.resolve(rel).normalize();
            if (!f.startsWith(dir)) return null;
            if (!Files.isRegularFile(f)) return null;
            return f;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String staticMeta(String base, String rel) {
        Path f = confined(base, rel);
        if (f == null) return null;
        try {
            long total = Files.size(f);
            return mime(f.getFileName().toString()) + "|" + total;
        } catch (java.io.IOException e) {
            return null;
        }
    }

    private static byte[] staticRead(String base, String rel, long start, long end) {
        Path f = confined(base, rel);
        if (f == null) return null;
        try (var ch = java.nio.channels.FileChannel.open(f,
                java.nio.file.StandardOpenOption.READ)) {
            long total = ch.size();
            if (end >= total) end = total - 1;
            if (start < 0 || end < start) return new byte[0];
            int len = (int) (end - start + 1);
            byte[] out = new byte[len];
            int read = 0;
            ch.position(start);
            while (read < len) {
                int n = ch.read(java.nio.ByteBuffer.wrap(out, read, len - read));
                if (n < 0) break;
                read += n;
            }
            if (read < len) {
                byte[] trimmed = new byte[read];
                System.arraycopy(out, 0, trimmed, 0, read);
                return trimmed;
            }
            return out;
        } catch (java.io.IOException e) {
            return null;
        }
    }

    private static String mime(String fileName) {
        String n = fileName == null ? "" : fileName.toLowerCase();
        int dot = n.lastIndexOf('.');
        if (dot < 0) return "application/octet-stream";
        switch (n.substring(dot + 1)) {
            case "html", "htm": return "text/html; charset=utf-8";
            case "css": return "text/css; charset=utf-8";
            case "js", "mjs": return "text/javascript; charset=utf-8";
            case "json": return "application/json; charset=utf-8";
            case "txt", "md", "log": return "text/plain; charset=utf-8";
            case "xml", "yaml", "yml": return "application/xml; charset=utf-8";
            case "svg": return "image/svg+xml";
            case "png": return "image/png";
            case "jpg", "jpeg": return "image/jpeg";
            case "gif": return "image/gif";
            case "webp": return "image/webp";
            case "ico": return "image/x-icon";
            case "bmp": return "image/bmp";
            case "avif": return "image/avif";
            case "wav": return "audio/wav";
            case "mp3": return "audio/mpeg";
            case "ogg", "oga": return "audio/ogg";
            case "flac": return "audio/flac";
            case "m4a", "m4b": return "audio/mp4";
            case "mp4", "m4v": return "video/mp4";
            case "mov": return "video/quicktime";
            case "webm": return "video/webm";
            case "mkv": return "video/x-matroska";
            case "avi": return "video/x-msvideo";
            case "mpeg", "mpg": return "video/mpeg";
            case "ts": return "video/mp2t";
            case "3gp": return "video/3gpp";
            case "pdf": return "application/pdf";
            case "woff": return "font/woff";
            case "woff2": return "font/woff2";
            case "ttf": return "font/ttf";
            case "otf": return "font/otf";
            case "wasm": return "application/wasm";
            default: return "application/octet-stream";
        }
    }
}
