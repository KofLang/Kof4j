package dev.kof.runtime;

import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/**
 * D-JS-WEB-TLS-WS (maintainer 25/12, issue #1158) + A6/#1159: the SSLContext
 * builders and the per-app TLS state for the KofJS web server's TLS face.
 *
 * <p>Mirrors the JVM runtime's builders: the self-signed dev certificate
 * (generated with the JDK's {@code keytool}), the user's own PKCS#8 PEM pair,
 * the SNI multi-cert map ({@code secureHost} list), mutual TLS (client CA
 * required) and the atomic {@code reloadTls} swap (a failed reload keeps the
 * old state and reports WEB007). The GraalJS runtime reaches these through
 * {@code Java.type('dev.kof.runtime.KofJsWebTls')}.
 */
public final class KofJsWebTls {

    private KofJsWebTls() {}

    /** The per-app TLS state: contexts keyed by SNI host ("" = single cert). */
    static final class Config {
        final Map<String, SSLContext> contexts;
        final String defaultHost;
        final boolean needClientAuth;

        Config(Map<String, SSLContext> contexts, String defaultHost, boolean needClientAuth) {
            this.contexts = contexts;
            this.defaultHost = defaultHost;
            this.needClientAuth = needClientAuth;
        }

        boolean sni() {
            return !contexts.containsKey("");
        }
    }

    private static final ConcurrentHashMap<String, AtomicReference<Config>> HOLDERS =
            new ConcurrentHashMap<>();

    /** Publishes the state for {@code appId}; the JS runtime calls this before start. */
    public static Config install(String appId, Config config) {
        if (appId != null) HOLDERS.put(appId, new AtomicReference<>(config));
        return config;
    }

    static AtomicReference<Config> holderFor(String appId, Config fallback) {
        if (appId == null) return new AtomicReference<>(fallback);
        return HOLDERS.computeIfAbsent(appId, k -> new AtomicReference<>(fallback));
    }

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
            KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
            kmf.init(ks, "changeit".toCharArray());
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(kmf.getKeyManagers(), null, new java.security.SecureRandom());
            return ctx;
        } catch (Exception e) {
            throw new RuntimeException("cannot build the self-signed TLS context: " + e.getMessage(), e);
        }
    }

    /** Context from the user's own PKCS#8 PEM pair. */
    public static Object pem(String certPem, String keyPem) {
        try {
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(keyManagers(certPem, keyPem), null, new java.security.SecureRandom());
            return ctx;
        } catch (Exception e) {
            throw new RuntimeException("cannot build the PEM TLS context: " + e.getMessage(), e);
        }
    }

    public static Config selfSignedConfig() {
        return new Config(Map.of("", (SSLContext) selfSigned()), "", false);
    }

    public static Config pemConfig(String certPem, String keyPem) {
        return new Config(Map.of("", (SSLContext) pem(certPem, keyPem)), "", false);
    }

    /** mTLS context: own PEM pair + a client certificate signed by clientCaPem. */
    public static Config mtlsConfig(String certPem, String keyPem, String clientCaPem) {
        return new Config(Map.of("", contextPemMtls(certPem, keyPem, clientCaPem)), "", true);
    }

    /** SNI map: one context per secureHost(host, certPem, keyPem). */
    public static Config sniConfig(String[] hosts, String[] certs, String[] keys) {
        int n = hosts == null ? 0 : hosts.length;
        if (n == 0) {
            throw new IllegalArgumentException(
                    "listenSecure(port, hosts): at least one secureHost(...) is required (WEB007)");
        }
        if (certs == null || keys == null || certs.length != n || keys.length != n) {
            throw new IllegalArgumentException(
                    "listenSecure(port, hosts): hosts/certs/keys lengths disagree (WEB007)");
        }
        Map<String, SSLContext> contexts = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            String host = hosts[i] == null ? "" : hosts[i].trim().toLowerCase(Locale.ROOT);
            if (host.isEmpty()) {
                throw new IllegalArgumentException(
                        "listenSecure(port, hosts): host name is empty at index " + i + " (WEB007)");
            }
            if (contexts.containsKey(host)) {
                throw new IllegalArgumentException(
                        "listenSecure(port, hosts): duplicate host '" + host + "' (WEB007)");
            }
            contexts.put(host, (SSLContext) pem(certs[i], keys[i]));
        }
        return new Config(Collections.unmodifiableMap(contexts),
                contexts.keySet().iterator().next(), false);
    }

    /** Atomic single-cert swap; a failure keeps the old state and reports WEB007. */
    public static void reloadPem(String appId, String certPem, String keyPem) {
        AtomicReference<Config> ref = HOLDERS.get(appId);
        if (ref == null || ref.get() == null) {
            throw new RuntimeException(
                    "WEB007: reloadTls on a non-TLS app — listenSecure(certPem, keyPem) first");
        }
        try {
            SSLContext ctx = (SSLContext) pem(certPem, keyPem);
            Config old = ref.get();
            ref.set(new Config(Map.of("", ctx), "", old != null && old.needClientAuth));
        } catch (RuntimeException e) {
            throw new RuntimeException(
                    "WEB007: TLS reload failed — the old certificate keeps serving: " + e.getMessage(), e);
        }
    }

    /** Atomic SNI map swap; a failure keeps the old map and reports WEB007. */
    public static void reloadSni(String appId, String[] hosts, String[] certs, String[] keys) {
        AtomicReference<Config> ref = HOLDERS.get(appId);
        if (ref == null || ref.get() == null) {
            throw new RuntimeException(
                    "WEB007: reloadTls on a non-TLS app — listenSecure(hosts) first");
        }
        int n = hosts == null ? 0 : hosts.length;
        if (n == 0 || certs == null || keys == null || certs.length != n || keys.length != n) {
            throw new RuntimeException(
                    "WEB007: reloadTls(hosts): hosts/certs/keys lengths disagree");
        }
        Map<String, SSLContext> contexts = new LinkedHashMap<>();
        try {
            for (int i = 0; i < n; i++) {
                String host = hosts[i] == null ? "" : hosts[i].trim().toLowerCase(Locale.ROOT);
                if (host.isEmpty()) {
                    throw new IllegalArgumentException(
                            "reloadTls(hosts): host name is empty at index " + i + " (WEB007)");
                }
                if (contexts.containsKey(host)) {
                    throw new IllegalArgumentException(
                            "reloadTls(hosts): duplicate host '" + host + "' (WEB007)");
                }
                contexts.put(host, (SSLContext) pem(certs[i], keys[i]));
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(
                    "WEB007: TLS reload failed — the old map keeps serving: " + e.getMessage(), e);
        }
        ref.set(new Config(Collections.unmodifiableMap(contexts),
                contexts.keySet().iterator().next(), false));
    }

    private static SSLContext contextPemMtls(String certPem, String keyPem, String clientCaPem) {
        try {
            KeyStore ts = KeyStore.getInstance(KeyStore.getDefaultType());
            ts.load(null, null);
            X509Certificate[] cas = pemCerts(clientCaPem);
            for (int i = 0; i < cas.length; i++) ts.setCertificateEntry("ca" + i, cas[i]);
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(
                    TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ts);
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(keyManagers(certPem, keyPem), tmf.getTrustManagers(),
                    new java.security.SecureRandom());
            return ctx;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("cannot build the mTLS context: " + e.getMessage(), e);
        }
    }

    private static X509Certificate[] pemCerts(String pem) throws Exception {
        java.util.Collection<? extends java.security.cert.Certificate> cols =
                java.security.cert.CertificateFactory.getInstance("X.509")
                        .generateCertificates(new java.io.ByteArrayInputStream(
                                pem.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        java.util.List<X509Certificate> out = new java.util.ArrayList<>();
        for (java.security.cert.Certificate c : cols) {
            if (c instanceof X509Certificate x) out.add(x);
        }
        if (out.isEmpty()) {
            throw new IllegalArgumentException(
                    "mTLS: clientCaPem has no X.509 certificate (WEB007)");
        }
        return out.toArray(new X509Certificate[0]);
    }

    private static KeyManager[] keyManagers(String certPem, String keyPem) throws Exception {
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
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        ks.setKeyEntry("kof", key, "changeit".toCharArray(),
                new java.security.cert.Certificate[]{cert});
        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(ks, "changeit".toCharArray());
        return kmf.getKeyManagers();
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
