package dev.kof.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue #1227 — a multi-package project whose entrypoint lives in a subpackage
 * ({@code src/app/Main.kf} with {@code package app}) could not be run or built:
 * {@code kof run}/{@code kof build} had no {@code --module-root} equivalent to
 * {@code kof test}/{@code kof check}. The flag is now accepted by run and build
 * (symmetric to check/test), and without it the old PKG004 behaviour is kept.
 */
class CmdRunBuildModuleRootTest {

    private record Cli(int exit, String out) {}

    private static Cli cli(Path workDir, String... args) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add("dev.kof.cli.Main");
        cmd.addAll(List.of(args));
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(workDir.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(180, TimeUnit.SECONDS), "o proprio CLI nao pode hangar\n" + out);
        return new Cli(p.exitValue(), out);
    }

    private static void writeApp(Path dir) throws Exception {
        Path app = dir.resolve("src/app");
        Files.createDirectories(app);
        Files.writeString(app.resolve("Main.kf"), """
                package app
                main() {
                    println(helper())
                }
                """);
        Files.writeString(app.resolve("Helper.kf"), """
                package app
                String helper() { return "hello from app" }
                """);
    }

    @Test
    void runAcceptsModuleRootForSubpackageEntrypoint(@TempDir Path dir) throws Exception {
        writeApp(dir);
        Cli c = cli(dir, "run", "src/app/Main.kf", "--module-root", "src");
        assertEquals(0, c.exit(), "--module-root should let run compile a subpackage entry:\n" + c.out());
        assertTrue(c.out().contains("hello from app"), c.out());
    }

    @Test
    void buildAcceptsModuleRootForSubpackageEntrypoint(@TempDir Path dir) throws Exception {
        writeApp(dir);
        Path out = dir.resolve("out");
        Cli c = cli(dir, "build", "src/app/Main.kf", "--module-root", "src", "--target", "jvm",
                "--output", out.toString());
        assertEquals(0, c.exit(), "--module-root should let build compile a subpackage entry:\n" + c.out());
        assertTrue(Files.isRegularFile(out.resolve("Default/Main.class"))
                        || Files.isRegularFile(out.resolve("app/Main.class")),
                "build should emit the entry class:\n" + c.out());
    }

    @Test
    void withoutModuleRootTheOldPkg004IsKept(@TempDir Path dir) throws Exception {
        writeApp(dir);
        Cli c = cli(dir, "run", "src/app/Main.kf");
        assertNotEquals(0, c.exit(), "without --module-root the PKG004 refusal stays:\n" + c.out());
        assertTrue(c.out().contains("PKG004"), c.out());
    }
}
