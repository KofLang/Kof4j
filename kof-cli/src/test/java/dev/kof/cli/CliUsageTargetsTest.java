package dev.kof.cli;

import dev.kof.compiler.Target;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regressao de paridade help x parser: a linha de usage de cada comando deve
 * anunciar exatamente os targets que o comando aceita.
 *
 * Drift historico (corrigido aqui):
 *  - `build`/`run` omitiam `native.risc|native.arm` — aceitos por
 *    {@link KofCliSupport#parseTarget(String)} e documentados em
 *    `docs/status.md:88-89`;
 *  - `bench`/`profile` anunciavam `android`, que `BenchDiscovery.parseTarget`
 *    e `Profile.parseTarget` rejeitam com `unknown target`;
 *  - `test` anunciava `jvm|native` e omitia `js` (`docs/status.md:566`).
 */
class CliUsageTargetsTest {

    private static String mainUsage() {
        PrintStream realOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            Main.main(new String[0]);
        } finally {
            System.setOut(realOut);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private static String lineOf(String usage, String cmd) {
        for (String l : usage.split("\\R")) {
            if (l.trim().startsWith(cmd + " ")) return l.trim();
        }
        return fail("usage sem linha para `" + cmd + "`:\n" + usage);
    }

    @Test
    void buildAndRunAdvertiseNativeRiscAndArm() {
        String usage = mainUsage();
        for (String cmd : new String[] { "build", "run" }) {
            String line = lineOf(usage, cmd);
            assertTrue(line.contains("native.risc"),
                    cmd + " deve anunciar native.risc (aceito por parseTarget): " + line);
            assertTrue(line.contains("native.arm"),
                    cmd + " deve anunciar native.arm (aceito por parseTarget): " + line);
            // M-8 (#1135): o alvo macOS (Mach-O x86-64) é aceito pelo
            // parseTarget e deve aparecer na linha de usage.
            assertTrue(line.contains("native.mac"),
                    cmd + " deve anunciar native.mac (aceito por parseTarget): " + line);
        }
    }

    @Test
    void benchAndProfileDoNotAdvertiseUnsupportedAndroid() {
        String usage = mainUsage();
        for (String cmd : new String[] { "bench", "profile" }) {
            String line = lineOf(usage, cmd);
            assertFalse(line.contains("android"),
                    cmd + " rejeita android (unknown target) — usage nao deve anuncia-lo: " + line);
        }
    }

    @Test
    void testAdvertisesJsAndNotAndroid() {
        String line = lineOf(mainUsage(), "test");
        assertTrue(line.contains("js"), "test aceita js (status.md:566) — usage: " + line);
        assertFalse(line.contains("android"), "test nao aceita android — usage: " + line);
    }

    /**
     * O runner WASI (TIER 15, 21/11): o `run` agora EXECUTA o alvo wasi (um
     * modulo WASI e' um modulo de comando — exporta `_start` — e um host WASI o
     * roda direto). O alvo `wasm` continua de fora: ele emite um modulo
     * REACTOR (sem `_start`), que precisa de um embedder, nao de um runner.
     */
    @Test
    void runAdvertisesWasiButNotWasm() {
        String line = lineOf(mainUsage(), "run");
        assertTrue(line.contains("wasi"),
                "run executa o alvo wasi (o runner WASI) — usage: " + line);
        assertFalse(line.contains("wasm"),
                "run nao executa o alvo wasm (modulo reator — precisa de embedder) — usage: " + line);
    }

    /**
     * Regressao #715 (a face fatal do teste introduzido em 5aa776881): aquele
     * teste chamava {@code CmdBuild.run({"build"})} IN-PROCESS; apos #708 esse
     * caminho faz {@code System.exit(1)}, matando o JVM do surefire ("forked
     * VM terminated without properly saying goodbye") e derrubando o modulo
     * kof-cli antes de qualquer teste rodar. O CLI tem de ser exercitado em
     * SUBPROCESSO (como {@code TwoRootsCliE2ETest}) para o exit ser contido e
     * observavel, e a assercao do texto mudou (o caminho sem fonte agora diz
     * explicitamente o que falta, nao o usage generico).
     */
    @Test
    void buildWithoutSourceFailsExplicitlyInSubprocess(@TempDir Path dir) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add("dev.kof.cli.Main");
        cmd.add("build");
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(dir.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(300, TimeUnit.SECONDS), "o CLI nao pode hangar\n" + out);
        assertEquals(1, p.exitValue(), "`kof build` sem raiz deve exit 1 (nunca crashar):\n" + out);
        assertTrue(out.contains("no source root given"),
                "deve dizer o que falta (nao um AIOOBE/stacktrace):\n" + out);
    }

    /**
     * Q7 (R6): a REAL Kof target must never be reported as "unknown". `bench` and
     * `profile` only RUN jvm|native|js, but `wasm`/`wasi`/`script`/`native.*`
     * exist — the refusal must say so instead of denying the target exists.
     *
     * <p>Checked at the SOURCE-visible seam: any message produced for a real
     * target must not contain "unknown target".
     */
    @Test
    void realTargetsAreNeverReportedAsUnknown() throws Exception {
        for (String t : java.util.List.of("wasm", "wasi", "script", "native.mac")) {
            for (String cmd : java.util.List.of("bench", "profile")) {
                java.util.List<String> args = cmd.equals("bench")
                        ? java.util.List.of(cmd, "/nonexistent.kf", "--target", t)
                        : java.util.List.of(cmd, "/nonexistent.kf", "--target", t);
                java.util.List<String> full = new java.util.ArrayList<>();
                full.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
                full.add("-cp");
                full.add(System.getProperty("java.class.path"));
                full.add("dev.kof.cli.Main");
                full.addAll(args);
                Process p = new ProcessBuilder(full).redirectErrorStream(true).start();
                String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                p.waitFor();
                assertFalse(out.contains("unknown target"),
                        cmd + " --target " + t + " must not call a REAL target 'unknown':\n" + out);
            }
        }
    }

    @Test
    void aGenuinelyUnknownTargetStillSaysUnknown() throws Exception {
        java.util.List<String> full = java.util.List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"),
                "dev.kof.cli.Main", "bench", "/nonexistent.kf", "--target", "notatarget");
        Process p = new ProcessBuilder(full).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.waitFor();
        assertTrue(out.contains("unknown target"), "a bogus name should still say unknown:\n" + out);
    }

    /** kof-esp8266 gate 4 (14/11): the THIRD MCU face gains the CLI — the usage
     *  line announces it AND parseTarget accepts it (the workflow gate). */
    @Test
    void buildAnnouncesAndAcceptsEsp8266() {
        String usage = mainUsage();
        String line = lineOf(usage, "build");
        assertTrue(line.contains("native.esp8266"),
                "build deve anunciar native.esp8266 (o gate 4 do plano): " + line);
        assertEquals(Target.NATIVE_ESP8266, KofCliSupport.parseTarget("native.esp8266"));
        assertEquals(Target.NATIVE_ESP8266, KofCliSupport.parseTarget("esp8266"));
        assertTrue(KofCliSupport.unknownTargetMessages("native.esp8266").isEmpty(),
                "a flag legado também aceita: " + KofCliSupport.unknownTargetMessages("native.esp8266"));
    }
}