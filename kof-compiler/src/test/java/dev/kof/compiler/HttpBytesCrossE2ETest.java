package dev.kof.compiler;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * known-bugs §1228/§1298-aux (issue #1184, a fatia cross): o {@code
 * http.send(...).status()/.body()/.bytes()} do cruz riscv64/aarch64 — o
 * {@code kof_http_send_response} + os accessors eram x86-only (§1198) e o
 * {@code ld} recusava com "referência não definida" na forma idiomática
 * (MEDIDO: o build riscv64 falha com undefined reference ANTES desta fatia).
 * O port (NativeRiscvHttpResponse) espelha o handle de duas palavras
 * {status, body} do x86: o corpo sai dos verbos riscv e o status de
 * {@code .Lhttp_last_status} (LIDO DEPOIS do kof_alloc — o allocator riscv
 * clobbera os temporários t*, medido: o status lido antes virava lixo no
 * handle); put/patch/delete roteiam pelo core direto (a convenção dos
 * wrappers do NativeRiscvHttpVerbs — o núcleo riscv não tem as variantes
 * *_headers para eles). O aarch64 herda pelo tradutor.
 *
 * <p>Oráculo regra 5: o MESMO fonte roda no JVM e nos dois cruz sob qemu;
 * os bytes do PNG (0x89 0x50 0x4E 0x47) voltam EXATOS — nunca o U+FFFD.
 * Sem toolchain cross → skip honesto, nunca falso-verde.
 */
class HttpBytesCrossE2ETest {

    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private HttpServer startServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/test.png", ex -> {
            ex.getResponseHeaders().add("Content-Type", "image/png");
            ex.sendResponseHeaders(200, PNG.length);
            try (var os = ex.getResponseBody()) {
                os.write(PNG);
            }
        });
        server.start();
        return server;
    }

    private static String kofSource(int port) {
        return """
                main() {
                    var r = http.send("GET", "http://127.0.0.1:%d/test.png", null, null)
                    println("st=" + r.status())
                    var bs = r.bytes()
                    println("b0=" + bs[0] + " b1=" + bs[1] + " b2=" + bs[2] + " b3=" + bs[3])
                }
                """.formatted(port);
    }

    private static final String GOLDEN =
            "st=200" + System.lineSeparator() + "b0=137 b1=80 b2=78 b3=71";

    @Test
    void sendStatusBytesBindAndMatchOnBothCrosses(@TempDir Path dir) throws Exception {
        HttpServer server = startServer();
        try {
            int port = server.getAddress().getPort();
            for (String[] a : new String[][]{{"riscv64", Target.NATIVE_RISCV64.name()},
                    {"aarch64", Target.NATIVE_AARCH64.name()}}) {
                String arch = a[0];
                Target t = Target.valueOf(a[1]);
                assumeTrue(NativeRiscv64E2ETest.hasToolchain(arch),
                        "cross toolchain " + arch + " + qemu ausente — pulando (NATIVE002)");
                Path src = dir.resolve("bytes-" + arch + ".kf");
                Files.writeString(src, kofSource(port));
                Path out = dir.resolve("out-bytes-" + arch);
                CompilationResult r = driver.compile(src, out, t);
                assertTrue(r.success(),
                        "§1228: o send/status/bytes deve bindar no cruz " + arch
                                + " (o NativeRiscvHttpResponse port; era undefined-reference): "
                                + r.diagnostics().getDiagnostics());
                ProcessBuilder pb = NativeRiscv64E2ETest.qemu(arch, out.resolve("Default/Main"));
                pb.redirectErrorStream(true);
                Process p = pb.start();
                String o = new String(p.getInputStream().readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
                assertTrue(p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS),
                        arch + " must finish");
                assertEquals(0, p.exitValue(), arch + " exit, output: " + o);
                // os bytes do PNG voltam EXATOS (0x89=137, 0x50=80, 0x4E=78, 0x47=71)
                // — nunca o U+FFFD (236) do caminho decodificado
                assertTrue(o.contains("st=200") && o.contains("b0=137 b1=80 b2=78 b3=71"),
                        "JVM-oracle bytes cru no cruz " + arch + " (sem U+FFFD): " + o);
            }
        } finally {
            server.stop(0);
        }
    }

    @Test
    void bytesMatchOnJs(@TempDir Path dir) throws Exception {
        // §1228 (31/12): o JS TAMBÉM tem a face — o http.send guarda o rawBody
        // (BodyHandlers.ofByteArray) e o bytes() devolve Int[] 0-255 (kof_platform.bytesToIntArray);
        // os bytes do PNG voltam EXATOS (137 80 78 71), nunca o U+FFFD.
        HttpServer server = startServer();
        try {
            int port = server.getAddress().getPort();
            Path src = dir.resolve("bytes-js.kf");
            Files.writeString(src, kofSource(port));
            Path out = dir.resolve("out-bytes-js");
            CompilationResult r = driver.compile(src, out, Target.JS);
            assertTrue(r.success(), "JS bytes() compile: " + r.diagnostics().getDiagnostics());
            var stdout = new java.io.ByteArrayOutputStream();
            var stderr = new java.io.ByteArrayOutputStream();
            int exit = dev.kof.runtime.KofJsRunner.run(out.resolve("Default.mjs"), stdout,
                    new java.io.ByteArrayInputStream(new byte[0]), stderr);
            assertEquals(0, exit, () -> "JS exit: " + stderr);
            assertEquals("st=200\nb0=137 b1=80 b2=78 b3=71",
                    stdout.toString(java.nio.charset.StandardCharsets.UTF_8).replace("\r\n", "\n").trim(),
                    "JS bytes cru (sem U+FFFD)");
        } finally {
            server.stop(0);
        }
    }
}
