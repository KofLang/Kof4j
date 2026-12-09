package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * issue #1181 (a fatia residual): `json.decode<List<Record>>` no alvo NATIVE —
 * a recusa honesta `JSN004` vira decode REAL: o lowerer emite um laço de IR
 * sobre os elementos do array (kof_json_array_elem devolve o texto cru do
 * elemento; o MESMO decode inline de record — NewObject+find_value+escalares
 * +ctor — roda sobre ele) e o `kof_list_add` acumula.
 */
class NativeJsonRecordListE2ETest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private record Run(String output, int exitCode, String diagnostics) {}

    private Run decodeRun() throws Exception {
        Path src = tmp.resolve("src");
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), """
                record Ponto(Int x, Int y)

                main() {
                    var ps = json.decode<List<Ponto>>("[{\\"x\\":1,\\"y\\":2},{\\"x\\":3,\\"y\\":4}]")
                    println(ps.size())
                    for (var p in ps) {
                        println(p.x + "," + p.y)
                    }
                }
                """);
        Path out = tmp.resolve("out");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE,
                src.toAbsolutePath().normalize());
        String diags = r.diagnostics().getDiagnostics().toString();
        if (!r.success()) {
            return new Run("", -1, diags);
        }
        var pb = new ProcessBuilder(out.resolve("Default/Main").toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        p.waitFor();
        return new Run(text, p.exitValue(), diags);
    }

    @Test
    void recordListDecodesOnNative() throws Exception {
        Run run = decodeRun();
        assertTrue(run.exitCode() >= 0,
                "compile failed: " + run.diagnostics());
        assertEquals(0, run.exitCode(), run.output());
        assertEquals("2\n1,2\n3,4", run.output().trim(),
                "the record list decodes element by element — the JSN004 refusal was the "
                        + "#1181 residual face");
    }
}
