package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GITHUB (Énois §167) — chamadas estáticas a membros HOMÔNIMOS de classes
 * DIFERENTES, com ARIDADES diferentes, no MESMO programa: a seleção de
 * sobrecarga lê o membro da classe ERRADA e o resultado é um número da outra
 * classe (ou o SEM013/Wrong number of arguments).
 *
 * <p>MEDIDO: `A.height()` (0 args, 58) e `B.height(Int, Int)` (2 args) → o
 * compile recusa `height` com 0 args como se fosse de `B`; e no app,
 * `ComposerCard.height(...)` passou a devolver o valor de outro membro quando
 * `ComposerBar`/outros arquivos declaravam `height` com outra aridade.
 */
class CrossClassSameNameArityBindE2ETest {

    @Test
    void eachCallBindsToItsOwnClass(@TempDir Path tmp) throws Exception {
        Path src = tmp.resolve("src");
        Files.createDirectories(src.resolve("p"));
        Files.writeString(src.resolve("Main.kf"), """
                import p.A
                import p.B

                main() {
                    println("a=" + A.height())
                    println("b=" + B.height(3, 4))
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(src.resolve("p/A.kf"), """
                package p

                class A {
                    static Int height() { return 58 }
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(src.resolve("p/B.kf"), """
                package p

                class B {
                    static Int w() { return 7 }
                    static Int height(Int x, Int y) { return x + y }
                }
                """, StandardCharsets.UTF_8);
        CompilationResult r = new CompilerDriver().compileSources(List.of(src.resolve("Main.kf")),
                tmp.resolve("out"), Target.NATIVE, src);
        assertTrue(r.success(), () -> "compile: " + r.diagnostics().getDiagnostics());
        Path bin = tmp.resolve("out/Default/Main");
        Process p = new ProcessBuilder(bin.toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        assertEquals(0, p.waitFor(), out);
        assertEquals("a=58\nb=7", out);
    }
}