package dev.kof.compiler.js;

/**
 * kof-runtime.mjs — WebSocket no host GraalJS (issue #1158, D-JS-WEB-TLS-WS).
 * Concatenado ao bloco "ui-web" (mesmo escopo de módulo de JsRuntimeUiWeb,
 * padrão SSE): {@code kofWebWsRoute} registra a rota WS embrulhada ({@code __ws});
 * o handshake RFC 6455 e o codec de frames vivem no host Java
 * ({@code KofJsWebServer}/{@code KofJsHttpExchange.wsUpgrade}/
 * {@code KofJsWsConnection}); o pump JS (single-thread) despacha os eventos
 * TEXT/close da fila {@code kofWebWsEvents}.
 */
public final class JsRuntimeUiWebWs {
    private JsRuntimeUiWebWs() {
    }

    // §176: método (não literal constante) — evita inlining nos consumidores.
    static String uiWebWsRuntime() {
        return """
            // ── WebSocket no host GraalJS (#1158, D-JS-WEB-TLS-WS) ──
            let kofWebWsEvents = null;
            let kofWebWsConn = null;
            let kofWebWsMessageText = null;
            const kofWebWsConns = new Map();
            const kofWebWsReqs = new Map();

            function kofWebWsAttach(conn, handler, req) {
                const id = conn.getId();
                kofWebWsConns.set(id, handler);
                kofWebWsReqs.set(id, req);
            }

            function kofWebWsDispatch(ev) {
                const conn = ev.getConnection();
                const id = conn.getId();
                const text = ev.getText();
                if (text === null) {
                    kofWebWsConns.delete(id);
                    kofWebWsReqs.delete(id);
                    return;
                }
                const handler = kofWebWsConns.get(id);
                if (handler === undefined) return;
                const savedReq = kofWebRequest;
                const savedConn = kofWebWsConn;
                const savedMsg = kofWebWsMessageText;
                const req = kofWebWsReqs.get(id);
                kofWebRequest = req !== undefined ? req : savedReq;
                kofWebWsConn = conn;
                kofWebWsMessageText = text;
                try {
                    if (typeof handler.invoke === 'function') handler.invoke();
                    else if (typeof handler === 'function') handler();
                } catch (e) {
                    console.log("kof web ws handler error: " + e);
                } finally {
                    kofWebRequest = savedReq;
                    kofWebWsConn = savedConn;
                    kofWebWsMessageText = savedMsg;
                }
            }

            export function kofWebWsRoute(appId, path, handler) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                // idem JVM: route.kind WS, method decorativo (o matching não
                // filtra método p/ WS); o host Java faz o upgrade.
                app.handlers.set("GET:" + path, { __ws: true, handler: handler });
                return 0;
            }

            export function kofWebWsSend(text) {
                if (kofWebWsConn !== null) {
                    kofWebWsConn.sendText(String(text));
                }
            }

            export function kofWebWsMessage() {
                return kofWebWsMessageText === null ? "" : String(kofWebWsMessageText);
            }

            """;
    }
}
