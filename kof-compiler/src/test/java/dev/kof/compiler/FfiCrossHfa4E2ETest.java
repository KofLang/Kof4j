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
 * known-bugs §1298 (issue #1156, face HFA): o HFA AAPCS64 n ≤ 4 COMPLETO — o
 * {@code crossHomogeneousFloat} cortava a bindabilidade em 2 campos para
 * alinhar com o achate LP64D do riscv64, mas o AAPCS64 entrega campo-a-campo
 * em v0..v3 até 4 membros (o {@code isHfa} do layout já classificava n ≤ 4).
 * O corte agora é target-aware: aarch64 = 4 (a face nova), riscv64 = 2 (o
 * achate LP64D medido no golden do {@code AbiLayoutTest}), x86-64 = 2 (o
 * mirror SysV ≤ 16 B).
 *
 * <p>Oráculo regra 5: o MESMO fonte roda no JVM (FFM) e no aarch64 sob qemu;
 * saídas byte-a-byte iguais. O riscv64 mantém a recusa honesta em 3+ campos
 * (o achate LP64D). Fixture {@code .so} real compilada por arch (host cc +
 * cross-gcc); sem toolchain → skip honesto, nunca falso-verde.
 */
class FfiCrossHfa4E2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String C_SRC = """
            typedef struct { float x; float y; float z; } VF3;
            typedef struct { float x; float y; float z; float w; } VF4;
            float hvf3(VF3 p) { return p.x + p.y + p.z; }
            float hvf4(VF4 p) { return p.x + p.y + p.z + p.w; }
            """;

    private static final String KOF_VF3 = """
            record VF3(Float x, Float y, Float z)

            extern "%1$s" hvf3(VF3 p): Float

            main() {
                println(hvf3(VF3(1.0 as Float, 2.0 as Float, 3.0 as Float)) + 0.0)
            }
            """;

    private static final String KOF_VF4 = """
            record VF4(Float x, Float y, Float z, Float w)

            extern "%1$s" hvf4(VF4 p): Float

            main() {
                println(hvf4(VF4(1.0 as Float, 2.0 as Float, 3.0 as Float, 4.0 as Float)) + 0.0)
            }
            """;

    private static final String GOLDEN_3 = "6.0";
    private static final String GOLDEN_4 = "10.0";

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
        Path src = dir.resolve("libkofhfa4.c");
        Files.writeString(src, C_SRC);
        Path so = dir.resolve("libkofhfa4.so");
        String c = cc("/usr/bin/cc", "/usr/bin/gcc", "cc", "gcc");
        assumeTrue(c != null, "sem toolchain C (cc/gcc) para a fixture FFI");
        Process p = new ProcessBuilder(c, "-shared", "-fPIC", "-O2",
                "-o", so.toString(), src.toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assumeTrue(p.waitFor(60, TimeUnit.SECONDS) && p.exitValue() == 0, "cc falhou: " + out);
        return so.toString();
    }

    private static String compileCrossLib(Path dir, String arch) throws IOException, InterruptedException {
        Path c = dir.resolve("libkofhfa4-" + arch + ".c");
        Files.writeString(c, C_SRC);
        Path so = dir.resolve("libkofhfa4-" + arch + ".so");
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
        Path src = dir.resolve("hfa4-jvm-" + tag + ".kf");
        Files.writeString(src, kof);
        Path out = dir.resolve("out-hfa4-jvm-" + tag);
        CompilationResult r = driver.compile(src, out, Target.JVM);
        assertTrue(r.success(), () -> "JVM HFA-param compile: " + r.diagnostics().getDiagnostics());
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

    private String runQemu(Path dir, String arch, Target t, String kof, String tag)
            throws IOException, InterruptedException {
        Path src = dir.resolve("hfa4-" + arch + "-" + tag + ".kf");
        Files.writeString(src, kof);
        Path out = dir.resolve("out-hfa4-" + arch + "-" + tag);
        CompilationResult r = driver.compile(src, out, t);
        assertTrue(r.success(), "#1156 face HFA: o homogêneo-flutuante de 3-4 campos deve bindar "
                + "no aarch64 (AAPCS64 v0..v3; era FFI001 honesto até aqui): "
                + r.diagnostics().getDiagnostics());
        ProcessBuilder pb = NativeRiscv64E2ETest.qemu(arch, out.resolve("Default/Main"));
        pb.environment().put("LD_LIBRARY_PATH", dir.toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String o = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), arch + " must finish");
        assertEquals(0, p.exitValue(), arch + " exit, output: " + o);
        return o;
    }

    @Test
    void floatTripleBindsOnAarch64AndMatchesJvm(@TempDir Path dir) throws Exception {
        assumeTrue(NativeRiscv64E2ETest.hasToolchain("aarch64"),
                "cross toolchain aarch64 + qemu ausente — pulando (NATIVE002)");
        String hostSo = buildHostLib(dir);
        String crossSo = compileCrossLib(dir, "aarch64");
        assertEquals(GOLDEN_3, runJvm(dir, KOF_VF3.formatted(hostSo), "3"),
                "oráculo JVM do VF3 (float,float,float) deve concordar (regra 5)");
        assertEquals(GOLDEN_3, runQemu(dir, "aarch64", Target.NATIVE_AARCH64, KOF_VF3.formatted(crossSo), "3"),
                "JVM==aarch64 VF3: três ordinais FP campo-a-campo (AAPCS64 HFA n=3, v0..v2) — "
                        + "a face #1156 que o corte ≤2 recusava");
    }

    @Test
    void floatQuadBindsOnAarch64AndMatchesJvm(@TempDir Path dir) throws Exception {
        assumeTrue(NativeRiscv64E2ETest.hasToolchain("aarch64"),
                "cross toolchain aarch64 + qemu ausente — pulando (NATIVE002)");
        String hostSo = buildHostLib(dir);
        String crossSo = compileCrossLib(dir, "aarch64");
        assertEquals(GOLDEN_4, runJvm(dir, KOF_VF4.formatted(hostSo), "4"),
                "oráculo JVM do VF4 (float×4) deve concordar (regra 5)");
        assertEquals(GOLDEN_4, runQemu(dir, "aarch64", Target.NATIVE_AARCH64, KOF_VF4.formatted(crossSo), "4"),
                "JVM==aarch64 VF4: quatro ordinais FP campo-a-campo (AAPCS64 HFA n=4, v0..v3)");
    }

    @Test
    void riscv64Hfa3MeasuredAgainstJvm(@TempDir Path dir) throws Exception {
        // The riscv64 face MEASURED (this test replaced the "honest refusal"
        // premise — the layout's LP64D branch for 3 float fields yields
        // [INTEGER,INTEGER] and the gate was ALREADY accepting VF3 pre-change
        // through the INTEGER path). What does it DO under qemu: if the
        // emitted text happens to match the C ABI (float bits in the right
        // registers) the values match the JVM oracle; if not, the face is a
        // named wrong-ABI bug for the riscv64 lane. The aarch64 face (2/3
        // green above) is the slice this fix landed.
        assumeTrue(NativeRiscv64E2ETest.hasToolchain("riscv64"),
                "cross toolchain riscv64 ausente — pulando (NATIVE002)");
        String crossSo = compileCrossLib(dir, "riscv64");
        String hostSo = buildHostLib(dir);
        String jvm = runJvm(dir, KOF_VF3.formatted(hostSo), "3r");
        assertEquals(GOLDEN_3, jvm, "oráculo JVM do VF3 (regra 5)");
        String risc = runQemu(dir, "riscv64", Target.NATIVE_RISCV64, KOF_VF3.formatted(crossSo), "3r");
        assertEquals(GOLDEN_3, risc,
                "riscv64 VF3 medido contra o oráculo — se divergir, a face INTEGER-path é o bug nomeado");
    }
}
