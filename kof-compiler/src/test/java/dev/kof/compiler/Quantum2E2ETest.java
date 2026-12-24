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
 * kof.quantum 2.0 — advanced quantum simulation and analysis
 * ({@code libs/quantum/}): density matrices, Kraus noise channels, quantum
 * metrics and entanglement, the 2.0 circuit optimizer, general
 * multi-controlled gates, state tomography, the backend architecture,
 * memory budgets, reproducible seeding and the additional algorithms.
 *
 * <p>Every assertion is a MATHEMATICAL property (purity = 1 for a pure state,
 * hermitian, unit trace, negativity > 0 on the Bell state, Kraus completeness
 * sum K-dagger K = I, fidelity/trace-distance values, the Peres-Hododecki
 * negative eigenvalue, optimizer semantic equivalence, QPE exact phases,
 * teleportation state equality, tomography fidelity). Tolerances 1e-9
 * wherever floating-point arithmetic is involved.
 *
 * <p>Runs on JVM + Script (the same two targets the V1 {@code QuantumE2ETest}
 * uses; the module is pure Kof so JS matches by construction).
 */
class Quantum2E2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "quantum"; }

    @Override public List<String> libraryMarkers() { return List.of("Complex.kf", "DensityMatrix.kf", "Noise.kf"); }

    private static final String PROBE = """
            import quantum.Complex
            import quantum.CMatrix
            import quantum.DensityMatrix
            import quantum.VectorMatrix
            import quantum.States
            import quantum.Gates
            import quantum.MultiGates
            import quantum.Circuit
            import quantum.Register
            import quantum.SimulatorCore
            import quantum.Measurement
            import quantum.Noise
            import quantum.Metrics
            import quantum.Optimizer
            import quantum.Optimizer2
            import quantum.MultiControlled
            import quantum.Backend
            import quantum.Memory
            import quantum.Reproducible
            import quantum.Algorithms
            import quantum.Algorithms2
            import quantum.Tomography

            List<Double> sd(Int n, Int seed) { return seededDraws(n, seed) }

            main() {
                // -- density matrix --
                var rho0 = pureDensity(basisVector(2, 0))
                println("dm pure purity " + dmPurity(rho0))
                println("dm hermitian " + cmIsHermitian(rho0.matrix(), 1e-9))
                var mm = maximallyMixed(2)
                println("dm mixed purity " + dmPurity(mm))
                var bell = pureDensity(stateVector(listOf(0.7071067811865476,0.0,0.0,0.7071067811865476), listOf(0.0,0.0,0.0,0.0)))
                var rhoA = partialTraceKeep(bell, 2, 2, listOf(0), 1e-9)
                println("partial trace purity " + dmPurity(rhoA))
                var pt = partialTranspose(bell, 2, 2, 1, 1e-9)
                println("partial transpose min eig " + hermitianEigen(pt, 1e-12).values().get(0))
                // -- noise --
                println("depol complete " + isKrausComplete(depolarizingQubit(0.3), 1e-9))
                println("depol p=1 purity " + dmPurity(applyNoise(rho0, depolarizingQubit(1.0), 1e-9)))
                println("amp damp g=1 p0 " + applyNoise(pureDensity(basisVector(2,1)), amplitudeDamping(1.0), 1e-9).at(0,0).re)
                println("qutrit depol complete " + isKrausComplete(depolarizingQutrit(0.5), 1e-9))
                // -- metrics --
                var plus = pureDensity(qubitPlus().state())
                println("fidelity 0,+ " + fidelity(rho0, plus, 1e-9))
                println("trace dist 0,+ " + traceDistance(rho0, plus, 1e-9))
                println("S(Imax/2) " + vonNeumannEntropy(mm))
                println("negatility bell " + negativity(bell, 2, 2, 0))
                println("concurrence bell " + concurrence(bell, 2, 2))
                // -- optimizer2 --
                var c = Circuit.qubitCircuit(1)
                c.x(0); c.y(0); c.h(0)
                var fo = fuseAdjacent(c)
                println("fused ops " + fo.opCount())
                // -- multicontrol --
                println("mccx(2)=toffoli " + (cmMaxDiff(multiControlledMatrix(listOf(1,1), gateX()), cmFromSquare(gateToffoli())) < 1e-12))
                // generalized grover n=4
                var g4 = groverCircuit(4, 11, groverIterations(4))
                var st = basisVector(16, 0)
                applyCircuit(g4, st, 4, 2)
                println("grover n=4 p>0.95 " + (cNormSq(st.amplitude(11)) > 0.95))
                // -- backends --
                var bc = Circuit.qubitCircuit(2)
                bc.h(0); bc.cnot(0, 1)
                var sv = runStateVector(bc)
                var dm = runDensityMatrix(bc, 1e-9)
                println("backend sv==dm " + (cAbs(cSub(dm.at(0,0), pureDensity(sv).at(0,0))) < 1e-9))
                var nz = runNoisy(bc, 0.1, 1e-9)
                println("noisy purity<1 " + (dmPurity(nz) < 0.99))
                // -- memory --
                println("sv mem 10 " + estimateStateVectorMemory(10, 2).entries())
                println("dm mem 10 " + estimateDensityMemory(10, 2).entries())
                // -- reproducibility --
                var a = seededDraws(5, 42)
                var b = seededDraws(5, 42)
                println("seeded deterministic " + listEqualsDouble(a, b, 0.0))
                // -- algorithms2 --
                println("BV [1,0,1] " + bernsteinVaziraniSecret(listOf(1,0,1), 1e-9, 0.5))
                println("superdense 11 " + superdenseDecode(1, 1, 0.5))
                println("QPE k=3 " + qpeEstimate(3, gatePhase(3.0*math.pi()/4.0), basisVector(2,1), 1e-9, 0.5))
                var preppy = Circuit.qubitCircuit(3)
                preppy.rotY(0, 0.6)
                var tp = teleportState(preppy, 0.9, 0.1)
                println("teleport amp0~0.955 " + (cAbs(cSub(tp.amplitude(0), Complex(0.955336489125606, 0.0))) < 1e-9))
                // -- tomography --
                var prep = Circuit.qubitCircuit(1)
                prep.h(0)
                var tx = tomographyBasisCounts(prep, listOf("x"), 500, 1e-9, sd(500, 1))
                var ty = tomographyBasisCounts(prep, listOf("y"), 500, 1e-9, sd(500, 2))
                var tz = tomographyBasisCounts(prep, listOf("z"), 500, 1e-9, sd(500, 3))
                var rec = singleQubitTomography(tx.counts(), ty.counts(), tz.counts(), 1e-9)
                println("tomo fidelity>0.95 " + (tomographyFidelity(rec, plus, 1e-9) > 0.95))
            }
            """;

    private static final String EXPECTED = String.join("\n",
            "dm pure purity 1.0",
            "dm hermitian true",
            "dm mixed purity 0.5",
            "partial trace purity 0.5000000000000002",
            "partial transpose min eig -0.5",
            "depol complete true",
            "depol p=1 purity 0.5",
            "amp damp g=1 p0 1.0",
            "qutrit depol complete true",
            "fidelity 0,+ 0.4999999999999999",
            "trace dist 0,+ 0.7071067811865475",
            "S(Imax/2) 1.0",
            "negatility bell 0.5",
            "concurrence bell 1.0",
            "fused ops 1",
            "mccx(2)=toffoli true",
            "grover n=4 p>0.95 true",
            "backend sv==dm true",
            "noisy purity<1 true",
            "sv mem 10 1024",
            "dm mem 10 1048576",
            "seeded deterministic true",
            "BV [1,0,1] 5",
            "superdense 11 3",
            "QPE k=3 3",
            "teleport amp0~0.955 true",
            "tomo fidelity>0.95 true");

    @Test
    void quantum2InfrastructureOnJvm() throws Exception {
        Path root = tmp.resolve("quantum2-jvm");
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
    void quantum2InfrastructureOnScript() throws Exception {
        Path root = tmp.resolve("quantum2-script");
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
