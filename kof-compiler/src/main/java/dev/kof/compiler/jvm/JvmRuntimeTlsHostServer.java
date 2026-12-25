package dev.kof.compiler.jvm;

/**
 * Host-bound TLS listen faces (#1239): mirrors {@code listen(host, port)}
 * (#1114) for {@code listenSecure}, so a TLS server can bind one interface
 * (for example {@code 127.0.0.1}) instead of always binding {@code 0.0.0.0}.
 * The existing wildcard faces in {@link JvmRuntimeTlsServer} stay untouched
 * (additive compatibility): {@code listenSecure(host, port)},
 * {@code listenSecure(host, port, certPem, keyPem)} and
 * {@code listenSecure(host, port, listOf(secureHost(...), ...))}.
 */
public final class JvmRuntimeTlsHostServer {

    private JvmRuntimeTlsHostServer() {}

    static String source() {
        return """
                private static java.net.InetAddress kof_web_tls_bind_address(String host) {
                    String h = host == null ? "" : host.trim();
                    if (h.isEmpty()) {
                        throw new IllegalArgumentException(
                                "listenSecure(host, ...): bind host is empty (WEB007)");
                    }
                    try {
                        return java.net.InetAddress.getByName(h);
                    } catch (java.net.UnknownHostException e) {
                        throw new IllegalArgumentException(
                                "listenSecure(host, ...): invalid bind host '" + h + "' (WEB007)");
                    }
                }

                private static void kof_web_tls_serve_bound(String appId, WebApp app,
                        java.net.ServerSocket ss, boolean sni) {
                    app.serverSocket = ss;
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
                                        tlsHolder(aid), sni);
                                if (tls != null) kof_web_handle(app, tls);
                            });
                        } catch (java.io.IOException e) {
                            if (!app.running) break;
                        }
                    }
                }

                public static void kof_web_listen_secure_host(String appId, String host, int port) {
                    WebApp app = kof_web_app(appId);
                    if (app.serverSocket != null) {
                        throw new IllegalStateException("app already listening: " + appId);
                    }
                    java.net.InetAddress bindAddr = kof_web_tls_bind_address(host);
                    try {
                        javax.net.ssl.SSLContext ctx = kof_web_ssl_context();
                        javax.net.ssl.SSLServerSocketFactory ssf = ctx.getServerSocketFactory();
                        javax.net.ssl.SSLServerSocket ss = (javax.net.ssl.SSLServerSocket)
                                ssf.createServerSocket(port, 64, bindAddr);
                        ss.setNeedClientAuth(false);
                        app.serverSocket = ss;
                    } catch (Exception e) {
                        throw new RuntimeException("cannot bind TLS " + host + ":" + port
                                + ": " + e.getMessage(), e);
                    }
                    app.running = true;
                    kof_web_warn_security_default(app);
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> kof_web_close(appId)));
                    while (app.running) {
                        try {
                            java.net.Socket client = app.serverSocket.accept();
                            client.setSoTimeout(15000);
                            Thread.startVirtualThread(() -> kof_web_handle(app, client));
                        } catch (java.io.IOException e) {
                            if (!app.running) break;
                        }
                    }
                }

                public static void kof_web_listen_secure_pem_host(String appId, String host, int port,
                        String certPem, String keyPem) {
                    WebApp app = kof_web_app(appId);
                    if (app.serverSocket != null) {
                        throw new IllegalStateException("app already listening: " + appId);
                    }
                    java.net.InetAddress bindAddr = kof_web_tls_bind_address(host);
                    try {
                        tlsHolder(appId).set(new TlsState(
                                java.util.Map.of("", kof_web_ssl_context_pem(certPem, keyPem)), ""));
                        kof_web_tls_serve_bound(appId, app,
                                new java.net.ServerSocket(port, 64, bindAddr), false);
                    } catch (IllegalArgumentException e) {
                        throw e;
                    } catch (Exception e) {
                        throw new RuntimeException("cannot bind TLS " + host + ":" + port
                                + ": " + e.getMessage(), e);
                    }
                }

                public static void kof_web_listen_secure_sni_host(String appId, String host, int port,
                        String[] hosts, String[] certs, String[] keys) {
                    WebApp app = kof_web_app(appId);
                    if (app.serverSocket != null) {
                        throw new IllegalStateException("app already listening: " + appId);
                    }
                    java.net.InetAddress bindAddr = kof_web_tls_bind_address(host);
                    int n = hosts == null ? 0 : hosts.length;
                    if (n == 0) {
                        throw new IllegalArgumentException(
                                "listenSecure(host, port, hosts): at least one secureHost(...) is required (WEB007)");
                    }
                    if (certs == null || keys == null || certs.length != n || keys.length != n) {
                        throw new IllegalArgumentException(
                                "listenSecure(host, port, hosts): hosts/certs/keys lengths disagree (WEB007)");
                    }
                    java.util.Map<String, javax.net.ssl.SSLContext> contexts = new java.util.LinkedHashMap<>();
                    try {
                        for (int i = 0; i < n; i++) {
                            String name = hosts[i] == null ? "" : hosts[i].trim().toLowerCase(java.util.Locale.ROOT);
                            if (name.isEmpty()) {
                                throw new IllegalArgumentException(
                                        "listenSecure(host, port, hosts): host name is empty at index " + i + " (WEB007)");
                            }
                            if (contexts.containsKey(name)) {
                                throw new IllegalArgumentException(
                                        "listenSecure(host, port, hosts): duplicate host '" + name + "' (WEB007)");
                            }
                            contexts.put(name, kof_web_ssl_context_pem(certs[i], keys[i]));
                        }
                        tlsHolder(appId).set(new TlsState(
                                java.util.Collections.unmodifiableMap(contexts),
                                contexts.keySet().iterator().next()));
                        kof_web_tls_serve_bound(appId, app,
                                new java.net.ServerSocket(port, 64, bindAddr), true);
                    } catch (IllegalArgumentException e) {
                        throw e;
                    } catch (Exception e) {
                        throw new RuntimeException("cannot bind TLS " + host + ":" + port
                                + ": " + e.getMessage(), e);
                    }
                }
        """;
    }
}
