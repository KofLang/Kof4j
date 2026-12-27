package dev.kof.compiler;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * #1108 — Elvis operator {@code a ?: b}: se {@code a} pode ser null, retorna
 * {@code a} quando diferente de null, senao retorna {@code b}. Para tipos
 * nao-nullable retorna {@code a} (curto-circuito, a direita nunca e avaliada).
 * Direito-associativo: {@code a ?: b ?: c} = {@code a ?: (b ?: c)}.
 *
 * <p>Q0: cada caso tem um repro RED antes do fix (sem o lowering de {@code ?:},
 * o lexer rejeita com PARSE041 e o programa nao compila). Apos o fix, o valor
 * e o bytecode estao corretos nos 4 alvos (JVM/Script/JS/Native), com paridade
 * byte-a-byte entre JVM e JS.
 */
class ElvisOperatorE2ETest extends JsParityRunSupport {

    @Test
    void elvisNonNullReturnsLeft(@TempDir Path tempDir) throws IOException {
        assertBoth("""
                String? f(String? s) {
                    return s ?: "default";
                }
                main() {
                    println(f("hello"))
                    println(f(null))
                }
                """, "hello\ndefault", tempDir, "elvisNonNull");
    }

    @Test
    void elvisNullReturnsRight(@TempDir Path tempDir) throws IOException {
        assertBoth("""
                Int? maybe(Int n) {
                    if (n > 0) { return n } else { return null }
                }
                main() {
                    println(maybe(5) ?: -1)
                    println(maybe(0) ?: -1)
                    println(maybe(-3) ?: -1)
                }
                """, "5\n-1\n-1", tempDir, "elvisNull");
    }

    @Test
    void elvisRightAssociative(@TempDir Path tempDir) throws IOException {
        assertBoth("""
                String? a() { return null }
                String? b() { return null }
                String c() { return "c" }
                main() {
                    println(a() ?: b() ?: c())
                }
                """, "c", tempDir, "elvisRightAssoc");
    }

    @Test
    void elvisNonNullableLeft(@TempDir Path tempDir) throws IOException {
        // Tipo nao-nullable: a direita nunca e avaliada (curto-circuito).
        assertBoth("""
                Int g(Int x) { return x * 2 }
                main() {
                    println(41 ?: g(1))
                }
                """, "41", tempDir, "elvisNonNullable");
    }

    @Test
    void elvisWithRecord(@TempDir Path tempDir) throws IOException {
        assertBoth("""
                record Box(String? v)
                main() {
                    Box b1 = new Box("ok")
                    Box b2 = new Box(null)
                    println(b1.v() ?: "none")
                    println(b2.v() ?: "none")
                }
                """, "ok\nnone", tempDir, "elvisRecord");
    }

    @Test
    void elvisChainedWithIf(@TempDir Path tempDir) throws IOException {
        assertBoth("""
                String? mood(String? s) {
                    return s ?: "happy" ?: "sad"
                }
                main() {
                    println(mood(null))
                    println(mood("joyful"))
                }
                """, "happy\njoyful", tempDir, "elvisChain");
    }
}
