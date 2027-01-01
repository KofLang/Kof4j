package dev.kof.compiler;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A14 (#1159): kof.media and {@code app.serveDir} (with Range requests) on
 * the KofJS target — the same contract the JVM runtime serves, via the host
 * bridge {@code KofJsMediaBridge}/{@code KofJsMediaVideoBridge} (ImageIO,
 * WAV, MP4 mvhd scan, mic) and {@code KofJsServeDirBridge} + the JS pump's
 * static fallback (206/416, traversal blocked, content types).
 */
class KofMediaJsE2ETest {

    private final CompilerDriver driver = new CompilerDriver();
    private String previousRoot;

    @TempDir Path appDir;

    @BeforeEach
    void makeMediaJsAssets() throws IOException {
        Path assets = appDir.resolve("assets");
        Files.createDirectories(assets);
        BufferedImage img = new BufferedImage(37, 41, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                img.setRGB(x, y, (x * 305 | y * 7 | 0x404040) & 0xFFFFFF);
            }
        }
        assertTrue(ImageIO.write(img, "png", assets.resolve("logo.png").toFile()));
        Files.writeString(assets.resolve("style.css"),
                ":root { --accent: #8be9fd; }\nbody { background: var(--accent); }\n");
        Files.write(assets.resolve("tone.wav"), KofMediaSupport.makeWav(16000, 1, 8000));
        Files.write(assets.resolve("clip.mp4"), KofMediaSupport.makeMp4());
        Files.write(assets.resolve("clip-ext.mp4"), KofMediaSupport.makeMp4WithExtendedSizeBoxBeforeMoov());
        previousRoot = System.getProperty("kof.root");
        System.setProperty("kof.root", appDir.toAbsolutePath().toString());
    }

    @AfterEach
    void restoreRoot() {
        if (previousRoot == null) System.clearProperty("kof.root");
        else System.setProperty("kof.root", previousRoot);
    }

    private static Path findJsEntry(Path dir) throws IOException {
        try (var s = Files.walk(dir)) {
            var opt = s.filter(p -> p.getFileName().toString().equals("Default.mjs")).findFirst();
            if (opt.isPresent()) return opt.get();
        }
        try (var s = Files.walk(dir)) {
            return s.filter(p -> p.toString().endsWith(".mjs"))
                    .findFirst().orElseThrow(() -> new IOException("no .mjs in " + dir));
        }
    }

    private int startJs(Path tempDir, String source, int port, String threadName) throws Exception {
        Path src = tempDir.resolve("App-" + port + ".kf");
        Files.writeString(src, source.replace("PORT", String.valueOf(port)));
        Path out = tempDir.resolve("out-" + port);
        CompilationResult r = driver.compile(src, out, Target.JS);
        assertTrue(r.success(), "JS compile: " + r.diagnostics().getDiagnostics());
        Path entry = findJsEntry(out);
        ByteArrayOutputStream serverErr = new ByteArrayOutputStream();
        Thread t = new Thread(() -> {
            try {
                dev.kof.runtime.KofJsRunner.run(entry, OutputStream.nullOutputStream(),
                        java.io.InputStream.nullInputStream(), serverErr);
            } catch (Exception ignored) {
            }
        }, threadName);
        t.setDaemon(true);
        t.start();
        boolean listening = TestServerFixture.awaitTrue(100, 100, () -> {
            try (Socket s = new Socket("127.0.0.1", port)) {
                s.setSoTimeout(200);
                return true;
            } catch (Exception e) {
                return false;
            }
        });
        assertTrue(listening, "server JS não abriu a porta " + port
                + " | stderr: " + serverErr.toString(StandardCharsets.UTF_8));
        return port;
    }

    private String request(int port, String raw) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write(raw.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return TestServerFixture.readResponse(socket.getInputStream());
        }
    }

    private byte[] rawBytes(int port, String raw) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write(raw.getBytes(StandardCharsets.UTF_8));
            out.flush();
            byte[] all = TestServerFixture.readResponseBytes(socket.getInputStream());
            String text = new String(all, StandardCharsets.ISO_8859_1);
            int at = text.indexOf("\r\n\r\n");
            return at < 0 ? all : Arrays.copyOfRange(all, at + 4, all.length);
        }
    }

    private static String bodyOf(String rawResponse) {
        int idx = rawResponse.indexOf("\r\n\r\n");
        return idx >= 0 ? rawResponse.substring(idx + 4) : rawResponse;
    }

    private String headersOf(String rawResponse) {
        int idx = rawResponse.indexOf("\r\n\r\n");
        return idx >= 0 ? rawResponse.substring(0, idx) : rawResponse;
    }

    private static int freePort() throws IOException {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    // ── media faces (Image/Audio/Video/Mic) on JS ────────────────────────

    private static final String MEDIA_APP = """
            main() {
                var app = web.app()
                app.get("/image") {
                    var img = Image.open("assets/logo.png")
                    var fmt = img.format()
                    var size = img.bytes().length
                    var uri = img.dataUri()
                    var prefix = uri.substring(0, 22)
                    img.saveAs("assets/logo-conv.jpg", "jpeg")
                    return "w=" + img.width() + " h=" + img.height() + " fmt=" + fmt
                        + " bytes=" + size + " prefix=" + prefix
                }
                app.get("/audio") {
                    var a = Audio.openWav("assets/tone.wav")
                    a.saveWav("assets/tone-copy.wav")
                    return "sr=" + a.sampleRate() + " ms=" + a.durationMs()
                }
                app.get("/video") {
                    var v = Video.open("assets/clip.mp4")
                    return "fmt=" + v.format() + " size=" + v.size()
                        + " ms=" + v.durationMs() + " path=" + v.path()
                }
                app.get("/video-ext") {
                    var v = Video.open("assets/clip-ext.mp4")
                    return "fmt=" + v.format() + " ms=" + v.durationMs()
                }
                app.get("/mic") {
                    var m = Mic.record(1)
                    return "ok"
                }
                app.listen(PORT)
            }
            """;

    @Test
    void mediaFacesRunOnJs(@TempDir Path tempDir) throws Exception {
        int port = freePort();
        startJs(tempDir, MEDIA_APP, port, "kof-media-js");

        String image = request(port, "GET /image HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(image.startsWith("HTTP/1.1 200"), image);
        String imageBody = bodyOf(image).trim();
        assertTrue(imageBody.startsWith("w=37 h=41 fmt=png bytes="),
                "dimensões e formato reais: " + imageBody);
        assertTrue(imageBody.endsWith("prefix=data:image/png;base64,"),
                "data-URI gerado em runtime: " + imageBody);
        Path converted = appDir.resolve("assets/logo-conv.jpg");
        assertTrue(Files.isRegularFile(converted), "JPEG gravado no disco");
        BufferedImage read = ImageIO.read(converted.toFile());
        assertNotNull(read, "JPEG legível");
        assertEquals(37, read.getWidth());
        assertEquals(41, read.getHeight());

        String audio = request(port, "GET /audio HTTP/1.1\r\nHost: x\r\n\r\n");
        assertEquals("sr=16000 ms=500", bodyOf(audio).trim(), audio);
        assertArrayEquals(Files.readAllBytes(appDir.resolve("assets/tone.wav")),
                Files.readAllBytes(appDir.resolve("assets/tone-copy.wav")),
                "saveWav grava o mesmo PCM");

        String video = request(port, "GET /video HTTP/1.1\r\nHost: x\r\n\r\n");
        long clipLen = Files.size(appDir.resolve("assets/clip.mp4"));
        assertEquals("fmt=mp4 size=" + clipLen + " ms=3000 path=assets/clip.mp4",
                bodyOf(video).trim(), video);

        String videoExt = request(port, "GET /video-ext HTTP/1.1\r\nHost: x\r\n\r\n");
        assertEquals("fmt=mp4 ms=3000", bodyOf(videoExt).trim(),
                "extended-size box before moov must not blind durationMs(): " + videoExt);

        String mic = request(port, "GET /mic HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(mic.contains("MEDIA003") || mic.startsWith("HTTP/1.1 200"),
                "gap honesto (MEDIA003) ou sucesso se houver hardware: " + mic);
    }

    // ── serveDir + Range on JS ───────────────────────────────────────────

    private static final String SERVE_APP = """
            main() {
                var app = web.app()
                app.serveDir("/img", "assets")
                app.listen(PORT)
            }
            """;

    @Test
    void serveDirWithRangeOnJs(@TempDir Path tempDir) throws Exception {
        Files.writeString(appDir.resolve("assets/index.html"), "<html>home</html>");
        int port = freePort();
        startJs(tempDir, SERVE_APP, port, "kof-servedir-js");

        byte[] png = Files.readAllBytes(appDir.resolve("assets/logo.png"));
        byte[] body = rawBytes(port, "GET /img/logo.png HTTP/1.1\r\nHost: x\r\n\r\n");
        assertArrayEquals(png, body, "PNG servido em binário cru");
        String r = request(port, "GET /img/logo.png HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(r.startsWith("HTTP/1.1 200"), r);
        assertTrue(r.contains("Content-Type: image/png"), headersOf(r));
        assertTrue(r.contains("Cache-Control: public"), headersOf(r));

        String css = request(port, "GET /img/style.css HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(css.contains("Content-Type: text/css"), headersOf(css));
        assertEquals(Files.readString(appDir.resolve("assets/style.css")),
                bodyOf(css), "CSS servido como ARQUIVO");

        String traversal = request(port, "GET /img/..%2f..%2fApp.kf HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(traversal.startsWith("HTTP/1.1 404"), "traversal bloqueado: "
                + traversal.split("\r\n", 2)[0]);
        String missing = request(port, "GET /img/nao-existe.png HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(missing.startsWith("HTTP/1.1 404"), missing.split("\r\n", 2)[0]);

        String index = request(port, "GET /img/ HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(index.startsWith("HTTP/1.1 200"), index);
        assertTrue(bodyOf(index).contains("home"), "index.html servido: " + index);

        // Range requests (206/416)
        byte[] full = Files.readAllBytes(appDir.resolve("assets/style.css"));
        byte[] part = rawBytes(port,
                "GET /img/style.css HTTP/1.1\r\nHost: x\r\nRange: bytes=10-19\r\n\r\n");
        assertArrayEquals(Arrays.copyOfRange(full, 10, 20), part, "bytes 10..19");
        String ranged = request(port,
                "GET /img/style.css HTTP/1.1\r\nHost: x\r\nRange: bytes=10-19\r\n\r\n");
        assertTrue(ranged.startsWith("HTTP/1.1 206"), ranged.split("\r\n", 2)[0]);
        assertTrue(ranged.contains("Content-Range: bytes 10-19/" + full.length),
                "Content-Range correto: " + headersOf(ranged));
        assertTrue(ranged.contains("Accept-Ranges: bytes"), headersOf(ranged));

        String unsat = request(port,
                "GET /img/style.css HTTP/1.1\r\nHost: x\r\nRange: bytes=99999-\r\n\r\n");
        assertTrue(unsat.startsWith("HTTP/1.1 416"), unsat.split("\r\n", 2)[0]);
        assertTrue(unsat.contains("Content-Range: bytes */"), headersOf(unsat));

        String ok = request(port, "GET /img/style.css HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(ok.startsWith("HTTP/1.1 200"));
        assertTrue(ok.contains("Accept-Ranges: bytes"), headersOf(ok));
        assertFalse(ok.contains("Content-Range:"), "200 completo não tem Content-Range");
    }

    @Test
    void serveDirRootPrefixOnJs(@TempDir Path tempDir) throws Exception {
        Files.writeString(appDir.resolve("secret.txt"), "top-secret");
        int port = freePort();
        String src = """
                main() {
                    var app = web.app()
                    app.serveDir("/", "assets")
                    app.listen(PORT)
                }
                """;
        startJs(tempDir, src, port, "kof-servedir-root-js");
        assertTrue(request(port, "GET /style.css HTTP/1.1\r\nHost: x\r\n\r\n")
                .startsWith("HTTP/1.1 200"), "arquivo no prefixo raiz serve (200)");
        assertTrue(request(port, "GET /logo.png HTTP/1.1\r\nHost: x\r\n\r\n")
                .startsWith("HTTP/1.1 200"), "binário no prefixo raiz serve (200)");
        assertTrue(request(port, "GET / HTTP/1.1\r\nHost: x\r\n\r\n")
                .startsWith("HTTP/1.1 404"), "sem index.html no dir → 404");
        String traversal = request(port, "GET /..%2fsecret.txt HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(traversal.startsWith("HTTP/1.1 404"), "traversal no prefixo raiz bloqueado (404)");
        assertFalse(traversal.contains("top-secret"), "arquivo fora do dir não vaza");
    }
}
