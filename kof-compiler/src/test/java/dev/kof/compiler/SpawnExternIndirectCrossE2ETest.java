package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue #1221 option 1 — TRANSITIVE CONC0xx: on the cross targets
 * (riscv64/aarch64) an extern reachable from a spawn worker through a helper
 * is refused at compile time too (the direct call in the block was already
 * refused by the lowerer; through a helper the program compiled and hung /
 * lost output: 11/15 hangs measured, issue #1172). A call to the SAME helper
 * from main stays allowed.
 */
class SpawnExternIndirectCrossE2ETest {

    private final CompilerDriver driver = new CompilerDriver();

    private static final String THROUGH_HELPER = """
            extern "libc.so.6" abs(Int x): Int

            Int helper(Int x) {
                return abs(x) + 1
            }

            main() {
                var h = spawn { return helper(5) }
                println(await h)
            }
            """;

    private static final String HELPER_FROM_MAIN = """
            extern "libc.so.6" abs(Int x): Int

            Int helper(Int x) {
                return abs(x) + 1
            }

            main() {
                println(helper(5))
            }
            """;

    private CompilationResult compile(Path dir, String name, String src, Target target) throws Exception {
        Path f = dir.resolve(name + ".kf");
        Files.writeString(f, src);
        return driver.compile(f, dir.resolve(name + "-out"), target);
    }

    @Test
    void externReachedThroughAHelperFromAWorkerIsRefusedOnCross(@TempDir Path dir) throws Exception {
        for (Target t : new Target[] {Target.NATIVE_RISCV64, Target.NATIVE_AARCH64}) {
            CompilationResult r = compile(dir, "t-" + t, THROUGH_HELPER, t);
            assertFalse(r.success(), t + ": extern through a helper in a spawn worker must be refused");
            String d = r.diagnostics().getDiagnostics().toString();
            assertTrue(d.contains("CONC0xx"), t + ": the diagnostic must be CONC0xx: " + d);
            assertTrue(d.contains("helper"), t + ": the diagnostic must name the callee: " + d);
        }
    }

    @Test
    void theSameHelperCalledFromMainStaysAllowedOnCross(@TempDir Path dir) throws Exception {
        for (Target t : new Target[] {Target.NATIVE_RISCV64, Target.NATIVE_AARCH64}) {
            CompilationResult r = compile(dir, "m-" + t, HELPER_FROM_MAIN, t);
            assertTrue(r.success(), t + ": an extern called from main must stay allowed: "
                    + r.diagnostics().getDiagnostics());
        }
    }

    @Test
    void theCrossRestrictionIsNotAppliedToNativeX86(@TempDir Path dir) throws Exception {
        CompilationResult r = compile(dir, "x86", THROUGH_HELPER, Target.NATIVE);
        assertTrue(r.success(), "x86-64 spawn/extern is thread-safe: " + r.diagnostics().getDiagnostics());
    }

    @Test
    void aDirectExternInTheSpawnBlockStaysRefused(@TempDir Path dir) throws Exception {
        String direct = """
                extern "libc.so.6" abs(Int x): Int
                main() {
                    var h = spawn { return abs(-5) }
                    println(await h)
                }
                """;
        CompilationResult r = compile(dir, "direct", direct, Target.NATIVE_RISCV64);
        assertFalse(r.success(), "the direct extern in a spawn block must stay refused");
        assertEquals(true, r.diagnostics().getDiagnostics().toString().contains("CONC0xx"));
    }
}
