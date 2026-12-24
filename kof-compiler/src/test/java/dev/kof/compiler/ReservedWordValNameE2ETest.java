package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1225 — {@code val} used as a NAME (variable, parameter, record
 * component): the diagnostic was the generic PARSE037 in cascade ("Expected
 * variable name" at the '=' column) with no hint that {@code val} is a
 * reserved word. Now {@code expectId} emits PARSE102 naming the word and the
 * fix, like fn/fun/func already get PARSE085.
 *
 * <p>RED-first: pre-fix the three shapes gave PARSE037/PARSE023/PARSE015; post-fix
 * they give PARSE102. Legitimate {@code val x = 1} keeps working.
 */
class ReservedWordValNameE2ETest {

    @TempDir
    Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    private String codes(String name, String source) throws IOException {
        Path file = tmp.resolve(name + "/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        CompilationResult r = driver.compile(file, tmp.resolve("out-" + name), Target.JVM);
        StringBuilder sb = new StringBuilder();
        r.diagnostics().getDiagnostics().forEach(d -> sb.append(d.code()).append(' '));
        return sb.toString();
    }

    @Test
    void valAsVariableNameGivesParse102() throws IOException {
        assertTrue(codes("Var", "main() {\n    var val = \"z\"\n    println(val)\n}\n").contains("PARSE102"),
                "var val should give PARSE102");
    }

    @Test
    void valAsParameterNameGivesParse102() throws IOException {
        assertTrue(codes("Param", "String f(String val) {\n    return val\n}\nmain() { println(f(\"x\")) }\n")
                .contains("PARSE102"), "parameter val should give PARSE102");
    }

    @Test
    void valAsRecordComponentNameGivesParse102() throws IOException {
        assertTrue(codes("Comp", "record R(String val) { }\nmain() { println(\"x\") }\n")
                .contains("PARSE102"), "record component val should give PARSE102");
    }

    @Test
    void legitimateValDeclarationStillWorks() throws IOException {
        Path file = tmp.resolve("Ok/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "main() {\n    val x = 1\n    println(x)\n}\n");
        CompilationResult r = driver.compile(file, tmp.resolve("out-ok"), Target.JVM);
        assertTrue(r.success(), () -> "val x = 1 must compile: " + r.diagnostics().getDiagnostics());
    }
}
