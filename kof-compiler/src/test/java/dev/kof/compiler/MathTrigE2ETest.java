package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MATH-TRIG (01/01/2027, MISSÃO 1.0 A12) — {@code kof.math} trigonometry on
 * every target that compiles {@code kof.math}: JVM, Script, JS, native x86_64
 * and the riscv64/aarch64 cross under qemu.
 *
 * <p>Native contract: {@code sin/cos/tan/asin/acos/atan/atan2} are libm shims
 * ({@code RuntimeMathTrig} on x86, {@code NativeRiscvAsmMathTrig} on the
 * cross; {@code -lm} link-by-use, the pow/log/exp path) and
 * {@code toRadians/toDegrees} are the JDK's single-multiply constants
 * ({@code 0.017453292519943295} / {@code 57.29577951308232}) — NO libm. The
 * transcendental values are asserted by INTERVAL (libm may differ from the JDK
 * by 1 ulp); the exact identities are asserted exactly (the JDK's
 * {@code toRadians(180) == PI}, {@code toDegrees(PI) == 180},
 * {@code toDegrees(toRadians(45)) == 45} are bit-exact without libm — a
 * {@code v/180*PI} formula would diverge at 1e10).
 */
class MathTrigE2ETest extends KofMathSupport {

    @TempDir Path tmp;

    private static final String PROBE = """
            main() {
                println(math.sin(0.0) == 0.0)
                println(math.cos(0.0) == 1.0)
                println(math.tan(0.0) == 0.0)
                println(math.asin(0.0) == 0.0)
                println(math.acos(1.0) == 0.0)
                println(math.atan(0.0) == 0.0)
                println(math.atan2(0.0, 1.0) == 0.0)
                var s1 = math.sin(1.0)
                println(s1 > 0.8414 && s1 < 0.8415)
                var c1 = math.cos(1.0)
                println(c1 > 0.5402 && c1 < 0.5404)
                var t1 = math.tan(1.0)
                println(t1 > 1.557 && t1 < 1.558)
                var s90 = math.sin(math.pi() / 2.0)
                println(s90 > 0.9999 && s90 < 1.0001)
                var cp = math.cos(math.pi())
                println(cp > -1.0001 && cp < -0.9999)
                var a5 = math.asin(0.5)
                println(a5 > 0.5235 && a5 < 0.5237)
                var ac5 = math.acos(0.5)
                println(ac5 > 1.0471 && ac5 < 1.0473)
                var at1 = math.atan(1.0)
                println(at1 > 0.7853 && at1 < 0.7855)
                var a2 = math.atan2(1.0, 0.0)
                println(a2 > 1.5707 && a2 < 1.5709)
                println(math.toRadians(180.0) == math.pi())
                println(math.toDegrees(math.pi()) == 180.0)
                println(math.toDegrees(math.toRadians(45.0)) == 45.0)
                var r1 = math.toRadians(1.0)
                println(r1 > 0.01745 && r1 < 0.01746)
                var nan = math.asin(2.0)
                println(nan != nan)
            }
            """;

    private static final String EXPECTED =
            "true\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\n"
                    + "true\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue\ntrue";

    @Test
    void trigOnJvm() throws Exception {
        runJvm(tmp, PROBE, EXPECTED);
    }

    @Test
    void trigOnScript() throws Exception {
        Path root = tmp.resolve("trig-script");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), PROBE);
        KofInterpreter.Result result = driver.interpret(java.util.List.of(root.resolve("Main.kf")),
                root, new String[0]);
        assertEquals(0, result.exitCode(), "script: " + result.stdout() + result.stderr());
        assertEquals(EXPECTED, result.stdout().strip());
    }

    @Test
    void trigOnJs() throws Exception {
        runJs(tmp, PROBE, EXPECTED);
    }

    @Test
    void trigOnNativeX86() throws Exception {
        runNative(tmp, PROBE, EXPECTED);
    }

    @Test
    void trigOnCrossArch() throws Exception {
        // riscv64/aarch64 under qemu: the NativeRiscvAsmMathTrig shims (libm
        // by use) + the constant multiply for toRadians/toDegrees.
        forCrossArch(tmp, PROBE, EXPECTED);
    }

    @Test
    void toRadiansUsesTheJdkConstantNotTheDivisionFormula() throws Exception {
        // 1e10 is the measured value where v/180*PI differs from the JDK's
        // single multiply by 0.017453292519943295 (1 ulp, JVM bytecode
        // measured). Both formulas are pure IEEE multiplies, so the equality
        // is exact on every target (no libm in this path).
        String src = """
                main() {
                    println(math.toRadians(1.0e10) == 1.0e10 * 0.017453292519943295)
                    println(math.toDegrees(1.0e10) == 1.0e10 * 57.29577951308232)
                }
                """;
        runJvm(tmp, src, "true\ntrue");
        runNative(tmp, src, "true\ntrue");
        runJs(tmp, src, "true\ntrue");
        forCrossArch(tmp, src, "true\ntrue");
    }
}
