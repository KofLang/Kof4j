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
 * MEDIDO 11/12 (migração Énois → desktop, §K91): no nativo x86-64 o corpo
 * devolvido por {@code http.get(url)} chega TRUNCADO — o teste baixa N bytes
 * de um servidor local e o arquivo gravado tem menos que N (o texto do
 * programa traz `len=` e `file=`; a medição de porte fora do JUnit, com o
 * MESMO servidor, viu N=200 → 164, N=1000 → 741, N=100000 → 73732).
 * CONTROLE: um cliente JVM lê exatamente N do mesmo servidor.
 *
 * CAUSA (medido 11/12 na sonda fora do JUnit, servidor cru em Python): o
 * recebedor alinha o início de CADA leitura a um múltiplo global de 128: o
 * corpo (N=1000) chega 0..127 corretos; em 128 entra a antiga posição 132 e
 * todo byte seguinte é o enviado em posição+4. O `read` cabe em 2048 bytes
 * por vez (cabeçalho 60 + 1000 < 2048), então são 4 bytes perdidos por
 * bloco de 128 — os bytes trocados, não só o tamanho. NEXT (nomeado): a
 * remontagem de pacotes no front nativo (a região que produz o bloco de 128).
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