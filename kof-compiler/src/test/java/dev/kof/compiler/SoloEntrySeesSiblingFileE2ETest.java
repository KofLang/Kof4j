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

/**
 * §1209 — a SOLO entry (`compile(one file)`) sees a no-import sibling of its own
 * directory: `src/Main.kf` using `src/Shared.kf` compiles and prints the
 * sibling's value, the same layout `kof run <dir>` already collected. Before the
 * fix the solo entry failed SEM011 (`Undefined variable or type: 'Shared'`).
 */
class SoloEntrySeesSiblingFileE2ETest {

    @Test
    void soloEntrySeesNoImportSibling(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("src");
        Files.createDirectories(src);
        Files.writeString(src.resolve("Shared.kf"), """
            class Shared {
                static Int v() { return 7 }
            }
            """);
        Files.writeString(src.resolve("Main.kf"), """
            main() {
                println("v=" + Shared.v())
            }
            """);
        Path out = dir.resolve("out");
        CompilationResult r = new CompilerDriver().compile(src.resolve("Main.kf"), out, Target.JVM);
        assertTrue(r.success(), "o irmão sem import deve resolver: "
                + r.diagnostics().getDiagnostics());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process p = new ProcessBuilder(java, "-cp", out.toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String outText = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(30, TimeUnit.SECONDS), "programa termina");
        assertEquals("v=7", outText.replace("\r\n", "\n").trim());
    }

    @Test
    void soloEntryWithoutMainStaysIsolatedFromSiblings(@TempDir Path dir) throws Exception {
        // uma fonte de BIBLIOTECA avulsa (sem main) nao e' um programa: os
        // irmaos do diretorio NAO sao coletados (o ValueRecordFrontEndE2ETest
        // 1.0.0-RC-1 cascade red: dois snippets `record` no mesmo temp dir).
        Files.writeString(dir.resolve("A.kf"), "record Box(Int n)\n");
        Files.writeString(dir.resolve("B.kf"), "value record Box(Int n)\n");
        CompilationResult r = new CompilerDriver().compile(dir.resolve("B.kf"),
                dir.resolve("out"), Target.JVM);
        assertTrue(r.success(), "o snippet sem main fica isolado do irmao: "
                + r.diagnostics().getDiagnostics());
    }
}
