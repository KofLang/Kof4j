package dev.kof.compiler;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A3 (MISSÃO 1.0, 01/01/2027): the frozen 1.0 stdlib contract. Locks the
 * public surface published by {@link StdCatalog} (36 namespaces, 327 members,
 * 319 recorded signatures) with a canonical SHA-256 digest recorded in
 * {@code docs/stdlib/contracts.md} (+pt_BR). Any member addition/removal or
 * signature change changes the digest and fails here until the contract doc
 * and the owning module doc are updated in the same commit.
 */
class StdlibContractTest {

    private static final String FROZEN_SHA256 =
            "838f0b4e46fa9ef88a1cabd225767d64dae29e112c955fc31d37ae07032a4d24";
    private static final int EXPECTED_NAMESPACES = 36;
    private static final int EXPECTED_MEMBERS = 327;
    private static final int EXPECTED_WITH_SIGNATURE = 319;

    private static String canonicalDump() {
        StringBuilder s = new StringBuilder();
        for (String ns : new TreeSet<>(StdCatalog.namespaces())) {
            s.append("[").append(ns).append("]\n");
            for (String mem : StdCatalog.membersOf(ns)) {
                List<String> sigs = StdCatalog.signaturesOf(ns, mem);
                s.append("  ").append(mem).append(" : ")
                        .append(sigs.isEmpty() ? "-" : String.join(" | ", sigs))
                        .append("\n");
            }
        }
        return s.toString();
    }

    @Test
    void stdlibContractDigestIsFrozen() throws Exception {
        String dump = canonicalDump();
        int withSig = 0;
        for (String ns : StdCatalog.namespaces()) {
            for (String mem : StdCatalog.membersOf(ns)) {
                if (!StdCatalog.signaturesOf(ns, mem).isEmpty()) withSig++;
            }
        }
        assertEquals(EXPECTED_NAMESPACES, StdCatalog.namespaces().size(), "namespace count");
        assertEquals(EXPECTED_MEMBERS, dump.lines().filter(l -> l.startsWith("  ")).count(),
                "member count");
        assertEquals(EXPECTED_WITH_SIGNATURE, withSig, "members with a recorded signature");
        String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(dump.getBytes(StandardCharsets.UTF_8)));
        assertEquals(FROZEN_SHA256, sha,
                "stdlib surface changed — update docs/stdlib/contracts(.pt_BR).md + this digest "
                        + "in the same commit (A3 contract freeze)");
    }

    @Test
    void contractDocsRecordTheFrozenSurface() throws Exception {
        for (String rel : List.of("../docs/stdlib/contracts.md", "../docs/stdlib/contracts.pt_BR.md")) {
            String doc = Files.readString(Path.of(rel));
            assertTrue(doc.contains(FROZEN_SHA256), rel + " must record the frozen digest");
            assertTrue(doc.contains("36 namespaces") || doc.contains("36 namespaces / 327")
                    || doc.contains("36 namespaces, 327"), rel + " must record the namespace count");
            assertTrue(doc.contains("327"), rel + " must record the member count");
            assertTrue(doc.contains("319"), rel + " must record the signature count");
            assertTrue(doc.contains("buffer.alloc"), rel + " must name the unsigned-table members");
            assertTrue(doc.contains("image.decode"), rel + " must name the unsigned-table members");
        }
    }
}
