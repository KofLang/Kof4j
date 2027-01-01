package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MISSÃO 1.0 A10 (#1160) — the BAM reader ({@code libs/bio/Bam.kf}): a pure-Kof
 * parser over {@code archive.gzipRead} (multi-member gzip = the BGZF blocks).
 * The fixture is built byte-exactly here (real BGZF members with the BC extra
 * field + raw DEFLATE + CRC32/ISIZE), so the test proves the whole chain with
 * no htslib, no FFI: header text, reference table, CIGAR text, 4-bit sequence
 * decoding, phred qualities (0xFF → -1), 1-based SAM pos and the named
 * refusals BAM001 (bad magic) / BAM002 (truncated block).
 */
class BamE2ETest implements LibraryInstallSupport {

    @TempDir Path tmp;

    private final CompilerDriver driver = new CompilerDriver();

    @Override public String libraryName() { return "bio"; }

    @Override public List<String> libraryNames() { return List.of("bio", "archive", "image"); }

    @Override public List<String> libraryMarkers() { return List.of("Bam.kf"); }

    private static void i32(ByteArrayOutputStream out, int v) {
        out.write(v & 0xff);
        out.write((v >>> 8) & 0xff);
        out.write((v >>> 16) & 0xff);
        out.write((v >>> 24) & 0xff);
    }

    private static void u16(ByteArrayOutputStream out, int v) {
        out.write(v & 0xff);
        out.write((v >>> 8) & 0xff);
    }

    private static byte[] bamBytes() {
        var out = new ByteArrayOutputStream();
        String header = "@HD\tVN:1.6\n@SQ\tSN:chr1\tLN:1000\n";
        byte[] hb = header.getBytes(StandardCharsets.UTF_8);
        out.write('B');
        out.write('A');
        out.write('M');
        out.write(1);
        i32(out, hb.length);
        out.writeBytes(hb);
        i32(out, 1);                       // n_ref
        i32(out, 5);                       // l_name incl. NUL
        out.writeBytes("chr1\0".getBytes(StandardCharsets.UTF_8));
        i32(out, 1000);                    // l_ref
        // record 1: r1 mapped, flag 16, refId 0, pos0 99 (SAM 100), mapq 60,
        // cigar 5M2I3M, seq ACGTNACGTN, quals 30x5 + 31x5
        var b1 = new ByteArrayOutputStream();
        i32(b1, 0);                        // refID
        i32(b1, 99);                       // pos (0-based)
        b1.write(3);                       // l_read_name = "r1\0"
        b1.write(60);                      // mapq
        u16(b1, 4681);                     // bin
        u16(b1, 3);                        // n_cigar_op
        u16(b1, 16);                       // flag
        i32(b1, 10);                       // l_seq
        i32(b1, -1);                       // next_refID
        i32(b1, -1);                       // next_pos
        i32(b1, 0);                        // tlen
        b1.writeBytes("r1\0".getBytes(StandardCharsets.UTF_8));
        i32(b1, (5 << 4) | 0);             // 5M
        i32(b1, (2 << 4) | 1);             // 2I
        i32(b1, (3 << 4) | 0);             // 3M
        b1.write(0x12);                    // A C
        b1.write(0x48);                    // G T
        b1.write(0xF1);                    // N A
        b1.write(0x24);                    // C G
        b1.write(0x8F);                    // T N
        for (int i = 0; i < 5; i++) b1.write(30);
        for (int i = 0; i < 5; i++) b1.write(31);
        byte[] r1 = b1.toByteArray();
        i32(out, r1.length);
        out.writeBytes(r1);
        // record 2: r2 unmapped (flag 4, refId -1, pos0 -1), no CIGAR, seq TGCA,
        // qualities all 0xFF (missing -> -1)
        var b2 = new ByteArrayOutputStream();
        i32(b2, -1);
        i32(b2, -1);
        b2.write(3);
        b2.write(0);
        u16(b2, 0);
        u16(b2, 0);
        u16(b2, 4);
        i32(b2, 4);
        i32(b2, -1);
        i32(b2, -1);
        i32(b2, 0);
        b2.writeBytes("r2\0".getBytes(StandardCharsets.UTF_8));
        b2.write(0x84);                    // T G
        b2.write(0x21);                    // C A
        for (int i = 0; i < 4; i++) b2.write(255);
        byte[] r2 = b2.toByteArray();
        i32(out, r2.length);
        out.writeBytes(r2);
        return out.toByteArray();
    }

    /** Real BGZF: gzip member with the BC extra field (BSIZE = total - 1). */
    private static byte[] bgzf(byte[] raw) throws Exception {
        var out = new ByteArrayOutputStream();
        int off = 0;
        while (off < raw.length) {
            int n = Math.min(65280, raw.length - off);
            byte[] block = new byte[n];
            System.arraycopy(raw, off, block, 0, n);
            var def = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
            def.setInput(block);
            def.finish();
            var comp = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            while (!def.finished()) {
                int got = def.deflate(buf);
                comp.write(buf, 0, got);
            }
            def.end();
            byte[] cbytes = comp.toByteArray();
            int total = 18 + cbytes.length + 8;
            out.write(0x1f);
            out.write(0x8b);
            out.write(8);
            out.write(4);                  // FEXTRA
            out.write(0);
            out.write(0);
            out.write(0);
            out.write(0);
            out.write(0);
            out.write(255);
            u16(out, 6);                   // XLEN
            out.write('B');
            out.write('C');
            u16(out, 2);
            u16(out, total - 1);           // BSIZE
            out.writeBytes(cbytes);
            CRC32 crc = new CRC32();
            crc.update(block);
            i32(out, (int) crc.getValue());
            i32(out, n);                   // ISIZE
            off += n;
        }
        return out.toByteArray();
    }

    private static byte[] gzip(byte[] raw) throws Exception {
        var bo = new ByteArrayOutputStream();
        try (var gz = new GZIPOutputStream(bo)) {
            gz.write(raw);
        }
        return bo.toByteArray();
    }

    private static byte[] truncatedBam() {
        var out = new ByteArrayOutputStream();
        out.write('B');
        out.write('A');
        out.write('M');
        out.write(1);
        i32(out, 0);                       // empty header text
        i32(out, 0);                       // n_ref 0
        i32(out, 999);                     // block_size claims more than the file holds
        out.write(0);
        return out.toByteArray();
    }

    private String probe() throws Exception {
        Path bam = tmp.resolve("tiny.bam");
        if (!Files.exists(bam)) Files.write(bam, bgzf(bamBytes()));
        Path bad = tmp.resolve("bad.bin");
        if (!Files.exists(bad)) Files.write(bad, gzip("hello".getBytes(StandardCharsets.UTF_8)));
        Path trunc = tmp.resolve("trunc.bam");
        if (!Files.exists(trunc)) Files.write(trunc, gzip(truncatedBam()));
        return """
                import bio.Bam

                main() {
                    var bf = readBam("%s", 1048576)
                    println(bf.refNames.size)
                    println(bf.refNames.get(0))
                    println(bf.alignments.size)
                    var a = bf.alignments.get(0)
                    println(a.name + " " + a.flag + " " + a.refId + " " + a.pos + " " + a.mapq)
                    println(a.cigar)
                    println(a.sequence)
                    println(a.qualities.size + " " + a.qualities.get(0) + " " + a.qualities.get(9))
                    var u = bf.alignments.get(1)
                    println(u.name + " " + u.flag + " " + u.refId + " " + u.pos + " " + u.mapq)
                    println(u.cigar)
                    println(u.sequence)
                    println(u.qualities.get(0))
                    try {
                        readBam("%s", 1048576)
                    } catch (String e) {
                        println(e.contains("BAM001"))
                    }
                    try {
                        readBam("%s", 1048576)
                    } catch (String e) {
                        println(e.contains("BAM002"))
                    }
                }
                """.formatted(bam, bad, trunc);
    }

    private static final String EXPECTED = String.join("\n", "1", "chr1", "2",
            "r1 16 0 100 60", "5M2I3M", "ACGTNACGTN", "10 30 31",
            "r2 4 -1 0 0", "", "TGCA", "-1", "true", "true");

    @Test
    void bamReaderOnJvm() throws Exception {
        String probe = probe();
        Path root = tmp.resolve("bam-jvm");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), probe);
        Path out = root.resolve("out");
        copyLibrary(root.resolve("kof-install/lib/kof-libs"));
        String previous = System.getProperty("kof.install.dir");
        System.setProperty("kof.install.dir", root.resolve("kof-install").toString());
        try {
            CompilationResult r = driver.compile(root.resolve("Main.kf"), out, Target.JVM);
            assertTrue(r.success(), () -> "compile: " + r.diagnostics().getDiagnostics());
            var stdout = new ByteArrayOutputStream();
            var previousOut = System.out;
            try {
                System.setOut(new java.io.PrintStream(stdout, true, StandardCharsets.UTF_8));
                try (var loader = new java.net.URLClassLoader(
                        new java.net.URL[]{out.toUri().toURL()}, getClass().getClassLoader())) {
                    Class.forName("Default.Main", true, loader)
                            .getMethod("main", String[].class)
                            .invoke(null, (Object) new String[0]);
                }
            } finally {
                System.setOut(previousOut);
            }
            assertEquals(EXPECTED, stdout.toString(StandardCharsets.UTF_8).strip());
        } finally {
            if (previous == null) System.clearProperty("kof.install.dir");
            else System.setProperty("kof.install.dir", previous);
        }
    }

    @Test
    void bamReaderOnScript() throws Exception {
        String probe = probe();
        Path root = tmp.resolve("bam-script");
        Files.createDirectories(root);
        Files.writeString(root.resolve("Main.kf"), probe);
        copyLibrary(root.resolve("kof-install/lib/kof-libs"));
        String previous = System.getProperty("kof.install.dir");
        System.setProperty("kof.install.dir", root.resolve("kof-install").toString());
        try {
            KofInterpreter.Result result = driver.interpret(List.of(root.resolve("Main.kf")),
                    root, new String[0]);
            assertEquals(0, result.exitCode(), "script: " + result.stdout() + result.stderr());
            assertEquals(EXPECTED, result.stdout().strip());
        } finally {
            if (previous == null) System.clearProperty("kof.install.dir");
            else System.setProperty("kof.install.dir", previous);
        }
    }
}
