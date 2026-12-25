package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * §1218 / #1206: the second of two prints must COMPUTE its own sum, never
 * inherit the previous line's value. The frontend may constant-fold a
 * literal-only expression — what matters is the observable VALUE, verified
 * identical on JVM, Script, JS and Native (see #1206's measurement table).
 *
 * <p>The discriminating case makes the contract tight: {@code println(5)} then
 * {@code println(2 + 2)} must print {@code 5 4} — a fold that reused the
 * previous statement's literal would print {@code 5 5}. The earlier IR-shape
 * assertion ({@code theSecondPrintKeepsItsArithmetic} expecting the second
 * statement to keep its {@code KofBinary}) was the WEAKER check: it forbade a
 * valid constant fold while the printed values were already correct (#1206).
 */
class PrintFoldReuseE2ETest {

    private static String interpret(Path dir, String program) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, program);
        return new CompilerDriver().interpret(List.of(src), dir, new String[0]).stdout().strip();
    }

    @Test
    void theSecondPrintKeepsItsArithmetic(@TempDir Path dir) throws Exception {
        assertEquals("2\n2", interpret(dir, """
                main() {
                    println(2)
                    println(1 + 1)
                }
                """), "1 + 1 = 2 (a soma roda)");
        assertEquals("5\n4", interpret(dir, """
                main() {
                    println(5)
                    println(2 + 2)
                }
                """), "2 + 2 = 4, nao o 5 da linha anterior (a dobra nao herda o literal anterior)");
    }

    @Test
    void theControlWithADifferentValueIsRight(@TempDir Path dir) throws Exception {
        assertEquals("5\n80", interpret(dir, """
                main() {
                    println(5)
                    println(40 + 40)
                }
                """));
    }
}