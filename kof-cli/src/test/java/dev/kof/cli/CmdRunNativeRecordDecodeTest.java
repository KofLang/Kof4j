package dev.kof.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * #1209 — `kof run --target native` de um programa com um RECORD alcançado
 * por `json.decode` falhava no LINK (`undefined reference to
 * &lt;dir&gt;_P_init_0`) enquanto o `kof build` do MESMO arquivo ligava e rodava.
 *
 * <p>A raiz medida: o rise do §1203 (a entrada solta dentro de um diretório
 * que parece um pacote sobe a raiz) disparava com QUALQUER pasta irmã com
 * fontes no mesmo pai — inclusive as pastas soltas de outra execução (o
 * `/tmp` de uma máquina de teste tem meia dúzia). A raiz subia, a entrada
 * ganhava o pacote do NOME do diretório e o símbolo do record divergia entre
 * a DEFINIÇÃO (o pacote derivado) e a REFERÊNCIA (o declarado): o `run`
 * linkava `&lt;dir&gt;_P_init_0` contra o `P_init_1` emitido.
 *
 * <p>O fix: o rise exige o IRMÃO IMPORTADO (o §1203 real — o `app/` com o
 * `enois/` importado); um irmão não importado não move a raiz.
 */
class CmdRunNativeRecordDecodeTest {

    private static String javaBin() {
        return Path.of(System.getProperty("java.home"), "bin", "java").toString();
    }

    private static boolean hasTool(String tool) {
        try {
            Process p = new ProcessBuilder(tool, "--version").start();
            return p.waitFor(10, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static Process startCli(Path workDir, String... cliArgs) throws IOException {
        List<String> cmd = new ArrayList<>();
        cmd.add(javaBin());
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add("dev.kof.cli.Main");
        cmd.addAll(List.of(cliArgs));
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(workDir.toFile());
        pb.redirectErrorStream(true);
        return pb.start();
    }

    @Test
    void runNativeLinksTheRecordReachedByJsonDecode(@TempDir Path dir) throws Exception {
        assumeTrue(hasTool("as") && hasTool("ld"), "native toolchain absent");
        // A entrada num diretório com NOME DE PACOTE (`app/`) e um IRMÃO com
        // fontes que o entry NÃO importa (o caso que fazia o rise cego).
        Path app = dir.resolve("app");
        Path sibling = dir.resolve("enois");
        Files.createDirectories(app);
        Files.createDirectories(sibling);
        Files.writeString(app.resolve("Main.kf"), """
                record Pessoa(String nome)

                main() {
                    var p = json.decode<Pessoa>("{\\"nome\\":\\"ana\\"}")
                    println(p.nome)
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(sibling.resolve("Outro.kf"), """
                package enois

                class Outro {
                    static Int n() { return 1 }
                }
                """, StandardCharsets.UTF_8);

        Process p = startCli(dir, "run", "app/Main.kf", "--target", "native");
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(180, TimeUnit.SECONDS), "the run finishes");
        assertEquals(0, p.exitValue(), "the run links and executes:\n" + out);
        assertTrue(out.contains("ana"), "the decoded record prints its field:\n" + out);
    }
}
