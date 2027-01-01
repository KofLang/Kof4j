package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * §1238 (the List-field slice) — json.decode of a record with List<String>
 * and List<Record> fields on the native target: the gate refused the field
 * with JSN002; the decode must match the JVM oracle element by element.
 */
class NativeJsonRecordListFieldE2ETest {

    private static final String PROGRAM = """
            record Tag(String name, Int weight)
            record Post(Int id, String title, List<String> tags, List<Tag> tagObjs)
            main() {
                val s = "{\\"id\\":7,\\"title\\":\\"hi\\",\\"tags\\":[\\"a\\",\\"b\\"],\\"tagObjs\\":[{\\"name\\":\\"x\\",\\"weight\\":1},{\\"name\\":\\"y\\",\\"weight\\":2}]}"
                val p = json.decode<Post>(s)
                println("id=" + p.id() + " title=" + p.title() + " tags=" + p.tags().size() + " t0=" + p.tags().get(0) + " t1=" + p.tags().get(1))
                println("objs=" + p.tagObjs().size() + " o0=" + p.tagObjs().get(0).name() + "/" + p.tagObjs().get(0).weight() + " o1=" + p.tagObjs().get(1).name() + "/" + p.tagObjs().get(1).weight())
            }
            """;

    @Test
    void recordListFieldsDecodeAndMatchTheJvmOracleOnNative(@TempDir Path dir) throws Exception {
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, PROGRAM);
        CompilerDriver driver = new CompilerDriver();

        CompilationResult rj = driver.compile(src, dir.resolve("out-jvm"), Target.JVM);
        assertTrue(rj.success(), () -> rj.diagnostics().getDiagnostics().toString());
        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process pj = new ProcessBuilder(javaBin, "-cp", dir.resolve("out-jvm").toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String jvmOut = new String(pj.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(pj.waitFor(120, TimeUnit.SECONDS), "o oraculo JVM termina");
        assertEquals("id=7 title=hi tags=2 t0=a t1=b\nobjs=2 o0=x/1 o1=y/2", jvmOut, "JVM oracle");

        CompilationResult r = driver.compile(src, dir.resolve("out"), Target.NATIVE);
        assertTrue(r.success(), () -> r.diagnostics().getDiagnostics().toString());
        Process p = new ProcessBuilder(dir.resolve("out/Default/Main").toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(120, TimeUnit.SECONDS), "o programa termina");
        assertEquals(jvmOut, out, "native == JVM oracle");
    }
}
