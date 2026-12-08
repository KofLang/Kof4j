package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * MEDIDO 08/12 (migração Énois → desktop, §1277): quando a condição de um
 * `if` compara um LOCAL atribuído a um literal constante com o mesmo literal
 * atribuído, o ramo é tomado MESMO quando a constante difere do literal:
 * <pre>
 *   class Q {
 *       static Bool c(String o) {
 *           val v = "true"
 *           if (v == "true") { return true }
 *           return false
 *       }
 *   }
 *   main() { println("c=" + Q.c("zz")) }   // esperado: c=false; medido: c=true
 * </pre>
 * MEDIDO em JVM, SCRIPT e native x86-64 (os três dão `c=true`). O CONTROLE com
 * a comparação direta do PARÂMETRO dá `c=false` nos três. O bytecode do caso
 * (JVM, `javap`) mostra a comparação `Objects.equals` cujo resultado BOOL é
 * seguido de um `iconst_0` + `if_icmpne <falso>` — o salto de verdade testa o
 * INT 0 em vez do BOOL — enquanto o controle emite o MESMO `iconst_0` e
 * pula certo. O defeito é do FRONT END (o javap é do build direto, antes de
 * qualquer passe do otimizador que o CLI aplique).
 */
class LocalAssignedConstantBranchE2ETest extends NullablePrimitiveContractSupport {

    private static final String LOCAL_CONST = """
            class Q {
                static Bool c(String o) {
                    val v = "true"
                    if (v == "true") { return true }
                    return false
                }
            }
            main() {
                println(Q.c("zz"))
            }
            """;

    private static final String PARAM = """
            class Q {
                static Bool c(String o) {
                    if (o == "true") { return true }
                    return false
                }
            }
            main() {
                println(Q.c("zz"))
                println(Q.c("true"))
            }
            """;

    @Test
    void control_comparisonOfTheParameter(@TempDir Path dir) throws Exception {
        runAll3(dir, PARAM, "false\ntrue");
    }

    @Test
    void localAssignedToTheSameLiteral(@TempDir Path dir) throws Exception {
        runAll3(dir, LOCAL_CONST, "false");
    }

    @Test
    void localAssignedConstant_native(@TempDir Path dir) throws Exception {
        var file = dir.resolve("Main.kf");
        var out = dir.resolve("out");
        java.nio.file.Files.writeString(file, LOCAL_CONST);
        var r = driver.compile(file, out, Target.NATIVE);
        org.junit.jupiter.api.Assertions.assertTrue(r.success(), "NATIVE compile: " + r.diagnostics().getDiagnostics());
        var p = new ProcessBuilder(out.resolve("Default/Main").toString()).redirectErrorStream(true).start();
        var text = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim();
        org.junit.jupiter.api.Assertions.assertEquals(0, p.waitFor(), text);
        org.junit.jupiter.api.Assertions.assertEquals("false", text, "NATIVE output");
    }
}
