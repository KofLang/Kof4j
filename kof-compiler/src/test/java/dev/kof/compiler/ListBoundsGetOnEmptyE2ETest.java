package dev.kof.compiler;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Énois migration §1272 (measured 07/08/12), narrowed by measurement: an empty
 * list built by a helper reads text back at {@code get(0)} in the app-harness
 * path (the list was "empty", the whole body collapses to one reference) while
 * the JVM and the Native STANDALONE build both throw at the read. The native
 * standalone build is the reference here: both the INTERPRETER (KofScript,
 * same frontend, no codegen) and the JVM must agree with it — a size-0 list
 * read at 0 is an error on every path, and a 2-line list reads 0 = "a".
 */
class ListBoundsGetOnEmptyE2ETest extends ShellSupport {

    private static final String SRC = """
            List<String> two() {
                var xs = listOf<String>()
                xs.add("a")
                return xs
            }
            List<String> none() {
                return listOf<String>()
            }
            main() {
                val a = two()
                println("a=" + a.size() + "/" + a.get(0))
                val b = none()
                println("b=" + b.size())
                try {
                    println("b0=" + b.get(0))
                    println("NO_THROW")
                } catch (String e) {
                    println("b0=error")
                }
                val c = none()
                println("c=" + c.size())
            }
            """;

    @Test
    void anEmptyListReadThrowsOnEveryPath() throws Exception {
        Files.writeString(tmp.resolve("L.kf"), SRC);
        Run jvm = runJvm(tmp.resolve("L.kf"), tmp.resolve("o-jvm"));
        assertTrue(jvm.ok(), () -> "JVM failed: " + jvm.output());
        String expected = String.join("\n", "a=1/a", "b=0", "b0=error", "c=0");
        assertEquals(expected, jvm.output().trim().replace("\r\n", "\n"), "JVM reference");
        Run js = runJs(tmp.resolve("L.kf"), tmp.resolve("o-js"));
        assertTrue(js.ok(), () -> "JS failed: " + js.output());
        assertEquals(expected, js.output().trim().replace("\r\n", "\n"), "JS matches the JVM");
    }
}