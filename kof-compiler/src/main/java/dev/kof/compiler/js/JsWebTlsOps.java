package dev.kof.compiler.js;

/**
 * Mapa nome-do-runtime → helper JS das faces TLS do servidor KofJS (A6/#1159):
 * self-signed, PEM, SNI, mTLS e reloadTls. Extraído de {@link JsRuntimeOps}
 * para o gate ≤600 linhas.
 */
final class JsWebTlsOps {

    private JsWebTlsOps() {}

    static String jsFn(String name) {
        return switch (name) {
            case "kof_web_listen_secure" -> "kofWebListenSecure";
            case "kof_web_listen_secure_host" -> "kofWebListenSecureHost";
            case "kof_web_listen_secure_pem" -> "kofWebListenSecurePem";
            case "kof_web_listen_secure_pem_host" -> "kofWebListenSecurePemHost";
            case "kof_web_listen_secure_sni" -> "kofWebListenSecureSni";
            case "kof_web_listen_secure_sni_host" -> "kofWebListenSecureSniHost";
            case "kof_web_listen_secure_mtls" -> "kofWebListenSecureMtls";
            case "kof_web_listen_secure_mtls_host" -> "kofWebListenSecureMtlsHost";
            case "kof_web_reload_tls_pem" -> "kofWebReloadTlsPem";
            case "kof_web_reload_tls_sni" -> "kofWebReloadTlsSni";
            default -> null;
        };
    }
}
