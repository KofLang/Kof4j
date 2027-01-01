package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * §1191 — the FreeType-shaped two-step handle across `extern`, WITHOUT a C shim.
 * The measured contract: an opaque C handle that C WRITES through an out-pointer
 * crosses as a `Buffer(U8)` slot (the payload address), the caller reads the
 * pointer VALUE with `buffer.peek64`, and passes it to the next extern as a
 * `Long` (by value). This is the exact FT_Init_FreeType → FT_New_Face →
 * FT_Set_Pixel_Sizes chain; the C fixture reproduces its ABI (`void**` out-slot,
 * `void*` handle by value, a second `void**` out-slot) so the test does not need
 * the FreeType headers.
 *
 * <p>What the ledger called a SEGFAULT is the misuse of passing the buffer
 * itself as the handle: `Buffer(U8)` means "address of the bytes" (C would read
 * the buffer address as the struct pointer), not "the stored pointer value".
 * The value face is what the shim-free contract is pinned on here, JVM and
 * native x86-64 against the same golden.
 */
class FreeTypeHandleShapeE2ETest {

    private static final String C_SRC = """
            #include <stdlib.h>
            typedef struct FaceRec { int units; } FaceRec;
            static int g_lib = 1;
            int ft_init(void** out) { *out = (void*)&g_lib; return 0; }
            int ft_new_face(void* lib, const char* path, long idx, void** face_out) {
                if (lib == 0 || path == 0 || idx != 0) return 1;
                if (path[0] != 'M') return 2;
                FaceRec* f = (FaceRec*)malloc(sizeof(FaceRec));
                if (f == 0) return 3;
                f->units = 37;
                *face_out = (void*)f;
                return 0;
            }
            int ft_units(void* face) { return face ? ((FaceRec*)face)->units : -1; }
            void ft_done(void* face) { free(face); }
            """;

    private static final String KOF_TEMPLATE = """
            extern "%s" ft_init(Buffer(U8) out): Int
            extern "%s" ft_new_face(Long lib, Buffer(U8) path, Long idx, Buffer(U8) faceOut): Int
            extern "%s" ft_units(Long face): Int
            extern "%s" ft_done(Long face): void

            main() {
                var libSlot = buffer.alloc(8)
                println("init=" + ft_init(libSlot))
                var lib = buffer.peek64(libSlot, 0)
                println("lib!=0=" + (lib != 0))
                var ps = "Manrope.ttf"
                var pb = buffer.alloc(ps.length() + 1)
                var k = 0
                while (k < ps.length()) {
                    buffer.poke8(pb, k, ps.charAt(k) as Int)
                    k = k + 1
                }
                buffer.poke8(pb, ps.length(), 0)
                var faceSlot = buffer.alloc(8)
                println("face=" + ft_new_face(lib, pb, 0L, faceSlot))
                var face = buffer.peek64(faceSlot, 0)
                println("size=" + ft_units(face))
                ft_done(face)
                println("done")
            }
            """;

    private static final String GOLDEN = "init=0\nlib!=0=true\nface=0\nsize=37\ndone";

    private String buildSource(Path dir) throws Exception {
        Path cSrc = dir.resolve("ftshape.c");
        Files.writeString(cSrc, C_SRC);
        Path so = dir.resolve("libftshape.so");
        Process cc = new ProcessBuilder("cc", "-shared", "-fPIC", "-O2", "-o",
                so.toString(), cSrc.toString()).redirectErrorStream(true).start();
        String ccOut = new String(cc.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(cc.waitFor(30, TimeUnit.SECONDS) && cc.exitValue() == 0, "cc: " + ccOut);
        String s = so.toString();
        Path src = dir.resolve("Main.kf");
        Files.writeString(src, KOF_TEMPLATE.formatted(s, s, s, s));
        return GOLDEN;
    }

    @Test
    void twoStepHandleJvm(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("cc"), "cc ausente");
        String golden = buildSource(dir);
        Path out = dir.resolve("out-jvm");
        CompilationResult r = new CompilerDriver().compile(dir.resolve("Main.kf"), out, Target.JVM);
        assertTrue(r.success(), "JVM compile: " + r.diagnostics().getDiagnostics());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process p = new ProcessBuilder(java, "--enable-native-access=ALL-UNNAMED",
                "-cp", out.toString(), "Default.Main").redirectErrorStream(true).start();
        String outText = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(30, TimeUnit.SECONDS), "programa termina");
        assertEquals(0, p.exitValue(), "exit: " + outText);
        assertEquals(golden, outText, "JVM: out-slot + peek64 + Long-by-value chain");
    }

    @Test
    void twoStepHandleNativeX86MatchesJvm(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("cc", "as", "ld"),
                "toolchain cc/as/ld x86-64 ausente");
        String golden = buildSource(dir);
        Path out = dir.resolve("out-nat");
        CompilationResult r = new CompilerDriver().compile(dir.resolve("Main.kf"), out, Target.NATIVE);
        assertTrue(r.success(), "native compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString())
                .redirectErrorStream(true).start();
        String outText = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").trim();
        assertTrue(p.waitFor(30, TimeUnit.SECONDS), "programa termina");
        assertEquals(0, p.exitValue(), "exit: " + outText);
        assertEquals(golden, outText, "native x86-64 == JVM golden");
    }
}
