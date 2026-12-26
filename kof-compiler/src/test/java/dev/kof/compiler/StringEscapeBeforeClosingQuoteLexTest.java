package dev.kof.compiler;

import static org.junit.jupiter.api.Assertions.*;

import dev.kof.compiler.parser.Lexer;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * MEDIDO 08/12 (migração Énois → desktop, o JSON de leitura dos rascunhos): uma
 * string cujo PENÚLTIMO caractere é o escape <code>\\</code> (barra invertida
 * dupla) e cujo último é a aspa de fechamento — <code>"…\\"</code>, o valor JSON
 * <code>…\</code> — era lida como: a segunda barra escapa a ASPA DE FECHAMENTO
 * (<code>readEscape</code> devolve <code>"</code>), a string "continua" sobre o
 * código seguinte e o lexer acusa LEX005 no <code>\</code> da linha seguinte.
 * A gramática (<code>lexical-structure.md</code> §4.1) diz que
 * <code>…\\</code> é o escape válido de uma barra e a aspa seguinte FECHA a
 * string.
 *
 * <p>Ao varrer o escape:
 * <ul>
 *   <li>os escapes curtos (<code>\n \t \r \\ \' \" \0</code>) já consomem a
 *       barra e terminam a string — a próxima aspa fecha;</li>
 *   <li>só <code>\"</code> continua a string (a aspa escapada não fecha);</li>
 *   <li>um escape DESCONHECIDO (<code>\z</code>) colapsa no próprio caractere e
 *       o código seguinte é comum — <code>"a\z"</code> fecha na aspa.</li>
 * </ul>
 */
class StringEscapeBeforeClosingQuoteLexTest {

    private List<Diagnostic> lex(String src) {
        DiagnosticCollector diags = new DiagnosticCollector();
        new Lexer(src, "Main.kf", diags).tokenize();
        return diags.getDiagnostics();
    }

    private List<String> strings(String src) {
        DiagnosticCollector diags = new DiagnosticCollector();
        return new Lexer(src, "Main.kf", diags).tokenize().stream()
                .filter(t -> t.type() == TokenType.STRING_LITERAL)
                .map(t -> t.value())
                .toList();
    }

    @Test
    void doubleBackslashThenClosingQuoteClosesTheString() {
        List<Diagnostic> ds = lex("main() {\n  val s = \"a\\\\\"\n  println(s)\n}\n");
        assertTrue(ds.isEmpty(), "`\"a\\\\\"` is the value `a\\` and the next quote CLOSES it: " + ds);
        assertEquals(List.of("a\\"), strings("main() {\n  val s = \"a\\\\\"\n  println(s)\n}\n"),
                "the literal value ends in one backslash");
    }

    @Test
    void escapedQuoteStillKeepsTheStringOpen() {
        List<Diagnostic> ds = lex("main() {\n  val s = \"a\\\"b\"\n  println(s)\n}\n");
        assertTrue(ds.isEmpty(), "`a\\\"b` keeps the string open past the escaped quote: " + ds);
        List<String> v = strings("main() {\n  val s = \"a\\\"b\"\n  println(s)\n}\n");
        assertEquals(List.of("a\"b"), v, "the escaped quote is part of the value");
    }

    @Test
    void severalEscapesBackToBack() {
        List<String> v = strings("main() {\n  val s = \"x\\\\\" + \"\\\\\\\\\"\n}\n");
        assertEquals(List.of("x\\", "\\\\"), v,
                "`\"x\\\\\"` then `\"\\\\\\\\\"` (two literals, each ending in escapes): " + v);
        assertTrue(lex("main() {\n  val s = \"x\\\\\" + \"\\\\\\\\\"\n}\n").isEmpty(),
                "no LEX005 on a closing quote right after escapes");
    }

    @Test
    void backslashesInTheMappedStringAreOneCharacterEach() {
        // The app harness path measured TWO characters per backslash (§1270);
        // the lexer's token value must carry ONE (the old CLI jar's lexer
        // answers `2` here — the measured disagreement).
        String src = "main() {\n  val s = \"a\\\\b\"\n}\n";
        assertEquals(List.of("a\\b"), strings(src),
                "a backslash escape in the source is ONE backslash in the token value");
    }

    @Test
    void unknownEscapeCollapsesAndDoesNotSwallowTheClosingQuote() {
        String src = "main() {\n  val a = \"\\z\"\n  val b = \"q\"\n}\n";
        assertTrue(lex(src).isEmpty(), "`\\z` is the value `z`; the next quote CLOSES it: " + lex(src));
        assertEquals(List.of("z", "q"),
                strings(src), "`z` then `q` — the escaped character never eats the quote");
    }
}
