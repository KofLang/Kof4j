package dev.kof.compiler;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * B4/#1163 — the SERVER-side reference interop proof: a REAL grpcio 1.85.1
 * client drives a Kof {@code app.grpc} service (unary echo, server streaming,
 * unknown method -> UNIMPLEMENTED, thrown String -> INTERNAL). The reference
 * Python stack is looked up at {@code $KOF_GRPC_PYTHONPATH} (default
 * {@code /tmp/grpcpy/ext}, where the grpcio wheel is extracted); when absent
 * the test is SKIPPED with a named reason, never silently green.
 */
class GrpcReferenceServerInteropE2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;
    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "grpc"; }
    @Override public List<String> libraryMarkers() {
        return List.of("Proto.kf", "Frame.kf", "Hpack.kf", "H2.kf", "Client.kf", "Server.kf", "ProtoGen.kf");
    }

    private static Path referenceRoot() {
        String env = System.getenv("KOF_GRPC_PYTHONPATH");
        return Path.of(env == null || env.isBlank() ? "/tmp/grpcpy/ext" : env);
    }

    private static int freePort() throws Exception {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    @Test
    void realGrpcioClientCallsKofAppGrpcServer() throws Exception {
        Path refRoot = referenceRoot();
        Assumptions.assumeTrue(Files.isDirectory(refRoot.resolve("grpc")),
                "reference grpcio wheel not provisioned at " + refRoot + " — skip nomeado");

        int port = freePort();
        Path dir = tmp.resolve("srv");
        Files.createDirectories(dir);
        copyLibrary(dir);
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, """
                main() {
                    var app = web.app()
                    app.grpc("probe.Echo", (path: String, msg: Byte[]) -> {
                        if (path == "/probe.Echo/Unary") {
                            return listOf(msg)
                        }
                        if (path == "/probe.Echo/Stream") {
                            return listOf(msg, msg)
                        }
                        throw "boom"
                    })
                    app.listen(PORT)
                }
                """.replace("PORT", String.valueOf(port)));
        Path out = dir.resolve("out");
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), "server compile: " + r.diagnostics().getDiagnostics());
        Process server = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        try {
            TestServerFixture.awaitListening(server, port, 80, 100);
            Path py = tmp.resolve("client.py");
            Files.writeString(py, """
                    import grpc

                    port = PORT
                    ch = grpc.insecure_channel('127.0.0.1:' + str(port))
                    unary = ch.unary_unary('/probe.Echo/Unary',
                        request_serializer=None, response_deserializer=None)
                    print('unary=' + unary(b'\\x08\\x2a', timeout=8).hex())
                    stream = ch.unary_stream('/probe.Echo/Stream',
                        request_serializer=None, response_deserializer=None)
                    print('stream=' + ','.join(m.hex() for m in stream(b'\\x08\\x03', timeout=8)))
                    try:
                        miss = ch.unary_unary('/probe.Other/Nope',
                            request_serializer=None, response_deserializer=None)
                        miss(b'\\x08\\x01', timeout=8)
                        print('missing=NO-ERROR')
                    except grpc.RpcError as e:
                        print('missing=' + e.code().name + ':' + e.details())
                    try:
                        fail = ch.unary_unary('/probe.Echo/Fail',
                            request_serializer=None, response_deserializer=None)
                        fail(b'\\x08\\x01', timeout=8)
                        print('fail=NO-ERROR')
                    except grpc.RpcError as e:
                        print('fail=' + e.code().name + ':' + e.details())
                    ch.close()
                    """.replace("PORT", String.valueOf(port)));
            ProcessBuilder pb = new ProcessBuilder("python3", py.toString())
                    .redirectErrorStream(true);
            pb.environment().put("PYTHONPATH", refRoot.toString());
            Process client = pb.start();
            String output = new String(client.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .replace("\r\n", "\n").trim();
            assertTrue(client.waitFor(60, TimeUnit.SECONDS), "python client hung: " + output);
            assertEquals(0, client.exitValue(), "python client exit: " + output);
            assertEquals(String.join("\n",
                    "unary=082a",
                    "stream=0803,0803",
                    "missing=UNIMPLEMENTED:unimplemented: /probe.Other/Nope",
                    "fail=INTERNAL:boom"), output);
        } finally {
            server.destroyForcibly();
            server.waitFor(5, TimeUnit.SECONDS);
        }
    }
}
