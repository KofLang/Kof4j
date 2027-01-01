package dev.kof.compiler.js;

/** kof-runtime.mjs — web server (WEB001) + timers cooperativos. */
public final class JsRuntimeUiWeb {
    private JsRuntimeUiWeb() {
    }

    // §176: inicializado via método (NÃO literal constante) para que o valor
    // NÃO seja inlined/constant-folded nos consumidores (JsRuntimeSlices). Um
    // `static final` literal embute a string no .class do Slices, e o rebuild
    // incremental não recompila dependentes quando só a fonte-mestre muda —
    // o slice quebrado antigo sobrevive no gerador. getstatic lê o valor vivo.
    static final String UI_WEB_RUNTIME = uiWebRuntime() + JsRuntimeTime.calendarRuntime() + JsRuntimeTime.timeRuntime() + JsRuntimeCron.cronRuntime();

    private static String uiWebRuntime() {
        return """
            // ── Web runtime (WEB001) — GraalJS HttpServer com handler invoke
            // Handler lambda tem metodo invoke(); usamos Value para interop.
            const kofWebApps = new Map();
            let kofWebPort = 8080;
            let kofWebServer = null;
            let kofWebRunning = false;
            // WEB001-T1: fila criada LAZY no primeiro kofWebListen — o slice
            // ui-web é incluído por fallback em programas SEM web e a criação
            // top-level (Java.type) quebraria a execução desses programas.
            let kofWebPending = null;
            // WEB001-T1 (13/09): request corrente p/ os helpers de contexto
            // Kof (param/query/header/body/method/path). GraalJS executa o
            // handler numa thread por dispatch — o HttpServer default roda
            // o handler sequencialmente no dispatcher thread, e o handler
            // Kof roda sincrono dentro dele: contexto corrente e seguro.
            let kofWebRequest = null;

            // ── WEB001-T1: encoder UTF-8 puro JS (interop de INSTÂNCIA Java
            // host não expõe métodos nesta build — statics e Java.to ok) ──
            function kofWebBytesToUtf8(raw) {
                if (raw == null || raw.length === 0) return "";
                const out = [];
                for (let i = 0; i < raw.length; i++) {
                    const b = raw[i] & 0xFF;
                    out.push(b);
                }
                let result = "";
                let i = 0;
                while (i < out.length) {
                    const b = out[i];
                    let cp = 0, len = 0;
                    if (b < 0x80) { cp = b; len = 1; }
                    else if ((b & 0xE0) === 0xC0) { cp = b & 0x1F; len = 2; }
                    else if ((b & 0xF0) === 0xE0) { cp = b & 0x0F; len = 3; }
                    else { cp = b & 0x07; len = 4; }
                    for (let k = 1; k < len && i + k < out.length; k++) cp = (cp << 6) | (out[i + k] & 0x3F);
                    i += len;
                    result += String.fromCodePoint(cp);
                }
                return result;
            }

            function kofWebUtf8Bytes(text) {
                const out = [];
                for (let i = 0; i < text.length; i++) {
                    let c = text.charCodeAt(i);
                    if (c >= 0xD800 && c <= 0xDBFF && i + 1 < text.length) {
                        const c2 = text.charCodeAt(i + 1);
                        if (c2 >= 0xDC00 && c2 <= 0xDFFF) { c = 0x10000 + ((c - 0xD800) << 10) + (c2 - 0xDC00); i++; }
                    }
                    if (c < 0x80) out.push(c);
                    else if (c < 0x800) { out.push(0xC0 | (c >> 6), 0x80 | (c & 63)); }
                    else if (c < 0x10000) { out.push(0xE0 | (c >> 12), 0x80 | ((c >> 6) & 63), 0x80 | (c & 63)); }
                    else { out.push(0xF0 | (c >> 18), 0x80 | ((c >> 12) & 63), 0x80 | ((c >> 6) & 63), 0x80 | (c & 63)); }
                }
                // Java byte is signed: GraalJS refuses the lossy coercion of a
                // JS 128..255 value into byte[] ("Invalid or lossy primitive
                // coercion") — a non-ASCII body (e.g. a UTF-8 em dash) 500d
                // instead of serving. Carry the same byte bits as signed.
                for (let i = 0; i < out.length; i++) {
                    if (out[i] > 127) out[i] -= 256;
                }
                return Java.to(out, "byte[]");
            }
            function kofWebHandleRequest(exchange) {
                const path = exchange.getRequestURI().getPath();
                const method = exchange.getRequestMethod();
                // WEB001-T1 (13/09): match em TODOS os apps registrados — rotas
                // vivem em app.handlers (chave "METHOD:path"), idem JVM dispatch.
                let handler = null;
                let matched = null;
                for (const [, app] of kofWebApps) {
                    if (handler) break;
                    handler = app.handlers.get(method + ":" + path);
                    if (handler) break;
                    // Same rule as the JVM: at the first segment where two matching
                    // routes differ, the literal one wins over the :param one.
                    let bestSegs = null;
                    for (const [key, h] of app.handlers) {
                        const sep = key.indexOf(":");
                        const m = key.slice(0, sep);
                        const r = key.slice(sep + 1);
                        if (m !== method || !r.includes(":")) continue;
                        const rSegs = r.split("/"), pSegs = path.split("/");
                        if (rSegs.length !== pSegs.length) continue;
                        const params = new Map();
                        let ok = true;
                        for (let i = 0; i < rSegs.length; i++) {
                            if (rSegs[i].startsWith(":")) params.set(rSegs[i].slice(1), decodeURIComponent(pSegs[i]));
                            else if (rSegs[i] !== pSegs[i]) { ok = false; break; }
                        }
                        if (!ok) continue;
                        let better = bestSegs === null;
                        for (let i = 0; !better && i < rSegs.length; i++) {
                            const bp = bestSegs[i].startsWith(":"), rp = rSegs[i].startsWith(":");
                            if (bp !== rp) { better = bp; break; }
                        }
                        if (better) { handler = h; matched = params; bestSegs = rSegs; }
                    }
                }
                if (!handler) {
                    if (kofWebServeStatic(exchange, path)) return;
                    exchange.sendResponseHeaders(404, 0);
                    exchange.getResponseBody().close();
                    return;
                }
                // WEB001 SSE (16/09): rotas sse vivem embrulhadas — o wrapper
                // carrega o handler real + flag; matching ignora o método
                // (idem JVM: SSE só responde GET).
                let sseRoute = false;
                let wsRoute = false;
                if (handler && handler.__sse === true) {
                    sseRoute = true;
                    handler = handler.handler;
                } else if (handler && handler.__ws === true) {
                    // #1158 (D-JS-WEB-TLS-WS): rota WS — o upgrade RFC 6455 é
                    // feito pelo host Java (KofJsHttpExchange.wsUpgrade).
                    wsRoute = true;
                    handler = handler.handler;
                }
                try {
                    // WEB001-T1 (13/09): body = stream do request lido inteiro
                    // e decodificado UTF-8 (métodos de instância em objetos
                    // host RECEBIDOS funcionam; a criação new JString() dentro
                    // do JS não expõe membros nesta build — por isso o decoder
                    // puro JS kofWebUtf8Bytes para a resposta).
                    let body = null;
                    {
                        const is = exchange.getRequestBody();
                        const raw = is.readAllBytes();
                        body = kofWebBytesToUtf8(raw);
                        is.close();
                    }
                    kofWebRequest = {
                        method: method,
                        path: path,
                        query: exchange.getRequestURI().getQuery(),
                        headers: exchange.getRequestHeaders(),
                        body: body,
                        // #1110: o endereço TCP do peer (o mesmo dado que o
                        // rate limiter do JVM usa como chave).
                        remoteAddr: exchange.getRemoteAddress().getAddress().getHostAddress(),
                        paramsMap: matched || new Map(),
                        // §265 (JS): status/headerSet DEFERIDOS idem JVM
                        // (KOF_WEB_STATUS/KOF_WEB_HEADERS thread-local) — o
                        // handler faz `return status(201, body)`; o pump aplica
                        // no envio. O desenho antigo (response.status escrevendo
                        // na hora) nunca funcionava: `kofWebRequest` nao tinha o
                        // campo `response`, e o guard engolia a chamada (R6).
                        _status: null,
                        _headerQueue: []
                    };
                    const ctx = {
                        request: {
                            method: method,
                            path: path,
                            query: exchange.getRequestURI().getQuery(),
                            headers: exchange.getRequestHeaders()
                        },
                        body: body,
                        // §265 (JS): response.status/header DEFERIDOS idem
                        // kofWebStatus/kofWebHeaderSet — escrevia na hora e o
                        // pump escrevia DE NOVO (sendResponseHeaders 2x =
                        // erro; o branch `result.status === 'function'` no
                        // pump nunca era casado — o status() real devolvia
                        // String). O handler Kof usa status()/headerSet()
                        // documentados; ctx.response fica consistente.
                        response: {
                            status: function(code, text) {
                                kofWebRequest._status = Number(code);
                                return text == null ? "" : String(text);
                            },
                            header: function(name, value) {
                                kofWebRequest._headerQueue.push([String(name), String(value)]);
                                return String(value);
                            }
                        }
                    };
                    // WEB001-T1 (13/09): idem JVM (JvmRuntimeWebDispatch) — o
                    // RETORNO do handler é o body 200; null/undefined → 404.
                    if (wsRoute) {
                        // #1158: handshake WS no host Java. null = handshake
                        // inválido (400 já escrito; o servidor fecha o socket).
                        const conn = exchange.wsUpgrade(kofWebWsEvents);
                        if (conn !== null) kofWebWsAttach(conn, handler, kofWebRequest);
                        return;
                    }
                    if (sseRoute) {
                        // WEB001 SSE (16/09): HANDLER-SCOPED. O pump JS é
                        // single-thread — o stream vive DURANTE o corpo do
                        // handler (send/event flusham por evento, idem JVM
                        // writeFrame) e fecha no retorno. Push pós-return ou
                        // de outro handler = WEB003 (não há scheduler-side
                        // sender no JS); sse(text) fora de rota já falha em
                        // compile-time (contextJsSupported 16/09).
                        const conn = kofWebSseMakeConn(exchange);
                        kofWebSseConn = conn;
                        try {
                            if (typeof handler.invoke === 'function') handler.invoke(conn);
                            else if (typeof handler === 'function') handler(conn);
                        } catch (se) {
                            // idem JVM (JvmRuntimeWebServer): erro do handler
                            // SSE vai p/ stderr e o stream fecha — nunca 500
                            // (os headers do stream já foram enviados).
                            console.log("kof web sse handler error: " + se);
                        } finally {
                            kofWebSseConn = null;
                            conn.close();
                        }
                        return;
                    }
                    const result = (typeof handler.invoke === 'function') ? handler.invoke(ctx)
                                 : (typeof handler === 'function' ? handler(ctx) : undefined);
                    // §265 (JS): aplica os headers deferidos ANTES do envio
                    // (idem JVM — KOF_WEB_HEADERS lido no write) e o status
                    // deferido; sem status() o default é 200 (ou 404 se o
                    // handler retornou null).
                    for (const hv of kofWebRequest._headerQueue) {
                        // #1012: Set-Cookie REPETE (RFC 6265 §3, qualquer
                        // caixa); todo outro header fica last-wins (set).
                        if (hv[0].toLowerCase() === "set-cookie")
                            exchange.getResponseHeaders().add(hv[0], hv[1]);
                        else exchange.getResponseHeaders().set(hv[0], hv[1]);
                    }
                    if (result === null || result === undefined) {
                        const code404 = kofWebRequest._status != null ? kofWebRequest._status : 404;
                        const nf = '{"error": "not found"}';
                        exchange.sendResponseHeaders(code404, kofWebUtf8Bytes(nf).length);
                        const os0 = exchange.getResponseBody();
                        os0.write(kofWebUtf8Bytes(nf));
                        os0.close();
                    } else {
                        const text = String(result);
                        const bytes = kofWebUtf8Bytes(text);
                        const code = kofWebRequest._status != null ? kofWebRequest._status : 200;
                        exchange.sendResponseHeaders(code, bytes.length);
                        const os1 = exchange.getResponseBody();
                        os1.write(bytes);
                        os1.close();
                    }
                } catch(e) {
                    console.log("kofWeb handler error: " + e);
                    const msg = String(e);
                    exchange.sendResponseHeaders(500, msg.length);
                    const os = exchange.getResponseBody();
                    os.write(kofWebUtf8Bytes(msg));
                    os.close();
                } finally {
                    kofWebRequest = null;
                }
            }

            // ── WEB001-T1: helpers de contexto (idem JVM kof_web_*) ──
            export function kofWebParam(name) {
                if (!kofWebRequest) return "";
                const v = kofWebRequest.paramsMap.get(String(name));
                return v === undefined ? "" : v;
            }
            export function kofWebQuery(name) {
                if (!kofWebRequest || !kofWebRequest.query) return null;
                for (const kv of String(kofWebRequest.query).split("&")) {
                    const eq = kv.indexOf("=");
                    if (eq > 0 && kv.slice(0, eq) === String(name))
                        return decodeURIComponent(kv.slice(eq + 1));
                }
                return null;
            }
            export function kofWebHeader(name) {
                if (!kofWebRequest) return null;
                const v = kofWebRequest.headers.getFirst(String(name));
                return v === undefined || v === null ? null : String(v);
            }
            export function kofWebBody() {
                return kofWebRequest && kofWebRequest.body != null ? String(kofWebRequest.body) : "";
            }
            export function kofWebMethod() {
                return kofWebRequest ? kofWebRequest.method : "";
            }
            export function kofWebPath() {
                return kofWebRequest ? kofWebRequest.path : "";
            }
            export function kofWebRemoteAddr() {
                return kofWebRequest && kofWebRequest.remoteAddr != null
                        ? String(kofWebRequest.remoteAddr) : "";
            }
            export function kofWebStatus(code, text) {
                // §265 (JS): defere — o pump aplica no envio (idem JVM:
                // KOF_WEB_STATUS.set + retorna o body p/ uso como retorno).
                if (kofWebRequest) kofWebRequest._status = Number(code);
                return text == null ? "" : String(text);
            }
            export function kofWebHeaderSet(name, value) {
                // §265 (JS): defere p/ antes do sendResponseHeaders (o JDK
                // HttpServer exige headers ANTES do envio; idem JVM).
                // #1012: CR/LF no nome ou valor nunca chega ao fio (RFC 9112
                // §5) — recusar AQUI (o catch do pump responde 500) em vez de
                // escrever linha injetada. CR=13/LF=10 via fromCharCode: os
                // escapes de newline num text block Java chegam ao JS como
                // newline REAL e quebrariam o string literal.
                const n = String(name), v = value == null ? "" : String(value);
                const CR = String.fromCharCode(13), LF = String.fromCharCode(10);
                // A mensagem NÃO ecoa o nome/valor: um payload CRLF num
                // diagnóstico é log-injection.
                if (n.indexOf(CR) >= 0 || n.indexOf(LF) >= 0)
                    throw new Error("header name must not contain CR/LF");
                if (v.indexOf(CR) >= 0 || v.indexOf(LF) >= 0)
                    throw new Error("header value must not contain CR/LF");
                if (kofWebRequest) kofWebRequest._headerQueue.push([n, v]);
                return v;
            }
            export function kofWebAppNew() {
                const app = {
                    handlers: new Map(),
                    staticDirs: [],
                    _register: function(method, path, handler) {
                        this.handlers.set(method + ":" + path, handler);
                    }
                };
                const id = "app_" + kofWebApps.size;
                kofWebApps.set(id, app);
                return id;
            }
            export function kofWebRoute(appId, method, path, handler) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                app._register(method, path, handler);
                return 0;
            }
            // A14/#1159: app.serveDir no JS — prefixo normalizado + diretório;
            // os estáticos são o fallback do pump com Range (206/416), espelho
            // do dispatch do JVM.
            export function kofWebServeDir(appId, prefix, dir) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                let p = String(prefix);
                if (p.charAt(0) !== "/") p = "/" + p;
                while (p.length > 1 && p.charAt(p.length - 1) === "/") p = p.slice(0, -1);
                app.staticDirs.push({ prefix: p, dir: String(dir) });
                return 0;
            }
            function kofWebServeStatic(exchange, path) {
                for (const [, app] of kofWebApps) {
                    for (const sd of app.staticDirs || []) {
                        let rel = null;
                        if (path === sd.prefix) {
                            rel = "index.html";
                        } else if (sd.prefix === "/") {
                            rel = path.startsWith("/") ? path.slice(1) : path;
                            if (rel.length === 0) rel = "index.html";
                        } else if (path.startsWith(sd.prefix + "/")) {
                            rel = path.slice(sd.prefix.length + 1);
                            if (rel.length === 0) rel = "index.html";
                        }
                        if (rel === null) continue;
                        const meta = kof_platform.static_meta(sd.dir, rel);
                        if (meta === null || meta === undefined) continue;
                        const sm = String(meta);
                        const sep = sm.indexOf("|");
                        const mime = sm.slice(0, sep);
                        const total = Number(sm.slice(sep + 1));
                        const rangeHdr = exchange.getRequestHeaders().getFirst("range");
                        let start = 0, end = total - 1, ranged = false;
                        if (rangeHdr !== null && rangeHdr !== undefined
                                && String(rangeHdr).startsWith("bytes=")) {
                            const specAll = String(rangeHdr).slice(6).split(",")[0].trim();
                            const dash = specAll.indexOf("-");
                            if (dash > 0) {
                                const s = specAll.slice(0, dash).trim();
                                const e = specAll.slice(dash + 1).trim();
                                start = s.length === 0 ? Math.max(0, total - Number(e)) : Number(s);
                                end = e.length === 0 ? total - 1 : Math.min(Number(e), total - 1);
                                ranged = true;
                            }
                        }
                        const headers = exchange.getResponseHeaders();
                        if (ranged && (start > end || start >= total)) {
                            headers.set("Content-Range", "bytes */" + total);
                            exchange.sendResponseHeaders(416, 0);
                            exchange.getResponseBody().close();
                            return true;
                        }
                        const body = kof_platform.static_read(sd.dir, rel, start, end);
                        if (body === null || body === undefined) continue;
                        headers.set("Content-Type", mime);
                        headers.set("Accept-Ranges", "bytes");
                        headers.set("Cache-Control", "public, max-age=86400");
                        const len = ranged ? (end - start + 1) : total;
                        if (ranged) {
                            headers.set("Content-Range",
                                    "bytes " + start + "-" + (start + len - 1) + "/" + total);
                            exchange.sendResponseHeaders(206, len);
                        } else {
                            exchange.sendResponseHeaders(200, len);
                        }
                        const os = exchange.getResponseBody();
                        os.write(body);
                        os.close();
                        return true;
                    }
                }
                return false;
            }
            export function kofWebListen(appId, port) {
                return kofWebListenHost(appId, "0.0.0.0", port);
            }
            // #1158/D-JS-WEB-TLS-WS: o transporte é o KofJsWebServer (socket cru
            // Java: HTTP/1.1 + SSE + WS + TLS no mesmo porto) — o HttpServer do
            // JDK não faz upgrade WebSocket. As filas são criadas LAZY aqui.
            function kofWebPrepareQueues() {
                if (kofWebPending === null) {
                    kofWebPending = new (Java.type('java.util.concurrent.LinkedBlockingQueue'))();
                }
                if (kofWebWsEvents === null) {
                    kofWebWsEvents = new (Java.type('java.util.concurrent.LinkedBlockingQueue'))();
                }
            }
            // #1114: liga UMA interface (`app.listen("127.0.0.1", p)`); o
            // wildcard delega com 0.0.0.0 (o comportamento de sempre).
            export function kofWebListenHost(appId, host, port) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                kofWebPrepareQueues();
                kofWebPort = port | 0 || 8080;
                const Server = Java.type('dev.kof.runtime.KofJsWebServer');
                kofWebServer = Server.start(String(host), kofWebPort, null, null,
                        kofWebPending, kofWebWsEvents);
                return kofWebServe(app);
            }
            // D-JS-WEB-TLS-WS (#1158) + A6/#1159: TLS no servidor KofJS — o
            // estado (Config) de KofJsWebTls é instalado por appId e o
            // KofJsWebServer faz o handshake por conexão (SNI por ClientHello,
            // mTLS com client CA, reloadTls atômico). As strings[] da SNI são
            // arrays JS → java.lang.String[] pelo Java.to.
            function kofWebStrArray(a) {
                return a == null ? null : Java.to(a, "java.lang.String[]");
            }
            function kofWebStartTls(app, appId, host, port, defaultPort, cfg) {
                kofWebPrepareQueues();
                kofWebPort = port | 0 || defaultPort;
                const Server = Java.type('dev.kof.runtime.KofJsWebServer');
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                const installed = Tls.install(String(appId), cfg);
                kofWebServer = Server.start(String(host), kofWebPort, installed, String(appId),
                        kofWebPending, kofWebWsEvents);
                return kofWebServe(app);
            }
            export function kofWebListenSecure(appId, port) {
                return kofWebListenSecureHost(appId, "0.0.0.0", port);
            }
            export function kofWebListenSecureHost(appId, host, port) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                return kofWebStartTls(app, appId, host, port, 8443, Tls.selfSignedConfig());
            }
            export function kofWebListenSecurePem(appId, port, certPem, keyPem) {
                return kofWebListenSecurePemHost(appId, "0.0.0.0", port, certPem, keyPem);
            }
            export function kofWebListenSecurePemHost(appId, host, port, certPem, keyPem) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                return kofWebStartTls(app, appId, host, port, 8443, Tls.pemConfig(certPem, keyPem));
            }
            export function kofWebListenSecureSni(appId, port, hosts, certs, keys) {
                return kofWebListenSecureSniHost(appId, "0.0.0.0", port, hosts, certs, keys);
            }
            export function kofWebListenSecureSniHost(appId, host, port, hosts, certs, keys) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                const cfg = Tls.sniConfig(kofWebStrArray(hosts), kofWebStrArray(certs),
                        kofWebStrArray(keys));
                return kofWebStartTls(app, appId, host, port, 8443, cfg);
            }
            export function kofWebListenSecureMtls(appId, port, certPem, keyPem, clientCaPem) {
                return kofWebListenSecureMtlsHost(appId, "0.0.0.0", port, certPem, keyPem, clientCaPem);
            }
            export function kofWebListenSecureMtlsHost(appId, host, port, certPem, keyPem, clientCaPem) {
                const app = kofWebApps.get(appId);
                if (!app) throw new Error("Invalid app handle: " + appId);
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                const cfg = Tls.mtlsConfig(certPem, keyPem, clientCaPem);
                return kofWebStartTls(app, appId, host, port, 8443, cfg);
            }
            export function kofWebReloadTlsPem(appId, certPem, keyPem) {
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                Tls.reloadPem(String(appId), certPem, keyPem);
                return 0;
            }
            export function kofWebReloadTlsSni(appId, hosts, certs, keys) {
                const Tls = Java.type('dev.kof.runtime.KofJsWebTls');
                Tls.reloadSni(String(appId), kofWebStrArray(hosts), kofWebStrArray(certs),
                        kofWebStrArray(keys));
                return 0;
            }
            // Runs the main-thread event loop (listen is blocking, like JVM): the
            // connection threads only enqueue exchanges (KofJsWebServer), the
            // pump processes them here (GraalJS context is thread-confined) and
            // dispatches WS message/close events from kofWebWsEvents.
            function kofWebServe(app) {
                kofWebRunning = true;
                while (kofWebRunning) {
                    let ev = null;
                    try {
                        ev = kofWebWsEvents.poll();
                    } catch (ie) {
                        ev = null;
                    }
                    if (ev !== null) {
                        kofWebWsDispatch(ev);
                        continue;
                    }
                    let ex = null;
                    try {
                        ex = kofWebPending.poll(5, java.util.concurrent.TimeUnit.MILLISECONDS);
                    } catch (ie) {
                        continue;
                    }
                    if (ex !== null) kofWebHandleRequest(ex);
                }
                return 0;
            }

            export function kofEnumValueOf(values, name) {
                if (values != null && name != null) {
                    for (const v of values) {
                        if (v === name) return v;
                    }
                }
                return null;
            }

            export function kofEnumOrdinal(name, values) {
                if (values != null && name != null) {
                    return values.indexOf(name);
                }
                return -1;
            }

            export function kofNow() {
                return Date.now();
            }

            """;
    }

}
