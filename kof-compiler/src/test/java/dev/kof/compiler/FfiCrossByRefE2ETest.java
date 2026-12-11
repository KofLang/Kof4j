package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * known-bugs §1299: a face BYREF &gt; 16 B do cruz (issue #1156, face 2 residual)
 * — struct MAIOR que 16 B (o SysV MEMORY / o LP64D+AAPCS64 by-reference) param
 * e RETURN (sret), medido ponta a ponta nos DOIS cruz. O emitter já emitia o
 * caminho (`isMemStruct`/`crossMemoryReturn`, a fatia 30/09), mas NENHUM teste
 * E2E o exercitava com struct param &gt; 16 B nem com sret-return no cruz —
 * esta é a prova de regressão da face (o AbiLayoutTest só tem o golden de
 * classes; o FfiStructE2ETest tem o sret só no x86-64 host).
 *
 * <p>Oráculo regra 5: o MESMO fonte roda no JVM (FFM) e nos dois cross sob
 * qemu; saídas byte-a-byte iguais. Fixture {@code .so} real compilada por
 * arch (host cc + cross-gcc); sem toolchain → skip honesto, nunca falso-verde.
 */
class FfiCrossByRefE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String C_SRC = """
            typedef struct { long a, b, c, d, e; } Big5;
            typedef struct { long a, b, c; } Out3;
            long big_sum(Big5 v) { return v.a + v.b + v.c + v.d + v.e; }
            Out3 out_make(long s) { Out3 o; o.a = s; o.b = s * 2; o.c = s * 3; return o; }
            """;

    private static final String KOF_PARAM = """
            record Big5(Long a, Long b, Long c, Long d, Long e)

            extern "%1$s" big_sum(Big5 v): Long

            main() {
                var v = Big5(1, 2, 3, 4, 5)
                println("s=" + big_sum(v))
            }
            """;

    private static final String KOF_SRET = """
            record Out3(Long a, Long b, Long c)

            extern "%1$s" out_make(Long s): Out3

            main() {
                var o = out_make(7)
                println("a=" + o.a + " b=" + o.b + " c=" + o.c)
            }
            """;

    private static final String GOLDEN_PARAM = "s=15";
    private static final String GOLDEN_SRET = "a=7 b=14 c=21";

    private static String cc(String... cands) {
        for (String c : cands) {
            try {
                Process p = new ProcessBuilder(c, "--version").redirectErrorStream(true).start();
                p.getInputStream().readAllBytes();
                if (p.waitFor(15, TimeUnit.SECONDS) && p.exitValue() == 0) return c;
            } catch (Exception ignored) { /* tenta o próximo */ }
        }
        return null;
    }

    private static String buildHostLib(Path dir) throws IOException, InterruptedException {
        assumeTrue(System.getProperty("os.name", "").toLowerCase().contains("linux"),
                "FFI nativo usa um .so real (Linux + cc)");
        Path src = dir.resolve("libkofbyref.c");
        Files.writeString(src, C_SRC);
        Path so = dir.resolve("libkofbyref.so");
        String c = cc("/usr/bin/cc", "/usr/bin/gcc", "cc", "gcc");
        assumeTrue(c != null, "sem toolchain C (cc/gcc) para a fixture FFI");
        Process p = new ProcessBuilder(c, "-shared", "-fPIC", "-O2",
                "-o", so.toString(), src.toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assumeTrue(p.waitFor(60, TimeUnit.SECONDS) && p.exitValue() == 0, "cc falhou: " + out);
        return so.toString();
    }

    private static String compileCrossLib(Path dir, String arch, String soName)
            throws IOException, InterruptedException {
        Path c = dir.resolve("libkofbyref-" + arch + ".c");
        Files.writeString(c, C_SRC);
        Path so = dir.resolve(soName);
        String cross = arch + "-linux-gnu-gcc";
        assumeTrue(cc(cross) != null, "sem cross-gcc " + cross);
        Process p = new ProcessBuilder(cross, "-shared", "-fPIC", "-O2",
                "-o", so.toString(), c.toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assumeTrue(p.waitFor(60, TimeUnit.SECONDS) && p.exitValue() == 0,
                cross + " falhou ao compilar a fixture cross: " + out);
        return so.toString();
    }

    private String runJvm(Path dir, String kof, String tag) throws IOException, InterruptedException {
        Path src = dir.resolve("byref-jvm-" + tag + ".kf");
        Files.writeString(src, kof);
        Path out = dir.resolve("out-byref-jvm-" + tag);
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), () -> "JVM BYREF-param compile: " + r.diagnostics().getDiagnostics());
        ProcessBuilder pb = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "--enable-native-access=ALL-UNNAMED", "-cp", out.toString(), "Default.Main");
        pb.directory(dir.toFile()).redirectErrorStream(true);
        Process p = pb.start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertEquals(0, p.waitFor(), () -> "JVM run exit, output: " + o);
        return o;
    }

    private String runQemu(Path dir, String arch, Target t, String kof, String tag, String soName)
            throws IOException, InterruptedException {
        Path src = dir.resolve("byref-" + arch + "-" + tag + ".kf");
        Files.writeString(src, kof);
        Path out = dir.resolve("out-byref-" + arch + "-" + tag);
        CompilationResult r = driver.compile(src, out, t);
        assertTrue(r.success(), "a face BYREF >16 B (param por ponteiro a0/x0, sret a0/x8) deve bindar em "
                + arch + ": " + r.diagnostics().getDiagnostics());
        // o extern `library()` sem '/' vira `-l:<nome>` no ld do cruz — o .so
        // cross precisa estar no CWD com o nome que o fonte declara.
        Files.copy(dir.resolve(soName), dir.resolve("libkofbyref.so"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        ProcessBuilder pb = NativeRiscv64E2ETest.qemu(arch, out.resolve("Default/Main"));
        pb.environment().put("LD_LIBRARY_PATH", dir.toString());
        pb.directory(dir.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), arch + " must finish");
        assertEquals(0, p.exitValue(), arch + " exit, output: " + o);
        return o;
    }

    @Test
    void byRefParamBindsOnBothCrossesAndMatchesJvm(@TempDir Path dir) throws Exception {
        String hostSo = buildHostLib(dir);
        assertEquals(GOLDEN_PARAM, runJvm(dir, KOF_PARAM.formatted(hostSo), "p"),
                "oráculo JVM do Big5 (40 B por valor via FFM) deve concordar (regra 5)");
        for (String[] a : new String[][]{{"riscv64", "NATIVE_RISCV64"}, {"aarch64", "NATIVE_AARCH64"}}) {
            String arch = a[0];
            Target t = Target.valueOf(a[1]);
            assumeTrue(NativeRiscv64E2ETest.hasToolchain(arch),
                    "cross toolchain " + arch + " + qemu ausente — pulando (NATIVE002)");
            String crossSo = compileCrossLib(dir, arch, "libkofbyref-" + arch + ".so");
            assertEquals(GOLDEN_PARAM, runQemu(dir, arch, t, KOF_PARAM.formatted(crossSo), "p",
                            "libkofbyref-" + arch + ".so"),
                    "JVM==" + arch + " (struct >16 B param: BYREF, o ponteiro em a0/x0)");
        }
    }

    @Test
    void sretReturnBindsOnBothCrossesAndMatchesJvm(@TempDir Path dir) throws Exception {
        String hostSo = buildHostLib(dir);
        assertEquals(GOLDEN_SRET, runJvm(dir, KOF_SRET.formatted(hostSo), "r"),
                "oráculo JVM do Out3 (24 B devolvido por valor via FFM) deve concordar (regra 5)");
        for (String[] a : new String[][]{{"riscv64", "NATIVE_RISCV64"}, {"aarch64", "NATIVE_AARCH64"}}) {
            String arch = a[0];
            Target t = Target.valueOf(a[1]);
            assumeTrue(NativeRiscv64E2ETest.hasToolchain(arch),
                    "cross toolchain " + arch + " + qemu ausente — pulando (NATIVE002)");
            String crossSo = compileCrossLib(dir, arch, "libkofbyref-" + arch + ".so");
            assertEquals(GOLDEN_SRET, runQemu(dir, arch, t, KOF_SRET.formatted(crossSo), "r",
                            "libkofbyref-" + arch + ".so"),
                    "JVM==" + arch + " (sret >16 B: o ponteiro do resultado em a0/x8)");
        }
    }
}
