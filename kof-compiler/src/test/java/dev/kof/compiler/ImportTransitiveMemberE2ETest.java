package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Issue #1208 — the three faces, pinned on the current tip (all measured clean;
 * the proof trail lives on the issue and in the enois migration doc §141–§154):
 *
 * 1. A receiver's static member resolves from the class the file IMPORTS
 *    ({@code img.RichText.height(3)} = 6), even when an unrelated class with a
 *    same-named member ({@code img.Other2.height}) is reachable through the
 *    entry's other import ({@code img.Raster → img.Reach → img.Other2}).
 * 2. Sibling declarations are added to the IR once — the native build links
 *    (no {@code symbol 'img_RichText_vtable' is already defined}) and runs 6.
 * 3. A package-local sibling import ({@code package img} + {@code import img.Node}
 *    with {@code Node.kf} beside it) is NOT PKG007: it compiles and runs.
 */
class ImportTransitiveMemberE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private Path writeModule(Path tmp, boolean withPackageLocalSibling) throws Exception {
        Path src = tmp.resolve("src");
        Files.createDirectories(src.resolve("img"));
        Files.writeString(src.resolve("Main.kf"), """
                import img.RichText
                import img.Raster

                main() { println("h=" + RichText.height(3)) }
                """);
        Files.writeString(src.resolve("img/RichText.kf"), """
                package img

                class RichText {
                    static Int height(Int n) { return n * 2 }
                }
                """);
        Files.writeString(src.resolve("img/Other2.kf"), """
                package img

                class Other2 {
                    static Int height(Int n) { return 9 }
                }
                """);
        if (withPackageLocalSibling) {
            Files.writeString(src.resolve("img/Node.kf"), """
                    package img

                    class Node {
                        static Int size() { return 4 }
                    }
                    """);
            Files.writeString(src.resolve("img/RichText.kf"), """
                    package img

                    import img.Node

                    class RichText {
                        static Int height(Int n) { return n * 2 + Node.size() - Node.size() }
                    }
                    """);
        }
        Files.writeString(src.resolve("img/Reach.kf"), """
                package img

                import img.Other2

                class Reach {
                    static Int use() { return Other2.height(1) }
                }
                """);
        Files.writeString(src.resolve("img/Raster.kf"), """
                package img

                import img.Reach

                class Raster {
                    static Int w() { return Reach.use() }
                }
                """);
        return src;
    }

    private String runNative(Path src, Path out) throws Exception {
        String previousKeep = System.getProperty("KOF_KEEP_ASM");
        System.setProperty("KOF_KEEP_ASM", "1");
        CompilationResult r;
        try {
            r = driver.compileSources(
                    List.of(src.resolve("Main.kf")), out, Target.NATIVE, src.toAbsolutePath().normalize());
        } finally {
            if (previousKeep == null) System.clearProperty("KOF_KEEP_ASM");
            else System.setProperty("KOF_KEEP_ASM", previousKeep);
        }
        assertTrue(r.success(), "compile: " + r.diagnostics().getDiagnostics());
        String asm = Files.readString(out.resolve("Default/Main.s"));
        assertEquals(1, countOccurrences(asm, "img_RichText_vtable:"),
                "img_RichText_vtable emitted once (no IR duplication)");
        Process p = new ProcessBuilder(out.resolve("Default/Main").toString())
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        boolean ended = p.waitFor(30, TimeUnit.SECONDS);
        if (!ended) p.destroyForcibly();
        assertTrue(ended, "binary must terminate:\n" + text);
        assertEquals(0, p.exitValue(), "native exit, output:\n" + text);
        return text.trim();
    }

    private static int countOccurrences(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    @Test
    void memberResolvesFromTheImportedClassNotAReachableSameNamedMember(@TempDir Path tmp) throws Exception {
        Path src = writeModule(tmp, false);
        CompilationResult r = driver.compileSources(
                List.of(src.resolve("Main.kf")), tmp.resolve("out-jvm"), Target.JVM, src.toAbsolutePath().normalize());
        assertTrue(r.success(), "JVM compile: " + r.diagnostics().getDiagnostics());
        Process p = new ProcessBuilder("java", "-cp", tmp.resolve("out-jvm").toString(), "Default.Main")
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), text);
        assertEquals("h=6", text.trim(), "RichText.height(3), not Other2.height(3)=9");
    }

    @Test
    void siblingDeclarationsAreInTheIrOnceAndNativeLinks(@TempDir Path tmp) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        Path src = writeModule(tmp, false);
        assertEquals("h=6", runNative(src, tmp.resolve("out-native")));
    }

    @Test
    void packageLocalSiblingImportIsNotPkg007(@TempDir Path tmp) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("as", "ld", "gcc"), "toolchain ausente");
        Path src = writeModule(tmp, true);
        assertEquals("h=6", runNative(src, tmp.resolve("out-sibling")));
    }
}
