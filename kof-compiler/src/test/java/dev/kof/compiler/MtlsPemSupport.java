package dev.kof.compiler;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.List;

/**
 * #1239 item 2: a small PEM/keystore builder for the mTLS E2E — a test CA
 * (keytool), a server cert and a client cert signed by that CA, the CA cert
 * PEM (the {@code clientCaPem}) and the client's SSLContext (cert + key, trust
 * all servers). Test harness only.
 */
final class MtlsPemSupport {

    private MtlsPemSupport() {}

    record Mtls(String serverCertPem, String serverKeyPem, String clientCaPem,
                javax.net.ssl.SSLContext clientContext) {}

    private static String run(Path dir, String... args) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add("keytool");
        cmd.addAll(List.of(args));
        Process p = new ProcessBuilder(cmd).directory(dir.toFile())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.waitFor() != 0) {
            throw new IllegalStateException("keytool failed: " + String.join(" ", cmd) + "\n" + out);
        }
        return out;
    }

    static Mtls build(Path dir) throws Exception {
        Files.createDirectories(dir);
        String pass = "changeit";
        Path caKs = dir.resolve("ca.p12");
        Path caCer = dir.resolve("ca.cer");
        Path srvKs = dir.resolve("srv.p12");
        Path srvCer = dir.resolve("srv.cer");
        Path cliKs = dir.resolve("cli.p12");
        Path cliCer = dir.resolve("cli.cer");

        // CA
        run(dir, "-genkeypair", "-alias", "ca", "-keyalg", "RSA", "-keysize", "2048",
                "-validity", "365", "-dname", "CN=KofTestCA,O=Kof,C=US",
                "-ext", "bc:c=ca:true", "-keystore", caKs.toString(),
                "-storepass", pass, "-keypass", pass, "-storetype", "PKCS12", "-noprompt");
        run(dir, "-exportcert", "-alias", "ca", "-keystore", caKs.toString(),
                "-storepass", pass, "-file", caCer.toString());

        // server key + CSR -> CA signs
        run(dir, "-genkeypair", "-alias", "srv", "-keyalg", "RSA", "-keysize", "2048",
                "-validity", "365", "-dname", "CN=localhost,O=Kof,C=US",
                "-keystore", srvKs.toString(), "-storepass", pass, "-keypass", pass,
                "-storetype", "PKCS12", "-noprompt");
        Path srvCsr = dir.resolve("srv.csr");
        run(dir, "-certreq", "-alias", "srv", "-keystore", srvKs.toString(),
                "-storepass", pass, "-file", srvCsr.toString());
        Path srvSigned = dir.resolve("srv-signed.cer");
        run(dir, "-gencert", "-alias", "ca", "-keystore", caKs.toString(), "-storepass", pass,
                "-infile", srvCsr.toString(), "-outfile", srvSigned.toString(),
                "-ext", "SAN=IP:127.0.0.1,DNS:localhost", "-validity", "365");
        run(dir, "-importcert", "-alias", "ca", "-file", caCer.toString(),
                "-keystore", srvKs.toString(), "-storepass", pass, "-noprompt");
        run(dir, "-importcert", "-alias", "srv", "-file", srvSigned.toString(),
                "-keystore", srvKs.toString(), "-storepass", pass, "-noprompt");

        // client key + CSR -> CA signs (CN=client)
        run(dir, "-genkeypair", "-alias", "cli", "-keyalg", "RSA", "-keysize", "2048",
                "-validity", "365", "-dname", "CN=kof-client,O=Kof,C=US",
                "-keystore", cliKs.toString(), "-storepass", pass, "-keypass", pass,
                "-storetype", "PKCS12", "-noprompt");
        Path cliCsr = dir.resolve("cli.csr");
        run(dir, "-certreq", "-alias", "cli", "-keystore", cliKs.toString(),
                "-storepass", pass, "-file", cliCsr.toString());
        Path cliSigned = dir.resolve("cli-signed.cer");
        run(dir, "-gencert", "-alias", "ca", "-keystore", caKs.toString(), "-storepass", pass,
                "-infile", cliCsr.toString(), "-outfile", cliSigned.toString(),
                "-validity", "365");
        run(dir, "-importcert", "-alias", "ca", "-file", caCer.toString(),
                "-keystore", cliKs.toString(), "-storepass", pass, "-noprompt");
        run(dir, "-importcert", "-alias", "cli", "-file", cliSigned.toString(),
                "-keystore", cliKs.toString(), "-storepass", pass, "-noprompt");

        // server cert chain + key PEM
        KeyStore srvStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(srvKs)) { srvStore.load(in, pass.toCharArray()); }
        StringBuilder chainPem = new StringBuilder();
        for (Certificate c : srvStore.getCertificateChain("srv")) {
            chainPem.append("-----BEGIN CERTIFICATE-----\n").append(mime(c.getEncoded()))
                    .append("-----END CERTIFICATE-----\n");
        }
        PrivateKey srvKey = (PrivateKey) srvStore.getKey("srv", pass.toCharArray());
        String srvKeyPem = "-----BEGIN PRIVATE KEY-----\n" + mime(srvKey.getEncoded())
                + "-----END PRIVATE KEY-----\n";
        String caPem = "-----BEGIN CERTIFICATE-----\n"
                + mime(Files.readAllBytes(caCer)) + "-----END CERTIFICATE-----\n";

        // client SSLContext: client cert/key + trust-all (test client)
        javax.net.ssl.KeyManagerFactory kmf =
                javax.net.ssl.KeyManagerFactory.getInstance("SunX509");
        kmf.init(cliStore(cliKs, pass), pass.toCharArray());
        javax.net.ssl.SSLContext clientCtx = javax.net.ssl.SSLContext.getInstance("TLS");
        clientCtx.init(kmf.getKeyManagers(), new javax.net.ssl.TrustManager[]{
                new javax.net.ssl.X509TrustManager() {
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return new java.security.cert.X509Certificate[0];
                    }
                    public void checkClientTrusted(java.security.cert.X509Certificate[] c, String a) {}
                    public void checkServerTrusted(java.security.cert.X509Certificate[] c, String a) {}
                }}, new java.security.SecureRandom());

        return new Mtls(chainPem.toString(), srvKeyPem, caPem, clientCtx);
    }

    private static KeyStore cliStore(Path cliKs, String pass) throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(cliKs)) { ks.load(in, pass.toCharArray()); }
        return ks;
    }

    private static String mime(byte[] der) {
        return java.util.Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(der) + "\n";
    }

    static String kofLiteral(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
