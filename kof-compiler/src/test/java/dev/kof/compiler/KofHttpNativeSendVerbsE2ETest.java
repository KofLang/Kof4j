package dev.kof.compiler;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * §K14 of the Énois migration (measured 08/12): on native x86-64 `http.send`
 * threw `kof.http: no nativo, http.send aceita so' GET e HEAD (HTTP002)` for
 * every method whose first byte was not G/H, although the verb helpers
 * (`kof_http_post_put_delete_patch_headers`) already existed — the RESPONSE
 * handle simply never routed them. Every Énois panel write (submit, edit,
 * resubmit, delete) was unreachable from the native build.
 *
 * <p>RED-first: POST/PUT/PATCH/DELETE must reach a local server with their body
 * and return that server's status. GET keeps working.
 */
class KofHttpNativeSendVerbsE2ETest {

    private HttpServer server;
    private final List<String> seen = new CopyOnWriteArrayList<>();

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    private int start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            seen.add(ex.getRequestMethod() + " " + ex.getRequestURI().getPath() + " " + body);
            String reply = "{\"m\":\"" + ex.getRequestMethod() + "\"}";
            byte[] bytes = reply.getBytes(StandardCharsets.UTF_8);
            int status = "DELETE".equals(ex.getRequestMethod()) ? 204 : 201;
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(status, "DELETE".equals(ex.getRequestMethod()) ? -1 : bytes.length);
            if (!"DELETE".equals(ex.getRequestMethod())) {
                try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
            }
            ex.close();
        });
        server.start();
        return server.getAddress().getPort();
    }

    @Test
    void everyVerbReachesTheServer(@TempDir Path dir) throws Exception {
        int port = start();
        String src = String.join("\n",
                "main() {",
                "    val base = \"http://127.0.0.1:" + port + "\"",
                "    println(\"get=\" + http.send(\"GET\", base + \"/g\", null, null).status())",
                "    val p = http.send(\"POST\", base + \"/p\", \"{\\\"a\\\":1}\", \"Content-Type: application/json\")",
                "    println(\"post=\" + p.status() + \" body=\" + p.body())",
                "    println(\"put=\" + http.send(\"PUT\", base + \"/u\", \"x\", null).status())",
                "    println(\"patch=\" + http.send(\"PATCH\", base + \"/pa\", \"y\", null).status())",
                "    println(\"del=\" + http.send(\"DELETE\", base + \"/d\", null, null).status())",
                "}",
                "");
        Files.writeString(dir.resolve("W.kf"), src);
        CompilationResult r = new CompilerDriver().compile(dir.resolve("W.kf"),
                dir.resolve("o"), Target.NATIVE);
        assertTrue(r.success(), "NATIVE: " + r.diagnostics().getDiagnostics());
        Process proc = new ProcessBuilder(dir.resolve("o/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(proc.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        assertEquals(0, proc.waitFor(), "native: " + out);
        assertTrue(out.contains("get=201"), "GET keeps working: " + out);
        assertTrue(out.contains("post=201 body={\"m\":\"POST\"}"),
                "POST reaches the server and returns its body (§K14): " + out);
        assertTrue(out.contains("put=201"), "PUT: " + out);
        assertTrue(out.contains("patch=201"), "PATCH: " + out);
        assertTrue(out.contains("del=204"), "DELETE: " + out);
        assertTrue(seen.contains("POST /p {\"a\":1}"), "the server received the POST body: " + seen);
        assertTrue(seen.contains("PATCH /pa y"), "the server received the PATCH: " + seen);
        assertTrue(seen.contains("DELETE /d "), "the server received the DELETE: " + seen);
    }
}