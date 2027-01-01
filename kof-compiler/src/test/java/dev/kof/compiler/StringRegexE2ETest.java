package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * MISSÃO 1.0 A13 (01/01/2027) — the regex String members
 * ({@code matches}/{@code replaceAll}/{@code replaceFirst}) and
 * {@code validation.matches} with a dynamic pattern, on every target.
 *
 * <p>On JVM the oracle is java.util.regex; on JS and the three natives the
 * call lowers to the pure-Kof engine injected by {@code CompilerRegex}
 * ({@code /home/.../resources/dev/kof/regex-engine.kf}) — one implementation,
 * compiled by the normal pipeline, so all four non-JVM targets share the exact
 * same semantics (the JVM is compared too: same expected output).
 */
class StringRegexE2ETest extends KofMathSupport {

    @TempDir Path tmp;

    private static final String PROBE = """
            main() {
                println("abc".matches("a.*"))
                println("ab".matches("a|ab"))
                println("ab".matches("a"))
                println("a1b2".replaceAll("\\\\d", "#"))
                println("a1b2".replaceFirst("\\\\d", "#"))
                println("banana".replaceAll("an", "X"))
                println("banana".replaceFirst("an", "X"))
                println("abc".replaceAll("", "-"))
                println("abc".replaceAll("a*", "-"))
                println("baaac".replaceAll("a*", "-"))
                println("abc".replaceAll("[a-c]", "$0$0"))
                println("a1b2".replaceAll("(\\\\d)", "<$1>"))
                println("a.b+c".replaceAll("\\\\.|\\\\+", "_"))
                println("hello world".replaceAll("\\\\b", "|"))
                println("Hello".matches("[A-Z][a-z]+"))
                println("x123".matches("x\\\\d{3}"))
                println("xy".matches("x\\\\d{3}"))
                println("aaa".matches("a{2,}"))
                println("aa".matches("a{3}"))
                println("foo123".matches("^\\\\w+$"))
                println("abCD".matches("[a-z]+[A-Z]+"))
                println("abc".matches("a(b.)"))
                println(validation.matches("abc", "[a-c]+"))
                println(validation.matches("abc", "b"))
                println(validation.matches("abc", "zzz"))
                println(validation.matches("abc", "[a-c"))
                println(validation.matches("abc", "^abc$"))
                println(validation.matches("xxabcxx", "abc"))
                var dyn = "b"
                println(validation.matches("abc", dyn))
                var pat = "a.*"
                println("abc".matches(pat))
            }
            """;

    private static final String EXPECTED = String.join("\n",
            "true", "true", "false", "a#b#", "a#b2", "bXXa",
            "bXana", "-a-b-c-", "--b-c-", "-b--c-", "aabbcc", "a<1>b<2>",
            "a_b_c", "|hello| |world|", "true", "true", "false", "true",
            "false", "true", "true", "true", "true", "true",
            "false", "false", "true", "true", "true", "true"
            );

    @Test
    void regexOnJvm() throws Exception {
        runJvm(tmp, PROBE, EXPECTED);
    }

    @Test
    void regexOnScript() throws Exception {
        Path root = tmp.resolve("regex-script");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), PROBE);
        KofInterpreter.Result result = driver.interpret(java.util.List.of(root.resolve("Main.kf")),
                root, new String[0]);
        assertEquals(0, result.exitCode(), "script: " + result.stdout() + result.stderr());
        assertEquals(EXPECTED, result.stdout().strip());
    }

    @Test
    void regexOnJs() throws Exception {
        runJs(tmp, PROBE, EXPECTED);
    }

    @Test
    void regexOnNativeX86() throws Exception {
        runNative(tmp, PROBE, EXPECTED);
    }

    @Test
    void regexOnCrossArch() throws Exception {
        forCrossArch(tmp, PROBE, EXPECTED);
    }
}
