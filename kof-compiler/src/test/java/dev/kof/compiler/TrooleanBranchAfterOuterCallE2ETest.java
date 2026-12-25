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

    /** O helper do caso (o mesmo do app: guarda por `indexOf`, `substring(at)`). */
    private static final String CLASS_OPEN = """
            class Q {
                static String? pick(String o) {
                    val at = o.indexOf("x")
                    if (at < 0) { return null }
                    return o.substring(at)
                }

            """;

    private static String withClass(String body) {
        return CLASS_OPEN + body;
    }

    /** A guarda que mede: a chamada que devolve `null` por `indexOf(<0)`. */
    private static final String GUARDED = """
            class G {
                static String? pick(String o) {
                    if (o.indexOf("x") < 0) { return null }
                    return o
                }
            }
            """;

    @Test
    void guardedPick_returnsNullOnAMiss(@TempDir Path dir) throws Exception {
        runAll3(dir, GUARDED + "main() { println(G.pick(\"xtrue\") == \"xtrue\") }\n", "true");
    }

    @Test
    void guardedPick_literalComparisonInTheCaller(@TempDir Path dir) throws Exception {
        runAll3(dir, GUARDED + "main() { println(G.pick(\"xtrue\") != null) }\n", "true");
    }

    @Test
    void guardedPick_literalComparisonInALocal(@TempDir Path dir) throws Exception {
        // §1291: "true" NAO contem "x" — o guard devolve null; o caso correto
        // usa "xtrue" (a String que PASSA no guard) e a comparacao e' true.
        runAll3(dir, GUARDED + """
                main() {
                    val v = G.pick("xtrue")
                    println(v == "xtrue")
                }
                """, "true");
    }

    @Test
    void guardedPick_trooleanBranchInsideAFunction(@TempDir Path dir) throws Exception {
        runAll3(dir, """
                class G {
                    static String? pick(String o) {
                        if (o.indexOf("x") < 0) { return null }
                        return o
                    }
                    static Troolean b(String o) {
                        val v = G.pick(o)
                        if (v == null) { return null }
                        if (v == o) { return true }
                        return false
                    }
                }
                main() {
                    println(G.b("xtrue"))
                    println(G.b("nope"))
                }
                """, "true\nnull");
    }

    @Test
    void pick_itselfIsCorrect(@TempDir Path dir) throws Exception {
        runAll3(dir, withClass("""
                }
                main() { println(Q.pick("xtrue") + "/" + Q.pick("nope")) }
                """), "xtrue/null");
    }

    @Test
    void nullComparisonOnTheCallIsCorrect(@TempDir Path dir) throws Exception {
        runAll3(dir, withClass("""
                }
                main() { println(Q.pick("nope") == null) }
                """), "true");
    }

    @Test
    void literalComparisonOnAValidCallResult(@TempDir Path dir) throws Exception {
        runAll3(dir, withClass("""
                }
                main() { println(Q.pick("xtrue") == "xtrue") }
                """), "true");
    }

    @Test
    void literalComparisonWithTheValueInALocal(@TempDir Path dir) throws Exception {
        runAll3(dir, withClass("""
                }
                main() {
                    val v = Q.pick("xtrue")
                    println(v == "xtrue")
                }
                """), "true");
    }

    @Test
    void trooleanBranchInsideAFunction(@TempDir Path dir) throws Exception {
        runAll3(dir, withClass("""
                    static Troolean b(String o) {
                        val v = Q.pick(o)
                        if (v == null) { return null }
                        if (v == o) { return true }
                        return false
                    }
                }
                main() {
                    println(Q.b("xtrue"))
                    println(Q.b("nope"))
                }
                """), "true\nnull");
    }

    @Test
    void control_branchWithTheValueFromTheParameter(@TempDir Path dir) throws Exception {
        runAll3(dir, """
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
                """, "true\nnull");
    }
}
