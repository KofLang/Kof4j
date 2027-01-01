package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * B4/#1163 (first server slice): {@code libs/grpc/Server.kf} — h2c HTTP/2 +
 * gRPC framing for UNARY and SERVER-STREAMING calls in pure Kof over kof.net.
 * A spawned server answers a unary call (value+1), a server-streaming call
 * (two DATA messages: v*10 and v*100), and an unknown path (INTERNAL
 * grpc-status 13 + percent-encoded message) to the Kof client faces
 * (call / streamCall).
 */
class GrpcServerE2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "grpc"; }

    @Override public List<String> libraryMarkers() {
        return List.of("Proto.kf", "Frame.kf", "Hpack.kf", "H2.kf", "Client.kf", "Server.kf");
    }

    private static int freePort() throws Exception {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    @Test
    void serverAnswersUnaryServerStreamingAndErrorOnJvm() throws Exception {
        int port = freePort();
        Path dir = tmp.resolve("srv");
        Files.createDirectories(dir);
        copyLibrary(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, """
                import grpc.Server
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
                    var l = net.listen(PORT)
                    var srv = spawn {
                        serveN(l, (path: String, msg: Byte[]) -> {
                            if (path == "/pkg.Svc/Unary") {
                                return listOf(bareVarint(fieldValue(msg) + 1))
                            }
                            if (path == "/pkg.Svc/Stream") {
                                var v = fieldValue(msg)
                                return listOf(bareVarint(v * 10), bareVarint(v * 100))
                            }
                            throw "no route"
                        }, 3)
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
                    var r3 = call(Transport(c3), "127.0.0.1:PORT", "/pkg.Svc/Missing", probeMessage(1))
                    c3.close()
                    println("error=" + r3.status + ":" + r3.message)
                    await srv
                    l.close()
                    println("done")
                }
                """.replace("PORT", String.valueOf(port)));
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "server compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        int ec = p.waitFor();
        assertEquals(0, ec, "server test exit, output: " + output);
        String expected = String.join("\n",
                "unary=0:42", "stream=0:2:30:300", "error=13:no route", "done");
        assertEquals(expected, output);
    }
}
