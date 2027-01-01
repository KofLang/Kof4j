package dev.kof.compiler.nat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A10 (#1160, 01/01/2027) — the per-target FFI library resolution
 * ({@code FfiLibraryResolve}): portable names (no dot, no slash) resolve to
 * the target's concrete library name; explicit sonames/paths pass through.
 * The Linux rule mirrors the runtime resolvers of the JVM/JS hosts
 * (ldconfig SONAME, x86-64 preferred); the cross rule picks the sysroot file.
 */
class FfiLibraryResolveTest {

    @Test
    void portableMeansNoDotAndNoSlash() {
        assertTrue(FfiLibraryResolve.portable("pcap"));
        assertTrue(FfiLibraryResolve.portable("rsvg-2"));
        assertTrue(FfiLibraryResolve.portable("openblas"));
        assertFalse(FfiLibraryResolve.portable("libpcap.so.1"));
        assertFalse(FfiLibraryResolve.portable("/usr/lib/libx.so"));
        assertTrue(FfiLibraryResolve.portable("c"));
        assertFalse(FfiLibraryResolve.portable(""));
        assertFalse(FfiLibraryResolve.portable(null));
    }

    @Test
    void ldconfigPicksTheSonameForThePortableName() {
        List<String> lines = List.of(
                "\tlibpcap.so.0.8 (libc6,x86-64) => /lib/x86_64-linux-gnu/libpcap.so.0.8",
                "\tlibpcap.so.0.8 (libc6) => /lib/i386-linux-gnu/libpcap.so.0.8",
                "\tlibcairo.so.2 (libc6,x86-64) => /lib/x86_64-linux-gnu/libcairo.so.2",
                "\tlibcairomm-1.0.so.1 (libc6,x86-64) => /lib/libcairomm-1.0.so.1",
                "\tlibrsvg-2.so.2 (libc6,x86-64) => /lib/x86_64-linux-gnu/librsvg-2.so.2");
        assertEquals("libpcap.so.0.8", FfiLibraryResolve.sonameFromLdconfig("pcap", lines));
        assertEquals("libcairo.so.2", FfiLibraryResolve.sonameFromLdconfig("cairo", lines));
        assertEquals("librsvg-2.so.2", FfiLibraryResolve.sonameFromLdconfig("rsvg-2", lines));
        // libcairomm is NOT libcairo: the prefix must be lib<name>.so
        assertNull(FfiLibraryResolve.sonameFromLdconfig("cairomm", lines));
        assertNull(FfiLibraryResolve.sonameFromLdconfig("nope", lines));
        // another arch only -> fallback to the single match
        List<String> other = List.of("\tlibfoo.so.3 (libc6) => /lib/libfoo.so.3");
        assertEquals("libfoo.so.3", FfiLibraryResolve.sonameFromLdconfig("foo", other));
    }

    @Test
    void crossResolvesTheSysrootCandidate(@TempDir Path tmp) throws Exception {
        Path lib = tmp.resolve("usr/riscv64-linux-gnu/lib");
        Files.createDirectories(lib);
        Files.writeString(lib.resolve("libfoo.so.1.2"), "");
        Files.writeString(lib.resolve("libfoo.so.2"), "");
        assertEquals("libfoo.so.2", FfiLibraryResolve.forCross("foo", "riscv64", tmp.toString()));
        Files.writeString(lib.resolve("libfoo.so"), "");
        assertEquals("libfoo.so", FfiLibraryResolve.forCross("foo", "riscv64", tmp.toString()));
        // explicit soname passes through untouched
        assertEquals("libfoo.so.2", FfiLibraryResolve.forCross("libfoo.so.2", "riscv64", tmp.toString()));
        // no file -> the portable name stays (the linker answers honestly)
        assertEquals("bar", FfiLibraryResolve.forCross("bar", "riscv64", tmp.toString()));
    }

    @Test
    void sysrootHasLibraryMatchesPortableAndExplicit(@TempDir Path tmp) throws Exception {
        Path dir = tmp.resolve("libs");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("libpcap.so.0.8"), "");
        assertTrue(FfiLibraryResolve.sysrootHasLibrary(dir.toString(), "pcap"));
        assertTrue(FfiLibraryResolve.sysrootHasLibrary(dir.toString(), "libpcap.so.0.8"));
        assertFalse(FfiLibraryResolve.sysrootHasLibrary(dir.toString(), "libpcap.so.1"));
        assertFalse(FfiLibraryResolve.sysrootHasLibrary(dir.toString(), "openblas"));
        assertFalse(FfiLibraryResolve.sysrootHasLibrary(tmp.resolve("missing").toString(), "pcap"));
    }
}
