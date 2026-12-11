package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * known-bugs §1292 (issue #1172-family / §1274): a GUARDA de stack-overflow
 * no nativo x86-64 — uma recursão infinita não morre mais com SIGSEGV: o
 * prólogo de toda função compara o rsp pós-frame contra o piso
 * (kof_stack_limit = bottom − 4MB, registrado no _start) e cruza ->
 * `kof_stack_overflow_handler` (STACK001 + exit 1). O handler é .text (a
 * primeira versão nasceu no .data e o assembler o marcou como DATA — o
 * salto do prólogo dava SIGSEGV de execução-proibida). O JVM continua com
 * o StackOverflowError pescável (a §5 de functions.md não documenta
 * limite; os dois alvos agora têm a mesma forma honesta de falha).
 */
class NativeStackOverflowGuardTest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private record Run(String output, int exitCode) {}

    private Run infiniteRecursionRun() throws Exception {
        Path src = tmp.resolve("src");
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), """
                Int r(Int n) { return r(n + 1) }

                main() {
                    try {
                        println("v=" + r(0))
                    } catch (String e) {
                        println("caught=" + e)
                    }
                }
                """);
        Path out = tmp.resolve("out");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE,
                src.toAbsolutePath().normalize());
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        var pb = new ProcessBuilder(out.resolve("Default/Main").toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        p.waitFor();
        return new Run(text, p.exitValue());
    }

    @Test
    void infiniteRecursionPrintsStack001AndExitsCleanly() throws Exception {
        Run run = infiniteRecursionRun();
        assertTrue(run.output().contains("STACK001"),
                "the guard must print STACK001 (the named diagnostic); got:\n"
                        + run.output());
        assertEquals(1, run.exitCode(), "the guard exits 1 cleanly — no SIGSEGV (139); got:\n"
                + run.output());
    }

    @Test
    void normalRecursionStillWorks() throws Exception {
        Path src = tmp.resolve("src2");
        Files.createDirectories(src);
        Files.writeString(src.resolve("Main.kf"), """
                Int fact(Int n) {
                    if (n == 0) { return 1 }
                    return n * fact(n - 1)
                }

                main() {
                    println(fact(5))
                }
                """);
        Path out = tmp.resolve("out2");
        CompilationResult r = driver.compileSources(
                java.util.List.of(src.resolve("Main.kf")), out, Target.NATIVE,
                src.toAbsolutePath().normalize());
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        var pb = new ProcessBuilder(out.resolve("Default/Main").toString());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String text = new String(p.getInputStream().readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        p.waitFor();
        assertEquals(0, p.exitValue(), text);
        assertEquals("120", text.trim());
    }
}
