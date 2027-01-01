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
 * §1192 — an APP's own native library bound by soname (`extern "libX.so"`):
 * the link used to resolve only against the system linker path; now a bare
 * soname also searches `$kof.install.dir/lib` (where the packaged libs live)
 * with `-L` at link time and `-rpath` at run time — no absolute path baked
 * into the Kof source.
 */
class NativeAppLibraryResolutionE2ETest {

    @Test
    void appLibraryBoundBySonameResolvesFromTheInstallLib(@TempDir Path dir) throws Exception {
        assumeTrue(NativeToolchainAssumptions.hasTool("cc", "as", "ld"),
                "toolchain cc/as/ld x86-64 ausente");
        Path install = dir.resolve("install");
        Path libDir = install.resolve("lib");
        Files.createDirectories(libDir);
        Path cSrc = dir.resolve("apptest.c");
        Files.writeString(cSrc, "int kof_apptest_answer(int x) { return x + 41; }\n");
        Process cc = new ProcessBuilder("cc", "-shared", "-fPIC", "-o",
                libDir.resolve("libkof_apptest.so").toString(), cSrc.toString())
                .redirectErrorStream(true).start();
        String ccOut = new String(cc.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(cc.waitFor(30, TimeUnit.SECONDS) && cc.exitValue() == 0, "cc: " + ccOut);

        Path src = dir.resolve("Main.kf");
        Files.writeString(src, """
                foreign module apptest {
                    library "libkof_apptest.so"
                    abi c
                    ownership borrowed
                    extern kof_apptest_answer(Int x): Int
                }
                main() {
                    println("answer=" + kof_apptest_answer(1))
                }
                """);
        String previous = System.getProperty("kof.install.dir");
        System.setProperty("kof.install.dir", install.toString());
        try {
            CompilationResult r = new CompilerDriver().compile(src, dir.resolve("out"), Target.NATIVE);
            assertTrue(r.success(), "o linker deve achar libkof_apptest.so em $kof.install.dir/lib: "
                    + r.diagnostics().getDiagnostics());
            Process p = new ProcessBuilder(dir.resolve("out/Default/Main").toString())
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .replace("\r\n", "\n").trim();
            assertTrue(p.waitFor(30, TimeUnit.SECONDS), "o programa termina");
            assertEquals(0, p.exitValue(), "exit (a lib precisa achar no run: rpath): " + out);
            assertEquals("answer=42", out, "saida");
        } finally {
            if (previous == null) System.clearProperty("kof.install.dir");
            else System.setProperty("kof.install.dir", previous);
        }
    }
}
