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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * B4/#1163: {@code libs/grpc/ProtoGen.kf} — the pure-Kof proto3 parser and
 * Kof stub generator. The probe generates the stubs from a real .proto text,
 * the generated file is compiled and executed, and its encoders/decoders are
 * pinned against the protobuf wire bytes; unsupported constructs are refused
 * by name (PROTOGEN001-004).
 */
class ProtoGenE2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;
    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "grpc"; }
    @Override public List<String> libraryMarkers() {
        return List.of("Proto.kf", "Frame.kf", "Hpack.kf", "H2.kf", "Client.kf", "Server.kf", "ProtoGen.kf");
    }

    private static final String PROTO = """
            syntax = "proto3";
            package demo;
            message Item {
              int32 id = 1;
              string name = 2;
              bool active = 3;
              bytes raw = 4;
            }
            message Order {
              string customer = 1;
              repeated Item items = 2;
              int64 total = 3;
              Item featured = 4;
              repeated int32 scores = 5;
              repeated string tags = 6;
              repeated bool flags = 7;
            }
            message Ack {
              string status = 1;
              int32 count = 2;
            }
            service Shop {
              rpc Submit (Order) returns (Ack);
              rpc Feed (Order) returns (stream Item);
            }
            """;

    private static String kofLiteral(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }

    private String runJvm(List<Path> sources, Path out, Path root) throws Exception {
        CompilationResult r = driver.compileSources(sources, out, Target.JVM, root);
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

    @Test
    void generatesCompilableStubsThatMatchTheWireAndRefuseUnsupportedProto() throws Exception {
        Path dir = tmp.resolve("gen");
        Files.createDirectories(dir);
        copyLibrary(dir);

        // Phase 1: the generator probe (also checks the named refusals).
        Files.writeString(dir.resolve("Gen.kf"), """
                import grpc.ProtoGen

                main() {
                    println("<<<BEGIN>>>")
                    println(generateStubs(__PROTO_SRC__))
                    println("<<<END>>>")
                    try {
                        parseProto("syntax = \\"proto2\\";")
                        println("refuse1=NO")
                    } catch (String e) {
                        println("refuse1=" + e.startsWith("PROTOGEN001"))
                    }
                    try {
                        generateStubs("syntax = \\"proto3\\"; message M { double d = 1; }")
                        println("refuse2=NO")
                    } catch (String e) {
                        println("refuse2=" + e.startsWith("PROTOGEN002"))
                    }
                    try {
                        parseProto("syntax = \\"proto3\\"; message A {} service S { rpc M (stream A) returns (A); }")
                        println("refuse3=NO")
                    } catch (String e) {
                        println("refuse3=" + e.startsWith("PROTOGEN003"))
                    }
                    try {
                        generateStubs("syntax = \\"proto3\\"; message M { Missing x = 1; }")
                        println("refuse4=NO")
                    } catch (String e) {
                        println("refuse4=" + e.startsWith("PROTOGEN004"))
                    }
                }
                """.replace("__PROTO_SRC__", kofLiteral(PROTO)));
        String genOut = runJvm(List.of(dir.resolve("Gen.kf")), dir.resolve("out-gen"), dir);
        int begin = genOut.indexOf("<<<BEGIN>>>\n");
        int end = genOut.indexOf("\n<<<END>>>");
        assertTrue(begin >= 0 && end > begin, "generator output markers: " + genOut);
        String stubs = genOut.substring(begin + "<<<BEGIN>>>\n".length(), end).strip();
        assertTrue(genOut.contains("refuse1=true"), "proto2 refusal: " + genOut);
        assertTrue(genOut.contains("refuse2=true"), "double refusal: " + genOut);
        assertTrue(genOut.contains("refuse3=true"), "client-streaming refusal: " + genOut);
        assertTrue(genOut.contains("refuse4=true"), "unknown type refusal: " + genOut);
        assertTrue(stubs.contains("package demo"), "generated package: " + stubs);
        assertTrue(stubs.contains("String shopSubmitPath()"), "generated path helper: " + stubs);
        assertTrue(stubs.contains("StreamResult shopFeedCall("), "generated stream call: " + stubs);

        // Phase 2: compile and run the generated stubs + a consumer program.
        Path genDir = dir.resolve("app");
        Files.createDirectories(genDir.resolve("demo"));
        Files.writeString(genDir.resolve("demo/Stubs.kf"), stubs);
        Files.writeString(genDir.resolve("Main.kf"), """
                import demo.Stubs
                import grpc.Proto

                main() {
                    var ack = Ack("ok", 2)
                    var ackBytes = encodeAck(ack)
                    println(hex(ackBytes))
                    var back = decodeAck(ackBytes)
                    println(back.status + ":" + back.count)
                    var item = Item(7, "x", true, parseHex("0a0b"))
                    println(hex(encodeItem(item)))
                    var order = Order("Ana", listOf(item, Item(0, "", false, new Byte[0])), 1234567890123L, item, listOf(1, 150), listOf("a", "b"), listOf(true, false, true))
                    var od = decodeOrder(encodeOrder(order))
                    println(od.customer + ":" + od.items.size + ":" + od.items.get(0).id
                        + ":" + od.items.get(0).name + ":" + od.items.get(0).active
                        + ":" + hex(od.items.get(0).raw))
                    println(od.total)
                    println(od.scores.size + ":" + od.scores.get(0) + ":" + od.scores.get(1))
                    println(od.tags.get(0) + ":" + od.tags.get(1))
                    println(od.flags.size + ":" + od.flags.get(0) + ":" + od.flags.get(1) + ":" + od.flags.get(2))
                    var f = od.featured
                    if (f != null) { println("featured=" + f.id) } else { println("featured=none") }
                    println(shopService())
                    println(shopSubmitPath())
                    println(shopFeedPath())
                }
                """);
        copyLibrary(genDir);
        String out = runJvm(List.of(genDir.resolve("Main.kf"), genDir.resolve("demo/Stubs.kf")),
                genDir.resolve("out"), genDir);
        String expected = String.join("\n",
                "0a026f6b1002",
                "ok:2",
                "0807120178180122020a0b",
                "Ana:2:7:x:true:0a0b",
                "1234567890123",
                "2:1:150",
                "a:b",
                "3:true:false:true",
                "featured=7",
                "demo.Shop",
                "/demo.Shop/Submit",
                "/demo.Shop/Feed");
        assertEquals(expected, out);
    }

    private static int freePort() throws Exception {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    @Test
    void generatedStubsDriveAppGrpcUnaryAndStreaming() throws Exception {
        int port = freePort();
        String proto = """
                syntax = "proto3";
                package demo;
                message Ping { string text = 1; }
                message Pong { string text = 1; int32 len = 2; }
                service Echo {
                  rpc Send (Ping) returns (Pong);
                  rpc Many (Ping) returns (stream Pong);
                }
                """;
        Path dir = tmp.resolve("e2e");
        Files.createDirectories(dir);
        copyLibrary(dir);
        Files.writeString(dir.resolve("Gen2.kf"), """
                import grpc.ProtoGen

                main() {
                    println("<<<BEGIN>>>")
                    println(generateStubs(__PROTO_E2E__))
                    println("<<<END>>>")
                }
                """.replace("__PROTO_E2E__", kofLiteral(proto)));
        String genOut = runJvm(List.of(dir.resolve("Gen2.kf")), dir.resolve("out-gen"), dir);
        int begin = genOut.indexOf("<<<BEGIN>>>\n");
        int end = genOut.indexOf("\n<<<END>>>");
        assertTrue(begin >= 0 && end > begin, "generator output: " + genOut);
        String stubs = genOut.substring(begin + "<<<BEGIN>>>\n".length(), end).strip();
        Path appDir = dir.resolve("app");
        Files.createDirectories(appDir.resolve("demo"));
        Files.writeString(appDir.resolve("demo/Stubs.kf"), stubs);
        Files.writeString(appDir.resolve("Main.kf"), """
                import demo.Stubs
                import grpc.Client

                main() {
                    var app = web.app()
                    app.grpc(echoService(), (path: String, msg: Byte[]) -> {
                        if (path == echoSendPath()) {
                            var p = decodePing(msg)
                            return listOf(encodePong(Pong("hi " + p.text, p.text.length)))
                        }
                        if (path == echoManyPath()) {
                            var p = decodePing(msg)
                            return listOf(encodePong(Pong(p.text, 1)), encodePong(Pong(p.text, 2)))
                        }
                        throw "no route"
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
                    var r1 = echoSendCall(Transport(c1), "127.0.0.1:PORT", Ping("kof"))
                    c1.close()
                    var pong = decodePong(r1.payload)
                    println("unary=" + r1.status + ":" + pong.text + ":" + pong.len)
                    var c2 = net.connect("127.0.0.1", PORT)
                    var r2 = echoManyCall(Transport(c2), "127.0.0.1:PORT", Ping("x"))
                    c2.close()
                    println("stream=" + r2.status + ":" + r2.payloads.size
                        + ":" + decodePong(r2.payloads.get(0)).len
                        + ":" + decodePong(r2.payloads.get(1)).len)
                    app.close()
                    await srv
                    println("done")
                }
                """.replace("PORT", String.valueOf(port)));
        copyLibrary(appDir);
        String out = runJvm(List.of(appDir.resolve("Main.kf"), appDir.resolve("demo/Stubs.kf")),
                appDir.resolve("out"), appDir);
        assertEquals(String.join("\n",
                "unary=0:hi kof:3",
                "stream=0:2:1:2",
                "done"), out);
    }
}
