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
 * B5 (#1163): W3C Trace Context propagation library ({@code libs/otel/
 * TraceContext.kf}) — pure Kof over the observability primitives: outgoing
 * {@code traceparent()} / {@code traceparentForSpan(handle)} and incoming
 * strict version-00 parsing ({@code parseTraceparent}/{@code isTraceparent}).
 * Runs on JVM, Script, JS and Native x86 with the same deterministic output.
 */
class OtelTraceContextE2ETest implements LibraryInstallSupport {

    private final CompilerDriver driver = new CompilerDriver();

    @TempDir Path tmp;

    private static final String PROBE = """
            import otel.TraceContext

            main() {
                var tp = traceparent()
                println(tp.length)
                println(tp.substring(2, 3) == "-" && tp.substring(35, 36) == "-" && tp.substring(52, 53) == "-")
                println(tp.substring(0, 3) == "00-")
                println(parseTraceparent(tp) != null)
                var h = observability.spanStart("op")
                var sp = traceparentForSpan(h)
                println(sp.substring(3, 35) == h.substring(0, 32))
                println(sp.substring(36, 52) == h.substring(32, 48))
                var fixed = "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01"
                var p = parseTraceparent(fixed)
                if (p != null) {
                    println(p.traceId)
                    println(p.spanId)
                    println(p.flags)
                }
                println(isTraceparent(fixed))
                println(parseTraceparent("00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01-x") == null)
                println(parseTraceparent("ff-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01") == null)
                println(parseTraceparent("00-00000000000000000000000000000000-00f067aa0ba902b7-01") == null)
                println(parseTraceparent("00-4bf92f3577b34da6a3ce929d0e0e4736-0000000000000000-01") == null)
                println(parseTraceparent("00-4BF92F3577B34DA6A3CE929D0E0E4736-00f067aa0ba902b7-01") == null)
                println(parseTraceparent("00-4bf92f3577b34da6a3ce929d0e0e473g-00f067aa0ba902b7-01") == null)
                println(parseTraceparent("00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-0z") == null)
            }
            """;

    private static final String EXPECTED = String.join("\n",
            "55", "true", "true", "true", "true", "true",
            "4bf92f3577b34da6a3ce929d0e0e4736", "00f067aa0ba902b7", "1",
            "true", "true", "true", "true", "true", "true", "true", "true");

    @Override public String libraryName() { return "otel"; }

    @Override public List<String> libraryMarkers() { return List.of("TraceContext.kf"); }

    private <T> T withLibrary(Path root, CheckedSupplier<T> action) throws Exception {
        copyLibrary(root.resolve("kof-install/lib/kof-libs"));
        String previous = System.getProperty("kof.install.dir");
        System.setProperty("kof.install.dir", root.resolve("kof-install").toString());
        try {
            return action.get();
        } finally {
            if (previous == null) System.clearProperty("kof.install.dir");
            else System.setProperty("kof.install.dir", previous);
        }
    }

    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T get() throws Exception;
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
            } finally {
                System.setOut(old);
            }
            return stdout.toString(StandardCharsets.UTF_8).strip();
        }
        if (target == Target.NATIVE) {
            var p = new ProcessBuilder(out.resolve("Default/Main").toString())
                    .redirectErrorStream(true).start();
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

    @Test
    void traceContextOnJvm() throws Exception {
        assertEquals(EXPECTED, run(tmp.resolve("jvm"), Target.JVM));
    }

    @Test
    void traceContextOnScript() throws Exception {
        Path root = tmp.resolve("script");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), PROBE);
        KofInterpreter.Result result = withLibrary(root,
                () -> driver.interpret(List.of(root.resolve("Main.kf")), root, new String[0]));
        assertEquals(0, result.exitCode(), "script: " + result.stdout() + result.stderr());
        assertEquals(EXPECTED, result.stdout().strip());
    }

    @Test
    void traceContextOnJs() throws Exception {
        assertEquals(EXPECTED, run(tmp.resolve("js"), Target.JS));
    }

    @Test
    void traceContextOnNativeX86() throws Exception {
        assertEquals(EXPECTED, run(tmp.resolve("native"), Target.NATIVE));
    }

    @Test
    void traceContextOnCrossArch() throws Exception {
        for (String arch : new String[]{"riscv64", "aarch64"}) {
            if (!NativeRiscv64E2ETest.hasToolchain(arch)) continue;
            Target target = arch.equals("riscv64") ? Target.NATIVE_RISCV64 : Target.NATIVE_AARCH64;
            Path root = tmp.resolve("cross-" + arch);
            Files.createDirectories(root);
            Files.writeString(root.resolve("Main.kf"), PROBE);
            Path out = root.resolve("out");
            CompilationResult r = withLibrary(root, () -> driver.compile(root.resolve("Main.kf"), out, target));
            assertTrue(r.success(), arch + " compile: " + r.diagnostics().getDiagnostics());
            Path bin = out.resolve("Default/Main");
            ProcessBuilder pb = NativeRiscv64E2ETest.qemu(arch, bin);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            assertEquals(0, p.waitFor(), arch + " output: " + o);
            assertEquals(EXPECTED, o, arch + " output");
        }
    }
}
