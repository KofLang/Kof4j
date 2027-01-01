package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * B3/#1163: the declarative SSR frontend library {@code libs/webui/WebUi.kf}
 * — Node/Attr component tree, HTML escaping, routing links, forms and full
 * document rendering. Pure Kof; JVM + Script + JS + Native x86 must agree.
 */
class WebUiE2ETest implements LibraryInstallSupport {

    private final CompilerDriver driver = new CompilerDriver();
    @TempDir Path tmp;

    @Override public String libraryName() { return "webui"; }
    @Override public List<String> libraryMarkers() { return List.of("WebUi.kf"); }

    private static final String PROBE = """
            import webui.WebUi

            main() {
                var root = mainEl(listOf(
                    h1("Olá <mundo> & \\"aspas\\""),
                    p("texto"),
                    navLinks(listOf("/", "/sobre"), listOf("Início", "Sobre")),
                    form("/enviar", "post", listOf(
                        field("Nome", "nome", "text", "Ana"),
                        textArea("Obs", "obs", "linha1"),
                        selectField("Pais", "pais", listOf("BR", "PT"), "PT"),
                        button("Enviar")
                    )),
                    ul(listOf("a", "b")),
                    img("/logo.png", "logo")
                ))
                println(render(root))
                println("---")
                println(renderPage("T<1>", divText("x")))
                println("---")
                println(formEncode(listOf("q", "a b"), listOf("x&y", "1")))
            }
            """;

    private static final String EXPECTED = "<main><h1>Olá &lt;mundo&gt; &amp; &quot;aspas&quot;</h1><p>texto</p>"
            + "<nav><a href=\"/\">Início</a><a href=\"/sobre\">Sobre</a></nav>"
            + "<form action=\"/enviar\" method=\"post\"><div><label>Nome</label><input name=\"nome\" type=\"text\" value=\"Ana\"></div>"
            + "<div><label>Obs</label><textarea name=\"obs\">linha1</textarea></div>"
            + "<div><label>Pais</label><select name=\"pais\"><option>BR</option><option selected=\"selected\">PT</option></select></div>"
            + "<button type=\"submit\">Enviar</button></form>"
            + "<ul><li>a</li><li>b</li></ul><img src=\"/logo.png\" alt=\"logo\"></main>\n---\n"
            + "<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"utf-8\">\n"
            + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n"
            + "<title>T&lt;1&gt;</title>\n</head>\n<body>\n<div>x</div>\n</body>\n</html>\n---\n"
            + "q=x%26y&a+b=1";

    @FunctionalInterface
    private interface CheckedSupplier<T> { T get() throws Exception; }

    private <T> T withLibrary(Path root, CheckedSupplier<T> action) throws Exception {
        copyLibrary(root.resolve("kof-install/lib/kof-libs"));
        String previous = System.getProperty("kof.install.dir");
        System.setProperty("kof.install.dir", root.resolve("kof-install").toString());
        try { return action.get(); }
        finally {
            if (previous == null) System.clearProperty("kof.install.dir");
            else System.setProperty("kof.install.dir", previous);
        }
    }

    private String run(Path root, Target target) throws Exception {
        Files.createDirectories(root);
        Path src = root.resolve("Main.kf");
        Files.writeString(src, PROBE);
        Path out = root.resolve("out");
        CompilationResult r = withLibrary(root, () -> driver.compile(src, out, target));
        assertTrue(r.success(), target + " compile: " + r.diagnostics().getDiagnostics());
        if (target == Target.JVM) {
            var stdout = new ByteArrayOutputStream();
            var old = System.out;
            try {
                System.setOut(new java.io.PrintStream(stdout, true, StandardCharsets.UTF_8));
                try (var loader = new URLClassLoader(new java.net.URL[]{out.toUri().toURL()},
                        getClass().getClassLoader())) {
                    Class.forName("Default.Main", true, loader)
                            .getMethod("main", String[].class).invoke(null, (Object) new String[0]);
                }
            } finally { System.setOut(old); }
            return stdout.toString(StandardCharsets.UTF_8).strip();
        }
        if (target == Target.NATIVE) {
            var p = new ProcessBuilder(out.resolve("Default/Main").toString()).redirectErrorStream(true).start();
            String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            assertEquals(0, p.waitFor(), "native output: " + o);
            return o;
        }
        if (target == Target.JS) {
            var stdout = new ByteArrayOutputStream();
            int ec = dev.kof.runtime.KofJsRunner.run(out.resolve("Default.mjs"), stdout,
                    new java.io.ByteArrayInputStream(new byte[0]), new ByteArrayOutputStream());
            assertEquals(0, ec, "js output: " + stdout);
            return stdout.toString(StandardCharsets.UTF_8).strip();
        }
        throw new IllegalArgumentException(target.toString());
    }

    @Test void webUiOnJvm() throws Exception { assertEquals(EXPECTED, run(tmp.resolve("jvm"), Target.JVM)); }
    @Test void webUiOnScript() throws Exception {
        Path root = tmp.resolve("script");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), PROBE);
        KofInterpreter.Result result = withLibrary(root,
                () -> driver.interpret(List.of(root.resolve("Main.kf")), root, new String[0]));
        assertEquals(0, result.exitCode(), "script: " + result.stdout() + result.stderr());
        assertEquals(EXPECTED, result.stdout().strip());
    }
    @Test void webUiOnJs() throws Exception { assertEquals(EXPECTED, run(tmp.resolve("js"), Target.JS)); }
    @Test void webUiOnNativeX86() throws Exception { assertEquals(EXPECTED, run(tmp.resolve("native"), Target.NATIVE)); }

    @Test
    void ssrRouteServesRenderedHtmlOverHttpOnJvm() throws Exception {
        Path root = tmp.resolve("ssr");
        Files.createDirectories(root);
        int port;
        try (java.net.ServerSocket probe = new java.net.ServerSocket(0)) {
            port = probe.getLocalPort();
        }
        Path src = root.resolve("Main.kf");
        Files.writeString(src, """
                import webui.WebUi

                main() {
                    var app = web.app()
                    app.get("/") {
                        headerSet("Content-Type", "text/html; charset=utf-8")
                        var body = mainEl(listOf(
                            h1("Olá <Kof>"),
                            form("/enviar", "post", listOf(
                                field("Nome", "nome", "text", ""),
                                button("Enviar")
                            ))
                        ))
                        return renderPage("Loja <Kof>", body)
                    }
                    app.listen(PORT)
                }
                """.replace("PORT", String.valueOf(port)));
        Path out = root.resolve("out");
        CompilationResult r = withLibrary(root, () -> driver.compile(src, out, Target.JVM));
        assertTrue(r.success(), "SSR compile: " + r.diagnostics().getDiagnostics());
        Process server = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        try {
            boolean up = TestServerFixture.awaitPort(port, 80, 100);
            assertTrue(up, "SSR server did not open port " + port);
            String response;
            try (java.net.Socket socket = new java.net.Socket("127.0.0.1", port)) {
                socket.setSoTimeout(5000);
                OutputStream outStream = socket.getOutputStream();
                outStream.write(("GET / HTTP/1.1\r\nHost: x\r\nConnection: close\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
                outStream.flush();
                response = TestServerFixture.readResponse(socket.getInputStream());
            }
            assertTrue(response.startsWith("HTTP/1.1 200"), response);
            assertTrue(response.contains("Content-Type: text/html; charset=utf-8"), response);
            String body = response.substring(response.indexOf("\r\n\r\n") + 4);
            assertTrue(body.startsWith("<!DOCTYPE html>"), body);
            assertTrue(body.contains("<title>Loja &lt;Kof&gt;</title>"), body);
            assertTrue(body.contains("<h1>Olá &lt;Kof&gt;</h1>"), body);
            assertTrue(body.contains("<form action=\"/enviar\" method=\"post\">"), body);
            assertTrue(body.contains("<input name=\"nome\" type=\"text\" value=\"\">"), body);
        } finally {
            server.destroyForcibly();
        }
    }
}
