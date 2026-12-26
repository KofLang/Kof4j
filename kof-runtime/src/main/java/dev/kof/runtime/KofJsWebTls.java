package dev.kof.runtime;

import java.security.cert.X509Certificate;

/**
 * D-JS-WEB-TLS-WS (maintainer 25/12, issue #1158): the SSLContext builders
 * for the KofJS web server's TLS face ({@code app.listenSecure}).
 *
 * <p>Mirrors the JVM runtime's two builders: the self-signed dev certificate
 * (generated with the JDK's {@code keytool}, the same invocation the JVM
 * runtime uses) and the user's own PKCS#8 PEM pair (the same parse the JVM
 * {@code kof_web_ssl_context_pem} does). The GraalJS runtime reaches these
 * through {@code Java.type('dev.kof.runtime.KofJsWebTls')}.
 */
public final class KofJsWebTls {

    private KofJsWebTls() {}

    /** Self-signed dev context (CN=localhost, SAN 127.0.0.1/localhost). */
    public static Object selfSigned() {
        try {
            String ksPath = System.getProperty("java.io.tmpdir") + "/kof-js-tls-" + System.nanoTime() + ".jks";
            // Absolute keytool from the running JDK (java.home), never a
            // PATH-resolved bare name (CodeQL #1229 java/relative-path-command).
            String keytool = java.nio.file.Path.of(System.getProperty("java.home"), "bin", "keytool").toString();
            Process p = new ProcessBuilder(keytool, "-genkeypair", "-alias", "kof", "-keyalg", "RSA",
                    "-keysize", "2048", "-validity", "365",
                    "-dname", "CN=localhost, OU=Kof, O=Kof, L=Test, ST=Test, C=US",
                    "-ext", "SAN=IP:127.0.0.1,DNS:localhost", "-keystore", ksPath,
                    "-storepass", "changeit", "-keypass", "changeit", "-storetype", "JKS", "-noprompt")
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            int ec = p.waitFor();
            if (ec != 0) throw new RuntimeException("keytool failed: " + out);
            java.security.KeyStore ks = java.security.KeyStore.getInstance("JKS");
            try (java.io.FileInputStream fis = new java.io.FileInputStream(ksPath)) {
                ks.load(fis, "changeit".toCharArray());
            }
            javax.net.ssl.KeyManagerFactory kmf = javax.net.ssl.KeyManagerFactory.getInstance("SunX509");
            kmf.init(ks, "changeit".toCharArray());
            javax.net.ssl.SSLContext ctx = javax.net.ssl.SSLContext.getInstance("TLS");
            ctx.init(kmf.getKeyManagers(), null, new java.security.SecureRandom());
            return ctx;
        } catch (Exception e) {
            throw new RuntimeException("cannot build the self-signed TLS context: " + e.getMessage(), e);
        }
    }

    /** Context from the user's own PKCS#8 PEM pair. */
    public static Object pem(String certPem, String keyPem) {
        try {
            byte[] certDer = java.util.Base64.getMimeDecoder().decode(pemBody(certPem, "CERTIFICATE"));
            X509Certificate cert = (X509Certificate) java.security.cert.CertificateFactory
                    .getInstance("X.509").generateCertificate(new java.io.ByteArrayInputStream(certDer));
            byte[] keyDer = java.util.Base64.getMimeDecoder().decode(pemBody(keyPem, "PRIVATE KEY"));
            java.security.spec.PKCS8EncodedKeySpec spec =
                    new java.security.spec.PKCS8EncodedKeySpec(keyDer);
            java.security.PrivateKey key = null;
            for (String alg : new String[]{"RSA", "EC", "DSA"}) {
                try {
                    key = java.security.KeyFactory.getInstance(alg).generatePrivate(spec);
                    break;
                } catch (Exception ignored) {
                }
            }
            if (key == null) {
                throw new IllegalArgumentException("unsupported PKCS#8 private key (tried RSA/EC/DSA)");
            }
            java.security.KeyStore ks = java.security.KeyStore.getInstance("PKCS12");
            ks.load(null, null);
            ks.setKeyEntry("kof", key, "changeit".toCharArray(),
                    new java.security.cert.Certificate[]{cert});
            javax.net.ssl.KeyManagerFactory kmf = javax.net.ssl.KeyManagerFactory.getInstance("SunX509");
            kmf.init(ks, "changeit".toCharArray());
            javax.net.ssl.SSLContext ctx = javax.net.ssl.SSLContext.getInstance("TLS");
            ctx.init(kmf.getKeyManagers(), null, new java.security.SecureRandom());
            return ctx;
        } catch (Exception e) {
            throw new RuntimeException("cannot build the PEM TLS context: " + e.getMessage(), e);
        }
    }

    private static String pemBody(String pem, String label) {
        String begin = "-----BEGIN " + label + "-----";
        String end = "-----END " + label + "-----";
        int b = pem.indexOf(begin);
        int e = pem.indexOf(end);
        if (b < 0 || e < 0 || e <= b) {
            throw new IllegalArgumentException("not a " + label + " PEM block");
        }
        return pem.substring(b + begin.length(), e);
    }
}
