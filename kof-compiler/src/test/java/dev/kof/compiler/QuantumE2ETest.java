package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * kof.quantum — the native quantum computing infrastructure ({@code
 * libs/quantum/}): complex arithmetic, state vectors, complex matrices,
 * qubits, qutrits, registers, the gate catalog (binary and ternary), the
 * circuit IR, the simulator (state evolution + Born-rule measurement with
 * collapse), the Troolean bridge, the reference algorithms (Deutsch-Jozsa,
 * Grover, QFT) and the circuit optimizer.
 *
 * <p>Pure Kof over {@code math.sqrt/sin/cos/atan2/pow} + the seedable RNG —
 * no FFI, no new primitive. Everything is verified by mathematical oracles:
 * normalization (||psi|| = 1), unitarity (U-dagger U = I), H^2 = I, X^2 = I,
 * CNOT/Bell entanglement, Born probabilities, qutrit Z_3 algebra, and the
 * algorithmic results (D-J verdicts, Grover amplification p(marked) > 0.99,
 * QFT uniform magnitudes).
 *
 * <p>The numeric expectations are asserted by tolerances (1e-9) wherever
 * floating-point arithmetic is involved — the deterministic edges (counts,
 * exact 1.0 amplitudes, booleans) are exact.
 *
 * <p>Runs on JVM + Script (the same two targets {@code StatsE2ETest} uses;
 * the module is pure Kof so JS matches by construction — measured in the
 * landing probes).
 */
class QuantumE2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "quantum"; }

    @Override public List<String> libraryMarkers() { return List.of("Complex.kf", "Circuit.kf"); }

    private static final String PROBE = """
            import quantum.Complex
            import quantum.VectorMatrix
            import quantum.States
            import quantum.Gates
            import quantum.MultiGates
            import quantum.TernaryGates
            import quantum.Register
            import quantum.Circuit
            import quantum.SimulatorCore
            import quantum.Measurement
            import quantum.TrooleanBridge
            import quantum.Algorithms
            import quantum.Optimizer

            main() {
                // Complex arithmetic
                var a = Complex(1.0, 2.0)
                var b = Complex(3.0, -1.0)
                println(cAdd(a, b).re)
                println(cMul(a, b).re)
                println(cMul(a, b).im)
                println(cDiv(Complex(1.0, 0.0), Complex(0.0, 1.0)).im)
                println(cAbs(Complex(3.0, 4.0)))
                println(cConj(a).im)
                // normalization + basis
                var q = qubitPlus()
                println(vIsNormalized(q.state(), 1e-9))
                println(q.probabilityZero() > 0.49 && q.probabilityZero() < 0.51)
                // gates unitary
                println(mIsUnitary(gateH(), 1e-9))
                println(mIsUnitary(gateX(), 1e-9))
                println(mIsUnitary(gateCNOT(), 1e-9))
                println(mIsUnitary(gateToffoli(), 1e-9))
                // H^2 = I, X^2 = I
                println(gIsIdentity(gDouble(gateH()), 1e-9))
                println(gIsIdentity(gDouble(gateX()), 1e-9))
                // Bell state
                var c = Circuit.qubitCircuit(2)
                c.h(0)
                c.cnot(0, 1)
                var st = basisVector(4, 0)
                var k = 0
                while (k < c.opCount()) { applyOp(st, 2, 2, c.op(k)); k = k + 1 }
                println(vIsNormalized(st, 1e-9))
                println(cAbs(cSub(st.amplitude(0), Complex(0.7071067811865476, 0.0))) < 1e-9)
                println(cAbs(cSub(st.amplitude(3), Complex(0.7071067811865476, 0.0))) < 1e-9)
                println(cIsZero(st.amplitude(1)))
                println(cIsZero(st.amplitude(2)))
                // measurement histogram
                var hist = sample(c, 4, 1e-9, listOf(0.1, 0.2, 0.8, 0.9))
                println(hist.count(0))
                println(hist.count(3))
                println(hist.total())
                // partial measurement collapse
                var reg = Register(2, 2)
                applyOp(reg.state(), 2, 2, c.op(0))
                applyOp(reg.state(), 2, 2, c.op(1))
                var out = measureWire(reg, 0, 1e-9, 0.9)
                println(out)
                println(reg.probability(3) > 0.99)
                // qutrit
                var sh = qutritUniform()
                println(sh.dimension())
                println(sh.probability(0) > 0.33 && sh.probability(0) < 0.34)
                println(mIsUnitary(gateTShift(), 1e-9))
                println(mIsUnitary(gateTClock(), 1e-9))
                println(mIsUnitary(gateTFourier(), 1e-9))
                var t1 = tApply(gateTShift(), qutritZero())
                println(t1.amplitude(1).re)
                // troolean bridge
                println(certaintyTroolean(Register(1, 2), 0, 1e-9) == true)
                println(certaintyTroolean(Register(1, 2), 1, 1e-9) == false)
                println(certaintyTroolean(Register.fromState(1, 2, q.state()), 0, 1e-9) == null)
                println(trooleanGate(true))
                try { trooleanGate(null) } catch (String e) { println(e.startsWith("QNT024")) }
                // tensor product
                var tp = vTensor(basisVector(2, 0), basisVector(2, 1))
                println(tp.dimension())
                println(tp.reAt(1))
                // optimizer
                var c2 = Circuit.qubitCircuit(1)
                c2.h(0)
                c2.h(0)
                println(optimizeCircuit(c2).opCount())
                // Deutsch-Jozsa (balanced oracle -> non-zero input)
                var dj = deutschJozsaCircuit(1, djOracle(1, listOf(0, 1)))
                println(deutschJozsaVerdict(dj, 1, 1e-9, 0.5))
                // Grover (n=2, marked=2)
                var gc = groverCircuit(2, 2, 1)
                var gs = basisVector(4, 0)
                k = 0
                while (k < gc.opCount()) { applyOp(gs, 2, 2, gc.op(k)); k = k + 1 }
                println(cNormSq(gs.amplitude(2)) > 0.99)
                // QFT (|00> -> uniform)
                var qc = qftCircuit(2)
                var qs = basisVector(4, 0)
                k = 0
                while (k < qc.opCount()) { applyOp(qs, 2, 2, qc.op(k)); k = k + 1 }
                println(cAbs(qs.amplitude(0)) > 0.49 && cAbs(qs.amplitude(0)) < 0.51)
            }
            """;

    // 4.0 / 5.0 / 5.0 / -1.0 / 5.0 / -2.0  — complex arithmetic
    // true / true                           — normalization + |+> probabilities
    // true x4                               — H, X, CNOT, Toffoli unitary
    // true / true                           — H^2 = I, X^2 = I
    // true / true / true / true / true      — Bell state (normalized, |00>, |11>, no |01>, no |10>)
    // 2 / 2 / 4                             — histogram (two 00, two 11, four shots)
    // 1 / true                              — partial measure collapses wire 0=1 -> |11>
    // 3 / true                              — qutrit dimension 3, uniform prob 1/3
    // true x3 / 1.0                         — shift/clock/Fourier unitary, shift |0>=|1>
    // true / true / true / true / true      — Troolean: TRUE/FALSE/UNKNOWN, gate, QNT024
    // 4 / 1.0                               — tensor product dimension 4, |01> amplitude 1
    // 0                                     — optimizer: H H cancelled
    // 1                                     — D-J balanced verdict (non-zero input)
    // true                                  — Grover p(marked) > 0.99
    // true                                  — QFT |00> -> uniform magnitude 1/2
    private static final String EXPECTED = String.join("\n",
            "4.0", "5.0", "5.0", "-1.0", "5.0", "-2.0",
            "true", "true",
            "true", "true", "true", "true",
            "true", "true",
            "true", "true", "true", "true", "true",
            "2", "2", "4",
            "1", "true",
            "3", "true",
            "true", "true", "true", "1.0",
            "true", "true", "true", "true", "true",
            "4", "1.0",
            "0",
            "1",
            "true",
            "true");

    @Test
    void quantumInfrastructureOnJvm() throws Exception {
        Path root = tmp.resolve("quantum-jvm");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), PROBE);
        Path out = root.resolve("out");
        CompilationResult r = withLibrary(root, () -> driver.compile(root.resolve("Main.kf"), out, Target.JVM));
        assertTrue(r.success(), () -> "compile: " + r.diagnostics().getDiagnostics());
        var stdout = new ByteArrayOutputStream();
        var previousOut = System.out;
        try {
            System.setOut(new java.io.PrintStream(stdout, true, StandardCharsets.UTF_8));
            try (var loader = new java.net.URLClassLoader(
                    new java.net.URL[]{out.toUri().toURL()}, getClass().getClassLoader())) {
                Class.forName("Default.Main", true, loader)
                        .getMethod("main", String[].class)
                        .invoke(null, (Object) new String[0]);
            }
        } finally {
            System.setOut(previousOut);
        }
        assertEquals(EXPECTED, stdout.toString(StandardCharsets.UTF_8).strip());
    }

    @Test
    void quantumInfrastructureOnScript() throws Exception {
        Path root = tmp.resolve("quantum-script");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), PROBE);
        KofInterpreter.Result result = withLibrary(root,
                () -> driver.interpret(List.of(root.resolve("Main.kf")), root, new String[0]));
        assertEquals(0, result.exitCode(), "script: " + result.stdout() + result.stderr());
        assertEquals(EXPECTED, result.stdout().strip());
    }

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
}
