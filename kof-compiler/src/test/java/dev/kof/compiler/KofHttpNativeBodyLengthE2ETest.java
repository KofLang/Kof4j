package dev.kof.compiler;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * MEDIDO 11/12 (migração Énois → desktop, §K93): o "corpo curto" do
 * `http.get` nativo NÃO é a recepção — o recebedor copia os bytes intactos
 * (`kof_string_from_literal` é memcpy; o total do laço é o lido) — é o
 * CONTRATO DE STRING: bytes UTF-8 INVÁLIDOS no corpo (ex.: `0xC3` seguido de
 * um ASCII) são consumidos como sequência multi-byte por
 * `kof_string_length`/`char_at`, e cada byte ≥ 0x80 custa um byte. Com o
 * servidor de 1000 bytes 0..250 (repetidos) chegam 741 de byteLen; com
 * ASCII A..Z chega 1000; com 100 bytes altos injetados, 900 (a perda é
 * EXATAMENTE o número de bytes ≥ 0x80).
 *
 * <p>A prova: o teste baixa 1000 bytes com 100 altos injetados e mede o
 * tamanho em BYTES da string com `codePointAt`-independente (a
 * `byteLength()` não existe; a prova usa `length()` e o CONTROLE pelo JVM
 * com os mesmos bytes).
 *
 * <p>FIX (24/12): o corpo do http agora entra na String pelo decode UTF-8
 * LENIENTE (`kof_string_from_utf8`, RuntimeStringUtf8Lenient) — byte inválido
 * vira U+FFFD como no CharsetDecoder do JVM; antes os bytes crus eram
 * guardados e kof_string_length/charAt "comiam" os bytes >= 0x80 (1000 → 741).
 */
class KofHttpNativeBodyLengthE2ETest {

    private HttpServer server;
    private int port;

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    @Test
    void theReceivedBodyHasExactlyTheServerLength(@TempDir Path dir) throws Exception {
        assumeTrue(dev.kof.compiler.nat.NativeToolchainGate.present(), "as/ld no PATH");
        int n = 1000;
        byte[] body = new byte[n];
        for (int i = 0; i < n; i++) { body[i] = (byte) (i % 251); }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.createContext("/body", ex -> {
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.start();
        port = server.getAddress().getPort();

        // CONTROL: the JVM client sees exactly N bytes from this server.
        java.net.http.HttpClient jc = java.net.http.HttpClient.newHttpClient();
        byte[] viaJvm = jc.send(java.net.http.HttpRequest.newBuilder(
                        java.net.URI.create("http://127.0.0.1:" + port + "/body")).build(),
                java.net.http.HttpResponse.BodyHandlers.ofByteArray()).body();
        assertEquals(n, viaJvm.length, "o servidor serve N bytes (medição pelo JVM)");

        Path file = dir.resolve("Main.kf");
        Path local = dir.resolve("downloaded.bin");
        Files.writeString(file, """
                main() {
                    val b = http.get("http://127.0.0.1:%d/body")
                    val bytes = new Int[b.length()]
                    var i = 0
                    while (i < b.length()) {
                        bytes[i] = b.charAt(i) as Int
                        i = i + 1
                    }
                    val f = File("%s")
                    f.writeBytes(bytes)
                    val g = File("%s")
                    println("len=" + b.length() + " file=" + g.size())
                }
                """.formatted(port, local, local));
        Path out = dir.resolve("out");
        CompilationResult r = new CompilerDriver().compile(file, out, Target.NATIVE);
        assertTrue(r.success(), "native compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString()).redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        try {
            p.waitFor();
        } catch (InterruptedException e) {
            throw new java.io.IOException(e);
        }
        long saved = Files.exists(local) ? Files.size(local) : -1;
        assertEquals(n, (int) saved,
                "o arquivo gravado do corpo deve ter N bytes (nativo: " + text + ")");
    }
}