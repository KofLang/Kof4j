package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * §1276 (MEDIDO 08/12, migração Énois → desktop, `DraftApi.boolOf`): quando o
 * valor comparado com `"true"`/`"false"` vem de uma chamada que devolve
 * `String?` no MESMO corpo, o `Troolean` devolve `null` em vez de entrar no
 * ramo. O controle (o mesmo corpo com o valor vindo do PARÂMETRO) entra.
 * O caso mínimo independente:
 * <pre>
 *   class Q {
 *       static String? pick(String o) {
 *           val at = o.indexOf("x")
 *           if (at < 0) { return null }
 *           return o.substring(at)
 *       }
 *       static Troolean b(String o) {
 *           val v = Q.pick(o)
 *           if (v == "true") { return true }
 *           if (v == "false") { return false }
 *           return null
 *       }
 *   }
 * </pre>
 * MEDIDO: `Q.b("xtrue")` → `null` (JVM, SCRIPT, Native — o esperado é `true`),
 * `Q.b("nope")` → `null` (o esperado). O controle com `v` do parâmetro dá
 * `true`/`null`. A diferença para o controle é SÓ o `val v` vindo da
 * chamada; a avaliação isolada `val v = Q.pick("xtrue")` devolve `"xtrue"` e
 * `v == "true"` isolado dá `false` — o defeito aparece no corpo do `b`.
 */
class TrooleanBranchAfterOuterCallE2ETest extends NullablePrimitiveContractSupport {

    static final String FROM_CALL = """
            class Q {
                static String? pick(String o) {
                    val at = o.indexOf("x")
                    if (at < 0) { return null }
                    return o.substring(at)
                }
                static Troolean b(String o) {
                    val v = Q.pick(o)
                    if (v == "true") { return true }
                    if (v == "false") { return false }
                    return null
                }
            }
            main() {
                println(Q.b("xtrue"))
                println(Q.b("nope"))
            }
            """;

    static final String FROM_PARAMETER = """
            class Q {
                static Troolean b(String v) {
                    if (v == "true") { return true }
                    if (v == "false") { return false }
                    return null
                }
            }
            main() {
                println(Q.b("true"))
                println(Q.b("x"))
            }
            """;

    @Test
    void control_comparisonOnAParameter(@TempDir Path dir) throws Exception {
        runAll3(dir, FROM_PARAMETER, "true\nnull");
    }

    @Test
    void defect_comparisonOnAValueFromANullableCall(@TempDir Path dir) throws Exception {
        runAll3(dir, FROM_CALL, "true\nnull");
    }

    @Test
    void defect_native(@TempDir Path dir) throws Exception {
        var file = dir.resolve("Main.kf");
        var out = dir.resolve("out");
        java.nio.file.Files.writeString(file, FROM_CALL);
        var r = driver.compile(file, out, Target.NATIVE);
        org.junit.jupiter.api.Assertions.assertTrue(r.success(), "NATIVE compile: " + r.diagnostics().getDiagnostics());
        var p = new ProcessBuilder(out.resolve("Default/Main").toString()).redirectErrorStream(true).start();
        var text = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim();
        org.junit.jupiter.api.Assertions.assertEquals(0, p.waitFor(), text);
        org.junit.jupiter.api.Assertions.assertEquals("true\nnull", text, "NATIVE output");
    }
}
