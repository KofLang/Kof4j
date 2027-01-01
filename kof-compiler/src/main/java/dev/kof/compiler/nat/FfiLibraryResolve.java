package dev.kof.compiler.nat;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Per-target FFI library resolution (MISSÃO 1.0 A10, 01/01/2027 — closes the
 * "library is a raw Linux soname" contract recorded in docs/ffi-abi-structs.md
 * §8). A {@code library "name"} with NO '/' and NO '.' is a PORTABLE name
 * (e.g. {@code "pcap"}, {@code "cairo"}, {@code "rsvg-2"}, {@code "openblas"});
 * a string with a path separator or a dot is an explicit soname/path and passes
 * through unchanged.
 *
 * <p>Resolution per target:
 * <ul>
 *   <li>Linux host (native x86-64, JVM runtime, JS host runtime): the SONAME
 *       from the {@code ldconfig -p} cache whose name starts with
 *       {@code lib<name>.so} — preferring the x86-64 entry
 *       ({@code pcap -> libpcap.so.0.8}, {@code cairo -> libcairo.so.2}); with
 *       no cache hit the plain {@code lib<name>.so} / {@code -l<name>};</li>
 *   <li>the cross native sysroot (riscv64/aarch64): the matching
 *       {@code lib<name>.so*} file in the sysroot library dirs, preferring the
 *       exact {@code .so} and then the highest numeric version;</li>
 *   <li>macOS: {@code lib<name>.dylib}; Windows: {@code <name>.dll}.</li>
 * </ul>
 *
 * <p>This module is the compiler side (native link). The JVM/JS runtimes carry
 * the same Linux candidate rule inline (JvmFfiRuntime's generated helper and
 * KofJsFfiBridge.resolveLib), because the generated JVM runtime compiles
 * standalone and cannot call back into the compiler.
 */
public final class FfiLibraryResolve {

    private FfiLibraryResolve() {}

    /** A portable base name: no path separator and no extension dot. */
    public static boolean portable(String lib) {
        return lib != null && !lib.isEmpty()
                && lib.indexOf('/') < 0 && lib.indexOf('.') < 0;
    }

    /** The Linux SONAME for a portable name from `ldconfig -p` output lines,
     *  or null. Matches only lib<name>.so or lib<name>.so.<digits/dots>; the
     *  x86-64 entry wins over another arch. */
    public static String sonameFromLdconfig(String lib, List<String> lines) {
        String prefix = "lib" + lib + ".so";
        String fallback = null;
        for (String line : lines) {
            String t = line.trim();
            if (!t.startsWith(prefix)) continue;
            int sp = t.indexOf(' ');
            if (sp < 0) continue;
            String soname = t.substring(0, sp);
            if (soname.length() > prefix.length()) {
                char c = soname.charAt(prefix.length());
                if (c != '.' && !Character.isDigit(c)) continue;
            }
            if (t.contains("x86-64") || t.contains("x86_64")) return soname;
            if (fallback == null) fallback = soname;
        }
        return fallback;
    }

    /** `ldconfig -p` output lines on this host (empty when the cache is
     *  unavailable — the caller falls back to lib<name>.so). */
    public static List<String> ldconfigLines() {
        for (String cmd : new String[]{"/sbin/ldconfig", "/usr/sbin/ldconfig", "ldconfig"}) {
            try {
                Process p = new ProcessBuilder(cmd, "-p").redirectErrorStream(true).start();
                String out = new String(p.getInputStream().readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8);
                if (p.waitFor() == 0 && !out.isBlank()) {
                    return Arrays.asList(out.split("\n"));
                }
            } catch (Exception ignored) { }
        }
        return List.of();
    }

    /** Resolution for the Linux x86-64 native host at link time. Explicit
     *  names pass through; a portable name resolves to the ldconfig SONAME,
     *  else stays the portable name (the linker's -l<name>). */
    public static String forHost(String lib) {
        if (!portable(lib)) return lib;
        String soname = sonameFromLdconfig(lib, ldconfigLines());
        return soname != null ? soname : lib;
    }

    /** True when the sysroot lib dir holds a library for {@code lib}: an
     *  explicit name is the exact file; a portable name matches any
     *  lib<name>.so* entry. */
    public static boolean sysrootHasLibrary(String dir, String lib) {
        if (lib == null || lib.isEmpty()) return true;
        String name = lib;
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        if (!portable(name)) return new File(dir, name).exists();
        File[] entries = new File(dir).listFiles();
        if (entries == null) return false;
        String prefix = "lib" + name + ".so";
        for (File f : entries) {
            String fn = f.getName();
            if (fn.startsWith(prefix)) {
                if (fn.length() == prefix.length()) return true;
                char c = fn.charAt(prefix.length());
                if (c == '.' || Character.isDigit(c)) return true;
            }
        }
        return false;
    }

    /** Resolution for the cross link (riscv64/aarch64): a portable name picks
     *  the concrete lib<name>.so* file in the sysroot (exact .so first, then
     *  the highest numeric version); unresolved stays the portable name. */
    public static String forCross(String lib, String arch, String sysroot) {
        if (!portable(lib)) return lib;
        String base = sysroot == null ? "" : sysroot;
        List<String> dirs = List.of(
                base + "/usr/" + arch + "-linux-gnu/lib",
                base + "/lib",
                base + "/usr/lib");
        String best = null;
        for (String dir : dirs) {
            File[] entries = new File(dir).listFiles();
            if (entries == null) continue;
            String prefix = "lib" + lib + ".so";
            for (File f : entries) {
                String fn = f.getName();
                if (fn.equals(prefix)) return fn;
                if (!fn.startsWith(prefix + ".")) continue;
                if (best == null || versionGreater(fn, best)) best = fn;
            }
        }
        return best != null ? best : lib;
    }

    /** Numeric version comparison of two lib<name>.so.<v> file names. */
    static boolean versionGreater(String a, String b) {
        int ia = a.indexOf(".so.") + 4;
        int ib = b.indexOf(".so.") + 4;
        String[] pa = a.substring(ia).split("\\.");
        String[] pb = b.substring(ib).split("\\.");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            long va = i < pa.length ? parseLongSafe(pa[i]) : 0;
            long vb = i < pb.length ? parseLongSafe(pb[i]) : 0;
            if (va != vb) return va > vb;
        }
        return false;
    }

    private static long parseLongSafe(String s) {
        try { return Long.parseLong(s); } catch (NumberFormatException e) { return 0; }
    }

    /** Candidate dirs (for tests/diagnostics). */
    public static List<String> crossLibDirs(String arch, String sysroot) {
        String base = sysroot == null ? "" : sysroot;
        return new ArrayList<>(List.of(
                base + "/usr/" + arch + "-linux-gnu/lib",
                base + "/lib",
                base + "/usr/lib"));
    }
}
