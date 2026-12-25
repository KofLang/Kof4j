package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MEDIDO 08/12 (migração Énois → desktop, §1277): quando a condição de um
 * `if` compara um LOCAL atribuído a uma constante de STRING com o mesmo
 * literal, a função devolve `true` onde a comparação é `false`.
 * <pre>
 *   class Q {
 *       static Bool c(String a) {
 *           val v = "true"
 *           if (v == "true") { return true }
 *           return false
 *       }
 *   }
 *   main() { println(Q.c("zz")) }   // esperado: false; medido: true
 * </pre>
 * MEDIDO (JVM, SCRIPT e nativo x86-64): `c=true`. CONTROLES verdes nos três:
 * a comparação direta do PARÂMETRO (`if (a == "true")`), um `val v = a + ""`
 * (valor de runtime), e a mesma forma com retorno Int ou String (`d=0 e=N` —
 * o defeito só aparece com retorno BOOL). O bytecode JVM (javap, build
 * direto, otimizador desligado idem) mostra a comparação cujo BOOL é então
 * comparado com `iconst_0` por `if_icmpne` para o alvo FALSO — a forma que o
 * front end usa para a condição com constante.
 */
class LocalAssignedConstantBranchE2ETest extends NullablePrimitiveContractSupport {

    private static final String CONST_BOOL = """
            class Q {
                static Bool c(String a) {
                    val v = "true"
                    if (v == "true") { return true }
                    return false
                }
                static Bool d(String a) {
                    val v = a
                    if (v == "true") { return true }
                    return false
                }
            }
            main() {
                println(Q.c("zz") + "/" + Q.d("zz"))
            }
            """;

    private static final String PARAM = """
            class Q {
                static Bool c(String a) {
                    if (a == "true") { return true }
                    return false
                }
            }
            main() {
                println(Q.c("zz"))
                println(Q.c("true"))
            }
            """;

    private static final String RUNTIME_VALUE = """
            class Q {
                static Bool c(String a) {
                    val v = a + ""
                    if (v == "true") { return true }
                    return false
                }
            }
            main() {
                println(Q.c("zz"))
                println(Q.c("true"))
            }
            """;

    private static final String NON_BOOL_RETURN = """
            class Q {
                static Int d(String a) {
                    val f = 0
                    if (f == 1) { return 1 }
                    return 0
                }
                static String e(String a) {
                    val s = "a"
                    if (s == "b") { return "Y" }
                    return "N"
                }
            }
            main() { println("d=" + Q.d("zz") + " e=" + Q.e("zz")) }
            """;

    @Test
    void control_comparisonOfTheParameter(@TempDir Path dir) throws Exception {
        runAll3(dir, PARAM, "false\ntrue");
    }

    @Test
    void control_runtimeValuedLocal(@TempDir Path dir) throws Exception {
        runAll3(dir, RUNTIME_VALUE, "false\ntrue");
    }

    @Test
    void control_intAndStringReturnsAreCorrect(@TempDir Path dir) throws Exception {
        runAll3(dir, NON_BOOL_RETURN, "d=0 e=N");
    }

    @Test
    void constantValuedLocalInABoolFunction(@TempDir Path dir) throws Exception {
        // §1277 (corrected expectation): c() compares val v = "true" with
        // "true" -> TRUE (the test's earlier "false/false" misread the
        // program: the comparison IS true). d() compares the parameter "zz"
        // with "true" -> false. Oracle: Boolean.equals semantics.
        runAll3(dir, CONST_BOOL, "true/false");
    }

    @Test
    void constantValuedLocal_native(@TempDir Path dir) throws Exception {
        var file = dir.resolve("Main.kf");
        var out = dir.resolve("out");
        java.nio.file.Files.writeString(file, CONST_BOOL);
        var r = driver.compile(file, out, Target.NATIVE);
        assertTrue(r.success(), "NATIVE compile: " + r.diagnostics().getDiagnostics());
        var p = new ProcessBuilder(out.resolve("Default/Main").toString()).redirectErrorStream(true).start();
        var text = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim();
        assertEquals(0, p.waitFor(), text);
        assertEquals("true/false", text, "NATIVE output");
    }
}
