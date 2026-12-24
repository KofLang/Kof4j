package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompilerDriverTest {

    private final CompilerDriver driver = new CompilerDriver();

    @Test
    void externProducesHonestGapNotSilentDrop(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("ffi.kf");
        Files.writeString(source, """
                extern sum(List<Int> xs): Int

                main() {
                    println("hi")
                }
                """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "unsupported-signature extern must not silently drop: compilation should fail with gap");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("FFI001"), "expected FFI001 gap, got: " + diags);
    }

    @Test
    void unsupportedExternSignaturesEmitHonestGap(@TempDir Path tempDir) throws IOException {
        List<String> unsupported = List.of(
                "extern f(List<Int> xs): Int",  // not bindable in v1
                "extern f(Buffer(Int) b): Int"); // Buffer element other than U8/Byte
        for (String signature : unsupported) {
            Path source = tempDir.resolve("ffi_gap.kf");
            Files.writeString(source, signature + "\n\nmain() {\n    println(\"hi\")\n}\n");
            CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
            String diags = result.diagnostics().getDiagnostics().toString();
            assertFalse(result.success(), signature + " must not silently compile: " + diags);
            assertFalse(diags.contains("PARSE"), signature + " must fail with a gap, not a parse error: " + diags);
            assertTrue(diags.contains("FFI001") || diags.contains("SEM096"),
                    signature + " expected an honest gap (FFI001/SEM096), got: " + diags);
        }
    }

    @Test
    void externParsesWithoutSyntaxError(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("ffi2.kf");
        Files.writeString(source, """
                extern greet(String name): String

                main() {
                    println("hi")
                }
                """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(result.success(), "String→String extern is now bound on JVM (R3 generalization): " + diags);
        assertFalse(diags.contains("FFI001"), "bound extern must not emit FFI001: " + diags);
        assertFalse(diags.contains("PARSE"), "extern must not be a parse error: " + diags);
    }

    @Test
    void externWithLibraryParses(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("ffi3.kf");
        Files.writeString(source, """
                extern "libc.so.6" abs(Int x): Int

                main() {
                    println(abs(1))
                }
                """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(result.success(), "Int→Int extern is bound on JVM, must compile: " + diags);
        assertFalse(diags.contains("FFI001"), "bound extern must not emit FFI001: " + diags);
        assertFalse(diags.contains("PARSE"), "must not be a parse error: " + diags);
    }

    @Test
    void compilesRecordToJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Point.kf");
        Files.writeString(source, "record Point(int x, int y)");
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
        assertTrue(Files.exists(tempDir.resolve("out/Point.class")), "Class file should exist");
    }

    @Test
    void compilesRecordToNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Point.kf");
        Files.writeString(source, "record Point(int x, int y)");
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Native compilation should succeed");
    }

    // issue #53 — record com construtor explícito canônico: NÃO pode gerar
    // <init> duplicado (ClassFormatError no JVM). O automático é suprimido
    // quando o record declara um construtor com a mesma aridade do canônico.
    @Test
    void recordWithExplicitCanonicalConstructorCompilesToJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("P.kf");
        Files.writeString(source, """
            record P(Int x) {
                constructor(Int x) {
                    this.x = x
                }
            }
            main() {
                println(P(5).x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "record with explicit canonical ctor should compile: " + result.diagnostics().getDiagnostics());
        assertTrue(Files.exists(tempDir.resolve("out/P.class")), "Class file should exist");
    }

    // known-bugs #48 / §1278 — json.decode<List<Record>> on Native: the
    // runtime now decodes a list of records for real (parity with the JVM
    // oracle); the JSN004 refusal is obsolete.
    @Test
    void jsonDecodeListOfRecordNativeWorksLikeJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record P(Int x)
            main() {
                var l = json.decode<List<P>>("[{\\"x\\":1},{\\"x\\":2}]")
                println(l.size)
                println(l[0].x + " " + l[1].x)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "json.decode<List<Record>> no Native deve compilar agora; diags: "
                + result.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(tempDir.resolve("out/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8).trim();
        try {
            assertEquals(0, p.waitFor(), "native run: " + out);
        } catch (InterruptedException e) {
            throw new IOException("interrupted", e);
        }
        assertEquals("2\n1 2", out, "native decode parity with the JVM oracle");
    }

    @Test
    void compilesFunctionWithPrintln(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello, Kof!")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesFunctionWithVariables(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var nome = "Mel"
                var idade = 26
                println(nome)
                println(idade)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesPackageAndImport(@TempDir Path tempDir) throws IOException {
        // PKG004: o pacote deve corresponder ao diretório do arquivo
        Path pkgDir = tempDir.resolve("com").resolve("example");
        Files.createDirectories(pkgDir);
        Path source = pkgDir.resolve("Main.kf");
        Files.writeString(source, """
            package com.example

            import java.util.ArrayList

            main() {
                println("Package and import work!")
            }
            """);
        // módulo raiz = diretório que contém com/ (PKG004: pacote = diretório)
        CompilationResult result = driver.compileSources(java.util.List.of(source),
                tempDir.resolve("out"), Target.JVM, tempDir);
        assertTrue(result.success(), "Compilation should succeed: " + result.diagnostics().getDiagnostics());
    }

    @Test
    void compilesWithoutSemicolons(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("No semicolons!")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed without semicolons");
    }

    @Test
    void failsOnInvalidSyntax(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, "class {{{ invalid");
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Compilation should fail on invalid syntax");
        assertTrue(result.diagnostics().hasErrors(), "Should have error diagnostics");
    }

    // known-bugs #37 — `case Int n` (pattern de primitivo) dava VerifyError/
    // JavaFX em runtime; agora é SEM035 em compile-time (instanceof de
    // primitivo é ilegal no JVM).
    @Test
    void primitivePatternInSwitchIsDiagnosed(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Prim.kf");
        Files.writeString(source, """
                main() {
                    var o = 5
                    switch (o) {
                        case Int n: println(n)
                        default: println("outro")
                    }
                }
                """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "primitive pattern should fail to compile");
        String d = result.diagnostics().getDiagnostics().toString();
        assertTrue(d.contains("SEM035"), "should be SEM035, got: " + d);
    }

    // known-bugs #25 — literal Long fora do range dava NumberFormatException
    // crua (crash do compilador); agora é diagnóstico limpo PARSE084
    @Test
    void outOfRangeLongLiteralGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var big = 9223372036854775808
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Out-of-range Long literal should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("PARSE084"), "Should be a clean diagnostic, was: " + diags);
        assertFalse(diags.contains("NumberFormatException"), "Must not crash, was: " + diags);
    }

    // mesma familia (CodeQL uncaught-number-format-exception #572/#573,
    // #238-#242): hex sem sufixo virava INT_LITERAL no lowering sem checagem
    // de largura e estourava parseUnsignedLong (crash crua do compilador).
    @Test
    void oversizedHexIntLiteralGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("BigHex.kf");
        Files.writeString(source, """
            main() {
                var x = 0xFFFFFFFFFFFFFFFFF
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), ">16-digit hex should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("PARSE084"), "Should be a clean diagnostic, was: " + diags);
        assertFalse(diags.contains("NumberFormatException"), "Must not crash, was: " + diags);
    }

    @Test
    void malformedFloatLiteralGivesCleanDiagnosticAndValidFloatsStillCompile(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("BadFloat.kf");
        Files.writeString(source, """
            main() {
                var x = 1.2e
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "dangling exponent should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("PARSE084"), "Should be a clean diagnostic, was: " + diags);
        assertFalse(diags.contains("NumberFormatException"), "Must not crash, was: " + diags);
        // Q3: o caminho feliz NAO pode mudar (freeze) — float/double validos,
        // inclusive os que hoje compilam para Infinity/truncacao Java, seguem.
        Path ok = tempDir.resolve("OkFloat.kf");
        Files.writeString(ok, """
            main() {
                println(1e400)
                println(1.5f)
                println(2.5d)
                println(0xFFFFFFFF)
            }
            """);
        CompilationResult okRes = driver.compile(ok, tempDir.resolve("out-ok"), Target.JVM);
        assertTrue(okRes.success(), "valid literals must still compile: "
                + okRes.diagnostics().getDiagnostics());
    }

    // known-bugs #1 — `throw <não-String>` gerava bytecode inválido no JVM.
    // Exceções são Strings em Kof: rejeita em compile-time (SEM026), inclusive
    // dentro de try (que antes nem passava pela análise semântica).
    @Test
    void throwNonStringGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                try { throw 42 } catch (String e) { println("ok") }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "throw <Int> should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM026"), "Should be a clean diagnostic, was: " + diags);
        assertFalse(diags.contains("NumberFormatException"), "Must not crash, was: " + diags);
    }

    // known-bugs #17 — array has no get()/set() methods (API is arr[i]); the
    // compiler used to accept them and emit broken bytecode (ClassFormatError
    // JVM / undefined reference Native). Now a clean SEM028.
    @Test
    void arrayMethodCallGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var arr = new Int[3]
                arr.set(0, 5)
                println(arr.get(0))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "arr.get()/set() should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM028"), "Should be a clean diagnostic, was: " + diags);
    }

    // #512 — o SEM028 saía em `:0:0` sem arquivo (inútil no editor/CLI) e o
    // hint `arr[i]` era empurrado até em `arr.toString()`, onde não é
    // alternativa. Mesma família do #120 (SEM049): posição real do call-site.
    @Test
    void arrayMethodCallDiagnosticPointsToCallSite(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("P512.kf");
        Files.writeString(source, """
            main() {
                var arr = new Int[3]
                println("x")
                println(arr.toString())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "arr.toString() deve falhar no compile (SEM028)");
        String diags = result.diagnostics().getDiagnostics().toString();
        Diagnostic sem028 = result.diagnostics().getDiagnostics().stream()
                .filter(d -> "SEM028".equals(d.code())).findFirst()
                .orElseThrow(() -> new AssertionError("SEM028 não encontrado: " + diags));
        assertEquals(4, sem028.line(), "SEM028 deve apontar a linha do call-site, não 0: " + diags);
        assertTrue(sem028.file().endsWith("P512.kf"), "SEM028 deve apontar o arquivo real: " + diags);
        assertTrue(sem028.column() > 0, "SEM028 deve ter coluna real: " + diags);
        assertFalse(sem028.message().contains("arr[i]"),
                "hint arr[i] não faz sentido para toString(): " + sem028.message());
    }

    @Test
    void arrayGetMethodKeepsAccessHint(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("P512g.kf");
        Files.writeString(source, """
            main() {
                var arr = new Int[3]
                println(arr.get(0))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "arr.get() deve falhar no compile (SEM028)");
        Diagnostic sem028 = result.diagnostics().getDiagnostics().stream()
                .filter(d -> "SEM028".equals(d.code())).findFirst()
                .orElseThrow(() -> new AssertionError("SEM028 não encontrado"));
        assertEquals(3, sem028.line(), "SEM028 deve apontar a linha do get(): " + sem028);
        assertTrue(sem028.message().contains("arr[i]"),
                "get()/set() mantêm o hint da operadora correta: " + sem028.message());
    }

    // known-bugs #12 — `var c = a = b` (assignment as an expression VALUE)
    // produced invalid bytecode. Kof has no assignment-expression: reject with
    // SEM027. Statement `a = b` must keep working.
    @Test
    void chainedAssignmentRejectedAsExpression(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var a = 1
                var b = 2
                var c = a = b
                println(c)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Assignment as expression should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM027"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void assignmentToValGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                val x = 1
                x = 2
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "assignment to val should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM037"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void compoundAssignmentToValGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                val x = 1
                x += 5
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "compound assignment to val should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM037"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void varRemainsMutable(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ok.kf");
        Files.writeString(source, """
            main() {
                var x = 1
                x = 2
                println(x)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "var assignment should still compile: " + result.diagnostics().getDiagnostics());
    }

    // known-bugs #42 (b) — escrita em componente de record divergia nos 3
    // caminhos (JVM IllegalAccessError / JS TypeError / interp mutava). Agora
    // é SEM038 no frontend, igual nos 4 targets.
    @Test
    void writeRecordComponentGivesSem038(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            record P(Int x, Int y)
            main() {
                var p = P(1, 2)
                p.x = 9
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "write to record component should fail to compile");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM038"),
                "should be SEM038, was: " + result.diagnostics().getDiagnostics());
    }

    // known-bugs #469 — `record.x++`/`--` passava no `check` e só falhava em
    // runtime (IllegalAccessError no JVM). Agora é SEM038 no frontend, igual
    // à escrita direta/composta.
    @Test
    void incrementRecordComponentGivesSem038(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            record P(Int x)
            main() {
                var p = P(1)
                p.x++
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "increment of record component should fail to compile");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM038"),
                "should be SEM038, was: " + result.diagnostics().getDiagnostics());
    }

    @Test
    void decrementRecordComponentViaThisGivesSem038(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            record P(Int x) {
                bump() {
                    this.x--
                }
            }
            main() { println(P(1).x()) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "this.x-- in record method should fail to compile");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM038"),
                "should be SEM038, was: " + result.diagnostics().getDiagnostics());
    }

    // #469 controle positivo: `++` em campo de CLASSE mutável segue legal.
    @Test
    void incrementMutableClassFieldStillCompiles(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ok.kf");
        Files.writeString(source, """
            class C {
                Int x
                public constructor(Int x) { this.x = x }
                bump() { this.x++ }
            }
            main() { var c = C(1); c.bump(); println(c.x) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "++ on mutable class field should compile: "
                + result.diagnostics().getDiagnostics());
    }

    // known-bugs #42 (c) — `this.x =` em MÉTODO de record (não no construtor).
    @Test
    void writeRecordFieldViaThisInMethodGivesSem038(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            record P(Int x) {
                bump() {
                    this.x = 99
                }
            }
            main() { println(P(1).x()) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "this.x in record method should fail to compile");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM038"),
                "should be SEM038, was: " + result.diagnostics().getDiagnostics());
    }

    // #42: `this.x =` DENTRO DO CONSTRUTOR de record continua legal (init do
    // campo final, JVMS 4.4) e classe mutável nunca foi afetada.
    @Test
    void recordConstructorThisAssignRemainsLegal(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ok.kf");
        Files.writeString(source, """
            record P(Int x)
            class R {
                Int x
                constructor(Int x) { this.x = x }
                bump() { this.x = 9 }
            }
            main() {
                var r = R(1)
                r.bump()
                println(r.x)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "class field write must stay legal: " + result.diagnostics().getDiagnostics());
    }

    // #42 — o update do `for` tinha atalho que pulava o checkpoint de atribuição:
    // `for (val i = 0; ...; i = i + 1)` era silencioso. Agora SEM037.
    @Test
    void forUpdateAssignmentToValGivesSem037(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                for (val i = 0; i < 2; i = i + 1) { println(i) }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "for-update write to val should fail to compile");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM037"),
                "should be SEM037, was: " + result.diagnostics().getDiagnostics());
    }

    // known-bugs #26 — a void call used as a VALUE (println(f()) where f is
    // void, or `var x = voidCall()`) left the value stack empty → segfault on
    // Native / VerifyError on JVM. Now a clean SEM033.
    @Test
    void voidCallAsValueGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            void fazAlgo(Int a) { var x = a + 1 }
            main() {
                println(fazAlgo(5))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "void call as println arg should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM033"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void voidLambdaAsValueGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var f = (a: Int) -> { var x = a + 1 }
                println(f(5))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "void lambda as println arg should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM033"), "Should be a clean diagnostic, was: " + diags);
    }

    // known-bugs #26 (variante) — função com tipo NÃO-void cujo corpo pode
    // terminar sem return/throw emitia ireturn/areturn com pilha vazia →
    // VerifyError no JVM (disfarçado de "JavaFX"), stack underflow no JS,
    // NoSuchElementException no interpretador. Agora SEM036 em compile-time.
    @Test
    void nonVoidFunctionWithEmptyBodyGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("NoRet.kf");
        Files.writeString(source, """
            Int f() { }
            main() { println(f()) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Int f() { } should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM036"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void nonVoidFunctionFallingOffEndGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("FallOff.kf");
        Files.writeString(source, """
            Int f(Int x) { var y = x + 1 }
            main() { println(f(5)) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "corpo que cai no fim sem return deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM036"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void ifWithoutElseAtEndGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("IfOnly.kf");
        Files.writeString(source, """
            Int f(Int x) { if (x > 0) { return 1 } }
            main() { println(f(5)) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "if sem else no fim deixa caminho sem return");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM036"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void typeMismatchDiagnosticsAreHumanReadable(@TempDir Path tempDir) throws IOException {
        // #324: as mensagens SEM010/SEM014/SEM036 nao podem expor o toString()
        // do node do AST (`PrimitiveType[name=int, sort=10]`) nem `ClassType[...]`.
        // Forma legivel: 'Int', 'String'.
        Path source = tempDir.resolve("Readable.kf");
        Files.writeString(source, """
            class A { Int compute() { return "wrong" } }
            main() { }
            """);
        CompilationResult r10 = driver.compile(source, tempDir.resolve("o10"), Target.JVM);
        String d10 = r10.diagnostics().getDiagnostics().toString();
        assertTrue(d10.contains("SEM010"), "esperava SEM010, veio: " + d10);
        assertTrue(d10.contains("expected 'Int' but got 'String'"), "SEM010 ilegivel: " + d10);
        assertFalse(d10.contains("PrimitiveType[") || d10.contains("ClassType["),
                "SEM010 expoe AST interno: " + d10);

        Files.writeString(tempDir.resolve("Main14.kf"), """
            class C { void show(String s) { } }
            main() { var c = new C(); c.show(42) }
            """);
        CompilationResult r14 = driver.compile(tempDir.resolve("Main14.kf"), tempDir.resolve("o14"), Target.JVM);
        String d14 = r14.diagnostics().getDiagnostics().toString();
        assertTrue(d14.contains("SEM014"), "esperava SEM014, veio: " + d14);
        assertTrue(d14.contains("expected 'String' but got 'Int'"), "SEM014 ilegivel: " + d14);
        assertFalse(d14.contains("PrimitiveType[") || d14.contains("ClassType["),
                "SEM014 expoe AST interno: " + d14);

        Files.writeString(tempDir.resolve("Main36.kf"), """
            class Y { Int f(Int n) { var x = n * 2 } }
            main() { }
            """);
        CompilationResult r36 = driver.compile(tempDir.resolve("Main36.kf"), tempDir.resolve("o36"), Target.JVM);
        String d36 = r36.diagnostics().getDiagnostics().toString();
        assertTrue(d36.contains("SEM036"), "esperava SEM036, veio: " + d36);
        assertTrue(d36.contains("'Int'"), "SEM036 nao usa forma legivel: " + d36);
        assertFalse(d36.contains("PrimitiveType["), "SEM036 expoe AST interno: " + d36);
    }

    @Test
    void allPathsReturnStillCompiles(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ok.kf");
        Files.writeString(source, """
            Int f(Int x) { if (x > 0) { return 1 } else { return 2 } }
            Int g() { throw "sempre sai" }
            Int loop(Int x) { while (true) { return x } }
            main() { println(f(5)); println(loop(7)) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "caminhos completos não devem acusar: "
                + result.diagnostics().getDiagnostics());
    }

    // known-bugs #16 — List.toArray() (unsupported/undocumented) produced
    // invalid bytecode on JVM and undefined references on Native. Now a clean
    // SEM029; Java interop methods like stream() must keep working.
    @Test
    void toArrayOnCollectionGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var arr = listOf(1, 2, 3).toArray()
                println(arr.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "toArray should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM029"), "Should be a clean diagnostic, was: " + diags);
    }

    // known-bugs #16 (cauda) — sublist()/subSet() return a collection, which
    // the backends cannot materialize → invalid bytecode. Now a clean SEM034.
    @Test
    void sublistOnCollectionGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var l = listOf(1, 2, 3, 4)
                var sub = l.sublist(1, 3)
                println(sub.size)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "sublist should fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM034"), "Should be a clean diagnostic, was: " + diags);
    }

    @Test
    void failsOnTypeMismatchAssignment(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            main() {
                var x = 1
                x = "hello"
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Assigning String to Int should fail");
    }

    @Test
    void failsOnWrongReturnType(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            f(): Int {
                return "x"
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Returning String from Int function should fail");
    }

    @Test
    void failsOnWrongArgCount(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            add(Int a, Int b): Int { return a + b }
            main() { add(1) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Calling add with 1 arg should fail");
    }

    @Test
    void failsOnWrongArgType(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, """
            greet(String s): String { return s }
            main() { greet(42) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Passing Int to String param should fail");
    }

    @Test
    void failsOnUndefinedVariable(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, "main() { println(undefinedVar) }");
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Undefined variable should fail");
    }

    @Test
    void failsOnUndefinedFunction(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Bad.kf");
        Files.writeString(source, "main() { nope() }");
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Undefined function should fail");
    }

    @Test
    void compilesClassWithFieldsAndMethods(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public class User {
                String name
                public getName(): String {
                    return name
                }
                public constructor(String name) {
                    this.name = name
                }
            }
            main() {
                var user = new User("Mel")
                println(user.getName())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
        assertTrue(Files.exists(tempDir.resolve("out/User.class")), "User class should exist");
        assertTrue(Files.exists(tempDir.resolve("out/Default/Main.class")), "Main class should exist");
    }

    @Test
    void compilesClassWithExpressionBodyMethod(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public class Calculator {
                public add(Int a, Int b): Int = a + b
            }
            main() {
                var c = new Calculator()
                println(c.add(2, 3))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
        assertTrue(Files.exists(tempDir.resolve("out/Calculator.class")), "Calculator class should exist");
    }

    @Test
    void compilesRecordInstantiation(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
        assertTrue(Files.exists(tempDir.resolve("out/Point.class")), "Point class should exist");
    }

    @Test
    void compilesClassWithNestedScopes(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 10
                if (x > 5) {
                    var y = 20
                    println(y)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesForLoop(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                for (var i = 0; i < 5; i++) {
                    println(i)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesWhileLoop(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 0
                while (i < 5) {
                    println(i)
                    i = i + 1
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesIfElse(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 10
                if (x > 5) {
                    println("greater")
                } else {
                    println("smaller")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesArithmetic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 10
                var y = 20
                println(x + y)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesClassWithDefaultConstructor(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public class Empty {
                public getValue(): Int = 42
            }
            main() {
                var e = new Empty()
                println(e.getValue())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }



    @Test
    void irNodesHasNoAsmDependency() throws Exception {

        Path irNodes = Path.of("src/main/java/dev/kof/compiler/IRNodes.java");
        String content = Files.readString(irNodes);
        assertFalse(content.contains("org.objectweb.asm"), "IRNodes must not depend on ASM");
    }

    @Test
    void compilerDriverHasNoAsmDependency() throws Exception {
        Path compilerDriver = Path.of("src/main/java/dev/kof/compiler/CompilerDriver.java");
        String content = Files.readString(compilerDriver);
        assertFalse(content.contains("org.objectweb.asm"), "CompilerDriver must not depend on ASM");
    }

    @Test
    void typeSystemHasNoAsmDependency() throws Exception {
        Path type = Path.of("src/main/java/dev/kof/compiler/Type.java");
        String content = Files.readString(type);
        assertFalse(content.contains("org.objectweb.asm"), "Type must not depend on ASM");
    }

    @Test
    void semanticAnalyzerHasNoAsmDependency() throws Exception {
        Path sa = Path.of("src/main/java/dev/kof/compiler/SemanticAnalyzer.java");
        String content = Files.readString(sa);
        assertFalse(content.contains("org.objectweb.asm"), "SemanticAnalyzer must not depend on ASM");
    }

    @Test
    void symbolTableHasNoAsmDependency() throws Exception {
        Path st = Path.of("src/main/java/dev/kof/compiler/SymbolTable.java");
        String content = Files.readString(st);
        assertFalse(content.contains("org.objectweb.asm"), "SymbolTable must not depend on ASM");
    }

    @Test
    void nativeBackendHasNoJvmTypeMapperDependency() throws Exception {
        Path nb = Path.of("src/main/java/dev/kof/compiler/nat/NativeBackend.java");
        String content = Files.readString(nb);
        assertFalse(content.contains("JvmTypeMapper"), "NativeBackend must not use JvmTypeMapper");
    }



    @Test
    void irFieldUsesTypeNotDescriptor() {
        IRField field = new IRField("x", Type.PrimitiveType.INT, 0, null);
        assertEquals(Type.PrimitiveType.INT, field.type());
        assertEquals("x", field.name());
    }

    @Test
    void irMethodUsesTypeNotDescriptor() {
        IRMethod method = new IRMethod("add", Type.PrimitiveType.INT,
                List.of(Type.PrimitiveType.INT, Type.PrimitiveType.INT), 0, List.of(),
                List.of(), List.of());
        assertEquals(Type.PrimitiveType.INT, method.returnType());
        assertEquals(2, method.parameterTypes().size());
    }

    @Test
    void kofLoadLiteralCreation() {
        KofLoadLiteral intLit = KofLoadLiteral.ofInt(42);
        assertEquals(Type.PrimitiveType.INT, intLit.type());
        assertEquals(42, intLit.value());

        KofLoadLiteral strLit = KofLoadLiteral.ofString("hello");
        assertEquals("hello", strLit.value());

        KofLoadLiteral nullLit = KofLoadLiteral.ofNull();
        assertNull(nullLit.value());
    }

    @Test
    void kofCallSemanticRepresentation() {
        Type ownerType = new Type.ClassType("com.example", "Calculator", List.of());
        KofCall call = new KofCall(ownerType, "add",
                List.of(Type.PrimitiveType.INT, Type.PrimitiveType.INT),
                Type.PrimitiveType.INT, KofCallKind.INSTANCE);
        assertEquals("add", call.methodName());
        assertEquals(KofCallKind.INSTANCE, call.kind());
    }

    @Test
    void labelIdCreation() {
        LabelId.reset();
        LabelId a = LabelId.create();
        LabelId b = LabelId.create();
        assertNotEquals(a.id(), b.id());
    }

    @Test
    void accessFlagsAreSemantic() {
        assertTrue((AccessFlags.PUBLIC & 0x0001) != 0);
        assertTrue((AccessFlags.STATIC & 0x0008) != 0);
        assertTrue((AccessFlags.FINAL & 0x0010) != 0);
    }



    @Test
    void compilesRecordInstantiationWithAccessor(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
                println(p.y())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesClassWithConstructor(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public class User {
                String name
                public constructor(String name) { this.name = name }
                public getName(): String { return name }
            }
            main() {
                var user = new User("Mel")
                println(user.getName())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesNestedControlFlow(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 10
                if (x > 5) {
                    var y = 20
                    if (y > 15) {
                        println("nested")
                    }
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }

    @Test
    void compilesClassWithFieldAssignment(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public class Counter {
                Int value
                public constructor(Int v) { this.value = v }
                public getValue(): Int { return value }
                public increment() { this.value = this.value + 1 }
            }
            main() {
                var c = new Counter(10)
                c.increment()
                println(c.getValue())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Compilation should succeed");
    }



    @Test
    void phaseF_recordNativeConstructorEmitted(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Record with constructor should compile to native");
    }

    @Test
    void phaseF_multipleRecordTypesNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            record Size(Int width, Int height)
            main() {
                var p = Point(1, 2)
                var s = Size(100, 200)
                println(p.x())
                println(s.width())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Multiple record types should compile to native");
    }

    @Test
    void phaseF_classNativeCompilation(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public class User {
                String name
                public constructor(String name) {
                    this.name = name
                }
                public getName(): String {
                    return name
                }
            }
            main() {
                var u = new User("Mel")
                println(u.getName())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Class should compile to native");
    }

    @Test
    void phaseF_nativeRuntimeFunctionsExist(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("kof_alloc"), "Assembly should contain kof_alloc");
            assertTrue(asm.contains("kof_panic"), "Assembly should contain kof_panic");
            assertTrue(asm.contains("kof_null_error"), "Assembly should contain kof_null_error");
            assertTrue(asm.contains("kof_bounds_error"), "Assembly should contain kof_bounds_error");
        }
    }

    @Test
    void phaseF_heapAllocationInAssembly(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_alloc"), "Assembly should use kof_alloc for object creation");
        }
    }

    @Test
    void phaseF_constructorEmittedInNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Point_init"), "Assembly should contain Point constructor");
        }
    }

    @Test
    void phaseF_fieldLayoutCorrectOffsets(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
                println(p.y())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("16(%rax)"), "Field x should be at offset 16");
            assertTrue(asm.contains("24(%rax)"), "Field y should be at offset 24");
        }
    }

    @Test
    void phaseF_kofDupFunctional(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("movq (%rsp), %rax"), "KofDup should duplicate stack value");
            assertTrue(asm.contains("pushq %rax"), "KofDup should push duplicated value");
        }
    }

    @Test
    void phaseF_classLayoutTotalSize(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            main() {
                var p = Point(10, 20)
                println(p.x())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("movq $32, %rdi"), "Object size should be 32 bytes (16 header + 2×8 fields)");
        }
    }



    @Test
    void phaseF1_stringLiteralJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello, Kof!")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String literal should compile to JVM");
    }

    @Test
    void phaseF1_stringLiteralNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello, Kof!")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "String literal should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_string_from_literal"), "Native should create KofString from literal");
            assertTrue(asm.contains("call kof_println_string"), "Native should use kof_println_string");
        }
    }

    @Test
    void phaseF1_stringVariableJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = "Hello"
                println(a)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String variable should compile to JVM");
    }

    @Test
    void phaseF1_stringVariableNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = "Hello"
                println(a)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "String variable should compile to native");
    }

    @Test
    void phaseF1_utf8StringNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Olá, mundo!")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "UTF-8 string should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_string_from_literal"), "Should create KofString");
        }
    }

    @Test
    void phaseF1_stringTypeIsBuiltinString() {
        Type stringType = Type.of("String");
        assertTrue(BuiltinTypes.isString(stringType), "Type.of('String') should be recognized as BuiltinTypes.STRING");
        stringType = Type.of("string");
        assertTrue(BuiltinTypes.isString(stringType), "Type.of('string') should be recognized as BuiltinTypes.STRING");
    }

    @Test
    void phaseF1_stringTypeInIr() {
        Type stringType = BuiltinTypes.STRING;
        assertFalse(Type.isPrimitive(stringType), "String should not be primitive");
        assertFalse(Type.isVoid(stringType), "String should not be void");
        assertFalse(Type.isUnknown(stringType), "String should not be unknown");
        assertTrue(stringType instanceof Type.ClassType, "String should be ClassType");
    }

    @Test
    void phaseF1_multipleStringLiteralsNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello")
                println("World")
                println("!")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Multiple string literals should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("kof_string_from_literal"), "Should create KofStrings");
            assertTrue(asm.contains("kof_println_string"), "Should use kof_println_string");
        }
    }

    @Test
    void phaseF1_stringWithIntPrintlnNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println(42)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "println(int) should still work");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("kof_int_to_string") || asm.contains("kof_print_int"),
                    "Should convert int to text before printing");
            assertTrue(asm.contains("kof_println_string") || asm.contains("kof_print_int"),
                    "Should emit a string println path for int");
        }
    }

    @Test
    void phaseF1_kofStringLayoutConstants() {
        assertEquals(1, NativeRuntime.KOF_STRING_TYPE_ID, "KofString type_id should be 1");
        assertEquals(24, NativeRuntime.KOF_STRING_HEADER_SIZE, "KofString header should be 24 bytes");
    }



    @Test
    void phaseF2_arrayCreationJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array creation should compile to JVM");
    }

    @Test
    void phaseF2_arrayCreationNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array creation should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_array_alloc"), "Native should call kof_array_alloc");
            assertTrue(asm.contains("call kof_array_length"), "Native should call kof_array_length");
        }
    }

    @Test
    void phaseF2_arrayAccessJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                a[0] = 42
                println(a[0])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array access should compile to JVM");
    }

    @Test
    void phaseF2_arrayAccessNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                a[0] = 42
                println(a[0])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array access should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_array_get"), "Native should call kof_array_get");
            assertTrue(asm.contains("call kof_array_set"), "Native should call kof_array_set");
        }
    }

    @Test
    void phaseF2_arrayLengthJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[10]
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array length should compile to JVM");
    }

    @Test
    void phaseF2_arrayLengthNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[10]
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array length should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_array_length"), "Native should call kof_array_length");
        }
    }

    @Test
    void phaseF2_arrayReadWriteJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[3]
                a[0] = 10
                a[1] = 20
                a[2] = 30
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array read/write should compile to JVM");
    }

    @Test
    void phaseF2_arrayReadWriteNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[3]
                a[0] = 10
                a[1] = 20
                a[2] = 30
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array read/write should compile to native");
    }

    @Test
    void phaseF2_arrayWithLoopJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                for (var i = 0; i < 5; i++) {
                    a[i] = i * 10
                }
                for (var i = 0; i < 5; i++) {
                    println(a[i])
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array with loop should compile to JVM");
    }

    @Test
    void phaseF2_arrayWithLoopNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                for (var i = 0; i < 5; i++) {
                    a[i] = i * 10
                }
                for (var i = 0; i < 5; i++) {
                    println(a[i])
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array with loop should compile to native");
    }

    @Test
    void phaseF2_arrayAsArgumentJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            sum(Int[] arr): Int {
                var total = 0
                for (var i = 0; i < arr.length; i++) {
                    total = total + arr[i]
                }
                return total
            }
            main() {
                var a = new Int[3]
                a[0] = 1
                a[1] = 2
                a[2] = 3
                println(sum(a))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array as argument should compile to JVM");
    }

    @Test
    void phaseF2_arrayAsArgumentNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            sum(Int[] arr): Int {
                var total = 0
                for (var i = 0; i < arr.length; i++) {
                    total = total + arr[i]
                }
                return total
            }
            main() {
                var a = new Int[3]
                a[0] = 1
                a[1] = 2
                a[2] = 3
                println(sum(a))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array as argument should compile to native");
    }

    @Test
    void phaseF2_arrayAsReturnJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            createArray(): Int[] {
                var a = new Int[3]
                a[0] = 10
                a[1] = 20
                a[2] = 30
                return a
            }
            main() {
                var a = createArray()
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array as return should compile to JVM");
    }

    @Test
    void phaseF2_arrayAsReturnNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            createArray(): Int[] {
                var a = new Int[3]
                a[0] = 10
                a[1] = 20
                a[2] = 30
                return a
            }
            main() {
                var a = createArray()
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Array as return should compile to native");
    }

    @Test
    void phaseF2_arrayLongJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Long[3]
                a[0] = 100l
                a[1] = 200l
                a[2] = 300l
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Long array should compile to JVM");
    }

    @Test
    void phaseF2_arrayLongNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Long[3]
                a[0] = 100l
                a[1] = 200l
                a[2] = 300l
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Long array should compile to native");
    }

    @Test
    void phaseF2_arrayStringJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new String[3]
                a[0] = "Hello"
                a[1] = "World"
                a[2] = "Kof"
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String array should compile to JVM");
    }

    @Test
    void phaseF2_arrayStringNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new String[3]
                a[0] = "Hello"
                a[1] = "World"
                a[2] = "Kof"
                println(a[0])
                println(a[1])
                println(a[2])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "String array should compile to native");
    }

    @Test
    void phaseF2_emptyArrayJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[0]
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Empty array should compile to JVM");
    }

    @Test
    void phaseF2_emptyArrayNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[0]
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Empty array should compile to native");
    }

    @Test
    void phaseF2_arrayFirstAndLastIndexJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                a[0] = 100
                a[4] = 500
                println(a[0])
                println(a[4])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "First/last index should compile to JVM");
    }

    @Test
    void phaseF2_arrayFirstAndLastIndexNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                a[0] = 100
                a[4] = 500
                println(a[0])
                println(a[4])
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "First/last index should compile to native");
    }

    @Test
    void phaseF2_arrayRuntimeConstants() {
        assertEquals(2, NativeRuntime.KOF_ARRAY_TYPE_ID, "KofArray type_id should be 2");
        assertEquals(24, NativeRuntime.KOF_ARRAY_HEADER_SIZE, "KofArray header should be 24 bytes");
    }

    @Test
    void phaseF2_arrayTypeSystem() {
        Type intArray = Type.of("Int[]");
        assertTrue(Type.isArray(intArray), "Int[] should be array type");
        assertEquals(Type.PrimitiveType.INT, Type.arrayElementType(intArray), "Int[] element type should be Int");

        Type stringArray = Type.of("String[]");
        assertTrue(Type.isArray(stringArray), "String[] should be array type");
        assertTrue(Type.isString(Type.arrayElementType(stringArray)), "String[] element type should be String");

        Type nestedArray = Type.of("Int[][]");
        assertTrue(Type.isArray(nestedArray), "Int[][] should be array type");
        assertTrue(Type.isArray(Type.arrayElementType(nestedArray)), "Int[][] element type should be array");
    }

    @Test
    void phaseF2_arrayAssemblyContainsRuntimeFunctions(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                a[0] = 42
                println(a[0])
                println(a.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("kof_array_alloc"), "Should contain kof_array_alloc");
            assertTrue(asm.contains("kof_array_length"), "Should contain kof_array_length");
            assertTrue(asm.contains("kof_array_get"), "Should contain kof_array_get");
            assertTrue(asm.contains("kof_array_set"), "Should contain kof_array_set");
        }
    }



    @Test
    void phaseF3_simpleSubclassJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog()
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Simple subclass should compile to JVM");
    }

    @Test
    void phaseF3_simpleSubclassNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog()
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Simple subclass should compile to native");
    }

    @Test
    void phaseF3_superclassFieldJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
            }
            main() {
                var a = new Animal("Rex")
                println(a.name)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Superclass field should compile to JVM");
    }

    @Test
    void phaseF3_superclassFieldNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
            }
            main() {
                var a = new Animal("Rex")
                println(a.name)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Superclass field should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Animal_init"), "Should contain Animal constructor");
        }
    }

    @Test
    void phaseF3_inheritedFieldAccessJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
            }
            class Dog extends Animal {
                public constructor(String name) {
                    super(name)
                }
            }
            main() {
                var dog = new Dog("Rex")
                println(dog.name)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Inherited field access should compile to JVM");
    }

    @Test
    void phaseF3_inheritedFieldAccessNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
            }
            class Dog extends Animal {
                public constructor(String name) {
                    super(name)
                }
            }
            main() {
                var dog = new Dog("Rex")
                println(dog.name)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Inherited field access should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Dog_init"), "Should contain Dog constructor");
            assertTrue(asm.contains("Animal_init"), "Should contain Animal constructor");
        }
    }

    @Test
    void phaseF3_inheritedMethodJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog()
                println(dog.speak())
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Inherited method should compile to JVM");
    }

    @Test
    void phaseF3_inheritedMethodNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog()
                println(dog.speak())
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Inherited method should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Animal_speak"), "Should contain Animal.speak method");
            assertTrue(asm.contains("Dog_bark"), "Should contain Dog.bark method");
        }
    }

    @Test
    void phaseF3_constructorChainingJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
                public speak(): String {
                    return name
                }
            }
            class Dog extends Animal {
                public constructor(String name) {
                    super(name)
                }
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog("Rex")
                println(dog.speak())
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Constructor chaining should compile to JVM");
    }

    @Test
    void phaseF3_constructorChainingNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
                public speak(): String {
                    return name
                }
            }
            class Dog extends Animal {
                public constructor(String name) {
                    super(name)
                }
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog("Rex")
                println(dog.speak())
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Constructor chaining should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Dog_init"), "Should contain Dog constructor");
            assertTrue(asm.contains("Animal_init"), "Should contain Animal constructor");
        }
    }

    @Test
    void phaseF3_subclassOwnFieldJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
            }
            class Dog extends Animal {
                Int age
                public constructor(String name, Int age) {
                    super(name)
                    this.age = age
                }
            }
            main() {
                var dog = new Dog("Rex", 5)
                println(dog.name)
                println(dog.age)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Subclass with own field should compile to JVM");
    }

    @Test
    void phaseF3_subclassOwnFieldNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                String name
                public constructor(String name) {
                    this.name = name
                }
            }
            class Dog extends Animal {
                Int age
                public constructor(String name, Int age) {
                    super(name)
                    this.age = age
                }
            }
            main() {
                var dog = new Dog("Rex", 5)
                println(dog.name)
                println(dog.age)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Subclass with own field should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Dog_init"), "Should contain Dog constructor");
            assertTrue(asm.contains("Animal_init"), "Should contain Animal constructor");
        }
    }

    @Test
    void phaseF3_fieldLayoutInheritance(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                Int age
                public constructor(Int a) {
                    this.age = a
                }
            }
            class Dog extends Animal {
                Int weight
                public constructor(Int a, Int w) {
                    super(a)
                    this.weight = w
                }
            }
            main() {
                var dog = new Dog(5, 20)
                println(dog.age)
                println(dog.weight)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Field layout with inheritance should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("16(%rax)") || asm.contains("16(%rcx)"), "Animal.age should be at offset 16");
            assertTrue(asm.contains("24(%rax)") || asm.contains("24(%rcx)"), "Dog.weight should be at offset 24");
        }
    }

    @Test
    void phaseF3_superCallWithArgsJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Base {
                Int value
                public constructor(Int v) {
                    this.value = v
                }
            }
            class Derived extends Base {
                public constructor(Int v) {
                    super(v)
                }
            }
            main() {
                var d = new Derived(42)
                println(d.value)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Super call with args should compile to JVM");
    }

    @Test
    void phaseF3_superCallWithArgsNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Base {
                Int value
                public constructor(Int v) {
                    this.value = v
                }
            }
            class Derived extends Base {
                public constructor(Int v) {
                    super(v)
                }
            }
            main() {
                var d = new Derived(42)
                println(d.value)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Super call with args should compile to native");
    }

    @Test
    void phaseF3_threeLevelInheritanceJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class A {
                Int x
                public constructor(Int x) {
                    this.x = x
                }
            }
            class B extends A {
                Int y
                public constructor(Int x, Int y) {
                    super(x)
                    this.y = y
                }
            }
            class C extends B {
                Int z
                public constructor(Int x, Int y, Int z) {
                    super(x, y)
                    this.z = z
                }
            }
            main() {
                var c = new C(1, 2, 3)
                println(c.x)
                println(c.y)
                println(c.z)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Three-level inheritance should compile to JVM");
    }

    @Test
    void phaseF3_threeLevelInheritanceNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class A {
                Int x
                public constructor(Int x) {
                    this.x = x
                }
            }
            class B extends A {
                Int y
                public constructor(Int x, Int y) {
                    super(x)
                    this.y = y
                }
            }
            class C extends B {
                Int z
                public constructor(Int x, Int y, Int z) {
                    super(x, y)
                    this.z = z
                }
            }
            main() {
                var c = new C(1, 2, 3)
                println(c.x)
                println(c.y)
                println(c.z)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Three-level inheritance should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("A_init"), "Should contain A constructor");
            assertTrue(asm.contains("B_init"), "Should contain B constructor");
            assertTrue(asm.contains("C_init"), "Should contain C constructor");
        }
    }

    @Test
    void phaseF3_defaultConstructorInheritanceJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog()
                println(dog.speak())
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Default constructor with inheritance should compile to JVM");
    }

    @Test
    void phaseF3_defaultConstructorInheritanceNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var dog = new Dog()
                println(dog.speak())
                println(dog.bark())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Default constructor with inheritance should compile to native");
    }

    @Test
    void phaseF3_objectSizeInheritance() throws IOException {
        java.nio.file.Path tmpDir = java.nio.file.Files.createTempDirectory("kof_test");
        try {
            Path source = tmpDir.resolve("Main.kf");
            Files.writeString(source, """
                class Animal {
                    Int age
                    public constructor(Int a) {
                        this.age = a
                    }
                }
                class Dog extends Animal {
                    Int weight
                    public constructor(Int a, Int w) {
                        super(a)
                        this.weight = w
                    }
                }
                main() {
                    var dog = new Dog(5, 20)
                    println(dog.age)
                }
                """);
            CompilationResult result = driver.compile(source, tmpDir.resolve("out"), Target.NATIVE);
            assertTrue(result.success(), "Compilation should succeed");
            Path asmFile = tmpDir.resolve("out/Default/Main.s");
            if (Files.exists(asmFile)) {
                String asm = Files.readString(asmFile);
                assertTrue(asm.contains("movq $24, %rdi") || asm.contains("movq $32, %rdi"),
                        "Dog object size should include inherited fields (24 or 32 bytes)");
            }
        } finally {
            java.nio.file.Files.walk(tmpDir).sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { java.nio.file.Files.deleteIfExists(p); } catch (Exception e) {}
            });
        }
    }



    @Test
    void phaseF4_simpleOverrideJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                Animal a = new Dog()
                println(a.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Simple override should compile to JVM");
    }

    @Test
    void phaseF4_simpleOverrideNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                Animal a = new Dog()
                println(a.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Simple override should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Animal_vtable"), "Should contain Animal vtable");
            assertTrue(asm.contains("Dog_vtable"), "Should contain Dog vtable");
        }
    }

    @Test
    void phaseF4_polymorphismJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Shape {
                public area(): Int {
                    return 0
                }
            }
            class Circle extends Shape {
                Int radius
                public constructor(Int r) {
                    this.radius = r
                }
                public area(): Int {
                    return radius * radius
                }
            }
            class Square extends Shape {
                Int side
                public constructor(Int s) {
                    this.side = s
                }
                public area(): Int {
                    return side * side
                }
            }
            main() {
                Shape c = new Circle(5)
                Shape s = new Square(4)
                println(c.area())
                println(s.area())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Polymorphism should compile to JVM");
    }

    @Test
    void phaseF4_polymorphismNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Shape {
                public area(): Int {
                    return 0
                }
            }
            class Circle extends Shape {
                Int radius
                public constructor(Int r) {
                    this.radius = r
                }
                public area(): Int {
                    return radius * radius
                }
            }
            class Square extends Shape {
                Int side
                public constructor(Int s) {
                    this.side = s
                }
                public area(): Int {
                    return side * side
                }
            }
            main() {
                Shape c = new Circle(5)
                Shape s = new Square(4)
                println(c.area())
                println(s.area())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Polymorphism should compile to native");
    }

    @Test
    void phaseF4_threeLevelOverrideJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class A {
                public greet(): String {
                    return "A"
                }
            }
            class B extends A {
                public greet(): String {
                    return "B"
                }
            }
            class C extends B {
                public greet(): String {
                    return "C"
                }
            }
            main() {
                A a = new C()
                println(a.greet())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Three-level override should compile to JVM");
    }

    @Test
    void phaseF4_threeLevelOverrideNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class A {
                public greet(): String {
                    return "A"
                }
            }
            class B extends A {
                public greet(): String {
                    return "B"
                }
            }
            class C extends B {
                public greet(): String {
                    return "C"
                }
            }
            main() {
                A a = new C()
                println(a.greet())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Three-level override should compile to native");
    }

    @Test
    void phaseF4_superMethodJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
                public describe(): String {
                    return "I am a dog"
                }
            }
            main() {
                var d = new Dog()
                println(d.speak())
                println(d.describe())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Super method should compile to JVM");
    }

    @Test
    void phaseF4_superMethodNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
                public describe(): String {
                    return "I am a dog"
                }
            }
            main() {
                var d = new Dog()
                println(d.speak())
                println(d.describe())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Super method should compile to native");
    }

    @Test
    void phaseF4_methodNotOverriddenJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
                public walk(): String {
                    return "walking"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var d = new Dog()
                println(d.speak())
                println(d.walk())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Method not overridden should compile to JVM");
    }

    @Test
    void phaseF4_methodNotOverriddenNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
                public walk(): String {
                    return "walking"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var d = new Dog()
                println(d.speak())
                println(d.walk())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Method not overridden should compile to native");
    }

    @Test
    void phaseF4_vtableContainsMethods(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
                public bark(): String {
                    return "woof"
                }
            }
            main() {
                var d = new Dog()
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Compilation should succeed");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Dog_vtable"), "Should contain Dog vtable");
            assertTrue(asm.contains("Animal_vtable"), "Should contain Animal vtable");
            assertTrue(asm.contains("Dog_speak"), "Should contain Dog.speak method");
            assertTrue(asm.contains("Dog_bark"), "Should contain Dog.bark method");
        }
    }



    @Test
    void phaseF5_simpleInterfaceJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Dog implements Speaker {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Simple interface should compile to JVM");
    }

    @Test
    void phaseF5_simpleInterfaceNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Dog implements Speaker {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Simple interface should compile to native");
    }

    @Test
    void phaseF5_interfacePolymorphismJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Dog implements Speaker {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Speaker s = new Dog()
                println(s.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Interface polymorphism should compile to JVM");
    }

    @Test
    void phaseF5_interfacePolymorphismNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Dog implements Speaker {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Speaker s = new Dog()
                println(s.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Interface polymorphism should compile to native");
    }

    @Test
    void phaseF5_multipleInterfacesJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            interface Walker {
                walk(): String
            }
            class Dog implements Speaker, Walker {
                public speak(): String {
                    return "woof"
                }
                public walk(): String {
                    return "walking"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
                println(d.walk())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Multiple interfaces should compile to JVM");
    }

    @Test
    void phaseF5_multipleInterfacesNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            interface Walker {
                walk(): String
            }
            class Dog implements Speaker, Walker {
                public speak(): String {
                    return "woof"
                }
                public walk(): String {
                    return "walking"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
                println(d.walk())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Multiple interfaces should compile to native");
    }

    @Test
    void phaseF5_inheritedInterfaceJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal implements Speaker {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Inherited interface should compile to JVM");
    }

    @Test
    void phaseF5_inheritedInterfaceNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal implements Speaker {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Inherited interface should compile to native");
    }

    @Test
    void phaseF5_interfaceThroughSuperclassJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal implements Speaker {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
            }
            main() {
                Speaker s = new Dog()
                println(s.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Interface through superclass should compile to JVM");
    }

    @Test
    void phaseF5_interfaceThroughSuperclassNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal implements Speaker {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
            }
            main() {
                Speaker s = new Dog()
                println(s.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Interface through superclass should compile to native");
    }

    @Test
    void phaseF5_interfaceWithMethodOverrideJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal implements Speaker {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Speaker s1 = new Animal()
                Speaker s2 = new Dog()
                println(s1.speak())
                println(s2.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Interface with override should compile to JVM");
    }

    @Test
    void phaseF5_interfaceWithMethodOverrideNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal implements Speaker {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                Speaker s1 = new Animal()
                Speaker s2 = new Dog()
                println(s1.speak())
                println(s2.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Interface with override should compile to native");
    }

    @Test
    void phaseF5_interfaceMethodInVtable(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Dog implements Speaker {
                public speak(): String {
                    return "woof"
                }
                public bark(): String {
                    return "bark"
                }
            }
            main() {
                Dog d = new Dog()
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Interface method in vtable should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("Dog_speak"), "Should contain Dog.speak in vtable");
            assertTrue(asm.contains("Dog_bark"), "Should contain Dog.bark in vtable");
        }
    }



    @Test
    void phaseF6_throwJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                throw "error"
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Throw should compile to JVM");
    }

    @Test
    void phaseF6_throwNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                throw "error"
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Throw should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_panic"), "Should call kof_panic for throw");
        }
    }

    @Test
    void phaseF6_tryCatchJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } catch (String e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Try/catch should compile to JVM");
    }

    @Test
    void phaseF6_tryCatchNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } catch (String e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Try/catch should compile to native");
    }

    @Test
    void phaseF6_tryFinallyJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } finally {
                    println("finally")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Try/finally should compile to JVM");
    }

    @Test
    void phaseF6_tryFinallyNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } finally {
                    println("finally")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Try/finally should compile to native");
    }

    @Test
    void phaseF6_tryCatchFinallyJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } catch (String e) {
                    println(e)
                } finally {
                    println("finally")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Try/catch/finally should compile to JVM");
    }

    @Test
    void phaseF6_tryCatchFinallyNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } catch (String e) {
                    println(e)
                } finally {
                    println("finally")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Try/catch/finally should compile to native");
    }

    @Test
    void phaseF6_nestedTryJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    try {
                        throw "inner"
                    } catch (String e) {
                        println(e)
                    }
                } catch (String e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Nested try should compile to JVM");
    }

    @Test
    void phaseF6_nestedTryNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    try {
                        throw "inner"
                    } catch (String e) {
                        println(e)
                    }
                } catch (String e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Nested try should compile to native");
    }

    @Test
    void phaseF6_multipleCatchJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } catch (String e) {
                    println(e)
                } catch (Exception e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Multiple catch should compile to JVM");
    }

    @Test
    void phaseF6_multipleCatchNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    throw "error"
                } catch (String e) {
                    println(e)
                } catch (Exception e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Multiple catch should compile to native");
    }

    @Test
    void phaseF6_throwExpressionJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            boom(): String {
                throw "boom"
            }
            main() {
                try {
                    boom()
                } catch (String e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Throw in function should compile to JVM");
    }

    @Test
    void phaseF6_throwExpressionNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            boom(): String {
                throw "boom"
            }
            main() {
                try {
                    boom()
                } catch (String e) {
                    println(e)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Throw in function should compile to native");
    }



    @Test
    void stringConcatJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = "Hello"
                var b = " World"
                println(a + b)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String concat should compile to JVM");
    }

    @Test
    void stringConcatNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = "Hello"
                var b = " World"
                println(a + b)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "String concat should compile to native");
        Path asmFile = tempDir.resolve("out/Default/Main.s");
        if (Files.exists(asmFile)) {
            String asm = Files.readString(asmFile);
            assertTrue(asm.contains("call kof_string_concat"), "Should call kof_string_concat");
        }
    }

    @Test
    void stringConcatLiteralJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello" + " World")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String concat literal should compile to JVM");
    }

    @Test
    void stringConcatLiteralNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("Hello" + " World")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "String concat literal should compile to native");
    }



    @Test
    void typeCheck_stringConcatResultType(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = "Hello"
                var b = " World"
                var c = a + b
                println(c)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String concat result should be String");
    }

    @Test
    void typeCheck_intArithmetic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = 10
                var b = 20
                var c = a + b
                println(c)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Int arithmetic should work");
    }

    @Test
    void typeCheck_comparisonReturnsBool(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = 10
                var b = 20
                var c = a < b
                if (c) {
                    println("less")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Comparison should return Bool");
    }

    @Test
    void parse_genericCallAmbiguity(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            pick<T>(T x, T y): T {
                return x
            }
            main() {
                var a = 10
                var b = 20
                var lt = a < b
                var le = a <= b
                var arr = new Int[3]
                var len = arr.length
                var v = arr[0]
                var n = pick<Int>(1, 2)
                if (lt && le) {
                    println(n + len + v)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Less-than must not be parsed as generic call");
    }

    @Test
    void parse_genericCallAmbiguityLoop(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var l = new List<Int>()
                for (var i = 0; i < l.size; i++) {
                    l.add(i)
                }
                var sum = 0
                for (var i = 0; i < l.size; i++) {
                    sum = sum + l.get(i)
                }
                println(sum)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "i < l.size must not be parsed as generic call");
    }

    @Test
    void typeCheck_logicalOperators(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = true
                var b = false
                var c = a && b
                var d = a || b
                if (c) {
                    println("both")
                }
                if (d) {
                    println("either")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Logical operators should work");
    }

    @Test
    void typeCheck_arrayLengthReturnsInt(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[10]
                var len = a.length
                println(len)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Array length should return Int");
    }

    @Test
    void typeCheck_methodReturnType(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            add(Int a, Int b): Int {
                return a + b
            }
            main() {
                var result = add(2, 3)
                println(result)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Method return type should be correct");
    }

    @Test
    void typeCheck_inheritanceReturnType(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var d = new Dog()
                var s = d.speak()
                println(s)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Inherited method return type should be correct");
    }

    @Test
    void typeCheck_interfaceReturnType(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Dog implements Speaker {
                public speak(): String {
                    return "woof"
                }
            }
            main() {
                var d = new Dog()
                var s = d.speak()
                println(s)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Interface method return type should be correct");
    }



    @Test
    void integration_fullProgramJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal {
                String name
                public constructor(String n) {
                    this.name = n
                }
                public getName(): String {
                    return name
                }
            }
            class Dog extends Animal implements Speaker {
                public constructor(String n) {
                    super(n)
                }
                public speak(): String {
                    return "woof"
                }
                public bark(): String {
                    return "bark!"
                }
            }
            main() {
                var d = new Dog("Rex")
                println(d.getName())
                println(d.speak())
                println(d.bark())
                Speaker s = new Dog("Buddy")
                println(s.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Full program should compile to JVM");
    }

    @Test
    void integration_fullProgramNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            interface Speaker {
                speak(): String
            }
            class Animal {
                String name
                public constructor(String n) {
                    this.name = n
                }
                public getName(): String {
                    return name
                }
            }
            class Dog extends Animal implements Speaker {
                public constructor(String n) {
                    super(n)
                }
                public speak(): String {
                    return "woof"
                }
                public bark(): String {
                    return "bark!"
                }
            }
            main() {
                var d = new Dog("Rex")
                println(d.getName())
                println(d.speak())
                println(d.bark())
                Speaker s = new Dog("Buddy")
                println(s.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Full program should compile to native");
    }

    @Test
    void integration_arraysAndStringsJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                for (var i = 0; i < 5; i++) {
                    a[i] = i * 10
                }
                for (var i = 0; i < 5; i++) {
                    println(a[i])
                }
                var s = "Hello" + " World"
                println(s)
                println(s.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Arrays and strings should compile to JVM");
    }

    @Test
    void integration_arraysAndStringsNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var a = new Int[5]
                for (var i = 0; i < 5; i++) {
                    a[i] = i * 10
                }
                for (var i = 0; i < 5; i++) {
                    println(a[i])
                }
                var s = "Hello" + " World"
                println(s)
                println(s.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Arrays and strings should compile to native");
    }

    @Test
    void integration_exceptionHandlingJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    var a = new Int[3]
                    a[0] = 10
                    println(a[0])
                } catch (String e) {
                    println(e)
                } finally {
                    println("done")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Exception handling should compile to JVM");
    }

    @Test
    void integration_exceptionHandlingNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                try {
                    var a = new Int[3]
                    a[0] = 10
                    println(a[0])
                } catch (String e) {
                    println(e)
                } finally {
                    println("done")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Exception handling should compile to native");
    }

    @Test
    void integration_virtualDispatchJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Shape {
                public area(): Int {
                    return 0
                }
            }
            class Circle extends Shape {
                Int radius
                public constructor(Int r) {
                    this.radius = r
                }
                public area(): Int {
                    return radius * radius
                }
            }
            class Square extends Shape {
                Int side
                public constructor(Int s) {
                    this.side = s
                }
                public area(): Int {
                    return side * side
                }
            }
            main() {
                Shape c = new Circle(5)
                Shape s = new Square(4)
                println(c.area())
                println(s.area())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Virtual dispatch should compile to JVM");
    }

    @Test
    void integration_virtualDispatchNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Shape {
                public area(): Int {
                    return 0
                }
            }
            class Circle extends Shape {
                Int radius
                public constructor(Int r) {
                    this.radius = r
                }
                public area(): Int {
                    return radius * radius
                }
            }
            class Square extends Shape {
                Int side
                public constructor(Int s) {
                    this.side = s
                }
                public area(): Int {
                    return side * side
                }
            }
            main() {
                Shape c = new Circle(5)
                Shape s = new Square(4)
                println(c.area())
                println(s.area())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Virtual dispatch should compile to native");
    }

    @Test
    void integration_fieldInitializationJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Config {
                String host = "localhost"
                Int port = 8080
                public constructor() {
                }
            }
            main() {
                var c = new Config()
                println(c.host)
                println(c.port)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Field initialization should compile to JVM");
    }

    @Test
    void integration_fieldInitializationNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Config {
                String host = "localhost"
                Int port = 8080
                public constructor() {
                }
            }
            main() {
                var c = new Config()
                println(c.host)
                println(c.port)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Field initialization should compile to native");
    }

    @Test
    void integration_nestedControlFlowJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 10
                if (x > 5) {
                    var y = 20
                    if (y > 15) {
                        for (var i = 0; i < 3; i++) {
                            println(i)
                        }
                    }
                } else {
                    println("small")
                }
                var i = 0
                while (i < 3) {
                    println(i)
                    i = i + 1
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Nested control flow should compile to JVM");
    }

    @Test
    void integration_nestedControlFlowNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 10
                if (x > 5) {
                    var y = 20
                    if (y > 15) {
                        for (var i = 0; i < 3; i++) {
                            println(i)
                        }
                    }
                } else {
                    println("small")
                }
                var i = 0
                while (i < 3) {
                    println(i)
                    i = i + 1
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Nested control flow should compile to native");
    }

    @Test
    void integration_recursionJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            factorial(Int n): Int {
                if (n <= 1) {
                    return 1
                }
                return n * factorial(n - 1)
            }
            main() {
                println(factorial(5))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Recursion should compile to JVM");
    }

    @Test
    void integration_recursionNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            factorial(Int n): Int {
                if (n <= 1) {
                    return 1
                }
                return n * factorial(n - 1)
            }
            main() {
                println(factorial(5))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Recursion should compile to native");
    }

    @Test
    void integration_multipleClassesJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            class Rect {
                Point topLeft
                Point bottomRight
                public constructor(Point tl, Point br) {
                    this.topLeft = tl
                    this.bottomRight = br
                }
                public width(): Int {
                    return bottomRight.x() - topLeft.x()
                }
                public height(): Int {
                    return bottomRight.y() - topLeft.y()
                }
            }
            main() {
                var tl = Point(0, 0)
                var br = Point(10, 5)
                var r = new Rect(tl, br)
                println(r.width())
                println(r.height())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Multiple classes should compile to JVM");
    }

    @Test
    void integration_multipleClassesNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            record Point(Int x, Int y)
            class Rect {
                Point topLeft
                Point bottomRight
                public constructor(Point tl, Point br) {
                    this.topLeft = tl
                    this.bottomRight = br
                }
                public width(): Int {
                    return bottomRight.x() - topLeft.x()
                }
                public height(): Int {
                    return bottomRight.y() - topLeft.y()
                }
            }
            main() {
                var tl = Point(0, 0)
                var br = Point(10, 5)
                var r = new Rect(tl, br)
                println(r.width())
                println(r.height())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Multiple classes should compile to native");
    }



    @Test
    void doWhileSimpleJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 0
                do {
                    println(i)
                    i = i + 1
                } while (i < 3)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Simple do-while should compile to JVM");
    }

    @Test
    void doWhileSimpleNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 0
                do {
                    println(i)
                    i = i + 1
                } while (i < 3)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Simple do-while should compile to native");
    }

    @Test
    void doWhileNestedJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 0
                do {
                    var j = 0
                    do {
                        println(j)
                        j = j + 1
                    } while (j < 2)
                    i = i + 1
                } while (i < 2)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Nested do-while should compile to JVM");
    }

    @Test
    void doWhileNestedNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 0
                do {
                    var j = 0
                    do {
                        println(j)
                        j = j + 1
                    } while (j < 2)
                    i = i + 1
                } while (i < 2)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Nested do-while should compile to native");
    }

    @Test
    void doWhileRunsAtLeastOnceJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 10
                do {
                    println(i)
                    i = i + 1
                } while (i < 5)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "do-while runs at least once should compile to JVM");
    }

    @Test
    void doWhileRunsAtLeastOnceNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var i = 10
                do {
                    println(i)
                    i = i + 1
                } while (i < 5)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "do-while runs at least once should compile to native");
    }



    @Test
    void instanceofBasicJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                if (a instanceof Dog) {
                    println("is Dog")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "instanceof should compile to JVM");
    }

    @Test
    void instanceofBasicNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                if (a instanceof Dog) {
                    println("is Dog")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "instanceof should compile to native");
    }

    @Test
    void instanceofInheritanceJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                if (a instanceof Animal) {
                    println("is Animal")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "instanceof with inheritance should compile to JVM");
    }

    @Test
    void instanceofInheritanceNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                if (a instanceof Animal) {
                    println("is Animal")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "instanceof with inheritance should compile to native");
    }

    @Test
    void castBasicJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                var d = a as Dog
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "cast should compile to JVM");
    }

    @Test
    void castBasicNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                var d = a as Dog
                println(d.speak())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "cast should compile to native");
    }

    @Test
    void instanceofWithIfElseJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                if (a instanceof Dog) {
                    println("Dog")
                } else {
                    println("Animal")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "instanceof with if/else should compile to JVM");
    }

    @Test
    void instanceofWithIfElseNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            class Animal {
                public speak(): String {
                    return "animal"
                }
            }
            class Dog extends Animal {
                public speak(): String {
                    return "dog"
                }
            }
            main() {
                var a = new Dog()
                if (a instanceof Dog) {
                    println("Dog")
                } else {
                    println("Animal")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "instanceof with if/else should compile to native");
    }



    @Test
    void switchBasicJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 1
                switch (x) {
                    case 1:
                        println("one")
                    case 2:
                        println("two")
                    default:
                        println("other")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Basic switch should compile to JVM");
    }

    @Test
    void switchBasicNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 1
                switch (x) {
                    case 1:
                        println("one")
                    case 2:
                        println("two")
                    default:
                        println("other")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Basic switch should compile to native");
    }

    @Test
    void switchStringJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var s = "hello"
                switch (s) {
                    case "hello":
                        println("greeting")
                    case "goodbye":
                        println("farewell")
                    default:
                        println("unknown")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "String switch should compile to JVM");
    }

    @Test
    void switchStringNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var s = "hello"
                switch (s) {
                    case "hello":
                        println("greeting")
                    case "goodbye":
                        println("farewell")
                    default:
                        println("unknown")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "String switch should compile to native");
    }

    @Test
    void switchNestedJvm(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 1
                switch (x) {
                    case 1:
                        var y = 10
                        switch (y) {
                            case 10:
                                println("ten")
                            default:
                                println("other")
                        }
                    default:
                        println("other")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "Nested switch should compile to JVM");
    }

    @Test
    void switchNestedNative(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                var x = 1
                switch (x) {
                    case 1:
                        var y = 10
                        switch (y) {
                            case 10:
                                println("ten")
                            default:
                                println("other")
                        }
                    default:
                        println("other")
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.NATIVE);
        assertTrue(result.success(), "Nested switch should compile to native");
    }

    /**
     * Regressão crítica de correção semântica: NENHUM identificador não
     * declarado pode ser aceito porque o compilador "inferiu um tipo" para ele.
     * Não há fallback silencioso para Unknown/Object/Any — todo identificador
     * não resolvido deve emitir SEM011 em QUALQUER posição.
     */
    private void assertUndeclaredRejected(String source, Path tempDir, String name) throws IOException {
        Path src = tempDir.resolve(name + ".kf");
        Files.writeString(src, source);
        CompilationResult result = driver.compile(src, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Undeclared identifier must fail to compile: " + name);
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM011"),
                "Must report SEM011 (no silent fallback), got: " + diags);
    }

    @Test
    void undeclaredIdentifiersNeverInferredIntoVariables(@TempDir Path tempDir) throws IOException {
        // declaração + uso: válido
        Path ok = tempDir.resolve("ok.kf");
        Files.writeString(ok, """
            main() {
                val x = 10
                println(x)
            }
            """);
        assertTrue(driver.compile(ok, tempDir.resolve("okout"), Target.JVM).success(),
                "Declared variable must work");

        // uso sem declaração: SEM011 em cada posição
        assertUndeclaredRejected("""
            main() { println(ghost) }
            """, tempDir, "u1");
        assertUndeclaredRejected("""
            main() { foo(ghost) }
            """, tempDir, "u2");
        assertUndeclaredRejected("""
            main() { var r = ghost + 1; println(r) }
            """, tempDir, "u3");
        assertUndeclaredRejected("""
            main() { ghost = 5 }
            """, tempDir, "u4");
        assertUndeclaredRejected("""
            main() { var s = "v:" + ghost; println(s) }
            """, tempDir, "u5");
        assertUndeclaredRejected("""
            Int f() { return ghost }
            main() { println(f()) }
            """, tempDir, "u6");
        assertUndeclaredRejected("""
            main() { val a = ghost; println(a) }
            """, tempDir, "u7");
        assertUndeclaredRejected("""
            class C { Int campo = ghost }
            main() { var c = C(); println("ok") }
            """, tempDir, "u8");
        assertUndeclaredRejected("""
            main() { for (var item in ghost) { println(item) } }
            """, tempDir, "u9");
        // dentro de lambda (body analisado)
        assertUndeclaredRejected("""
            main() { val f = (x: Int) -> x + ghost; println(f(1)) }
            """, tempDir, "u10");
        assertUndeclaredRejected("""
            main() { var r = listOf(1, 2).map((x: Int) -> ghost + x); println(r.size) }
            """, tempDir, "u11");
        // lambda aninhada: corpo do lambda interno também é analisado
        assertUndeclaredRejected("""
            main() { val f = (a: Int) -> ((b: Int) -> ghost + b); println("ok") }
            """, tempDir, "u12");
    }

    @Test
    void lambdaParametersBoundInOwnScope(@TempDir Path tempDir) throws IOException {
        // parâmetros de lambda são registrados no escopo próprio
        Path ok = tempDir.resolve("lambdascope.kf");
        Files.writeString(ok, """
            main() {
                val f = (x: Int) -> x + 1
                println(f(10))
            }
            """);
        assertTrue(driver.compile(ok, tempDir.resolve("out"), Target.JVM).success(),
                "Lambda param in own scope must work");
        // shadowing: param sombreia variável externa
        Path sh = tempDir.resolve("shadow.kf");
        Files.writeString(sh, """
            main() {
                val y = 100
                val f = (y: Int) -> y + 1
                println(f(10))
            }
            """);
        assertTrue(driver.compile(sh, tempDir.resolve("out2"), Target.JVM).success(),
                "Lambda param shadowing must work");
        // identificador desconhecido no corpo do lambda: SEM011
        assertUndeclaredRejected("""
            main() { val f = (x: Int) -> y + 1; println(f(10)) }
            """, tempDir, "u13");
    }

    // known-bugs #8 — function types `(Int) -> Int` now PARSE as type
    // annotations, generic arguments and lambda parameter types. Invoking a
    // bug 8: a value of a DECLARED function type (no synthetic lambda class)
    // is invoked via the synthetic interface that all lambdas of the
    // signature implement (added 04/09) — no longer SEM032.
    @Test
    void functionTypeSyntax(@TempDir Path tempDir) throws IOException {
        Path ok = tempDir.resolve("ft.kf");
        Files.writeString(ok, """
            main() {
                var fs = listOf<(Int) -> Int>()
                println(fs.size)
            }
            """);
        assertTrue(driver.compile(ok, tempDir.resolve("out"), Target.JVM).success(),
                "Function type as generic argument should parse");

        Path now = tempDir.resolve("invoke.kf");
        Files.writeString(now, """
            main() {
                val f = (s: (Int) -> Int) -> s(1)
                println(f((x: Int) -> x * 10))
            }
            """);
        CompilationResult result = driver.compile(now, tempDir.resolve("out2"), Target.JVM);
        assertTrue(result.success(), "Invoking a declared function type must work via interface dispatch: "
                + result.diagnostics().getDiagnostics());
    }

    // known-bugs #15 — primitive assigned to Object must box (JVM); String
    // must still reject Int. Also: no-initializer declarations get a default
    // (0 primitive / null reference) — they used to crash the frame.
    @Test
    void primitiveAssignableToObject(@TempDir Path tempDir) throws IOException {
        Path ok = tempDir.resolve("obj.kf");
        Files.writeString(ok, """
            main() {
                Object n = 42
                Object d = 3.14
                Object b = true
                Object o
                o = 7
                println("ok")
                Int x
                println(x)
            }
            """);
        Path outJvm = tempDir.resolve("outjvm");
        Path outNat = tempDir.resolve("outnat");
        assertTrue(driver.compile(ok, outJvm, Target.JVM).success(),
                "primitive → Object should compile on JVM");
        assertTrue(driver.compile(ok, outNat, Target.NATIVE).success(),
                "primitive → Object should compile on Native");

        Path bad = tempDir.resolve("bad.kf");
        Files.writeString(bad, """
            main() {
                String s = 42
            }
            """);
        CompilationResult result = driver.compile(bad, tempDir.resolve("out2"), Target.JVM);
        assertFalse(result.success(), "Int → String must still be rejected");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM021"),
                "Int → String should be SEM021");
    }

    /**
     * Regressão (SEM-AUDIT): parâmetro de lambda SEM anotação de tipo não pode
     * virar `Object` silencioso e aceitar aritmética — o emit faria IADD sobre
     * referência (bytecode inválido; a JVM rejeita com VerifyError disfarçado de
     * "JavaFX launcher"). A regra: inferência nunca mascara tipo inaplicável;
     * diagnóstico SEM explícito, com dica de como corrigir.
     */
    @Test
    void untypedLambdaParamArithmeticIsDiagnosedNotEmitted(@TempDir Path tempDir) throws IOException {
        // aritmética sobre param sem tipo → SEM001, nunca bytecode quebrado
        Path bad = tempDir.resolve("untyped.kf");
        Files.writeString(bad, """
            main() {
                val f = (x) -> x + 1
                println(f(10))
            }
            """);
        CompilationResult result = driver.compile(bad, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(),
                "Object + Int must not compile (would emit IADD over reference)");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM001"), "must be SEM001, got: " + diags);
        assertTrue(diags.contains("non-numeric"), "message must name the problem: " + diags);

        // com anotação: o mesmo corpo é válido (a dica do diagnóstico funciona)
        Path ok = tempDir.resolve("typed.kf");
        Files.writeString(ok, """
            main() {
                val f = (x: Int) -> x + 1
                println(f(10))
            }
            """);
        assertTrue(driver.compile(ok, tempDir.resolve("out2"), Target.JVM).success(),
                "(x: Int) -> x + 1 must compile");

        // comparação (== / !=) sobre Object continua válida — só aritmética é
        // que não tem opcode para referência
        Path cmp = tempDir.resolve("cmp.kf");
        Files.writeString(cmp, """
            main() {
                val f = (x) -> x == null
                println(f("a"))
            }
            """);
        assertTrue(driver.compile(cmp, tempDir.resolve("out3"), Target.JVM).success(),
                "== sobre Object deve continuar válido");
    }

    // SG-016 (SEM042) — tipo aninhado dentro de tipo não existe em Kof:
    // `class A { class B {} }` é erro de parse limpo, não aceitação silenciosa.
    @Test
    void nestedClassGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Nested.kf");
        Files.writeString(source, """
            class Outer {
                class Inner {
                    Int x
                }
            }
            main() { println("ok") }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "nested class must fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM042"), "should be SEM042, got: " + diags);
    }

    @Test
    void topLevelClassStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Top.kf");
        Files.writeString(source, """
            class Inner {
                Int x
            }
            main() {
                var i = Inner()
                i.x = 3
                println(i.x)
            }
            """);
        CompilationResult ok = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(ok.success(), "top-level class deve compilar: " + ok.diagnostics().getDiagnostics());
    }

    // SG-015 (SEM043) — classe que implementa interface deve declarar os
    // métodos da interface; aridade divergente também é erro.
    @Test
    void missingInterfaceMethodImplGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Impl.kf");
        Files.writeString(source, """
            interface Greeter {
                String greet(String name)
            }
            class Pt implements Greeter {
            }
            main() { println("ok") }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "missing interface method must fail");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM043"), "should be SEM043, got: " + diags);
        assertTrue(diags.contains("greet"), "must name the missing method: " + diags);
    }

    @Test
    void wrongArityInterfaceMethodImplGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Arity.kf");
        Files.writeString(source, """
            interface Greeter {
                String greet(String name)
            }
            class Pt implements Greeter {
                String greet() { return "oi" }
            }
            main() { println("ok") }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "wrong arity implementation must fail");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM043"), "should be SEM043, got: " + diags);
    }

    @Test
    void completeInterfaceImplStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ok.kf");
        Files.writeString(source, """
            interface Greeter {
                String greet(String name)
            }
            class Pt implements Greeter {
                String greet(String name) { return "oi " + name }
            }
            main() {
                var g = Pt()
                println(g.greet("Mel"))
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "complete implementation must compile: "
                + result.diagnostics().getDiagnostics());
    }

    // SG-011B — sobrecarga top-level com assinatura DIFERENTE É permitida (oracle
    // JVM): f(Int) e f(String) coexistem e resolvem no call site. O que SEM047
    // continua rejeitando é DUPLICATA EXATA (mesmo nome + mesmos parâmetros) e a
    // colisão só-de-retorno (JVM também rejeita — retorno não é assinatura).
    @Test
    void distinctSignatureOverloadCompiles(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("D.kf");
        Files.writeString(source, """
            Int f(Int x) { return x + 1 }
            Int f(String s) { return 2 }
            main() { println(f(1)) println(f("z")) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertTrue(result.success(), "assinaturas distintas devem sobrecarregar: "
                + result.diagnostics().getDiagnostics());
    }

    @Test
    void duplicateExactSignatureFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("D.kf");
        Files.writeString(source, """
            Int f(Int x) { return x + 1 }
            Int f(Int x) { return x + 2 }
            main() { println(f(1)) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "duplicata exata de assinatura deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM047"), "should be SEM047, got: " + diags);
        assertTrue(diags.contains("already defined"), "deve nomear o conflito: " + diags);
    }

    @Test
    void returnOnlyCollisionFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("D.kf");
        Files.writeString(source, """
            Int h(Int x) { return x }
            String h(Int x) { return "s" }
            main() { println(h(1)) }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "mesma assinatura com retorno diferente deve falhar (JVM)");
        assertTrue(result.diagnostics().getDiagnostics().toString().contains("SEM047"),
                "should be SEM047, got: " + result.diagnostics().getDiagnostics());
    }

    // SG-002 — tokens mortos removidos: `~`, `=>`, `|>`, `::`, `...`, `_`
    // não são mais reconhecidos pelo lexer (erro limpo LEX005 — a gramática
    // nunca os usou). `sealed` deixou de ser identificador morto: virou
    // keyword CONTEXTUAL (X5.1/D-X5-SURFACE, ver SealedTypeE2ETest).
    @Test
    void deadTokensGiveCleanLexerError(@TempDir Path tempDir) throws IOException {
        String[][] cases = {
            {"main() { var x = ~5 }", "LEX005"},
            {"main() { val f = (x) => x }", "PARSE041"},
            {"main() { var y = xs |> f }", "PARSE041"},
            {"main() { var z = A::b }", "PARSE041"},
        };
        for (int i = 0; i < cases.length; i++) {
            Path source = tempDir.resolve("T" + i + ".kf");
            Files.writeString(source, cases[i][0]);
            CompilationResult result = driver.compile(source, tempDir.resolve("out" + i), Target.JVM);
            assertFalse(result.success(), "deve falhar: " + cases[i][0]);
            String diags = result.diagnostics().getDiagnostics().toString();
            assertTrue(diags.contains(cases[i][1]),
                "esperava " + cases[i][1] + " para '" + cases[i][0] + "', foi: " + diags);
        }
    }

    // SG-018 (SEM044) — o entry point é SÓ `main()`: sem tipo de retorno,
    // sem modifiers. O IR emite public static void; a fonte nunca declara.
    @Test
    void typedMainGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            Int main() {
                println("hi")
                return 0
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Int main() must fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM044"), "should be SEM044, got: " + diags);
    }

    @Test
    void modifiedMainGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        // o parser não aceita modifiers em top-level function (PARSE007) —
        // o SEM044 protege o contrato na camada semântica (desugar/futuro)
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            public main() {
                println("hi")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "modified main() must fail to compile");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("PARSE007") || diags.contains("SEM044"),
                "should be PARSE007 or SEM044, got: " + diags);
    }

    @Test
    void plainMainStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Main.kf");
        Files.writeString(source, """
            main() {
                println("hi")
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "plain main() deve compilar");
    }

    // SG-019 (SEM045) — cláusula `throw X` valida que X é um tipo conhecido
    // (não mais decorativa): classe do módulo, interface, builtin ou import.
    @Test
    void throwsUnknownTypeGivesCleanDiagnostic(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("T.kf");
        Files.writeString(source, """
            main() {
                throw "x"
            }
            """);
        Path src2 = tempDir.resolve("F.kf");
        Files.writeString(src2, """
            Int falha() throw NaoExiste {
                return 1
            }
            """);
        CompilationResult result = driver.compile(src2, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "unknown throw type must fail");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM045"), "should be SEM045, got: " + diags);
    }

    @Test
    void throwsKnownTypeStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("T.kf");
        Files.writeString(source, """
            class MinhaExcecao {
                String msg
            }
            Int falha() throw MinhaExcecao {
                return 1
            }
            main() {
                println(falha())
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "throws com classe do módulo deve compilar");
    }

    // SG-013 (SEM046) — private/protected checados em compile-time (antes:
    // IllegalAccessError em runtime).
    @Test
    void privateMethodAccessOutsideClassFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("P.kf");
        Files.writeString(source, """
            class Segredo {
                private String revela() { return "shh" }
            }
            main() {
                var s = Segredo()
                println(s.revela())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "private access outside class must fail");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM046"), "should be SEM046, got: " + diags);
    }

    @Test
    void privateMethodAccessInsideClassStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("P.kf");
        Files.writeString(source, """
            class Segredo {
                private String revela() { return "shh" }
                String publica() { return revela() }
            }
            main() {
                var s = Segredo()
                println(s.publica())
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "private dentro da própria classe deve compilar");
    }

    @Test
    void protectedAccessFromSubclassStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Prot.kf");
        Files.writeString(source, """
            class Base {
                protected Int seed() { return 7 }
            }
            class Sub extends Base {
                Int usa() { return seed() }
            }
            main() {
                var s = Sub()
                println(s.usa())
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "protected acessado da subclasse deve compilar");
    }

    @Test
    void protectedAccessOutsideHierarchyFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Prot.kf");
        Files.writeString(source, """
            class Base {
                protected Int seed() { return 7 }
            }
            class Estranho {
                Int usa(Base b) { return b.seed() }
            }
            main() {
                println("ok")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "protected fora da hierarquia deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM046"), "should be SEM046, got: " + diags);
    }

    // SG-012 — inferência contextual: lambda de map/filter/reduce herda o
    // tipo do elemento da coleção; anotação explícita continua válida.
    @Test
    void lambdaParamInferredFromListContext(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ctx.kf");
        Files.writeString(source, """
            main() {
                var nums = listOf(1, 2, 3)
                var dobro = nums.map((x) -> x * 2)
                println(dobro.get(0))
                var pares = nums.filter((n) -> n > 1)
                println(pares.size())
                var soma = nums.reduce((a: Int, b: Int) -> a + b, 0)
                println(soma)
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "lambda sem anotação em contexto List<Int> deve compilar");
    }

    @Test
    void annotatedLambdaStillWorks(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("Ann.kf");
        Files.writeString(source, """
            main() {
                var nums = listOf(1, 2, 3)
                var dobro = nums.map((x: Int) -> x * 2)
                println(dobro.get(1))
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out2"), Target.JVM).success(),
                "lambda anotada continua válida");
    }

    // SG-005/008 (SEM048) — null safety é por narrowing; o literal `null` não
    // é atribuível: nem na declaração (`T? x = null`), nem na reatribuição
    // (`x = null`). APIs devolvem T?; o programador não fabrica null.
    @Test
    void nullInVarDeclFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("N1.kf");
        Files.writeString(source, """
            main() {
                Int? a = null
                println("unreachable")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "Int? a = null deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM048"), "should be SEM048, got: " + diags);
    }

    @Test
    void nullInAssignmentFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("N2.kf");
        Files.writeString(source, """
            main() {
                String? s = "mel"
                s = null
                println("unreachable")
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "s = null deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM048"), "should be SEM048, got: " + diags);
    }

    @Test
    void nullFromApiStaysGreen(@TempDir Path tempDir) throws IOException {
        // o idioma correto: T? vem de API (map.get/readLine), narrowing decide
        Path source = tempDir.resolve("N3.kf");
        Files.writeString(source, """
            main() {
                Int? a = mapOf("x", 1).get("y")
                if (a == null) {
                    println("vazio")
                } else {
                    println(a + 1)
                }
                println("done")
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "T? de API (sem literal null) deve compilar: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }

    // SG-005 (SEM049) — deref de T? sem narrowing é erro: null safety é por
    // narrowing (`if (x != null)` re-tipa o símbolo no escopo). Antes o
    // lowering desembrulhava silenciosamente — advisory, NPE em runtime.
    @Test
    void nullableDerefWithoutNarrowingFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("N4.kf");
        Files.writeString(source, """
            main() {
                var s: String? = mapOf("k", "v").get("k")
                println(s.length)
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "deref de T? sem narrowing deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM049"), "should be SEM049, got: " + diags);
        // #120: a posição do diagnóstico era hardcoded (arquivo="", linha=0,
        // coluna=0) — inútil pra localizar o deref no fonte. `s.length` está
        // na linha 3 (1-indexed, incluindo a linha em branco do text block).
        Diagnostic sem049 = result.diagnostics().getDiagnostics().stream()
                .filter(d -> "SEM049".equals(d.code())).findFirst()
                .orElseThrow(() -> new AssertionError("SEM049 não encontrado: " + diags));
        assertEquals(3, sem049.line(), "SEM049 deve apontar a linha real do deref, não 0: " + diags);
        assertTrue(sem049.file().endsWith("N4.kf"), "SEM049 deve apontar o arquivo real, não \"\": " + diags);
    }

    @Test
    void nullableDerefPropertyWithoutNarrowingFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("N5.kf");
        Files.writeString(source, """
            main() {
                var s: String? = mapOf("k", "v").get("k")
                println(s.toUpperCase())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "method call em T? sem narrowing deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM049"), "should be SEM049, got: " + diags);
        // #120: mesma causa raiz do teste acima, agora no branch de MethodCallExpr.
        Diagnostic sem049 = result.diagnostics().getDiagnostics().stream()
                .filter(d -> "SEM049".equals(d.code())).findFirst()
                .orElseThrow(() -> new AssertionError("SEM049 não encontrado: " + diags));
        assertEquals(3, sem049.line(), "SEM049 deve apontar a linha real do deref, não 0: " + diags);
        assertTrue(sem049.file().endsWith("N5.kf"), "SEM049 deve apontar o arquivo real, não \"\": " + diags);
    }

    @Test
    void nullableNarrowedIfStaysGreen(@TempDir Path tempDir) throws IOException {
        // narrowing simples: if (x != null) re-tipa no escopo do THEN
        Path source = tempDir.resolve("N6.kf");
        Files.writeString(source, """
            main() {
                var s: String? = mapOf("k", "v").get("k")
                if (s != null) {
                    println(s.length)
                }
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "deref com narrowing deve compilar: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }

    @Test
    void nullableNarrowedAndStaysGreen(@TempDir Path tempDir) throws IOException {
        // narrowing por conjunção: if (x != null && Y) — o lado direito da
        // && e o THEN veem x narrowed (short-circuit)
        Path source = tempDir.resolve("N7.kf");
        Files.writeString(source, """
            main() {
                var s: String? = mapOf("k", "v").get("k")
                if (s != null && s.length > 0) {
                    println(s.toUpperCase())
                }
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "deref com narrowing && deve compilar: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }

    @Test
    void nullableNarrowedElseStaysGreen(@TempDir Path tempDir) throws IOException {
        // narrowing pela negativa: if (x == null) A else B — B ve x narrowed
        Path source = tempDir.resolve("N8.kf");
        Files.writeString(source, """
            main() {
                var s: String? = mapOf("k", "v").get("k")
                if (s == null) {
                    println("vazio")
                } else {
                    println(s.length)
                }
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "deref no else de x==null deve compilar: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }

    // SG-009 — subtipagem nominal: A a = <classe não-relacionada> é erro
    // compile-time (antes só o checkcast do emit salvava, em runtime).
    @Test
    void unrelatedClassAssignmentFails(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("S1.kf");
        Files.writeString(source, """
            class Cat {
                String meow() { return "miau" }
            }
            class Dog {
                String bark() { return "au" }
            }
            main() {
                Cat c = Dog()
                println(c.meow())
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(), "atribuição de classe não-relacionada deve falhar");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM021"), "should be SEM021, got: " + diags);
    }

    // Regression (§204): a codeql "unread-variable" cleanup (a892b3c5) removed
    // the else-branch analysis from StatementAnalyzer.IfStmt together with the
    // truly-unread `condType` binding. The `analyzeStatement(elseBranch)` call
    // was NOT dead: without it the else branch's expressions are never typed →
    // the JVM lowering emits invalid frames (ASM COMPUTE_FRAMES AIOOBE, seen as
    // `Supervisor.lacoUnico` frame crash) or invalid operand stack (VerifyError).
    // The analyzer MUST walk BOTH branches.
    @Test
    void elseBranchIsAnalyzedBothBranches(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("ElseAnalyzed.kf");
        Files.writeString(source, """
            main() {
                var n = 1
                if (n == 1) {
                    println("a")
                } else {
                    Int s = "not an int"
                    println(s)
                }
            }
            """);
        CompilationResult result = driver.compile(source, tempDir.resolve("out"), Target.JVM);
        assertFalse(result.success(),
                "type error inside the else branch must be diagnosed, not emitted as broken bytecode");
        String diags = result.diagnostics().getDiagnostics().toString();
        assertTrue(diags.contains("SEM021"), "else-branch type error should be SEM021, got: " + diags);
    }

    @Test
    void subclassAssignmentStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("S2.kf");
        Files.writeString(source, """
            class Animal {
                String speak() { return "..." }
            }
            class Dog extends Animal {
                String speak() { return "au" }
            }
            main() {
                Animal a = Dog()
                println(a.speak())
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "subclasse deve atribuir à superclasse: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }

    @Test
    void interfaceAssignmentStaysGreen(@TempDir Path tempDir) throws IOException {
        Path source = tempDir.resolve("S3.kf");
        Files.writeString(source, """
            interface Speaker {
                String speak()
            }
            class Cat implements Speaker {
                String speak() { return "miau" }
            }
            main() {
                Speaker s = Cat()
                println(s.speak())
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "implementador deve atribuir à interface: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }

    @Test
    void externalTypeAssignmentStaysConservative(@TempDir Path tempDir) throws IOException {
        // tipos builtin/externos ficam conservadores (regra 6: nunca quebrar
        // interop) — String s = <externo desconhecido> não vira erro aqui
        Path source = tempDir.resolve("S4.kf");
        Files.writeString(source, """
            main() {
                var x = mapOf("k", "v")
                var s = x.get("k")
                if (s != null) {
                    println(s.length)
                }
            }
            """);
        assertTrue(driver.compile(source, tempDir.resolve("out"), Target.JVM).success(),
                "builtin/nullable continua pelo caminho próprio: " + driver.compile(
                        source, tempDir.resolve("out2"), Target.JVM).diagnostics());
    }
}
