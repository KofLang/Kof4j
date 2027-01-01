package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * B4/#1163: {@code app.grpc(service, handler)} — the h2c gRPC server on the
 * same {@code kof.web} listener (JVM first). The Kof program registers a
 * service on the app, serves unary + server streaming, answers UNIMPLEMENTED
 * (12) for an unknown service, INTERNAL (13) for a thrown String, and keeps
 * the plain HTTP routes working on the same port. Non-JVM targets refuse with
 * the named gap WEB009.
 */
class GrpcWebAppE2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;
    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "grpc"; }
    @Override public List<String> libraryMarkers() {
        return List.of("Proto.kf", "Frame.kf", "Hpack.kf", "H2.kf", "Client.kf", "Server.kf", "ProtoGen.kf");
    }

    private String runJvm(String source, Path dir) throws Exception {
        Files.createDirectories(dir);
        copyLibrary(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, source);
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        var stdout = new ByteArrayOutputStream();
        var old = System.out;
        try {
            System.setOut(new java.io.PrintStream(stdout, true, StandardCharsets.UTF_8));
            try (var loader = new URLClassLoader(new java.net.URL[]{out.toUri().toURL()},
                    getClass().getClassLoader())) {
                Class.forName("Default.Main", true, loader)
                        .getMethod("main", String[].class).invoke(null, (Object) new String[0]);
            }
        } finally {
            System.setOut(old);
        }
        return stdout.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").strip();
    }

    private static int freePort() throws Exception {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    @Test
    void appGrpcServesUnaryStreamingErrorsAndHttpOnOneListener() throws Exception {
        int port = freePort();
        String source = """
                import grpc.Client
                import grpc.Proto

                Byte[] bareVarint(Int value) {
                    var w = newWriter()
                    w = varint(w, value as Long)
                    return bytes(w)
                }

                Int fieldValue(Byte[] msg) {
                    var t = readTag(Reader(msg, 0))
                    return readVarint(t.reader).value
                }

                main() {
                    var app = web.app()
                    app.get("/ping") { return "pong" }
                    app.grpc("pkg.Svc", (path: String, msg: Byte[]) -> {
                        if (path == "/pkg.Svc/Unary") {
                            return listOf(bareVarint(fieldValue(msg) + 1))
                        }
                        if (path == "/pkg.Svc/Stream") {
                            var v = fieldValue(msg)
                            return listOf(bareVarint(v * 10), bareVarint(v * 100))
                        }
                        throw "boom"
                    })
                    var srv = spawn { app.listen(PORT) }
                    var ready = false
                    var tries = 0
                    while (!ready && tries < 100) {
                        try {
                            var probe = net.connect("127.0.0.1", PORT)
                            probe.close()
                            ready = true
                        } catch (String e) {
                            tries = tries + 1
                        }
                    }
                    var c1 = net.connect("127.0.0.1", PORT)
                    var r1 = call(Transport(c1), "127.0.0.1:PORT", "/pkg.Svc/Unary", probeMessage(41))
                    c1.close()
                    println("unary=" + r1.status + ":" + probeValue(r1.payload))
                    var c2 = net.connect("127.0.0.1", PORT)
                    var r2 = streamCall(Transport(c2), "127.0.0.1:PORT", "/pkg.Svc/Stream", probeMessage(3))
                    c2.close()
                    println("stream=" + r2.status + ":" + r2.payloads.size
                        + ":" + probeValue(r2.payloads.get(0)) + ":" + probeValue(r2.payloads.get(1)))
                    var c3 = net.connect("127.0.0.1", PORT)
                    var r3 = call(Transport(c3), "127.0.0.1:PORT", "/pkg.Other/Missing", probeMessage(1))
                    c3.close()
                    println("missing=" + r3.status + ":" + r3.message)
                    var c4 = net.connect("127.0.0.1", PORT)
                    var r4 = call(Transport(c4), "127.0.0.1:PORT", "/pkg.Svc/Fail", probeMessage(1))
                    c4.close()
                    println("fail=" + r4.status + ":" + r4.message)
                    println("http=" + http.get("http://127.0.0.1:PORT/ping"))
                    app.close()
                    await srv
                    println("done")
                }
                """.replace("PORT", String.valueOf(port));
        String out = runJvm(source, tmp.resolve("server"));
        String expected = String.join("\n",
                "unary=0:42",
                "stream=0:2:30:300",
                "missing=12:unimplemented: /pkg.Other/Missing",
                "fail=13:boom",
                "http=pong",
                "done");
        assertEquals(expected, out);
    }

    @Test
    void nonJvmTargetsRefuseWithWeb009() throws Exception {
        Path dir = tmp.resolve("gap");
        Files.createDirectories(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, """
                main() {
                    var app = web.app()
                    app.grpc("pkg.Svc", (path: String, msg: Byte[]) -> {
                        return listOf(msg)
                    })
                    app.listen(8123)
                }
                """);
        CompilationResult js = driver.compile(src, dir.resolve("out-js"), Target.JS);
        assertFalse(js.success(), "JS must refuse app.grpc");
        assertTrue(js.diagnostics().getDiagnostics().toString().contains("WEB009"),
                "JS diagnostic: " + js.diagnostics().getDiagnostics());
        CompilationResult nat = driver.compile(src, dir.resolve("out-nat"), Target.NATIVE);
        assertFalse(nat.success(), "Native must refuse app.grpc");
        assertTrue(nat.diagnostics().getDiagnostics().toString().contains("WEB009"),
                "Native diagnostic: " + nat.diagnostics().getDiagnostics());
    }
}
