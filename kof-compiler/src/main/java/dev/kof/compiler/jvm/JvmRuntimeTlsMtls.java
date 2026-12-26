package dev.kof.compiler.jvm;

/**
 * #1239 item 2: mutual TLS (mTLS) for the JVM web server — an ADDITIVE face
 * ({@code app.listenSecureMtls(...)}) alongside the existing listenSecure
 * faces. The server presents its own cert/key AND requires a client
 * certificate signed by the configured CA ({@code clientCaPem}); a connection
 * without a valid client cert fails the handshake (never served). The
 * context is built with a TrustManagerFactory from the CA PEM and the engine
 * sets {@code needClientAuth(true)} (the TlsState flag added for this).
 */
public final class JvmRuntimeTlsMtls {

    private JvmRuntimeTlsMtls() {}

    static String source() {
        return """
                private static java.security.cert.X509Certificate[] kof_web_pem_certs(String pem) throws Exception {
                    // CertificateFactory parses PEM (markers included) natively and
                    // reads every CERTIFICATE block of a chain/CA bundle.
                    java.util.Collection<? extends java.security.cert.Certificate> cols =
                            java.security.cert.CertificateFactory.getInstance("X.509")
                                    .generateCertificates(new java.io.ByteArrayInputStream(
                                            pem.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                    java.util.List<java.security.cert.X509Certificate> out = new java.util.ArrayList<>();
                    for (java.security.cert.Certificate c : cols) {
                        if (c instanceof java.security.cert.X509Certificate x) out.add(x);
                    }
                    if (out.isEmpty()) {
                        throw new IllegalArgumentException("mTLS: clientCaPem has no X.509 certificate (WEB007)");
                    }
                    return out.toArray(new java.security.cert.X509Certificate[0]);
                }

                private static javax.net.ssl.SSLContext kof_web_ssl_context_pem_mtls(
                        String certPem, String keyPem, String clientCaPem) throws Exception {
                    // trust: the CA(s) from clientCaPem — a client cert must chain to them
                    java.security.KeyStore ts = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType());
                    ts.load(null, null);
                    java.security.cert.X509Certificate[] cas = kof_web_pem_certs(clientCaPem);
                    for (int i = 0; i < cas.length; i++) ts.setCertificateEntry("ca" + i, cas[i]);
                    javax.net.ssl.TrustManagerFactory tmf =
                            javax.net.ssl.TrustManagerFactory.getInstance(javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm());
                    tmf.init(ts);
                    byte[] keyDer = java.util.Base64.getMimeDecoder().decode(kof_web_pem_body(keyPem, "PRIVATE KEY"));
                    java.security.spec.PKCS8EncodedKeySpec spec = new java.security.spec.PKCS8EncodedKeySpec(keyDer);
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
                    java.security.cert.X509Certificate[] chain = kof_web_pem_certs(certPem);
                    java.security.KeyStore ks = java.security.KeyStore.getInstance("PKCS12");
                    ks.load(null, null);
                    ks.setKeyEntry("kof", key, "changeit".toCharArray(), chain);
                    javax.net.ssl.KeyManagerFactory kmf =
                            javax.net.ssl.KeyManagerFactory.getInstance("SunX509");
                    kmf.init(ks, "changeit".toCharArray());
                    javax.net.ssl.SSLContext ctx = javax.net.ssl.SSLContext.getInstance("TLS");
                    ctx.init(kmf.getKeyManagers(), tmf.getTrustManagers(), new java.security.SecureRandom());
                    return ctx;
                }

                public static void kof_web_listen_secure_mtls(String appId, int port,
                        String certPem, String keyPem, String clientCaPem) {
                    kof_web_listen_secure_mtls_impl(appId, "0.0.0.0", port, certPem, keyPem, clientCaPem);
                }

                public static void kof_web_listen_secure_mtls_host(String appId, String host, int port,
                        String certPem, String keyPem, String clientCaPem) {
                    kof_web_listen_secure_mtls_impl(appId, host, port, certPem, keyPem, clientCaPem);
                }

                private static void kof_web_listen_secure_mtls_impl(String appId, String host, int port,
                        String certPem, String keyPem, String clientCaPem) {
                    WebApp app = kof_web_app(appId);
                    if (app.serverSocket != null) {
                        throw new IllegalStateException("app already listening: " + appId);
                    }
                    java.net.InetAddress bindAddr = kof_web_tls_bind_address(host);
                    try {
                        tlsHolder(appId).set(new TlsState(
                                java.util.Map.of("", kof_web_ssl_context_pem_mtls(certPem, keyPem, clientCaPem)),
                                "", true));
                        app.serverSocket = new java.net.ServerSocket(port, 64, bindAddr);
                    } catch (IllegalArgumentException e) {
                        throw e;
                    } catch (Exception e) {
                        throw new RuntimeException("cannot bind mTLS " + host + ":" + port
                                + ": " + e.getMessage(), e);
                    }
                    app.running = true;
                    kof_web_warn_security_default(app);
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> kof_web_close(appId)));
                    final String aid = appId;
                    while (app.running) {
                        try {
                            java.net.Socket client = app.serverSocket.accept();
                            client.setSoTimeout(15000);
                            Thread.startVirtualThread(() -> {
                                java.net.Socket tls = kof_web_tls_handshake(client,
                                        tlsHolder(aid), false);
                                if (tls != null) kof_web_handle(app, tls);
                            });
                        } catch (java.io.IOException e) {
                            if (!app.running) break;
                        }
                    }
                }
        """;
    }
}
