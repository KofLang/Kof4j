[English](stdlib-web.md) | [Português](stdlib-web.pt_BR.md)

# stdlib web — Stack Web Nativa do Kof

**Última atualização:** 30 de dezembro de 2026
**Versão:** 0.6.7 (`kof.http` JVM+JS + retry/circuit; WebSocket/SSE JVM + hardening)
**Status:** implementado (Fase 1 do plano de independência do Spring) — `kof serve` + `kof.http` JVM+JS + `app.ws` (JVM; JS 30/12 #1158; Native x86-64 30/12 #1159) + `app.sse` (JVM; JS handler-scoped 16/09; Native x86-64 30/12 #1159) + limites/contadores

---

## 1. Filosofia

> Uma aplicação web Kof não precisa de Spring. HTTP, rotas, JSON, contexto de
> request e middleware são parte do ecossistema Kof.

Nenhuma dependência externa: o servidor HTTP é gerado dentro do runtime JVM do
próprio programa compilado (`dev.kof.runtime.KofRuntime`). Sem servlet
container, sem Spring MVC, sem annotations.

## 2. Exemplo completo

```kof
record User(String name, Int age)

main() {
    var app = web.app()

    // Middleware: retorna null para continuar; String para responder direto
    app.use {
        if (header("x-auth") == "secret") {
            return null
        }
        return "{\"error\": \"unauthorized\"}"
    }

    app.get("/hello") {
        return "Hello from Kof"
    }

    // Path parameter + query string
    app.get("/users/:id") {
        return "user " + param("id") + " q=" + query("name")
    }

    app.get("/agent") {
        return "agent=" + header("user-agent")
    }

    app.get("/me") {
        return method() + " " + path()
    }

    // Corpo da request
    app.post("/echo") {
        return "got:" + body()
    }

    // JSON tipado de ponta a ponta
    app.post("/user") {
        var user = json.decode<User>(body())
        return json.encode(user)
    }

    app.listen(8080)
}
```

```bash
kof serve app.kf              # compila e executa (a app chama app.listen)
kof run app.kf                # idem — o programa inicia o próprio servidor
```

## 3. API

### `web.app()`

Cria uma aplicação. O valor retornado (`kof.web.App`) é um handle; em runtime
é um identificador de registro interno.

### Rotas

| Chamada | Método HTTP |
|---------|-------------|
| `app.get(path) { ... }` | GET |
| `app.post(path) { ... }` | POST |
| `app.put(path) { ... }` | PUT |
| `app.delete(path) { ... }` | DELETE |
| `app.patch(path) { ... }` | PATCH |
| `app.options(path) { ... }` | OPTIONS |

O corpo `{ ... }` é um lambda trailing — o handler da rota. Um handler pode
também ser passado explicitamente: `app.get("/x", handler)`.

- `path` suporta segmentos com parâmetro: `/users/:id` (prefixo `:`).
- Quando várias rotas casam, a literal vence: no primeiro segmento em que duas rotas diferem, um segmento literal ganha de um `:param` (`/posts/seals` antes de `/posts/:id`), seja qual for a ordem de registro (JVM e JS).
- O handler retorna `String` (corpo da resposta, 200) ou `null` (404).
- A resposta detecta JSON automaticamente quando o corpo começa com `{` ou `[`
  (`Content-Type: application/json`).

### Middleware

`app.use { ... }` registra um middleware executado antes do roteamento.
Retorno `null` → continua; retorno `String` → resposta imediata (200).

### Segurança (`app.security()`) — D-SEC C18 (14/09)

| Chamada | Descrição |
|---------|-----------|
| `app.security()` | Middleware composto com defaults seguros (headers de hardening) |
| `app.security(opts)` | Idem, com overrides via `Map` |
| `app.policy(prefix, opts)` | Política de recurso — mesmos opts, aplicada a toda rota sob `prefix` (D-HTTP-POLICIES, F2) |

Aplica a **ordem fixa** rate-limit → CORS → headers → cookies/session → csrf →
auth → RBAC → rota (D-SEC). Substitui a cadeia manual de `app.use`.

Sem argumentos, liga os **headers de hardening** (sempre seguros) e o **CSRF**
para métodos que mudam estado:

- `Content-Security-Policy: default-src 'self'; frame-ancestors 'none'; base-uri 'self'`
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Referrer-Policy: no-referrer`
- `Strict-Transport-Security` — só sob TLS (`listenSecure`)

Um app que nunca chama `app.security()` não manda nenhum desses headers (§823). Antes da 0.8 o runtime os mandava em toda resposta mesmo assim; um app que dependia disso adiciona `app.security()` (ou `app.security(mapOf("csrf", false))` para manter o CSRF desligado). Um escopo `app.policy(prefix, opts)` só os liga com `headers: true`.

Opts documentados (chaves do `Map`; qualquer outra é ignorada):

| Chave | Tipo | Default | Efeito |
|-------|------|---------|--------|
| `headers` | `Bool` | `true` | Liga/desliga os headers acima |
| `cors` / `corsOrigin` | `String` | off | Origem permitida, CSV ou `*`. Origem não listada → 403; preflight `OPTIONS` → 204 |
| `rateLimit` | `String` ou `Number` | off | `"limite/janelaSegundos"` (ex.: `"100/60"`) ou só o limite. Por IP remoto **+ padrão de rota**; excedeu → 429 + `Retry-After` |
| `csrf` | `Bool` | `true` | Double-submit cookie: emite `csrf` (SameSite=Lax) em métodos seguros; exige `X-CSRF-Token` casando com o cookie em POST/PUT/PATCH/DELETE, senão 403. `csrf:false` desliga |
| `sessionHeader` | `String` | off | Nome do header de sessão. Fora dos `publicPaths`, **toda** request (GET incluído) exige sessão válida; ausente/inválida → 401 |
| `publicPaths` / `permitAll` | `String` CSV | — | Allow-list de matchers públicos (ex.: `"/register,/login"`); todo o resto exige autenticação |
| `auth` | `Bool` | `false` | Exige `Authorization: Bearer` JWT válido (secret via `auth.secret`); ausente/inválido → 401 + `WWW-Authenticate` |
| `roles` | `String` CSV ou `List` | — | Exige todas as roles (claims `roles`); falta → 403 (implica auth) |
| `responses` | `Map` | off | Corpos declarativos para as rejeições sintéticas do pipeline: `unauthorized` (401), `forbidden` (403), `tooManyRequests` (429), `notFound` (404). Valor = corpo literal (JSON auto-detectado). Chaves ausentes mantêm os corpos embutidos (retrocompatível) |

**Payloads de rejeição declarativos (D-HTTP-POLICIES):** `responses` substitui o
JSON embutido das rejeições do pipeline — ex.
`o.put("responses", mapOf("unauthorized", "{\"error\":\"nope\"}"))` faz todo 401
responder esse corpo. Chaves ausentes mantêm os corpos de hoje, então adicionar
`responses` é aditivo e nunca muda um status não declarado. Com escopos/endpoints
o payload vem da política **efetiva**, e `notFound` também alimenta os dois
caminhos de 404 (`return null` e rota desconhecida).

**Auth-if-present:** mesmo sem `auth: true`, uma request que **traz**
`Authorization` com token inválido nunca passa (401) — evita "token ruim vira
anônimo". Faz parte do `app.security()` / `app.policy()`: um app que não
configura nenhum dos dois ignora o header (a rota o lê), §781.

```kof
main() {
    auth.secret(secrets.get("JWT_SECRET", "dev"))
    var app = web.app()
    var o = mapOf()
    o.put("cors", "https://app.example")
    o.put("rateLimit", "100/60")
    o.put("auth", true)
    o.put("roles", "admin")
    app.security(o)
    app.get("/admin") { return "ok" }
    app.listen(8080)
}
```

**Security by default:** `listen`/`listenSecure` com `KOF_ENV=production` sem
`app.security()` avisa em `stderr` (nunca falha silenciosamente).

**Políticas de recurso (D-HTTP-POLICIES, F2):** `app.policy(prefix, opts)`
escopa os mesmos opts às rotas sob um prefixo simples de path (`/admin`,
`/api/v1`); `"*"` (ou `""`) significa toda request. O `app.security(opts)` global
segue sendo o default. Para uma request a política **efetiva** é o global
mesclado com todo escopo que casa, **do prefixo mais curto ao mais longo** (o
mais longo vence) — a lei de merge:

- **escalares** (todas as chaves exceto as listas): **o mais profundo vence** —
  chave não declarada é herdada, nunca resetada ao default;
- **listas** (`publicPaths`, `roles`): **união** — allow-lists só crescem, o
  escopo mais profundo adiciona, nunca remove.

```kof
app.security(mapOf("rateLimit", "200/60"))
app.policy("/admin", mapOf("roles", "admin"))       // 20/60 + admin
app.policy("*", mapOf("publicPaths", "/health"))    // público independente do escopo
```

Só prefixo na v1 (sem glob/regex, sem path params). Mesma regra JVM-only do
`app.security`: Native/JS reportam `WEB006`.

**Política por endpoint (F3):** uma rota pode carregar os próprios opts como
segundo argumento (`app.get(path, opts) { … }`, mesmas chaves). É o escopo **mais
profundo**, então vence a política de recurso naquela rota exata; rota sem opts
herda a política de recurso/global. Só se aplica depois que a rota casa — um path
desconhecido continua protegido pelos escopos/global.

```kof
app.policy("/api", mapOf("headers", false))
app.get("/api/show", mapOf("headers", true)) { return "show" }  // hardening de volta
app.get("/api/hide") { return "hide" }                          // herda desligado
```

**JVM-only** — Native/JS reportam `WEB006` (gap honesto, mesmo precedente
`WEB002`/`WEB005`).

### Servidor

| Chamada | Descrição |
|---------|-----------|
| `app.listen(port)` | Inicia o servidor (bloqueante) em `0.0.0.0` |
| `app.listen("127.0.0.1", port)` | Liga UMA interface (serviços somente-locais) — \`app.listen(port)\` mantém o wildcard (#1114) |
| `app.listenSecure(port)` | Idem, com TLS (JVM; self-signed `keytool` + `SSLServerSocket`) |
| `app.port()` | Porta efetivamente vinculada (útil com `listen(0)`) |
| `app.close()` | Encerra o servidor (graceful shutdown) |

`app.listen(0)` vincula uma porta efêmera; `app.port()` revela a porta real.
Um serviço para a máquina local (servidor de teste, sidecar) usa
`app.listen("127.0.0.1", port)`: o curinga é alcançável pela rede, e no macOS
um bind curinga pode dividir uma porta que outro processo segura em 127.0.0.1,
então um cliente de 127.0.0.1 chegaria nesse processo (§825).
`app.listenSecure` está disponível no JVM e no KofJS (self-signed, PEM
próprio, SNI com lista `web.secureHost`, mTLS `listenSecureMtls`, `reloadTls`;
desde A6/#1159 01/01/2027 a face JS está completa — o Native segue `WEB002`).

**Conexões persistentes (JVM):** conexões HTTP/1.1 ficam abertas entre
requisições (RFC 9112 §9.3) — `Connection: keep-alive` em cada resposta,
requisições em pipeline respondidas em ordem, conexão ociosa fechada após 5 s.
Uma requisição com `Connection: close`, HTTP/1.0 sem `Connection: keep-alive`, ou
um corpo com `Transfer-Encoding` recebe `Connection: close` e o socket fecha após
a resposta. Native/JS seguem com uma requisição por conexão (residual `WEB001`).

### Arquivos estáticos (`app.serveDir`) (31/08)

| Chamada | Descrição |
|---------|-----------|
| `app.serveDir(prefix, dir)` | Serve os arquivos de `dir` sob `prefix` (fallback após as rotas dinâmicas) |

O handler devolve o **arquivo em binário** do disco com `Content-Type` pela
extensão (HTML/CSS/JS, imagens, áudio, **vídeo**, fontes, PDF...),
`Cache-Control` e proteção contra path-traversal (`..`). É a alternativa a
colar base64/HTML/CSS em `String` literal no fonte — o app trata o ARQUIVO.

**Range requests**: `serveDir` responde `Range: bytes=...` com `206 Partial
Content` + `Content-Range` + `Accept-Ranges: bytes` (e `416` para range
inválido). Isso é o que permite `<video>`/`<audio>` navegarem e seekarem no
browser — sem Range, o player não consegue posicionar no meio do arquivo.

```kof
var app = web.app()
app.serveDir("/media", "assets")   // GET /media/clip.mp4 → bytes + Range 206
app.listen(8080)
```

```html
<video src="/media/clip.mp4" controls></video>
```

Caminhos relativos do app resolvem contra a raiz do projeto
(`-Dkof.root`, definido pelo CLI `run`/`serve`). **JVM-only** — Native/JS
reportam `WEB005` (gap documentado).

### Health (`app.health`) (01/09)

| Chamada | Descrição |
|---------|-----------|
| `app.health(path)` | Registra um endpoint de saúde built-in (ex.: `/health`) |

`app.health("/health")` responde com o estado do app em JSON
(`{"status":"UP","ready":true,"alive":true}` — valor de
`observability.health()/readiness()/liveness()`) **antes dos middlewares**:
sondas de load balancer/health-check não passam por auth/middleware. O app
também pode montar o próprio: `app.get("/health") { return
observability.health() }`.

```kof
var app = web.app()
app.health("/health")   // GET /health → {"status":"UP","ready":true,"alive":true}
app.listen(8080)
```

### WebSocket (`app.ws`, RFC 6455) (30/08)

| Chamada | Descrição |
|---------|-----------|
| `app.ws(path) { ... }` | Rota WebSocket (route kind `WS`) |
| `wsMessage()` | Texto da mensagem `TEXT` que acionou o handler (String) |
| `wsSend(text)` | Envia um frame `TEXT` de volta pela conexão corrente |

O handshake RFC 6455 e o frame codec (com máscara cliente→servidor) são
implementados dentro do engine HTTP gerado; o handler Kof é chamado por
mensagem `TEXT`. O runtime também trata `PING`→`PONG`, `CLOSE` (ack) e
descarta frames acima do limite configurável de frame (default 1 MiB, close
`1009`).

No host **JS** (#1158, 30/12) o handshake e o codec de frames vivem no
`KofJsWebServer`/`KofJsWsConnection` (host raw-socket Java, a mesma porta do
HTTP/SSE/TLS): `app.ws` responde `101`, `wsSend`/`wsMessage` despacham no pump
single-thread, e cada conexão guarda o contexto da requisição de handshake
(`param`/`query`/`header`). Limites `app.configure` e `stats()` seguem JVM
(`stats()` → `WEB001` no JS).

No host **Native x86-64** (30/12, #1159) a rota é handler-scoped:
`app.ws` registra uma rota kind `2` (`NativeWebWs`: `kof_web_ws_route`), o
runtime valida o handshake `Upgrade`/`Connection`/`Sec-WebSocket-Version: 13`/key
(`101 Switching Protocols` com `Sec-WebSocket-Accept` de SHA-1 + Base64,
`400 Bad Request` caso contrário) e roda o codec de frames RFC 6455
(máscara obrigatória, `PING`→`PONG`, `CLOSE` ack, close `1003` fragmentado,
`1002` sem máscara, `1009` acima do teto de 1 MiB); `wsSend`/`wsMessage` são os
hooks do runtime (`kof_web_ws_send`/`kof_web_ws_message`). Os alvos cross
(riscv64/aarch64) mantêm `WEB004`.

```kof
app.ws("/chat") {
    var m = wsMessage()
    if (m == "bye") {
        return
    }
    wsSend("echo: " + m)
}
```

### Server-Sent Events (`app.sse`) (30/08)

| Chamada | Descrição |
|---------|-----------|
| `app.sse(path) { ... }` | Rota SSE (route kind `SSE`); o handler recebe o sender como parâmetro `sse` |
| `sse.send(data)` | Evento sem nome (`data: ...`) |
| `sse.event(name, data)` | Evento com nome (`event: name\ndata: ...`) |
| `sse.close()` | Encerra o stream do cliente |
| `sse.isOpen()` | `Bool` — o stream segue aberto |

No host **JS** (Graal) o SSE é **handler-scoped**: os eventos são escritos durante
o corpo do handler e o stream fecha quando ele retorna — o pump é single-thread,
então push pós-return e múltiplos clientes simultâneos são o residual `WEB003`
ali. No JVM cada conexão SSE é independente (ThreadLocal por conexão). Nos dois, os headers
`Content-Type: text/event-stream`, `Cache-Control: no-cache`,
`Connection: keep-alive` e `X-Accel-Buffering: no` são emitidos; os headers que o middleware e o `app.security()` definem (request id, CORS, cookies) entram depois dos fixos — os headers fixos do stream mantêm seus valores (um `Content-Type` de middleware nunca substitui `text/event-stream`, #1066).

```kof
app.sse("/events") {
    sse.send("one")
    sse.event("tick", "two")
    sse.close()
}
```

`app.ws` está disponível no **JVM**, no **JS** (desde 30/12, #1158, sobre o
`KofJsWebServer`) e no **Native x86-64** (desde 30/12, #1159, handler-scoped
`NativeWebWs`, rota kind 2); `app.sse` funciona no JVM, no **JS** (desde 16/09,
handler-scoped) e no **Native x86-64** (desde 30/12, #1159, handler-scoped,
`NativeWebSse`). Nos alvos **Native** cross (riscv64/aarch64) a rota WebSocket
é `WEB004` e o SSE é `WEB003` (`stats()` → `WEB001` no JS).

### Limites e observabilidade (`app.configure`, `app.stats`)

| Chamada | Descrição |
|---------|-----------|
| `app.configure("maxConnections", n)` | Cap de conexões concorrentes (default `1024`); acima disso responde `503` |
| `app.configure("maxFrameBytes", n)` | Limite de frame WebSocket mutável (default `1 MiB`) |
| `app.configure("maxMessageBytes", n)` | Limite de mensagem WebSocket mutável (default `8 MiB`) |
| `app.configure("idleMs", n)` | Idle timeout aplicado a WebSocket e deadline SSE |
| `stats("SSE_CONNECTIONS_ACTIVE")` | Conexões SSE ativas |
| `stats("WS_CONNECTIONS_ACTIVE")` | Conexões WebSocket ativas |
| `stats("SSE_EVENTS_SENT")` | Eventos SSE enviados |
| `stats("WS_MESSAGES_RECEIVED")` / `stats("WS_MESSAGES_SENT")` | Mensagens WS recebidas/enviadas |

`app.configure` atua no app corrente (por handle); as estatísticas são
globais por JVM e devolvidas como `String`.

### Contexto de request (dentro de handlers/middleware)

| Função | Retorna |
|--------|---------|
| `param("id")` | Path parameter (`String` — só rota matchada chega ao handler) |
| `query("name")` | Query parameter (`String?` — `null` se ausente; narrow antes de deref) |
| `header("x-auth")` | Header case-insensitive (`String?` — `null` se ausente; narrow antes de deref) |
| `body()` | Corpo cru da request |
| `method()` | Método HTTP ("GET", "POST", ...) |
| `path()` | Caminho da request |
| `remoteAddr()` | Endereço TCP do peer da request (`"127.0.0.1"`, `""` quando desconhecido) — atrás de um proxy o cliente é o header `x-forwarded-for` (#1110). JVM e JS; no Native é `WEB001` |
| `status(code, body)` | Define o status da resposta e retorna o corpo — use como retorno (ex.: `return status(201, "{\"ok\":true}")`) |
| `headerSet(name, value)` | Adiciona um header de resposta (ex.: `headerSet("X-Total", "42")`); um `Set-Cookie` repetido (qualquer caixa) REPETE em vez de substituir (RFC 6265 §3), todo outro header mantém last-wins, e CR/LF no nome ou valor é recusado (a rota responde 500 — RFC 9112 §5, #1012) |

O contexto é por-request (ThreadLocal em runtime) — handlers podem ser
concorrentes sem estado compartilhado. `status(code, body)` e
`headerSet(name, value)` permitem respostas ricas (status customizado +
headers) — antes os handlers só produziam 200/404 automáticos.

## 4. Concorrência

Cada conexão é tratada em uma virtual thread (JVM). O programador escreve
handlers síncronos; o runtime decide a estratégia. Handlers SSE rodam no
`KOF_SSE_HANDLERS` compartilhado e têm deadline `idleMs * 4`; em timeout o
stream é fechado e a task cancelada.

### gRPC (`app.grpc`, B4/#1163)

`app.grpc(service, handler)` registra um serviço gRPC h2c no mesmo listener
das rotas HTTP: `handler(path: String, message: Byte[]) -> List<Byte[]>` devolve
uma mensagem (unary) ou N (server streaming); String lançada responde
`grpc-status: 13`, serviço/método desconhecido responde `grpc-status: 12`
(UNIMPLEMENTED). O handler de conexão detecta o preface HTTP/2 antes do parser
HTTP/1.1, então rotas normais seguem funcionando na mesma porta. JVM primeiro:
JS/Native/cross recusam em compile-time com `WEB009` (Android `AND002`).
Contrato completo, o gerador de stubs `.proto` (`libs/grpc/ProtoGen.kf`) e as
provas de interop de referência estão em [`docs/stdlib/grpc.pt_BR.md`](grpc.pt_BR.md).

## 5. Limitações atuais (Fase 1, 0.6.3)

- O target `js` suporta a base da stack web (`web.app()` + rotas + context-fns com runtime: param/query/header/body/method/path/status/headerSet — `WEB001` fatia honestidade 16/09), **SSE handler-scoped** (`app.sse` + `sse.send/event/close/isOpen` + `sse()`, framing/headers idem JVM — 16/09) e **WS ✅ 30/12 (#1158)** (`app.ws` + `wsSend`/`wsMessage` sobre o `KofJsWebServer` — host raw-socket, handshake RFC 6455 + codec de frames, teto de 1 MiB, PING/PONG, close codes, contexto da requisição preservado por conexão); gaps residuais: SSE push depois do retorno do handler e múltiplos clientes simultâneos (`WEB003`) e `stats()` reportado em compile-time (`WEB001`); `kof.http` já funciona no JS via `Java HttpClient`.
- O target `native` (`x86_64`/`riscv64`/`aarch64`) tem a base do servidor web desde 03/09 (`NativeWebRuntime.java`: accept/route/lambda/body, `KofWebNativeE2ETest` 4/4); no x86-64 o contexto carrega `method()`/`path()`/`param()`/`status()`/`query()`/`headerSet` (20-21/11), keep-alive/pipelining (25/12) e SSE/WS handler-scoped (30/12, #1159 — `NativeWebSse`/`NativeWebWs`); residuais: TLS `WEB002` (nas três arches), ws `WEB004` e sse `WEB003` no riscv64/aarch64.
- `app.ws` é JVM + JS (30/12, #1158) + Native x86-64 handler-scoped (30/12, #1159 — `NativeWebWs`, `NativeWebWsE2ETest` 14/14; cross `WEB004`). `app.sse` é JVM + JS handler-scoped (16/09) + Native x86-64 handler-scoped (30/12, #1159 — `NativeWebSse`, `NativeWebSseE2ETest` 4/4; cross `WEB003`, push pós-return no JS `WEB003` residual).
- `app.serveDir` (arquivos estáticos + Range 206/416) é JVM + KofJS (01/01/2027 A14/#1159: `KofJsServeDirBridge` + fallback do pump, `KofMediaJsE2ETest` 3/3); Native segue `WEB005`.
- Hardening PR6 (connection cap, limites `maxFrameBytes`/`maxMessageBytes`,
  `idleMs`, `app.stats`) é JVM; backpressure e fragmentação seguem follow-up.
- `kof.http` client — ✅ JVM+JS (27/08; `timeout/retry/circuit` em paridade 30/08), Native ✅ (asm HTTP/1.1; configuradores `timeout/retry/circuit` são REAIS nos 4 alvos nativos desde 17/09 — §259 FECHADO; o ramo `HTTP002` continua morto porque `KofHttp.supportedOn` sempre devolve `true`).
- Middleware/rotas de outros métodos HTTP além dos listados: futuramente.

> Fechas nesta fase (27–30/08): status codes + headers customizados
> (`status(code, body)` / `headerSet(name, value)`); `kof.cache` nos 3
> targets; `WebSocket` (`app.ws`) + `SSE` (`app.sse`) no JVM; `http.retry`/
> `http.circuit` em paridade JVM+JS.

## 6. Testes (0.6.0)

`KofWebE2ETest` 10 + `KofHttpServerTest` 8 + `KofHttpE2ETest` 4 (JVM+JS,
27/08) + `KofWebTlsTest` 5 + `KofWebSseE2ETest` 7 + `KofWebWsE2ETest` 11 + `KofWebWsJsE2ETest` 13 +
`KofWebStreamE2ETest` 4 + `KofWsFrameTest` 7 + `KofHttpResilienceE2ETest` 3 +
`KofWebHardeningTest` 6 —
cada teste compila um programa Kof, executa o bytecode/JS como subprocesso e
exercita o servidor/cliente com sockets reais (routing, path params, query,
headers, body, JSON round-trip, middleware, 404, múltiplas rotas com lambda
trailing, `http.get/post/put/delete` + TLS + `retry`/`circuit`, handshake
WebSocket RFC 6455, frame codec com máscara, SSE eventos nomeados/multi-line,
streaming WS/SSE concorrente).

## 7. Arquitetura

```
Kof source (.kf)
   ↓ CompilerDriver
Kof IR (KofCall kof_web_*)
   ↓ JvmBackend
bytecode JVM
   ↓
dev.kof.runtime.KofRuntime (gerado)  ← engine HTTP embutido no programa
   ├── KOF_WEB_APPS (registro de apps)
   ├── WebRoute (method, segments, params, handler, kind)
   ├── SseConnection / WsConnection / WsFrame
   ├── WebRequest (method, path, query, headers, body)
   └── accept loop (virtual threads) + dispatch
```

As chamadas `kof_web_*` são resolvidas em compile-time pela tabela `KofWeb`
(dança análoga a `KofIo`): o programador nunca vê threads, sockets ou parsing
HTTP.

## 8. Referências

- Plano: `docs/development/DECISIONS.md` §D-SPRING (Fase 1)
- Status: `docs/status.md`
- Roadmap: `docs/development/roadmap.md` (Fase 3 — Web Platform)
