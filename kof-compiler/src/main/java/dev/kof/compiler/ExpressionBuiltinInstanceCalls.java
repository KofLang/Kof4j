package dev.kof.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Chamadas de instância em receivers BUILTIN por domínio (enum name / kof.web /
 * kof.media / kof.io) — extraído verbatim do ExpressionInstanceCallLowerer
 * (§140 split-5, regra ≤500). Cada bloco termina em return localIdx: quem casa,
 * consome a chamada inteira; o caller decide se continua (Io devolve localIdx
 * quando nenhum método casa — o fluxo do caller segue).
 */
final class ExpressionBuiltinInstanceCalls {

    private ExpressionBuiltinInstanceCalls() {}

    /**
     * D-FULL-PARITY-050 row 13: faces de kof.io JA portadas para o cross
     * riscv64/aarch64 (fatia {@code NativeRiscvAsmIoStat}). As demais seguem
     * com gate honesto NAT006 (§427) — nunca um link break silencioso (R6).
     */
    static final Set<String> CROSS_IO_READY = Set.of(
            "kof_io_file_exists", "kof_io_file_is_file", "kof_io_file_is_dir",
            "kof_io_read_text", "kof_io_write_text", "kof_io_append_text",
            "kof_io_delete", "kof_io_dir_create", "kof_io_dir_create_dirs",
            "kof_io_file_size", "kof_io_read_bytes", "kof_io_write_bytes",
            "kof_io_append_bytes", "kof_io_dir_list", "kof_io_read_range",
            "kof_io_read_range_path", "kof_io_file_name", "kof_io_path_file_name",
            "kof_io_path_parent", "kof_io_path_extension", "kof_io_path_is_absolute",
            "kof_io_path_resolve", "kof_io_path_normalize", "kof_io_path_to_absolute", "kof_io_dir_delete", "kof_io_file_modified_time", "kof_io_file_is_symlink", "kof_io_file_move_to", "kof_io_file_copy_to", "kof_io_path_real_path",
            // #854: openat(O_CREAT|O_EXCL) — mesmo molde do kof_io_dir_create
            // (mkdirat) já portado; ganha aarch64 pelo tradutor riscv->aarch64.
            "kof_io_file_create_new");

    /** #1239 item 5: durable / NOFOLLOW kof.io faces exist only in the JVM
     *  runtime — the native and JS targets refuse them with a NAMED code
     *  (NAT006 / IOJS001), never a link break or a runtime miss. */
    static final Set<String> JVM_ONLY_IO = Set.of(
            "kof_io_write_text_durable", "kof_io_file_fsync", "kof_io_read_text_no_follow");

    /**
     * Faces de kof.io sem binding no runtime JS ({@code kof-runtime-io.mjs}
     * não exporta estes símbolos). Emitir a chamada compilava e quebrava no
     * runtime com {@code SyntaxError}: ... does not provide an export named
     * 'kofIoReadRange' — um fallback silencioso (R6). Sem host primitivo para
     * leitura parcial, o lowering recusa no compile time com IOJS001.
     */
    static final Set<String> JS_MISSING_IO = Set.of(
            "kof_io_write_text_durable", "kof_io_file_fsync", "kof_io_read_text_no_follow",
            "kof_io_read_range", "kof_io_read_range_path",
            "kof_io_file_copy_to", "kof_io_file_move_to",
            "kof_io_file_modified_time",
            // #995: kof_io_file_is_symlink SAIU — o host JS ganhou a ligação
            // real (kof_platform.fileIsSymlink → Files.isSymbolicLink), então a
            // face deixa de ser recusada e `import archive.Zip` compila inteiro.
            "kof_io_path_real_path");

    /** Diagnóstico de gap honesto (R6) numa chamada kof.web. */
    private static void webGap(CompilerDriver driver, MethodCallExpr mc, String msg, String code) {
        if (driver.currentDiagnostics == null) return;
        SourcePosition p = mc.position();
        driver.currentDiagnostics.error(p != null ? p.file() : "",
                p != null ? p.line() : 0, p != null ? p.column() : 0, 0, msg, code);
    }

    /**
     * Lowering de métodos em instância de enum (name, toString, ordinal, compareTo).
     * Retorna >= 0 se o método foi consumido, ou -1 se não é método de enum tratado aqui.
     *
     * <p>D-ENUM207 (#207): o valor agora é uma INSTÂNCIA de enum real com os
     * métodos {@code name()}/{@code ordinal()}/{@code toString()}/{@code
     * compareTo()} emitidos por {@link CompilerEnumLowering}. O receiver já
     * está na pilha — basta o INVOKEVIRTUAL; o caminho antigo (lista de
     * Strings + {@code kof_enum_ordinal}) empilhava tipo errado.
     */
    static int lowerEnum(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                         String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        if (!CompilerTypes.isEnumType(recvType, driver.currentUnit)) return -1;
        String mn = mc.methodName();
        if (("name".equals(mn) || "toString".equals(mn)) && mc.arguments().isEmpty()) {
            ops.add(new KofCall(recvType, mn, List.of(), BuiltinTypes.STRING, KofCallKind.INSTANCE));
            return localIdx;
        }
        if ("ordinal".equals(mn) && mc.arguments().isEmpty()) {
            ops.add(new KofCall(recvType, "ordinal", List.of(),
                    Type.PrimitiveType.INT, KofCallKind.INSTANCE));
            return localIdx;
        }
        if ("compareTo".equals(mn) && mc.arguments().size() == 1) {
            localIdx = ExpressionLowerer.emitExpression(driver, mc.arguments().get(0), ops, owner, localIdx, locals);
            ops.add(new KofCall(recvType, "compareTo", List.of(recvType),
                    Type.PrimitiveType.INT, KofCallKind.INSTANCE));
            return localIdx;
        }
        return -1;
    }

    private static void emitEnumValuesList(List<KofOperation> ops, Type enumT, Type listT, List<String> consts) {
        ops.add(new KofCall(listT, "kof_list_new", List.of(), listT, KofCallKind.FUNCTION));
        for (String c : consts) {
            ops.add(new KofDup());
            ops.add(new KofGetStatic(enumT, c, enumT));
            ops.add(new KofCall(listT, "kof_list_add", List.of(enumT), Type.PrimitiveType.VOID, KofCallKind.INSTANCE));
        }
    }

    static int lowerWeb(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                        String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        if (KofWeb.isSseConnectionType(recvType)) {
            return lowerNativeSse(driver, mc, ops, owner, localIdx, locals);
        }
        List<Type> webArgTypes = new ArrayList<>();
        for (ExpressionNode arg : mc.arguments()) webArgTypes.add(ExpressionTyper.inferExprType(driver, arg, locals));
        KofWeb.WebCall webCall = KofWeb.instanceMethod(mc.methodName(), webArgTypes);
        if (webCall != null) {
            // AND002: no Android o servidor embutido não tem realização
            // (app móvel não escuta porta) — diagnóstico honesto em compile
            // time (R6), nunca código de servidor que não roda.
            if (driver.target == Target.ANDROID) {
                webGap(driver, mc,
                        "web: embedded server not available on Android — a mobile app "
                                + "does not listen on a port; use interop (AND002)",
                        "AND002");
                return localIdx;
            }
            boolean crossNative = driver.target == Target.NATIVE_RISCV64
                    || driver.target == Target.NATIVE_AARCH64;
            boolean webT1Fn = webCall.function().equals("kof_web_listen")
                    || webCall.function().equals("kof_web_route");
            // §427: the native HTTP server runtime (NativeWebRuntime —
            // kof_web_listen/route) is emitted only on the x86_64 path; the
            // riscv64/aarch64 runtime has no such symbols (loud `ld`
            // undefined-reference). Honest compile-time refusal (NAT007),
            // never a link break (R6).
            if (crossNative && webT1Fn) {
                webGap(driver, mc,
                        "web T1 (listen/route): not available on the riscv64/aarch64"
                                + " native targets yet (NAT007) — the native HTTP server"
                                + " runtime is x86_64-only; use --target native",
                        "NAT007");
                return localIdx;
            }
            boolean nativeWebT1 = driver.target == Target.NATIVE && webT1Fn;
            // §1159 (30/12): SSE no Native x86-64 (handler-scoped, como o JS):
            // a rota kind=1 casa sem método e o handler escreve os frames com
            // sse(text)/sse.send/sse.event. O cross segue WEB003 (sem runtime).
            boolean nativeSseRoute = driver.target == Target.NATIVE
                    && webCall.function().equals("kof_web_sse_route");
            // §1159 (30/12): WS no Native x86-64 — rota kind=2
            // (kof_web_ws_route) + handshake/frames em NativeWebWs.
            boolean nativeWsRoute = driver.target == Target.NATIVE
                    && webCall.function().equals("kof_web_ws_route");
            // WEB001-T1 JS (13/09): routes HTTP + listen liberados no JS — o
            // runtime JsRuntimeUiWeb emite kofWebAppNew/Route/Listen (server
            // GraalJS real); SSE ✅ 16/09 handler-scoped (push pós-return do
            // handler = WEB003 residual — o pump JS é single-thread); TLS ✅
            // 25/12 e WS ✅ #1158 (D-JS-WEB-TLS-WS): KofJsWebServer (socket cru
            // Java) serve HTTP+SSE+WS+TLS no mesmo porto; A6/#1159: SNI, mTLS
            // e reloadTls no JS.
            String jsFn = webCall.function();
            boolean jsWebT1 = driver.target == Target.JS
                    && (jsFn.equals("kof_web_listen") || jsFn.equals("kof_web_listen_host")
                        || jsFn.equals("kof_web_listen_secure") || jsFn.equals("kof_web_listen_secure_host")
                        || jsFn.equals("kof_web_listen_secure_pem") || jsFn.equals("kof_web_listen_secure_pem_host")
                        || jsFn.equals("kof_web_listen_secure_sni") || jsFn.equals("kof_web_listen_secure_sni_host")
                        || jsFn.equals("kof_web_listen_secure_mtls") || jsFn.equals("kof_web_listen_secure_mtls_host")
                        || jsFn.equals("kof_web_reload_tls_pem") || jsFn.equals("kof_web_reload_tls_sni")
                        || jsFn.equals("kof_web_serve_dir")
                        || jsFn.equals("kof_web_route") || jsFn.equals("kof_web_sse_route")
                        || jsFn.equals("kof_web_ws_route") || jsFn.equals("kof_web_app_new"));
            if (driver.target != Target.JVM && driver.target != Target.ANDROID
                    && !nativeWebT1 && !nativeSseRoute && !nativeWsRoute && !jsWebT1) {
                String webCode = KofWeb.gapCode(webCall.function());
                String webMsg = switch (webCode) {
                    case "WEB002" -> "web TLS: not available on the " + driver.target
                            + " driver.target yet (WEB002)";
                    case "WEB003" -> "web SSE: not available on the " + driver.target
                            + " driver.target yet (WEB003)";
                    case "WEB004" -> "web WebSocket: not available on the " + driver.target
                            + " driver.target yet (WEB004)";
                    case "WEB005" -> "web serveDir: not available on the " + driver.target
                            + " driver.target yet (WEB005)";
                    case "WEB006" -> "web security middleware: not available on the "
                            + driver.target + " driver.target yet (WEB006)";
                    case "WEB009" -> "web gRPC: not available on the " + driver.target
                            + " driver.target yet (WEB009)";
                    default -> "web: not available on the " + driver.target
                            + " driver.target yet (WEB001)";
                };
                if (driver.currentDiagnostics != null) {
                    driver.currentDiagnostics.error(mc.position() != null ? mc.position().file() : "",
                            mc.position() != null ? mc.position().line() : 0,
                            mc.position() != null ? mc.position().column() : 0,
                            0, webMsg, webCode);
                }
                return localIdx;
            }
            // TLS hardening slice 1: listenSecure(port, List<SecureHost>) —
            // the list is a LITERAL of web.secureHost(host, cert, key) calls
            // (the only shape the typer accepts). Flatten it into three
            // parallel String arrays so the runtime never sees a Kof type.
            if ("kof_web_listen_secure_sni".equals(webCall.function())
                    || "kof_web_listen_secure_sni_host".equals(webCall.function())) {
                return emitSniListen(driver, mc, ops, owner, localIdx, locals,
                        "kof_web_listen_secure_sni_host".equals(webCall.function()));
            }
            if ("kof_web_reload_tls_sni".equals(webCall.function())) {
                return emitSniReload(driver, mc, ops, owner, localIdx, locals);
            }
            List<Type> webParams = new ArrayList<>();
            webParams.add(BuiltinTypes.STRING);
            if (KofWeb.isRouteMethod(mc.methodName()) && !"ws".equals(mc.methodName())) {
                ops.add(new KofLoadLiteral(BuiltinTypes.STRING, mc.methodName().toUpperCase()));
                webParams.add(BuiltinTypes.STRING);
            }
            for (ExpressionNode arg : mc.arguments()) {
                webParams.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(KofWeb.APP, webCall.function(), webParams,
                    webCall.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }

    /**
     * TLS hardening slice 1 — {@code app.listenSecure(port, listOf(secureHost(...), ...))}.
     * Emits {@code kof_web_listen_secure_sni(appId, port, hosts[], certs[], keys[])}.
     * A non-literal list (a variable) is refused with a named diagnostic: the
     * certificate set must be explicit at the call site (plan principle 3.1 —
     * never a silent default).
     */
    private static int emitSniListen(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                                     String owner, int localIdx, List<IRLocalVariable> locals,
                                     boolean hostBound) {
        if (mc.arguments().size() != (hostBound ? 3 : 2)) {
            if (driver.currentDiagnostics != null) {
                var pos = mc.position();
                driver.currentDiagnostics.error(pos != null ? pos.file() : "",
                        pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                        "listenSecure: SNI overload expects "
                                + (hostBound ? "listenSecure(host, port, hosts)" : "listenSecure(port, hosts)")
                                + " (WEB007)", "WEB007");
            }
            return localIdx;
        }
        int listIdx = hostBound ? 2 : 1;
        int portIdx = hostBound ? 1 : 0;
        String shape = hostBound ? "listenSecure(host, port, hosts)" : "listenSecure(port, hosts)";
        ExpressionNode listArg = mc.arguments().get(listIdx);
        List<ExpressionNode> entries = new ArrayList<>();
        if (listArg instanceof MethodCallExpr lc && "listOf".equals(lc.methodName())
                && lc.receiver() == null) {
            entries.addAll(lc.arguments());
        } else {
            if (driver.currentDiagnostics != null) {
                var pos = mc.position();
                driver.currentDiagnostics.error(pos != null ? pos.file() : "",
                        pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                        shape + ": the host list must be a literal "
                                + "listOf(secureHost(host, certPem, keyPem), ...) at the call site "
                                + "— the certificate set is explicit, never resolved at runtime (WEB007)",
                        "WEB007");
            }
            return localIdx;
        }
        List<String[]> triples = new ArrayList<>();
        for (ExpressionNode e : entries) {
            if (!(e instanceof MethodCallExpr hc) || !"secureHost".equals(hc.methodName())
                    || hc.arguments().size() != 3) {
                if (driver.currentDiagnostics != null) {
                    var pos = mc.position();
                    driver.currentDiagnostics.error(pos != null ? pos.file() : "",
                            pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                            shape + ": every entry must be "
                                    + "web.secureHost(host, certPem, keyPem) (WEB007)", "WEB007");
                }
                return localIdx;
            }
            triples.add(new String[3]);
        }
        // The receiver (appId) is ALREADY on the stack — lowerWeb is an
        // instance call. Host-bound form pushes host first; then port, then
        // the three arrays in call order.
        if (hostBound) {
            localIdx = ExpressionLowerer.emitExpression(driver, mc.arguments().get(0), ops, owner, localIdx, locals);
        }
        localIdx = ExpressionLowerer.emitExpression(driver, mc.arguments().get(portIdx), ops, owner, localIdx, locals);
        for (int field = 0; field < 3; field++) {
            int n = triples.size();
            ops.add(KofLoadLiteral.ofInt(n));
            ops.add(new KofNewArray(BuiltinTypes.STRING));
            for (int i = 0; i < n; i++) {
                ops.add(new KofDup());
                ops.add(KofLoadLiteral.ofInt(i));
                MethodCallExpr hc = (MethodCallExpr) entries.get(i);
                localIdx = ExpressionLowerer.emitExpression(driver, hc.arguments().get(field),
                        ops, owner, localIdx, locals);
                ops.add(new KofArrayStore(BuiltinTypes.STRING));
            }
        }
        Type strArray = new Type.ArrayType(BuiltinTypes.STRING);
        String fn = hostBound ? "kof_web_listen_secure_sni_host" : "kof_web_listen_secure_sni";
        List<Type> params = hostBound
                ? List.of(BuiltinTypes.STRING, BuiltinTypes.STRING, Type.PrimitiveType.INT,
                        strArray, strArray, strArray)
                : List.of(BuiltinTypes.STRING, Type.PrimitiveType.INT,
                        strArray, strArray, strArray);
        ops.add(new KofCall(KofWeb.APP, fn, params, Type.PrimitiveType.VOID, KofCallKind.FUNCTION));
        return localIdx;
    }

    /**
     * TLS hardening slice 2 — {@code app.reloadTls(listOf(secureHost(...), ...))}:
     * same flattening as the listen overload, no port argument. Emits
     * {@code kof_web_reload_tls_sni(appId, hosts[], certs[], keys[])}.
     */
    private static int emitSniReload(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                                     String owner, int localIdx, List<IRLocalVariable> locals) {
        ExpressionNode listArg = mc.arguments().get(0);
        List<ExpressionNode> entries = new ArrayList<>();
        if (listArg instanceof MethodCallExpr lc && "listOf".equals(lc.methodName())
                && lc.receiver() == null) {
            entries.addAll(lc.arguments());
        } else {
            if (driver.currentDiagnostics != null) {
                var pos = mc.position();
                driver.currentDiagnostics.error(pos != null ? pos.file() : "",
                        pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                        "reloadTls(hosts): the host list must be a literal "
                                + "listOf(secureHost(host, certPem, keyPem), ...) at the call site "
                                + "— the certificate set is explicit, never resolved at runtime (WEB007)",
                        "WEB007");
            }
            return localIdx;
        }
        for (ExpressionNode e : entries) {
            if (!(e instanceof MethodCallExpr hc) || !"secureHost".equals(hc.methodName())
                    || hc.arguments().size() != 3) {
                if (driver.currentDiagnostics != null) {
                    var pos = mc.position();
                    driver.currentDiagnostics.error(pos != null ? pos.file() : "",
                            pos != null ? pos.line() : 0, pos != null ? pos.column() : 0, 0,
                            "reloadTls(hosts): every entry must be "
                                    + "web.secureHost(host, certPem, keyPem) (WEB007)", "WEB007");
                }
                return localIdx;
            }
        }
        // receiver (appId) already on the stack — emit the three arrays.
        for (int field = 0; field < 3; field++) {
            int n = entries.size();
            ops.add(KofLoadLiteral.ofInt(n));
            ops.add(new KofNewArray(BuiltinTypes.STRING));
            for (int i = 0; i < n; i++) {
                ops.add(new KofDup());
                ops.add(KofLoadLiteral.ofInt(i));
                MethodCallExpr hc = (MethodCallExpr) entries.get(i);
                localIdx = ExpressionLowerer.emitExpression(driver, hc.arguments().get(field),
                        ops, owner, localIdx, locals);
                ops.add(new KofArrayStore(BuiltinTypes.STRING));
            }
        }
        Type strArray = new Type.ArrayType(BuiltinTypes.STRING);
        ops.add(new KofCall(KofWeb.APP, "kof_web_reload_tls_sni",
                List.of(BuiltinTypes.STRING, strArray, strArray, strArray),
                Type.PrimitiveType.VOID, KofCallKind.FUNCTION));
        return localIdx;
    }

    static int lowerMedia(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                          String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        KofMedia.MediaCall mediaCall =
                KofMedia.handleMethod(recvType, mc.methodName(), mc.arguments().size());
        if (mediaCall != null) {
            // §509-era/linha-4 parity: as faces de handle seguiam sem gate de
            // target (buraco latente — só não era alcançado porque o OPEN
            // estático era MEDIA001 nos demais alvos). Agora espelham o gate
            // do ExpressionUiMediaCallLowerer via a tabela KofMedia.mediaFaceReady
            // (JVM/ANDROID sim; x86-64 Video/Audio; demais = gap honesto).
            if (driver.target != Target.JVM && driver.target != Target.ANDROID
                    && !KofMedia.mediaFaceReady(driver.target, mediaCall.function())) {
                String code = KofMedia.gapCode(mediaCall.function());
                if (driver.currentDiagnostics != null) {
                    driver.currentDiagnostics.error(mc.position() != null ? mc.position().file() : "",
                            mc.position() != null ? mc.position().line() : 0,
                            mc.position() != null ? mc.position().column() : 0,
                            0,
                            mc.methodName() + ": not available on the "
                                    + driver.target + " driver.target yet (" + code + ")",
                            code);
                }
                return localIdx;
            }
            List<Type> mediaParams = new ArrayList<>();
            mediaParams.add(Type.PrimitiveType.INT);      // handle (receiver)
            for (ExpressionNode arg : mc.arguments()) {
                mediaParams.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(new Type.ClassType("dev.kof.runtime", "KofRuntime", List.of()),
                    mediaCall.function(), mediaParams,
                    mediaCall.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }


    /** D-KOF-NET fatia 1: membros de handle `net` (Listener/Conn/Endpoint). O
     *  handle é o receiver (carregado a montante, padrão buffer/media). Fora de
     *  JVM/ANDROID = recusa honesta NET002 (fatias 3–5 do plano portam os alvos). */
    static int lowerNet(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                        String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        List<Type> netArgTypes = new ArrayList<>();
        netArgTypes.add(recvType);
        for (ExpressionNode arg : mc.arguments()) {
            netArgTypes.add(ExpressionTyper.inferExprType(driver, arg, locals));
        }
        KofNet.NetCall netCall = KofNet.instanceMethod(mc.methodName(), netArgTypes);
        if (netCall != null) {
            // Fatia 1 (Q5): recusa em TODO alvo ate KofNet.socketRuntimeReady
            // virar JVM-only na fatia 2 (corpo java.net real no runtime gerado).
            if (!KofNet.socketRuntimeReady(driver.target)) {
                if (driver.currentDiagnostics != null) {
                    driver.currentDiagnostics.error(mc.position() != null ? mc.position().file() : "",
                            mc.position() != null ? mc.position().line() : 0,
                            mc.position() != null ? mc.position().column() : 0,
                            0,
                            mc.methodName() + ": kof.net sockets are not available on the "
                                    + driver.target + " target yet (NET002) — plan network-kofnet",
                            "NET002");
                }
                return localIdx;
            }
            List<Type> netParams = new ArrayList<>();
            netParams.add(recvType); // handle (receiver) first — JvmTypeMapper maps it
            for (ExpressionNode arg : mc.arguments()) {
                netParams.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(new Type.ClassType("dev.kof.runtime", "KofRuntime", List.of()),
                    netCall.function(), netParams,
                    netCall.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }

    static int lowerBuffer(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                           String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        KofBuffer.BufferCall bufferCall =
                KofBuffer.instanceMethod(recvType, mc.methodName(), mc.arguments().size());
        if (bufferCall != null) {
            List<Type> params = new ArrayList<>();
            params.add(recvType); // receiver (kof.Buffer) first — JvmTypeMapper maps it
            for (ExpressionNode arg : mc.arguments()) {
                params.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(new Type.ClassType("dev.kof.runtime", "KofRuntime", List.of()),
                    bufferCall.function(), params,
                    bufferCall.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }

    static int lowerSecret(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                           String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        KofSecurity.SecCall secretCall =
                KofSecurity.instanceMethod(recvType, mc.methodName(), mc.arguments().size());
        if (secretCall != null) {
            List<Type> params = new ArrayList<>();
            params.add(recvType); // receiver (kof.Secret) first — JvmTypeMapper maps it
            for (ExpressionNode arg : mc.arguments()) {
                params.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(new Type.ClassType("dev.kof.runtime", "KofRuntime", List.of()),
                    secretCall.function(), params,
                    secretCall.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }

    static int lowerInteropError(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                                 String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        KofInteropError.InteropCall call = KofInteropError.instanceMethod(recvType, mc.methodName(), mc.arguments().size());
        if (call != null) {
            List<Type> params = new ArrayList<>();
            params.add(recvType);
            for (ExpressionNode arg : mc.arguments()) {
                params.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(new Type.ClassType("dev.kof.runtime", "KofRuntime", List.of()),
                    call.function(), params, call.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }

    /** #1126: acessores do builtin kof.http.Response (status/header/headers/body). */
    static int lowerHttpResponse(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                                 String owner, int localIdx, List<IRLocalVariable> locals, Type recvType) {
        KofHttpResponse.ResponseCall call = KofHttpResponse.instanceMethod(
                recvType, mc.methodName(), mc.arguments().size());
        if (call != null) {
            // #1184: a face de BYTES só existe no JVM — no Native/JS o `body()`
            // é uma String DECODIFICADA (o byte cru não volta dela, medido: o
            // U+FFFD re-codifica em 0xEF e o corpo de 8 bytes vira 11), então o
            // `bytes()` recusa com o diagnóstico NOMEADO em vez de devolver
            // bytes errados (R6). A face cross é a fatia nomeada no ledger.
            // #1184: a face de BYTES no JVM e no NATIVO x86 (o simbolo
            // kof_http_response_bytes existe nos dois runtimes); os OUTROS alvos
            // recusam com o NOMEADO — o body() lá é uma String DECODIFICADA e o
            // re-encode NÃO recupera os bytes (medido: 8 bytes -> 11 no
            // getBytes()) — nunca bytes errados (R6).
            // §1228: os alvos riscv64/aarch64 AGORA têm o runtime
            // (NativeRiscvHttpResponse — o port do §1198); o JS fica
            // HTTP003 (o body lá é uma String DECODIFICADA do host).
            boolean crossHasResponse = driver.target == Target.NATIVE_RISCV64
                    || driver.target == Target.NATIVE_AARCH64;
            // #1228 (31/12): o JS TAMBÉM tem a face — o http.send guarda o
            // rawBody (ofByteArray) e o bytes() devolve Int[] 0-255.
            boolean jsHasResponse = driver.target == Target.JS;
            if ("kof_http_response_bytes".equals(call.function())
                    && driver.target != Target.JVM && driver.target != Target.NATIVE
                    && !crossHasResponse && !jsHasResponse) {
                if (driver.currentDiagnostics != null) {
                    SourcePosition p = mc.position();
                    driver.currentDiagnostics.error(p != null ? p.file() : "",
                            p != null ? p.line() : 0, p != null ? p.column() : 0, 0,
                            "Response.bytes(): the raw response bytes are not ported to the "
                                    + driver.target + " target yet (HTTP003) — use --target jvm "
                                    + "or --target native (the body() there is the decoded text, "
                                    + "and re-encoding it does NOT recover the bytes)",
                            "HTTP003");
                }
                return localIdx;
            }
            List<Type> params = new ArrayList<>();
            params.add(recvType);
            for (ExpressionNode arg : mc.arguments()) {
                params.add(ExpressionTyper.inferExprType(driver, arg, locals));
                localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
            }
            ops.add(new KofCall(new Type.ClassType("dev.kof.runtime", "KofRuntime", List.of()),
                    call.function(), params, call.returnType(), KofCallKind.FUNCTION));
        }
        return localIdx;
    }

    /**
     * §1159 (30/12): chamadas no param sintético `sse` (SseConnection) no
     * Native x86-64. O receptor já foi empilhado pelo lowerer — é descartado
     * (pop) e a chamada vira a context-fn irmã (kof_web_sse_send/
     * kof_web_sse_event) ou o estado open do runtime (close/isOpen). Modelo
     * handler-scoped, como o host JS: os frames saem durante o handler.
     */
    static int lowerNativeSse(CompilerDriver driver, MethodCallExpr mc, List<KofOperation> ops,
                              String owner, int localIdx, List<IRLocalVariable> locals) {
        List<Type> argTypes = new ArrayList<>();
        for (ExpressionNode arg : mc.arguments()) {
            argTypes.add(ExpressionTyper.inferExprType(driver, arg, locals));
        }
        KofWeb.WebCall sseCall = KofWeb.sseConnectionMethod(mc.methodName(), argTypes);
        if (sseCall == null) return localIdx;
        String fn = switch (mc.methodName()) {
            case "send" -> "kof_web_sse_send";
            case "event" -> "kof_web_sse_event";
            case "close" -> "kof_web_sse_close";
            case "isOpen" -> "kof_web_sse_is_open";
            default -> null;
        };
        if (fn == null) return localIdx;
        ops.add(new KofPop());                       // receiver (sse) já empilhado
        List<Type> paramTypes = new ArrayList<>();
        for (ExpressionNode arg : mc.arguments()) {
            paramTypes.add(ExpressionTyper.inferExprType(driver, arg, locals));
            localIdx = ExpressionLowerer.emitExpression(driver, arg, ops, owner, localIdx, locals);
        }
        ops.add(new KofCall(KofWeb.APP, fn, paramTypes, sseCall.returnType(), KofCallKind.FUNCTION));
        return localIdx;
    }

}
