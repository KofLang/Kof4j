[English](ecosystem-coverage.md) | [Português](ecosystem-coverage.pt_BR.md)

# ECOSYSTEM-COVERAGE.md — Matriz de Cobertura do Ecossistema Kof

> Auditoria da stdlib do Kof contra o ecossistema de capacidades de uma
> plataforma moderna (checklist derivado do ecossistema Spring, usado como
> **matriz de capacidades**, não como especificação de API).
>
> **Data:** 2 de setembro de 2026 · **Versão do snapshot:** 0.2.6-beta
> **Método:** auditoria do repositório (código + testes + docs) — ver §2.
> **Build (na data da auditoria):** `mvn clean package` PASS, `mvn test` 810 (793 kof-compiler +8 kof-script +5 kof-c-compiler +4 kof-cli), golden 16/16, integration 9/9, `scripts/package.sh` PASS, `release.yml` 2 jobs (`test-and-bump` → `package-and-release`) × 3 plataformas, Windows SIGPIPE fix.
>
> **⚠️ Snapshot 02/09 — números desatualizados (16/09):** o Kof está em
> **0.6.0** e a suíte tem **3225 testes** nos 4 módulos (2762 kof-compiler
> + 50 kof-script + 7 kof-c-compiler + 406 kof-cli; baseline medido 20/09 ~18:14, ver
> `docs/status.md`); este documento é **inventário de
> capacidades**, não o gate atual. A matriz de status (`DONE`/`PARTIAL`/
> `PLANNED`) reflete em grande parte 02/09; linhas reconferidas contra o código
> foram atualizadas 17/09 (events/transactions/queues/adapters de DB/tracing).
> Confirme contra `docs/stdlib/stdlib.md` e `docs/backend-parity.md` antes de usar
> uma linha como estado vivo.
> **Resultado:** nenhuma implementação nova foi feita neste documento —
> apenas inventário, matriz, gaps, prioridade e estratégia. 0.2.6-beta acrescenta targets `native.risc`/`native.arm`, free-list GC, pattern matching, `String?`, `KofScriptGlobals`, `KofCcompiler`; 30-31/08 acrescenta spawn Native (pthread/CONC001), FP XMM (FLT001), JSON completo no Native (JSN001/002/003), WebSocket/SSE JVM, `kof.cache` 3 targets, `kof.http` retry/circuit (JVM+JS), `kof fmt`/`kof config gen`, UI Fase 7 Router, SQLite nativo `.so` direto.

---

# 1. CLASSIFICAÇÃO

| Status | Significado |
|--------|-------------|
| `DONE` | implementado e testado (pelo menos JVM; ver colunas de target) |
| `PARTIAL` | existe, com limitações conhecidas |
| `PLANNED` | desenhado/documentedo, não implementado |
| `NA` | não se aplica à plataforma (por decisão de design) |
| `EXTERNAL` | fora da stdlib (interoperabilidade ou ferramenta externa) |

Colunas de target: `JVM` / `Native` / `JS` = suporte da capacidade naquele
backend. `Docs` = caminho relativo a `docs/` (ou `—`). `Tests` = arquivo(s) de teste em
`kof-compiler/src/test/java/dev/kof/compiler/`.

---

# 2. INVENTÁRIO ATUAL DO KOF (resumo da auditoria)

## 2.1 Mecanismo da stdlib

A stdlib não é uma biblioteca runtime clássica: cada módulo é uma
**tabela de dispatch em compile-time** no compilador.

```text
Código Kof → SemanticAnalyzer (tipos) → CompilerDriver (lowering p/ KofCall "kof_*")
  → JvmRuntime   (gera dev.kof.runtime.KofRuntime.java)
  → NativeRuntime (assembly x86-64, syscalls, sem libc)
  → JsBackend    (kof-runtime.mjs + kof_platform)
```

Gaps de target produzem diagnóstico em compile-time (SECN00x, CONC001,
JSN00x, WEB001) — nunca divergência silenciosa.

## 2.2 Superfície real (módulos → invocações Kof)

| Módulo | Invocações Kof | Arquivo de origem | Tests |
|--------|----------------|-------------------|-------|
| `kof.core`/`kof.collections` | `println/print`, `String` (concat, length, indexOf, split...), `List<T>`, `listOf`, `map/filter/reduce` (0.2.0), pattern matching `case String s` + `Point(x,y)` (0.2.0), `String?` (0.2.0) | JvmRuntime/NativeRuntime/JsBackend | KofHigherOrderTest (5) + JvmE2ETest, NativeE2ETest, KofJsE2ETest |
| `kof.io` | `File/Path/Directory` (+métodos), `readFile/writeFile/readLine` | KofIo.java | IoE2ETest (15) |
| `kof.time` | `now()`, `sleep`, `interval`/`cancel` (JVM/Native/JS — TIME001 fechado) | KofTime.java | KofTimeE2ETest |
| `kof.json` | `json.encode/decode<T>` | JvmRuntime/NativeRuntime/JsBackend | JsonE2ETest (14) |
| `kof.security` | `passwords.*`, `crypto.*`, `jwt.*`, `secrets.*`, `security.*`, `auth.*` | KofSecurity.java | KofSecurityTest (22) |
| `kof.web` | `web.app()`, `app.get/post/.../use/listen/port/close`, `param/query/header/body/method/path`, `status(code, body)`, `headerSet`, `app.ws("/chat") { }` (WebSocket, 30/08), `sse.send/event/close` (SSE, 30/08), `app.configure`/`app.stats` (hardening, 04/09) | KofWeb.java + JvmWebRuntime.java + KofHttpServer.java | KofWebE2ETest (9), KofHttpServerTest (8), KofWebWsE2ETest (11), KofWsFrameTest (7), KofWebSseE2ETest (7), KofWebHardeningTest (6) |
| `kof.http` (client) | `http.get/post/put/delete/patch/options/status/timeout` (headers, JSON) + `retry`/`circuit` (30/08, janela 30s, fail-fast) — JVM+JS (JS via `Java HttpClient` interop + fetch fallback) | KofHttp.java + JvmWebRuntime.java + KofJsRunner | KofHttpE2ETest (4, JVM+JS), KofHttpResilienceE2ETest (3, JVM+JS) |
| `kof.cache` | `cache.get/set/set(key,v,ttl)/ttl/delete/clear` (Map + TTL) — JVM/Native/JS (30/08) | JvmCacheRuntime.java / NativeRuntime (asm) | KofCacheE2ETest (5, x3 targets) |
| `kof.mq` | `mq.publish/subscribe/unsubscribe`, `queue/push/pop/queueSize` (JVM + Native + JS; MQ001 fechado 01/09) | KofMq.java + NativeRuntime (asm) | KofMqE2ETest (4, x3 targets) |
| `kof.concurrent` | `spawn expr` / `spawn { }` (join implícito) | JvmRuntime | SpawnE2ETest (3) |
| `kof.test` | `assert(cond[, msg])`, `test "nome" { }` (runner sintetizado), `kof test` | CompilerDriver/CLI | AssertE2ETest (5), StructuredTestE2ETest (11) |
| `kof.ui` | `Color/Theme/Palette`, `Window/Label/Button/Input`, `Column/Row/View/Style`, eventos por lambda com capturas, webview nativo | KofUi.java, JsBackend (runtime), kof-webview.c | UiE2ETest (14), WindowE2ETest (3) |
| `kof.process` | `process.run(cmd)`/`run(cmd, args)`/`exit(code)`, `process.spawn` (stdin/stdout ao vivo) → `Result` | JvmRuntimeCore / KofProcess | ProcessE2ETest, KofProcess* — JVM/JS reais; Native `PROC001` |
| `kof.shell` | `shell.cmd(program, args)`/`shell.run`/`shell.ok(r)`/`shell.pipeline(estágios)` — açucar sobre `kof.process`, argv-como-lista, nunca `sh -c` | KofShell.java (açúcar sobre `kof.process`; helper JVM `kof_shell_pipeline`) | ShellE2ETest (11) — JVM+JS reais (`run`/`ok`/`cmd`), pipeline JVM real, JS/Native `PROC001` honesto (18/09, `34e4344f`, plano `docs/shell-plan.md`) |
| `kof.interop` (motores, X2 fatias 1–3) | `KofPy(src)`/`KofR(src)` + `callInt/callDouble/callBool/callString/callJson(fn, listOf(...))` + `timeout(ms)`/`cancel()` — o deadline corre no FILHO, falhas NOMEADAS `INTEROP004`–`INTEROP008` (nunca chute de exit code); JVM/x86/JS/Script certificados na CI 26–27/09 — `experimental` ate os encoders cross pousarem (§514, R5); alvos sem runtime de processo provado recusam em compile-time `INTEROP005` mantendo a face (ANDROID/MCU/RISCV32/cross) | recursos `interop-py-host.kf`/`interop-r-host.kf`/`interop-py-refusal.kf` — Kof puro sobre `kof.process`+`kof.json` (regra 12: o core so fornece o mecanismo de processo) | `InteropPy*E2ETest` (8) · `InteropR*E2ETest` (12 — CI 10/10 skipped-0 com R real) · `InteropTimeout*E2ETest` (5) · recusa `InteropIdiomsCompileTest` (3) |
| `kof.config` | `config.get/env/has`, `config.str/int/long/bool(name, fallback)` — JVM/Native (arquivo+profiles+env) + JS (env) | KofConfig.java | KofConfigE2ETest (8) |
| `kof.log` | `log.debug/info/warn/error`, níveis (default INFO), `off`, warn→stderr | KofLog.java | KofLogE2ETest (7), NativeLogE2ETest (17) |
| `kof.cli` | 32 comandos (medidos no `Main.java`): `kof build/run/serve/check/md/test/bench/profile/inspect/decompile/translate/compare/migrate/debug/info/lsp/install/script/repl/init/new/connector/legacy/deps/deploy/workflow/makealive/c/fmt/editor/config/version` (`fmt` + `config gen` 31/08) | kof-cli | Bench, KofDebug E2E |

## 2.3 kof.security — inventário (6 namespaces, dispatch compile-time)

| Namespace | Chamada | JVM | Native | JS |
|-----------|---------|-----|--------|----|
| `passwords` | `hash/verify/needsRehash` (PBKDF2-HMAC-SHA256 600k) | ✅ | ✅ asm (G10, 25/08) | ✅ |
| `crypto` | `sha256`, `sha512`, `hmacSha256`, `encryptAesGcm/decryptAesGcm`, `randomHex`, `randomInt` | ✅ (sha512/AES-GCM) | ✅ asm: sha256/sha512/hmac/AES-GCM/random (G10, 25/08) | ✅ |
| `jwt` | `create(claims, secret[, ttl])`, `verify(token, secret[, iss, aud])`, `secret()` (HS256 fixo, iat/exp) | ✅ | ✅ asm (G10, 25/08) | ✅ |
| `secrets` | `get(name)`, `get(name, fallback)` (env `KOF_*`), `redact(value)` | ✅ | ✅ (`/proc/self/environ`) | ✅ |
| `security` | `constantTimeEquals`, `csrfToken/csrfValid`, `corsAllowed`, headers (CSP/HSTS/nosniff/Frame/Referrer), `randomHex/randomInt`, `redact` | ✅ | ✅ constant-time/redact; ❌ csrf/cors/headers | ✅ constant-time/redact; ❌ csrf/cors/headers |
| `auth` (web) | `secret(token)`, `token()`, `authenticated()`, `claims()`, `user()`, `hasRole(r)`, `hasPermission(p)` (Bearer JWT + ThreadLocal por request) | ✅ | ❌ | ❌ |

Formato dos hashes: `pbkdf2$sha256$<iter>$<saltB64>$<hashB64>`;
AES-GCM: `aesgcm$<ivB64>$<ctB64>` (key 32B, IV 12B).
Documentação: `docs/stdlib/security.md`; testes: `KofSecurityTest` (22).

## 2.4 kof.web — inventário

- `web.app()` → rotas `app.get/post/put/delete/patch/options(path) { }`,
  middleware `app.use { }`, `app.listen(port)` (bloqueante, virtual
  threads), `app.port()`, `app.close()`; `status(code, body)`/`headerSet`
  (27/08).
- **WebSocket** `app.ws("/chat") { }` — handshake RFC 6455 + frame codec com
  máscara (30/08); **SSE** `sse.send/event/close` (30/08) — ambos JVM;
  **hardening/observabilidade** `app.configure` (`maxConnections`,
  `maxFrameBytes`, `maxMessageBytes`, `idleMs`) + `app.stats` (04/09) — JVM.
- Contexto: `param/query/header/body/method/path` (ThreadLocal por request).
- Path params `:id`; query e headers case-insensitive; Content-Type
  automático (JSON se `{`/`[`); 404/500; middlewares em cadeia.
- Engine: `WebRoute/WebRequest` gerados no KofRuntime; `KofHttpServer`
  (legado `kof serve`, `ReflectiveHandler`).
- Targets: JVM ✅ (incl. ws/sse); Native ✅ base (servidor web Native em asm:
  `kof_web_*` — `NativeWebCore`/`Listen`/`Responses`/`Runtime`; prova
  `KofWebNativeE2ETest` 4/4 no gate 12/09; a cauda segue por feature —
  TLS `WEB002`; sse ✅ 30/12 #1159 + ws ✅ 30/12 #1159 handler-scoped x86-64, cross ws `WEB004` / sse `WEB003`); JS ✅ WEB001-T1
  (13/09: server GraalJS hostless — `kofWeb*` em `JsRuntimeUiWeb` + fila Java
  (Context thread-confined → event-loop em `kofWebListen`); desde 30/12 (#1158,
  D-JS-WEB-TLS-WS) o transporte é o `KofJsWebServer` raw-socket (HTTP/SSE/WS/
  TLS numa porta; ws ✅ sobre `KofJsWsConnection`); retorno do handler = body
  200 idem JVM; encoder UTF-8 puro JS (interop de instância host não expõe
  métodos nesta build); prova `KofWebJsE2ETest` + `KofWebWsJsE2ETest` 13/13
  (rotas exata/:param/query/method/path/POST-body, WS handshake/frames por
  sockets reais).
- Tests: `KofWebE2ETest` (9, sockets reais), `KofHttpServerTest` (8),
  `KofWebWsE2ETest` (11), `KofWsFrameTest` (7), `KofWebSseE2ETest` (7).
- Docs: `docs/stdlib/stdlib-web.md`.

## 2.5 Runtimes

| Runtime | Local | Conteúdo |
|---------|-------|----------|
| JVM | gerado no compile (`dev.kof.runtime.KofRuntime`) | json, io, time, spawn, web, security, ui |
| Native | `NativeRuntime.java` (asm x86-64, sem libc) | strings, listas, json, io, sec (parcial), net (símbolos), time, print |
| JS | `JsBackend` gera `kof-runtime.mjs` + `kof-runtime-io.mjs`; `kof-runtime` module = `KofJsRunner` (GraalJS embarcado) | linguagem, io via `kof_platform`, sec, ui (DOM/webview) |

## 2.6 Testes (810 JUnit: 793 kof-compiler +8 kof-script +5 kof-c-compiler +4 kof-cli) — por módulo (27/08)

Security (22) · CompilerDriver (190) · Native E2E (50) · KofJS E2E (35) ·
JVM E2E (29) · Optimizer (21) · Io (15) · Json (14 + completo 7) · CoreRegression (14) ·
BackendParity (10) · Exceptions (9) · Web E2E (9) · HttpServer (8) ·
**KofConfig (8 + Native 8)** · **KofLog (10 + Native 7)** · Idiomatic (7+6) · Ui (14) · Assert (5) ·
FunctionSyntax (4) · Lambda (4) · **KofTime (5)** · **KofMq (4)** ·
**KofHttp (4, JVM+JS) + Resilience (3, JVM+JS 30/08)** · TuringComplete (3) · **KofOrm (12+, E2E MariaDB/Postgres + MongoDB + SQLite native)** ·
**KofDb (8, + SQLite `.so` + MySQL wire x86-64 real)** · Spawn (3) · Window (3) · IRStatistics (2) · DebugInfo (2) ·
NativeDebug (5) · StructuredTest (11) · AndroidInterop (11) · **KofScript (8)** · **KofCcompiler (5)** ·
**KofWs (11) + KofWsFrame (7) + KofSse (7) + KofCache (5, x3 targets) + Router (E2E)** (30-31/08).
Golden: `tests/golden/` 16/16 (8 casos × jvm+native). Integration: `tests/run-integration.sh` 9/9. `mvn test` 810.

## 2.7 Benchmarks (37, em 17 categorias, `kof bench` PASS)

micro, algorithms, collections, strings, math, objects, inheritance,
interfaces, generics, json, io, concurrency, startup, memory, stress,
applications + `benchmarks/security/` (password-hash, jwt, hash-speed,
aes-gcm). Tooling: `kof bench` (mediana + RSS + baseline), `kof profile`.

---

# 3. MATRIZ DE COBERTURA

Legenda nas colunas de target: `y` = suportado, `~` = parcial, `–` = não.
`Docs`: `security.md` = `docs/stdlib/security.md`; `stdlib.md` = `docs/stdlib/stdlib.md`;
`web` = `docs/stdlib/stdlib-web.md`; `concurrency` = `docs/language-reference/concurrency.md`.

## 3.1 Core / Application

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| application lifecycle | `main()`/`args` | y | y (args vazios) | y | UiE2ETest | history/language-state.md |
| configuration model | `config.get/str/int/long/bool/has` (arquivo + env + profiles) | y | y | y (CONF001 fechado 16/09) | KofConfigE2ETest | stdlib/stdlib.md |
| dependency injection | `NA` (sem container; resolução direta) | — | — | — | — | philosophy.md |
| events | ✅ event bus via `kof.mq` (publish/subscribe/unsubscribe) — ver §3.4 | y | ✅ | ✅ | KofMqE2ETest | stdlib/stdlib.md |
| validation | ✅ `kof.validation` (required/notBlank/minLength/maxLength/lengthBetween/isEmail/isUrl/matches/isInt/isLong/inRange/min/max) — JVM/Native/JS | y | y | y | KofValidationTest | stdlib/stdlib.md |
| scheduling | ✅ `kof.time` now/sleep + interval/cancel (3 targets — TIME001 fechado) | y | y | y | KofTimeE2ETest | stdlib/stdlib.md |
| caching | ✅ `kof.cache` (get/set/ttl/delete/clear; 30/08) | y | y (asm) | y | KofCacheE2ETest (5, x3) | development/roadmap.md |
| transactions | ✅ `transaction {}` (JVM; commit/rollback real) | y | y (asm 01/09) | ✅ 16/09 (ponte JS) | KofDbE2ETest | stdlib/DATABASE_VISION.md |
| resource management | `PARTIAL` (try/finally real) | y | y | — | ExceptionsE2ETest | history/language-state.md |
| profiles/environments | `PARTIAL` (profile file + env; o resto em kof.config) | y | y | – CONF001 | KofConfigE2ETest | — |

## 3.2 Web / HTTP / REST

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| HTTP server | `web.app()` | y | ✅ base 03/09 | ✅ T1 (13/09) | KofWebE2ETest, KofWebJsE2ETest | stdlib/stdlib-web.md |
| routing (path params, query, headers) | `app.get("/users/:id")` | y | – | ✅ T1 (13/09) | KofWebE2ETest, KofWebJsE2ETest | stdlib/stdlib-web.md |
| REST verbs | get/post/put/delete/patch/options | y | – | ✅ get/post (T1) | KofWebE2ETest, KofWebJsE2ETest | stdlib/stdlib-web.md |
| JSON body | automático (Content-Type) | y | – | – | KofWebE2ETest | stdlib/stdlib-web.md |
| middleware | `app.use` | y | – | – | KofWebE2ETest | stdlib/stdlib-web.md |
| HTTP client | ✅ `kof.http` (get/post/put/delete/patch/options/status; 3 targets — Native via HTTP/1.1 asm, https/retry) | y | y (asm `NativeHttpRuntime`) | y (GraalJS `Java HttpClient` + fetch) | KofHttpE2ETest (6) + KofHttpResilienceE2ETest (3, JVM+JS) | stdlib/http.md |
| typed path/query/body | `PLANNED` (hoje strings) | — | — | — | — | stdlib/stdlib-web.md |
 | status codes custom | ✅ `status(201, body)` (27/08) | y | – WEB001 | ✅ 16/09 (§265) | KofWebE2ETest, KofWebJsE2ETest `jsWebStatusAndHeaderReachTheWire` | stdlib/stdlib-web.md |
 | headers de resposta custom | ✅ `headerSet("X","y")` (27/08) | y | – WEB001 | ✅ 16/09 (§265) | KofWebE2ETest, KofWebJsE2ETest `jsWebStatusAndHeaderReachTheWire` | stdlib/stdlib-web.md |
| cookies | `PLANNED` | — | — | — | — | development/roadmap.md |
| multipart | `PLANNED` | — | — | — | — | — |
| content negotiation | `PLANNED` | — | — | — | — | — |
| error handling | 404/500 + mensagem | y | – | ✅ 03/09 (JS 404/500) | KofWebE2ETest | stdlib/stdlib-web.md |
| WebSocket | ✅ `app.ws("/chat") { }` (JVM 30/08, JS 30/12 #1158, Native x86-64 30/12 #1159 — handshake RFC 6455 + frame codec/máscara) | y | Native cross `WEB004` | ✅ JVM + JS 30/12 (#1158 — `KofJsWebServer`/`KofJsWsConnection`: handshake + frames, teto 1 MiB, PING/PONG, close codes; `wsSend`/`wsMessage`) + Native x86-64 30/12 (#1159 — `NativeWebWs` rota kind=2: accept SHA-1/Base64, codec de frames, teto 1 MiB, close 1003/1002/1009; `kof_web_ws_send`/`kof_web_ws_message`) | KofWebWsE2ETest (11) + KofWebWsJsE2ETest (13) + NativeWebWsE2ETest (14) + KofWsFrameTest (7) | stdlib/stdlib-web.md |
| SSE | ✅ `sse.send/event/close` (JVM, 30/08; Native x86-64 ✅ 30/12 #1159 — rota kind=1 qualquer método, frames `data:`/`event:` + head event-stream, `send/event/close/isOpen`) | y | ✅ x86-64 30/12 #1159 (cross riscv64/aarch64 – WEB003) | ✅ handler-scoped 16/09 (`app.sse` + `send/event/close/isOpen` + `sse()`, framing/headers idem JVM; push pós-return/multi-cliente = WEB003 residual) | KofWebSseE2ETest (7) · KofWebJsE2ETest sse (3) · NativeWebSseE2ETest (4) | stdlib/stdlib-web.md |
| web limits/observability | ✅ `app.configure`/`app.stats` (JVM, 04/09) | y | – | – | KofWebHardeningTest (6) | stdlib/stdlib-web.md |
| gRPC / GraphQL / SOAP | `EXTERNAL`/`PLANNED` (interop) | — | — | — | — | development/roadmap.md |
| REST documentation (OpenAPI) | `PLANNED` | — | — | — | — | development/roadmap.md |
| HATEOAS | `NA` (sem framework pesado) | — | — | — | — | — |

## 3.3 Data / Database

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| SQL / JDBC | ✅ `kof.db` (SQL-first) + SQLite nativo via `.so` direto + MySQL wire protocol (handshake+scramble+auth-switch+COM_QUERY+resultset, 31/08) | y | y (SQLite + MySQL wire) | ✅ 16/09 (JDBC via host GraalJS) | KofDbE2ETest | stdlib/DATABASE_VISION.md |
| `db.connect/query/transaction` | ✅ (+ `query<T>` tipado) | y | y | ✅ nao-tipado 16/09; tipado `query<T>` `DB002` FECHADO 18/09 | KofDbE2ETest | stdlib/DATABASE_VISION.md |
| prepared statements | ✅ (binds `?`) | y | y | ✅ 16/09 (binds via ponte) | KofDbE2ETest | — |
| connection pools | `PLANNED` | — | — | — | — | — |
| migrations | ✅ `orm.migrate` versionado (`kof_migrations`) | y | x86-64 ✅ 22/09 (F2d1–F2d7); cross = ORM001 | ✅ 18/09 | KofOrmE2ETest | stdlib/DATABASE_VISION.md |
| repositories/ORM | ✅ `kof.orm`: `entity` + create/save/find/all/where/delete/count | y | x86-64 ✅ 22/09 (F2d1–F2d7); cross = ORM001 | ✅ 18/09 | KofOrmE2ETest | stdlib/DATABASE_VISION.md |
| NoSQL (MongoDB) | ✅ driver oficial via reflexão compatível | y | — | — | KofOrmE2ETest (E2E, skip condicional) | stdlib/DATABASE_VISION.md |
| mapping | ✅ entity → linha/documento por schema de compile-time | y | – | y | JsonE2ETest, KofOrmE2ETest | — |
| query DSL tipada (`User.query { where ... }`) | ✅ (nível 3, 01/09 — baixa p/ `db.query<T>`; E2E JVM H2) | ✅ | — | — | KofOrmE2ETest | stdlib/DATABASE_VISION.md |
| pagination | ✅ `orm.page(page, size[, where])` | y | – | – | KofOrmE2ETest | stdlib/DATABASE_VISION.md |
| PostgreSQL / MySQL / SQLite / MongoDB / Redis | ✅ SQLite (`.so` nativo) / MySQL (wire protocol) / MongoDB (driver) — ver linhas acima; PostgreSQL + Redis `PLANNED` | y | y (SQLite) | — | KofDbE2ETest, KofOrmE2ETest | stdlib/DATABASE_VISION.md |
| transactions | ✅ `transaction {}` (JVM; commit/rollback; ponte JS 16/09) — ver §3.1 | y | y (asm 01/09) | ✅ 16/09 | KofDbE2ETest | stdlib/DATABASE_VISION.md |
| optimistic/pessimistic locking | `PLANNED` | — | — | — | — | — |

## 3.4 Messaging

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| event bus / pub-sub | ✅ `kof.mq` (publish/subscribe/unsubscribe + queue/push/pop) — JVM + Native + JS (MQ001 fechado 01/09) | y | ✅ | ✅ | KofMqE2ETest (4, x3 targets) | concurrency |
| queues | ✅ produtor/consumidor realizado como `channel<T>()` (`send`/`receive`, `take` bloqueante) — o nome do plano era `kof.concurrent.Queue` | y | y | y | ConformanceMatrixTest, AndroidInteropE2ETest | language-reference/concurrency.md |
| Kafka / AMQP / Pulsar | `PLANNED` (adapters externos) | — | — | — | — | development/roadmap.md |
| retry / dead-letter / backpressure | `PLANNED` | — | — | — | — | — |
| consumer groups | `PLANNED` | — | — | — | — | — |

## 3.5 Security (kof.security)

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| password hashing (PBKDF2 600k) | `DONE` | y | y (asm, G10) | y | KofSecurityTest | stdlib/security.md |
| SHA-256 / SHA-512 / HMAC | `DONE` | y | y (asm, G10) | y | KofSecurityTest | stdlib/security.md |
| AES-GCM | `DONE` | y | y (asm, G10) | ✅ (01/09, SECN002 fechado — JS puro) | KofSecurityTest | stdlib/security.md |
| SecureRandom | `DONE` | y | y (getrandom) | y | KofSecurityTest | stdlib/security.md |
| JWT (HS256, exp/iss/aud) | `DONE` | y | y (asm, G10) | y | KofSecurityTest | stdlib/security.md |
| secrets (`secrets.get`, env) | `DONE` | y | y | y | KofSecurityTest | stdlib/security.md |
| constant-time comparison | `DONE` | y | y | y | KofSecurityTest | stdlib/security.md |
| redaction | `DONE` | y | y | y | KofSecurityTest | stdlib/security.md |
| CSRF | `DONE` (JVM) | y | – | – | — | stdlib/security.md |
| CORS | `DONE` (JVM) | y | – | – | — | stdlib/security.md |
| security headers (CSP/HSTS/nosniff/Frame/Referrer) | `DONE` (JVM) | y | – | – | — | stdlib/security.md |
| auth web (Bearer JWT + roles/permissions) | `DONE` (JVM) | y | – | – | — | stdlib/security.md |
| RBAC / ABAC | `PARTIAL` (auth.hasRole/hasPermission JVM) | y | – | – | — | stdlib/security.md |
| API keys | `PLANNED` | — | — | — | — | stdlib/security.md |
| rate limiting | ✅ `security.rateLimit(key, limit, window)` — JVM/Native/JS | y | y | y | KofSecurityG9Test | stdlib/security.md |
| sessions | ✅ `security.sessionCreate/sessionGet/sessionDestroy` — JVM/Native/JS | y | y | y | KofSecurityG9Test | stdlib/security.md |
| API keys | ✅ `security.apiKeyGenerate/apiKeyValid` — JVM/Native/JS | y | y | y | KofSecurityG9Test | stdlib/security.md |
| OAuth2 / OIDC (client, resource server, provider) | `PLANNED` | — | — | — | — | stdlib/security.md |
| TLS / certificates / HTTPS | ✅ `web.listenSecure(port)` + `kof.http` HTTPS — JVM (self-signed via keytool) | y | — WEB002 | — WEB002 | KofWebTlsTest | stdlib/http.md |
| secure cookies | `PLANNED` | — | — | — | — | — |
| token rotation / replay protection | `PLANNED` | — | — | — | — | — |
| audit logging | `PLANNED` | — | — | — | — | — |
| request signing | `PLANNED` | — | — | — | — | — |
| service-to-service auth | `PLANNED` | — | — | — | — | — |
| key management | `PLANNED` (hoje: env `KOF_*`) | y | y | y | — | stdlib/security.md |

## 3.6 Identity

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| OAuth2 client / resource server / authorization server | `PLANNED` | — | — | — | — | stdlib/security.md |
| OIDC provider | `PLANNED` | — | — | — | — | — |
| session management | `PLANNED` | — | — | — | — | — |
| LDAP / Kerberos | `EXTERNAL` | — | — | — | — | — |
| machine-to-machine auth | `PLANNED` | — | — | — | — | — |

## 3.7 Integration / Resilience

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| HTTP integrations | ✅ `kof.http` client (3 targets — Native asm HTTP/1.1) | y | y | y | KofHttpE2ETest | stdlib/http.md |
| file adapters | `DONE` (kof.io) | y | y | y | IoE2ETest | stdlib/IO.md |
| retry / timeout / circuit | ✅ `kof.http` `retry`/`timeout`/`circuit` (JVM+JS, 30/08; **Native x86_64+riscv64+aarch64 17/09 — §259 CLOSED: real nonblock+ppoll-deadline+SO_RCVTIMEO / N+1 attempts / fail-fast janela 30s, mensagens com paridade cross**) | y | ✅ §259 | y | KofHttpResilienceE2ETest | stdlib/http.md |
| circuit breaker / bulkhead | ✅ circuit breaker `kof.http` (30/08, 30s window, fail-fast; **§259 CLOSED — real em JVM/JS e nos 4 alvos nativos**); bulkhead `PLANNED` | y | y | y | KofHttpResilienceE2ETest | stdlib/http.md |
| idempotency | `PLANNED` | — | — | — | — | — |

## 3.8 Batch

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| jobs/steps/pipelines/checkpoints | ✅ `kof.workflow` — host puro-Kof `job`/`dag`/`after`/`run`/`Report` (2.1.2) + `checkpoint` (`ee63dc80`) | y | — (recon; compila ✅ `StdlibIdiomsCompileTest`) | y | WorkflowE2ETest 23, WorkflowPrimitivesE2ETest 6 | stdlib/workflow.md |
| retries / resumability / parallel | ✅ `flow.retry`/`retryFixed`/`exponential` (`7db91735`) + dead-letter (`95f81747`, `Report.dead` + fs) + ordem topo do DAG | y | — (recon; checkpoint-over-ORM = `ORM001`) | y (paridade de bytes §387) | WorkflowE2ETest | stdlib/workflow.md |
| scheduling | ✅ `schedule(expr, dag)` → `scheduler.at` (`95f81747`/`d9adeb03`) | y | — (`CRON001` honesto) | y (§274 5-campo UTC) | WorkflowE2ETest, StdlibIdiomsCompileTest | stdlib/workflow.md |

## 3.9 Observability

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| metrics (runtime API) | ✅ `kof.observability.counter/increment/gauge/histogram/metrics()` — JVM/Native/JS | y | y | y | KofObservabilityTest | stdlib/observability.md |
| health checks / readiness / liveness | ✅ `kof.observability.health/readiness/liveness` — JVM/Native/JS | y | y | y | KofObservabilityTest | stdlib/observability.md |
| tracing / OpenTelemetry | `DONE` (todos os alvos, B5 01/01/2027) — IDs W3C `traceId`/`spanId` + `spanStart`/`spanEnd` cronometrados/`metrics()` (`OBS002`), **export** OTel (`exportSpans()` → OTLP/JSON `resourceSpans`) em JVM/JS/Native (x86-64, riscv64, aarch64; `OBS003` aposentado), biblioteca de propagação `traceparent` W3C `libs/otel/TraceContext.kf` | y | y | y | KofObservabilityTest 12/12, OtelTraceContextE2ETest 5/5 | stdlib/observability.md |
| structured logging | `log.debug/info/warn/error` (níveis, stderr) | y | y (asm, UTC) | y (console.*, 01/09) | KofLogE2ETest, NativeLogE2ETest | — |
| correlation IDs / request IDs | ✅ `kof.observability.requestId/correlationId` — JVM/Native/JS | y | y | y | KofObservabilityTest | stdlib/observability.md |
| request IDs | ✅ `kof.observability.requestId` — JVM/Native/JS | y | y | y | KofObservabilityTest | stdlib/observability.md |
| profiling / runtime diagnostics | `PARTIAL` (`kof profile`) | y | y | – | — | architecture/performance.md |
| resource monitoring | `PARTIAL` (memstats nativo, RSS no bench) | – | y | – | Bench | architecture/performance.md |

## 3.10 Configuration

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| environment variables | `DONE` (`secrets.get`, `KOF_*`, `config.env`) | y | y | y | KofSecurityTest, KofConfigE2ETest | stdlib/security.md |
| command-line arguments | `DONE` (`main(args)`) | y | y (vazio) | y (vazio) | UiE2ETest | history/language-state.md |
| config files / profiles / precedence | `DONE` (JVM/Native: arquivo explícito > env > profile > default; JS: env) | y | y | y | KofConfigE2ETest | stdlib/stdlib.md |
| typed configuration | `DONE` (`config.str/int/long/bool`) | y | y | y | KofConfigE2ETest | — |
| hot reload | `PLANNED`/`NA` | — | — | — | — | — |

## 3.11 Testing

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| `assert(cond[, msg])` | `DONE` | y | y (free-list) | y | AssertE2ETest | history/language-state.md |
| `kof test` (per-file, exit code) | `DONE` | y | y | y | — | development/roadmap.md |
| suíte estruturada `test "nome" { }` | `DONE` (`test "nome" { }` + `kof test` nos 3 targets, `CompilerDriver.java:1`) | y | y | y | StructuredTestE2ETest | development/roadmap.md |
| HTTP testing | `DONE` (E2E com sockets) | y | — | — | KofWebE2ETest | stdlib/stdlib-web.md |
| mocks / fixtures | `PLANNED` | — | — | — | — | — |
| property testing / stress | `PARTIAL` (benchmarks stress) | y | y | – | Bench | architecture/performance.md |
| test containers | `NA`/`EXTERNAL` | — | — | — | — | — |
| golden tests | `DONE` | y | y | — | tests/golden | — |

## 3.12 CLI / Shell

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| `kof` CLI completo | `DONE` (32 comandos, medidos no `Main.java`: build/run/serve/check/md/test/bench/profile/inspect/decompile/translate/compare/migrate/debug/info/lsp/install/script/repl/init/new/connector/legacy/deps/deploy/workflow/makealive/c/fmt/editor/config/version — `fmt` + `config gen` 31/08) | y (native.risc/native.arm) | y (free-list + pthread) | y (GraalJS) | — | tooling/ |
| `kof script` / `kof repl` | `DONE` (top-level `var`/`val` → `KofScriptGlobals`, `--watch`, SIGPIPE fix) | y | y | y | KofScript | stdlib/stdlib.md |
| `kof c` (KofCcompiler) | `DONE` (C subset `while/if/deref &/*` → ELF x86_64) | — | y x86_64 native-only | — | KofCCompilerTest | architecture/architecture.md |
| command parsing (em Kof) | `PLANNED` (`kof.cli` como lib) | — | — | — | — | development/roadmap.md |
| interactive CLI / prompts / progress | `PLANNED` | — | — | — | — | — |

## 3.13 Modular Architecture

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| módulos multi-arquivo | `PLANNED` | — | — | — | — | development/roadmap.md |
| módulos de domínio / boundaries | `PLANNED` | — | — | — | — | — |
| módulos como construção nativa (`service UserService { }`) | `PLANNED` | — | — | — | — | — |
| architecture tests | `PLANNED` | — | — | — | — | — |

## 3.14 AI (investigação)

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| model clients / embeddings / RAG / tool calling | `PLANNED` (módulo externo ou stdlib futura — decisão pendente) | — | — | — | — | — |

## 3.15 Interoperabilidade

| Capacidade | Kof | JVM | Native | JS | Tests | Docs |
|-----------|-----|-----|--------|----|-------|------|
| chamar Java | `DONE` (interop direta) | y | – | – | CompilerDriverTest | architecture/architecture.md |
| Spring | `EXTERNAL` (`kof spring starter` planejado — start.spring.io) | — | — | — | — | DECISIONS.md §D-SPRING |
| JS (Node/browser) | `PARTIAL` (GraalJS embarcado, `kof_platform`) | — | — | y | KofJsE2ETest | targets/KOFJS.md |
| libc | `NA` (native sem libc) | — | — | — | — | architecture/architecture.md |

---

# 4. GAPS CRÍTICOS (prioridade P0)

| # | Gap | Impacto | Local proposto |
|---|-----|---------|----------------|
| G1 | ~~**Database/SQL** inexistente~~ — ✅ **nível 0 implementado**: `kof.db` (JDBC JVM, SQLite nativo, MySQL wire x86-64 real) + `kof.orm` (entity, CRUD, where, migrate, MongoDB) | apps reais com persistência no JVM/Native-SQLite | ✅ query DSL tipada (01/09) + kof.db no JS (16/09) + `kof.orm` no JS (18/09, `ORM001` fechado); resta: pools; ORM no **Native** x86-64 ✅ 22/09 (13/13 faces, F2d1–F2d7), `ORM001` só em riscv64/aarch64 |
| G2 | ~~**HTTP client** inexistente~~ — ✅ **implementado**: `kof.http` client (get/post/put/delete/patch/options/status/timeout + retry/circuit 30/08, headers; Native HTTP/1.1 asm, §259 resiliência real nos 4 nativos) | integrações, testes, frontend | ✅ fechado — `KofHttpE2ETest` (4, JVM+JS) + `KofHttpResilienceE2ETest` (3) |
| G3 | ~~Configuration~~ — ✅ `kof.config` implementado (arquivo > env > profile > default, typed `str/int/long/bool`); **CONF001 nativo fechado** (asm `/proc/self/environ`); JS: CONF001 fechado 16/09 | — | — |
| G4 | ~~**Validation** inexistente~~ — ✅ **implementado**: `kof.validation` (13 predicados nos 3 targets) | — | `KofValidationTest` (3/3) |
| G5 | ~~**Observabilidade runtime parcial**~~ — ✅ **implementado**: `kof.observability` (health/readiness/liveness, counter/increment/gauge, requestId/correlationId — JVM/Native/JS; `KofObservabilityTest` 10/10 incl. OBS003) | — | `KofObservabilityTest` |
| G6 | ~~**kof.test estruturado** inexistente~~ — ✅ **implementado**: `test "nome" { }` nos 3 targets; runner sintetizado em compile-time; PASS/FAIL por nome + exit code (`StructuredTestE2ETest`) | testes como cidadãos de primeira classe | timeouts ✅ 19/09 (`kof test --timeout <sec>` — o processo do harness é morto e o FAIL é reportado, R6; `CmdTestTimeoutTest` 3/3); **suítes nomeadas por diretório ✅ 21/09** (`kof test <dir>` recorre e reporta uma suíte nomeada por diretório com resumo por suíte; `CmdTestSuiteTest` 2/2); próximo: **`SG-023` ✅ DECIDIDO 21/09 (`D-PROPERTY`)** — sem superfície nova: property = idioma `test`+`kof.rng`+`assert`, fixtures = `close()`+`try/finally` (D5-B); prova `PropertyTestIdiomE2ETest` 7/7 (checksum JVM==JS==Native) |
| G7 | ~~**Diagnósticos de target incompletos no security/web**~~ — ✅ **fechado**: `jwt.*` com entrada explícita (SECN004 no Native); `csrf/cors/auth/headers` já cobertos; WEB001 emitido para web.app() e métodos de app fora do JVM | viola "nunca silencioso" | manter: toda função nova entra em `supportedOn` no mesmo PR |
| G8 | ~~**Scheduling** inexistente~~ — ✅ `kof.time.sleep` + `interval`/`cancel` 3 targets (`KofTimeE2ETest` 39/0/7skip; Native reusa scheduler, JS fila cooperativa — TIME001 fechado 02/09); **cron ✅ 17/09**: `scheduler.at(cron, fn)` = parser real de 5 campos UTC no JVM/JS (listas/faixas/passos, regra clássica DOM∨DOW; inválido → erro alto), gap honesto em compile-time no Native `CRON001` (§274) | jobs periódicos | próximos: nenhum item pendente (cron fechado) |
| G9 | ~~**Rate limiting / sessions / API keys** inexistentes~~ — ✅ **implementado**: `security.rateLimit`/`sessionCreate`/`sessionGet`/`sessionDestroy`/`apiKeyGenerate`/`apiKeyValid` — JVM/Native/JS (`KofSecurityG9Test` 3/3) | — | `KofSecurityG9Test` |
| G10 | ~~kof.security no Native~~ — ✅ **fechado**: PBKDF2, SHA-512, JWT HS256 e AES-GCM em asm (SECN001-004) | — | manter os vetores de teste (FIPS 197, NIST SP 800-38D, RFC 7519) |
| G11 | ~~**Lambdas com captura**~~ — ✅ **captura implementada** (mutable via box sintético `BoxN` + captura por valor; `Lambda0`/`Box0` gerados); **Map/Set** (COL001) e **await/join** (com unboxing) ambos fechados em 0.1.0 — nenhuma face aberta | expressividade | compilador (documentado em backend-parity.md) |
| G12 | ~~**TLS/HTTPS** no servidor web~~ — ✅ **implementado**: `web.listenSecure(port)` (JVM, `SSLServerSocket` + `keytool` self-signed, `SAN=IP:127.0.0.1,DNS:localhost`; `kof.http` trust-all) — Native/JS reportam `WEB002` | — | `KofWebTlsTest` 7/7 (incl. cert PKCS#8 PEM próprio) |

---

# 5. DEPENDÊNCIAS ENTRE MÓDULOS

```text
kof.config ──────────────► kof.database (DSN, credentials)
   │                        │
   ├──► kof.validation ────┤  (schema, payloads)
   │                        │
   ├──► kof.security ──────┘  (secrets, encrypt de campos)
   │
   ├──► kof.observability     (config de logging/metrics)
   │
   └──► kof.web               (profiles, secrets)

kof.http (client) ──► kof.web (server) ──► kof.security (auth web)
      │                    │
      │                    └──► kof.observability (request IDs, metrics)
      │
      └──► kof.test (E2E HTTP)

kof.database ──► kof.concurrent (pools, async) ──► kof.time (timeouts)

kof.security ──► kof.io (files/certs) ──► kof.json (JWT claims, config)
```

Regra: módulos de baixo nível (`kof.core`, `kof.io`, `kof.json`,
`kof.time`) nunca dependem de módulos de alto nível. `kof.security` é
infraestrutura crítica: nada depende dele para existir, mas tudo que é
exposto ao mundo depende dele para ser seguro.

---

# 6. ARQUITETURA PROPOSTA

```text
kof.core / kof.collections / kof.io / kof.time / kof.json
      │
      ├── kof.security          (crypto, secrets, auth, web security)
      ├── kof.config            (env + files + profiles, typed)
      ├── kof.concurrent        (spawn, queues, async, await)
      │
      ├── kof.http              (server + client, REST, middleware)
      ├── kof.validation
      ├── kof.database          (SQL-first, transactions, migrations)
      │
      ├── kof.observability     (logging, metrics, health, tracing)
      ├── kof.test              (suites estruturadas)
      ├── kof.messaging         (event bus, queues, adapters)
      └── kof.cli               (arg parsing em Kof)
```

Princípios mantidos:

1. **Intenção → Kof → stdlib → runtime/backend → plataforma** — nunca
   "Java API disfarçada", nunca "framework + annotations + reflection +
   container" quando o compilador resolve.
2. **Sem ceremony**: sem `@Service/@Repository/@Autowired` como paradigma;
   construções nativas (`service UserService { }` planejado).
3. **Secure by default**: TLS quando aplicável, cookies seguros,
   constant-time, redaction, erros sem vazamento, timeouts, limites.
4. **Multiplatform honesta**: JVM/Native/JS; quando uma capacidade não
   existe num target: diagnóstico claro (SECN00x/CONC001/JSN00x), nunca
   divergência silenciosa.
5. **Performance**: Kof → IR → código direto; sem reflexão/indireção
   desnecessária em runtime.
6. **`new` não é obrigatório**: `User(...)` é a forma idiomática (já
   vigente nas guidelines — `User("Mel")`); docs/learn/exemplos preferem
   a forma sem `new`.
7. **Spring = interoperabilidade opcional**: `kof spring starter`
   (planejado) consulta start.spring.io e gera projeto compatível — a
   stdlib não copia o modelo do Spring.

---

# 7. PRIORIDADE

## P0 — plataforma base (agora)

1. ~~G7~~ — ✅ diagnóstico de target completo no security/web.
2. ~~G6~~ — ✅ `kof.test` estruturado (`test "nome" { }` nos 3 targets,
   runner sintetizado em compile-time, `process.exit(code)`).
3. ~~G3~~ — ✅ `kof.config` (JVM + **Native** + JS); CONF001 fechado 16/09.
4. ~~G2~~ — ✅ `kof.http` client.
5. ~~G1~~ — ✅ `kof.db` + `kof.orm` nível 0 completo (JDBC idiomático, SQLite
   nativo, transactions, entity, migrations, **where com operadores**,
   **saveAll batch**, **page/count/deleteAll**, **MariaDB/PostgreSQL reais**,
   MongoDB); próximo: pools (ORM no Native x86-64 fechado 22/09, F2d1–F2d7). Query DSL tipada ✅ 01/09; `kof.db` no JS ✅ 16/09 (DB001 fechado), `kof.orm` no JS ✅ 18/09 (ORM001 fechado).
6. ~~G4~~ — ✅ `kof.validation` (13 predicados nos 3 targets; `KofValidationTest` 3/3).
7. ~~G5~~ — ✅ `kof.observability` (health/readiness/liveness, counter/increment/gauge, requestId/correlationId — JVM/Native/JS; `KofObservabilityTest` 10/10).
8. ~~G8~~ — ✅ `kof.time.sleep` + `interval`/`cancel` 3 targets (JS: fila cooperativa — TIME001 fechado 02/09) + **cron 17/09** (JVM/JS real, Native `CRON001`; §274).
9. ~~G10~~ — ✅ security no Native (PBKDF2, SHA-512, JWT HS256, AES-GCM em asm — `KofSecurityTest` E2E nativos) + config/log (asm).
10. ~~G9~~ — ✅ rate limiting, sessions, API keys (`security.rateLimit`, `sessionCreate`/`sessionGet`/`sessionDestroy`, `apiKeyGenerate`/`apiKeyValid` — JVM/Native/JS; `KofSecurityG9Test` 3/3).
11. ~~G12~~ — ✅ TLS/HTTPS (`web.listenSecure(port)` — JVM, `SSLServerSocket` + self-signed; `kof.http` HTTPS trust-all; `KofWebTlsTest` 7/7; Native/JS `WEB002`).

## P1

messaging (`kof.concurrent.Queue`, event bus, adapters Kafka/AMQP),
~~caching~~ — ✅ `kof.cache` (30/08, 3 targets),
~~resilience (retry/timeout/circuit breaker)~~ — ✅ `kof.http` (30/08, JVM+JS; **§259 CLOSED 17/09 — real nos 4 alvos nativos**),
~~WebSocket/SSE~~ — ✅ JVM (30/08; `KofWebWsE2ETest`/`KofWebSseE2ETest`); hardening/limites/observabilidade `app.configure`/`app.stats` (04/09),
GraphQL/gRPC (interop), HTTP/2.

## P2

batch, LDAP, OAuth2/OIDC completo, sessions avançadas, OpenAPI,
mail/SMTP, CLI argument parsing em Kof, modular architecture
(`service UserService { }`, módulos multi-arquivo, boundaries).

## P3

AI (model clients, embeddings, RAG, tool calling — decidir stdlib vs
módulo externo), cloud integrations, provider adapters.

---

# 8. ESTRATÉGIA DE IMPLEMENTAÇÃO

1. **Convergir, não duplicar**: toda capacidade nova passa pelo fluxo
   `SEARCH → EXISTE? → AUDIT/TEST → GAP → DESIGN → IMPLEMENT → TEST →
   DOCUMENT` (§17 do enunciado). Nunca criar `KofSecurity2`/`KofWeb2`.
2. **Atingir P0 por camadas** (cada camada entrega valor sozinha):
   a. diagnóstico de target (G7) + suíte estruturada de testes (G6);
   b. config (G3) + http client (G2) — habilitam testes e integrações;
   c. database (G1) — o maior motor de aplicações reais;
   d. validation (G4) + observability (G5);
   e. web security (G9, G12) — fechar o ciclo "produção".
3. **Cada módulo só é "DONE" com**: API idiomática + type safety +
   targets aplicáveis + testes unit/E2E + stress + benchmark + security
   review + docs + learn + training + exemplo real (Definition of Done).
4. **JVM primeiro** para módulos com backend pesado (database, TLS);
   Native e JS seguem com as primitivas já existentes (asm, kof_platform);
   gaps com diagnóstico, nunca stubs silenciosos.
5. **Documentação contínua**: atualizar `docs/stdlib/stdlib.md` e este documento
   a cada módulo entregue; criar `docs/database.md`, `docs/messaging.md`,
   `docs/stdlib/observability.md`, `docs/configuration.md`, `docs/testing.md`,
   `docs/platform.md` conforme cada módulo ganha corpo.

---

# 9. DECISÕES REGISTRADAS

- **Sem DI/container**: resolução direta e construções nativas
  (`service`/`component` planejados) — ver `docs/philosophy.md`,
  `docs/stdlib/security.md` §2.
- **Database SQL-first**: `db.query` + prepared statements como base;
  ORM opcional, nunca obrigatório — `docs/stdlib/DATABASE_VISION.md`.
- **JWT HS256 fixo** no v1 (sem confusão de algoritmo); rotação e
  assinatura flexível ficam para a camada P2 de identity.
- **`new` aceito por retrocompatibilidade**, não recomendado.
- **AI**: decisão stdlib vs módulo externo adiada até a P3.
- **Observabilidade**: tooling REAL 20/09 — `kof bench` + `kof profile --methods` amostragem por método (JVM: JFR próprio `jdk.ExecutionSample`, relatório na linha `.kf` via LineNumberTable; JS: `--cpu-prof` do Node + `.mjs.map` de volta à linha Kof; face nativa pendente) + `kof.log`
  (níveis, stderr — JVM); health/metrics/request IDs entram em P0-G5.
- **Configuration**: `kof.config` (JVM) segue a precedência
  arquivo explícito > env > profile > default; typed via
  `config.str/int/long/bool`; CONF001 fechado 16/09.
