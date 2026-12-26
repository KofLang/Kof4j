package dev.kof.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** O seam {@code kof.wasi.host} desliga a busca do host: a recusa honesta
 *  (R6) — sem host, o CLI tem que NOMEAR o host que falta. */
class WasiRunnerSeamTest {

    /** O seam seleciona o host pelo NOME ("wasmtime"/"node") — antes um
     *  `kof.wasi.host=node` fazia o wasmtime() devolver o binario do node e o
     *  runner executava `node run --dir . Main.wasm` (medido no #1155). */
    @Test
    void theSeamSelectsTheHostByName() {
        String prior = System.getProperty("kof.wasi.host");
        try {
            System.setProperty("kof.wasi.host", "node");
            assertNull(WasiRunner.wasmtime(), "seam=node must not select wasmtime");
            assertEquals("node".equals(WasiRunner.hostName()) || WasiRunner.node() == null,
                    true, "seam=node selects the node host: " + WasiRunner.hostName());

            System.setProperty("kof.wasi.host", "wasmtime");
            assertNull(WasiRunner.node(), "seam=wasmtime must not select node");
            assertEquals(WasiRunner.wasmtime() == null ? null : "wasmtime", WasiRunner.hostName(),
                    "seam=wasmtime selects wasmtime (or none when absent)");

            System.setProperty("kof.wasi.host", "");
            assertNull(WasiRunner.wasmtime(), "blank seam disables wasmtime");
            assertNull(WasiRunner.node(), "blank seam disables node");
            assertNull(WasiRunner.hostName(), "blank seam -> no host");
        } finally {
            if (prior == null) System.clearProperty("kof.wasi.host");
            else System.setProperty("kof.wasi.host", prior);
        }
    }

    @Test
    void withoutAHostTheRunnerRefusesHonestly(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, "main() { println(1) }\n", StandardCharsets.UTF_8);
        List<String> cmd = new ArrayList<>();
        cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add("-Dkof.wasi.host=");
        cmd.add("dev.kof.cli.Main");
        cmd.add("run");
        cmd.add(src.toString());
        cmd.add("--target");
        cmd.add("wasi");
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(dir.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(240, TimeUnit.SECONDS), "the CLI must not hang\n" + out);
        assertEquals(1, p.exitValue(), "without a host the run must fail:\n" + out);
        assertTrue(out.contains("needs a WASI host"),
                "the refusal NAMES the missing host:\n" + out);
        assertTrue(out.contains("wasmtime"),
                "the refusal names the host that would serve it:\n" + out);
    }
}
