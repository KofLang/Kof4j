package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * §1273 (measured 08/12): `File(path).writeBytes(text)` wrote every fourth
 * character's value across every byte — a text argument (the `String` arm)
 * has no conversion to the byte array the write reads (`Int[]`, one byte per
 * four-byte slot), unlike the library arm where the argument is already an
 * `Int[]`. A downloaded PNG landed as `89 0D 01 05 00 00 40 00 …`.
 *
 * <p>This pins the text arm's bytes on Native — the exact buffer the default
 * arm must not touch is guarded by `IoE2ETest#fileBytes` and
 * `NativeIoBytesCrossTest` (the `Int[]` arm).
 */
class NativeWriteBytesTextArmE2ETest {

    @Test
    void aTextArgumentIsWrittenBytePerCharacter(@TempDir Path dir) throws Exception {
        String src = String.join("\n",
                "main() {",
                "    val t = \"ABC\" + ((233) as Char) + ((0) as Char) + \"Z\"",
                "    File(\"t.bin\").writeBytes(t)",
                "    println(\"ok\")",
                "}",
                "");
        Files.writeString(dir.resolve("T.kf"), src);
        CompilationResult r = new CompilerDriver().compile(dir.resolve("T.kf"),
                dir.resolve("o"), Target.NATIVE);
        assertTrue(r.success(), "NATIVE: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(dir.resolve("o/Default/Main").toString())
                .directory(dir.toFile()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8).trim();
        assertEquals(0, p.waitFor(), "native: " + out);
        // The text's characters in UTF-8: A B C é(C3 A9) NUL Z.
        assertArrayEquals(new byte[]{65, 66, 67, (byte) 0xc3, (byte) 0xa9, 0, 90},
                Files.readAllBytes(dir.resolve("t.bin")), "text arm bytes");
    }
}