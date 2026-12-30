package dev.kof.compiler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Shared PEM/keytool/HTTPS helpers for the TLS E2E batteries
 * ({@code KofWebTlsTest}, {@code KofWebTlsHostBindTest}, {@code KofWebTlsJsE2ETest}).
 * Test harness only: one home for the cert generator, the trust-all HTTPS
 * client and the loopback-bind assertion, so each test class carries its
 * scenarios instead of its own copies.
 */
final class TlsTestSupport {

    private TlsTestSupport() {}

    record PemPair(String certPem, String keyPem) {}

    /** Generates a self-signed cert/key PEM pair (PKCS#8) via keytool+JDK. */
    static PemPair generatePem(Path dir) throws Exception {
        Path ks = dir.resolve("test.p12");
        Process p = new ProcessBuilder("keytool", "-genkeypair", "-alias", "kof",
                "-keyalg", "RSA", "-keysize", "2048", "-validity", "365",
                "-dname", "CN=localhost,OU=Kof,O=Kof,L=Test,ST=Test,C=US",
                "-ext", "SAN=IP:127.0.0.1,DNS:localhost",
                "-keystore", ks.toString(), "-storepass", "changeit",
                "-keypass", "changeit", "-storetype", "PKCS12", "-noprompt")
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), "keytool falhou: " + out);
        java.security.KeyStore store = java.security.KeyStore.getInstance("PKCS12");
        try (var in = java.nio.file.Files.newInputStream(ks)) {
            store.load(in, "changeit".toCharArray());
        }
        java.security.PrivateKey key = (java.security.PrivateKey)
                store.getKey("kof", "changeit".toCharArray());
        java.security.cert.Certificate cert = store.getCertificate("kof");
        return new PemPair(
                "-----BEGIN CERTIFICATE-----\n" + mime(cert.getEncoded()) + "-----END CERTIFICATE-----\n",
                "-----BEGIN PRIVATE KEY-----\n" + mime(key.getEncoded()) + "-----END PRIVATE KEY-----\n");
    }

    /** Generates a self-signed pair with the given hostname's CN/SAN (distinct fingerprint). */
    static PemPair generatePemFor(Path dir, String tag, String host) throws Exception {
        Path ks = dir.resolve("test-" + tag + ".p12");
        Process p = new ProcessBuilder("keytool", "-genkeypair", "-alias", "kof",
                "-keyalg", "RSA", "-keysize", "2048", "-validity", "365",
                "-dname", "CN=" + host + ",OU=Kof,O=Kof,L=Test,ST=Test,C=US",
                "-ext", "SAN=DNS:" + host,
                "-keystore", ks.toString(), "-storepass", "changeit",
                "-keypass", "changeit", "-storetype", "PKCS12", "-noprompt")
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), "keytool falhou: " + out);
        java.security.KeyStore store = java.security.KeyStore.getInstance("PKCS12");
        try (var in = java.nio.file.Files.newInputStream(ks)) {
            store.load(in, "changeit".toCharArray());
        }
        java.security.PrivateKey key = (java.security.PrivateKey)
                store.getKey("kof", "changeit".toCharArray());
        java.security.cert.Certificate cert = store.getCertificate("kof");
        return new PemPair(
                "-----BEGIN CERTIFICATE-----\n" + mime(cert.getEncoded()) + "-----END CERTIFICATE-----\n",
                "-----BEGIN PRIVATE KEY-----\n" + mime(key.getEncoded()) + "-----END PRIVATE KEY-----\n");
    }

    static String mime(byte[] der) {
        return java.util.Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(der) + "\n";
    }

    /** Escapes a PEM into a Kof String literal (same line, \n). */
    static String kofLiteral(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    static int freePort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0)) {
            return probe.getLocalPort();
        }
    }

    static String httpsRequest(int port, String raw) throws IOException {
        return httpsRequestTo("localhost", port, raw);
    }

    static String httpsRequestTo(String host, int port, String raw) throws IOException {
        javax.net.ssl.SSLSocketFactory factory = TlsTrustAllSupport.insecureFactory();
        try (javax.net.ssl.SSLSocket socket = (javax.net.ssl.SSLSocket) factory.createSocket(host, port)) {
            socket.setSoTimeout(5000);
            socket.startHandshake();
            OutputStream out = socket.getOutputStream();
            out.write(raw.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return TestServerFixture.readResponse(socket.getInputStream());
        }
    }

    /** A loopback-only server refuses a connection to any non-loopback IPv4 address of this host. */
    static void assertNotReachableFromOtherInterfaces(int port) throws IOException {
        for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!nic.isUp() || nic.isLoopback()) continue;
            for (InetAddress a : Collections.list(nic.getInetAddresses())) {
                if (!(a instanceof Inet4Address)) continue;
                assertThrows(IOException.class, () -> {
                    try (Socket s = new Socket()) {
                        s.connect(new InetSocketAddress(a, port), 2000);
                    }
                }, "the server must not answer on " + a.getHostAddress());
            }
        }
    }

    static String bodyOf(String rawResponse) {
        int idx = rawResponse.indexOf("\r\n\r\n");
        return idx >= 0 ? rawResponse.substring(idx + 4) : rawResponse;
    }

    /** Opens a TLS handshake with the given SNI host and returns the SHA-256 of the served cert. */
    static String servedFingerprint(int port, String sniHost) throws Exception {
        javax.net.ssl.SSLSocketFactory factory = TlsTrustAllSupport.insecureFactory();
        try (Socket plain = new Socket("127.0.0.1", port);
             javax.net.ssl.SSLSocket socket =
                     (javax.net.ssl.SSLSocket) factory.createSocket(plain, "127.0.0.1", port, true)) {
            socket.setSoTimeout(5000);
            if (sniHost != null) {
                javax.net.ssl.SNIHostName name = new javax.net.ssl.SNIHostName(sniHost);
                javax.net.ssl.SSLParameters p = socket.getSSLParameters();
                p.setServerNames(java.util.List.of(name));
                socket.setSSLParameters(p); // getSSLParameters() returns a COPY — mutate the copy, set it back
            }
            socket.startHandshake();
            java.security.cert.Certificate c = socket.getSession().getPeerCertificates()[0];
            return java.util.HexFormat.of().formatHex(
                    java.security.MessageDigest.getInstance("SHA-256").digest(c.getEncoded()));
        }
    }

    static String fingerprintOf(Path tempDir, PemPair pem) throws Exception {
        byte[] der = java.util.Base64.getMimeDecoder().decode(
                pem.certPem().replace("-----BEGIN CERTIFICATE-----", "")
                        .replace("-----END CERTIFICATE-----", ""));
        return java.util.HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(der));
    }
}
