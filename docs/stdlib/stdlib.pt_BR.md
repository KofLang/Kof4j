[English](stdlib.md) | [Português](stdlib.pt_BR.md)

# Kof Standard Library — Arquitetura

**Última atualização:** 12 de setembro de 2026
**Versão:** 0.6.7

> A Standard Library do Kof é a plataforma: HTTP, REST, auth, autorização,
> validação, serialização, database, messaging, observabilidade e testing
> devem ser construídos com a própria plataforma — sem dependência
> arquitetural de frameworks externos.

---

# 1. PRINCÍPIO

```text
intenção → Kof → resultado
```

A API pública é simples; a implementação interna é eficiente. O compilador
conhece cada chamada de stdlib em compile-time e a mapeia para o runtime
mais direto de cada target (JVM bytecode, assembly nativo, JS idiomático).

---

# 2. MECANISMO

Cada módulo da stdlib é uma **tabela de dispatch compile-time**:

```text
KofSecurity.java / KofWeb.java / KofIo.java / KofUi.java
        │
        ├── SemanticAnalyzer   → tipos das chamadas (inferência/checagem)
        ├── CompilerDriver     → lowering para KofCall(kof_*)
        ├── JvmRuntime         → KofRuntime gerado (javax.crypto, java.nio...)
        ├── NativeRuntime      → assembly x86-64 (syscalls, sem libc)
        └── JsBackend          → kof-runtime.mjs (JS puro + kof_platform)
```

Gaps de target produzem **diagnósticos claros em compile-time** (SECN00x,
CONC001, JSN00x) — nunca comportamento silenciosamente diferente.

> **Entrega:** o compilador inclui só o que o programa usa (tree-shaking
> por alcançabilidade — ver `docs/stdlib/stdlib-loading.md` com os números
> travados no `ArtifactSizeTest`).

---

# 3. MÓDULOS

| Módulo | Estado | Notas |
|--------|--------|-------|
| `kof.core` | ✅ | println, strings, arrays, aritmética; `enum Name { A, B }` + `values()/valueOf()/name()` + `==` por conteúdo — 3 targets (`KofEnumTest`); **0.2.0**: pattern matching `case String s` + `Point(x,y)` e `String?` básica (3 targets) |
| `kof.collections` | ✅ | `List<T>` `listOf` + `map/filter/reduce` (0.2.0, 3 targets); `Map<K,V>` (mapOf + put/get/remove/contains/size/keys/values/clear/isEmpty) e `Set<T>` (setOf + add/contains/remove/size/clear/isEmpty) — **3 targets** (Native: asm próprio sobre layout List; Set usa tag de tipo p/ equals); `Box<T>` via `substituteTypeVariable` `CompilerTypes.java:423` |
| `kof.io` | ✅ | `File/Path/Directory`, readFile/writeFile — JVM/Native/JS |
| `kof.time` | ✅ | `now()`, `sleep`, `interval`/`cancel` (3 targets — JS via fila cooperativa bombeada por `time.sleep`, TIME001 fechado) + calendário civil `isLeapYear/daysInMonth/dayOfWeek/daysBetween` (4 alvos) + `addDays`/`diffDays` em data ISO (5 alvos: JVM/Script `java.time` + JS algoritmo civil + x86 asm `RuntimeTimeIso` + riscv/aarch B33 — TIME002 fechado 11/09) — `KofTimeE2ETest` |
| `kof.json` | ✅ | encode/decode; objetos/records JVM+Native+JS (JSN002), Float/Double + arrays `Double[]`/`Float[]` (JSN001) e arrays `Int[]/Long[]/Bool[]/String[]` (JSN003) — Native completo 31/08 |
| `kof.http` | ✅ | `kof serve` (KofHttpServer, thread pool) — JVM; `kof.http` client `http.get/post/put/delete/patch/options/status` — JVM/JS/**Native 03/09** (HTTP/1.1 asm, `NativeHttpRuntime`, IPv4 só; https→throw); retry/circuit/timeout aceitam chamada mas só implementados em JVM/JS (`HTTP003`). **Assíncrono:** `var h = spawn http.get(url); await h` → `Handle<String>` nos 3 targets — no Node/browser é o único caminho real (fetch→Promise, §133; a chamada síncrona lá devolve o Promise cru — face síncrona não existe em JS puro, §133/HTTP003) |
| `kof.web` | ✅ | `web.app()`, rotas, middleware `app.use`, `listenSecure(port)` TLS, `status(code[, body])`/`headerSet`, `app.ws` (WebSocket RFC 6455) + `app.sse` (SSE) — JVM + JS (`KofJsWebServer`: TLS ✅ 25/12 + SNI/mTLS/reloadTls A6/#1159 01/01/2027, WS ✅ 30/12 #1158, SSE handler-scoped 16/09; residual `stats()` = `WEB001`, push SSE pós-return = `WEB003`) (Native x86-64: SSE ✅ 30/12 #1159 + WS ✅ 30/12 #1159 handler-scoped; residual: TLS `WEB002`, ws `WEB004` e SSE `WEB003` no cross riscv64/aarch64, rest `WEB001`) |
| `kof.security` | ✅ (v1 + G9) | passwords, crypto, jwt, secrets, auth, security, rateLimit, sessions, apiKeys — 3 targets; free-list Native 27/08 — ver `docs/stdlib/security.md` |
| `kof.concurrent` | ✅ | `spawn` (statement) + `val r = spawn f()` / `await r` (handle tipado) — JVM (virtual threads) + Native (pthread, 31/08, `CONC001` fechado) + JS event-loop (`CONC003` fechado 03/09) |
| `kof.test` | ✅ | `kof test` (`test "nome" { }` nos 3 targets) + `assert` — `StructuredTestE2ETest` 12/12 (medido 11/10); a suíte oficial de equivalência é 90 casos / 360 checagens (`tests/run-golden.sh`, `test-architecture-plan`) |
| `kof.cli` | ✅ | `kof build/run/serve/check/md/test/bench/profile/inspect/decompile/translate/compare/migrate/debug/info/lsp/install/script/repl/init/new/connector/legacy/deps/deploy/workflow/makealive/c/fmt/editor/config/version` (32 comandos — medidos no `Main.java`; ver `docs/status.md`; debug DAP, `kof script --watch` SIGPIPE fix 27/08) |
| `kof.script` | ✅ | `KofScript` top-level `var`/`val` → campos estáticos de `KofScriptGlobals` + REPL (suíte core `kof-script` 64/0, medido 11/10 — `KofScriptTest` 25/25, `KofScriptStdlibParityTest` 22/22, `KofScriptSyntaxCoverageTest` 9/9, `KofReplTest` 6/6, `KofScriptReplTest` 2/2; as classes de interop são separadas; o antigo sugar `let` foi removido em `183cb048` — ver §263) |
| `kof.c` | ✅ | `KofCcompiler` C subset (`int` globals, `void` funcs, `if`/`while`/`*(int*)`/`&`) → native x86_64 (5 testes kof-c-compiler, 27/08) |
| `kof.metrics` | ✅ | `kof bench`/`kof profile` (harness + baseline, 37 benchmarks, `benchmark.yml` threshold 1.20) |
| `kof.rest` | ⏳ | planejado |
| `kof.database` | ✅ | `kof.db` (JVM JDBC: H2/MySQL/MariaDB/PostgreSQL; Native SQLite via `.so` direto + MySQL wire real no x86-64 — auth scramble SHA-1; **riscv64/aarch64 SQLite ✅ 15/09** link-by-use `libsqlite3` + fatias `RtB46/RtB47`; JS **✅ 16/09** nao-tipado via ponte no host GraalJS, tipado `query<T>` **✅ 18/09** (`DB002` fechado)) + `kof.orm` (entity, create/save/saveAll/find/where/count/page/delete/deleteAll/migrate; **coluna tipada em where/count: literal não-campo → `ORM003` em compile-time**; JVM + MongoDB; Native `ORM001`, JS FECHADO 18/09 (`KofJsOrmBridge`)) — ver `docs/stdlib/DATABASE_VISION.md` |
| `kof.messaging` | ✅ | `kof.mq` publish/subscribe/queue — **3 targets** (JVM in-memory; Native asm 01/09; JS in-process) — `KofMqE2ETest` 6/6 (medido 11/10) |
| `kof.supervisor` | ✅ | Núcleo OTP (issue #83): `supervisor(name).child(id,fabrica,politica)`+`restartLimit`+`escalate`+`start`/`stop`/`stats` — host **puro-Kof** injetado por `import kof.supervisor` (mecanismo android-host). **JVM+Script ✅ 11/09**, **Native x86 ✅ 15/09** (§129 fechado — chain TLS por thread + handler por worker); **Native riscv64/aarch64 ✅ 19/09** (§129 port cross — tabela de cadeia por-TID `kof_exc_slots`; `OTP001` removido), **JS ✅ 18/09** (§132 fechado — `time.sleep` async cooperativo; `OTP002` levantado; `supervisorJsParity`). **S3 ✅ 14/09**: `restartLimitWindow(max, windowMs)` (janela deslizante, anel por filho), `.clock(nowFn)` (injetável, DD-OTP-10), `stats().dropped` = filhos temporary de fato descartados. `KofSupervisorE2ETest` 16/16 |
| `kof.validation` | ✅ | `validation.required/notBlank/minLength/maxLength/lengthBetween/isEmail/isUrl/matches/isInt/isLong/inRange/min/max` — JVM/Native/JS (`KofValidationTest` 34/34, medido 11/10) |
| `kof.logging` | ✅ | `log.debug/info/warn/error`, níveis, off — JVM+Native (asm, `kof_log_*`, 27/08) — `KofLogE2ETest` + `NativeLogE2ETest` |
| `kof.observability` | ✅ | `observability.health/readiness/liveness`, `counter`/`increment`/`gauge`/`histogram`/`metrics()`, `requestId()`/`correlationId()`/`traceId()`/`spanId()`/`spanStart`/`spanEnd`, **`exportSpans()` (OTel OTLP/JSON — JVM/JS/Native, B5 01/01/2027; `OBS003` aposentado)** + biblioteca de propagação `traceparent` W3C `libs/otel/TraceContext.kf` — JVM/Native/JS (`KofObservabilityTest` 12/12, `OtelTraceContextE2ETest` 5/5; `OBS002` 16/09) |
| `kof.cache` | ✅ | `cache.get/set/set(key,v,ttl)/ttl/delete/clear` — 3 targets (fix nativo 30/08) — `KofCacheE2ETest` (5) |
| `kof.scheduler` | ✅ | `scheduler.every(n, fn)`/`cancel(id)` — JVM (ScheduledExecutor) + JS (setInterval) + Native (`SCHED001` fechado 31/08 — thread por job, cross 05/09). `at(cron, fn)` = cron real de 5 campos em UTC (JVM + JS, 17/09); Native recusa em compile-time (`CRON001`) |
| `kof.process` | ✅ | `process.run`/`process.spawn` (subprocesso com stdin/stdout vivos) — **JVM ✅ (ProcessBuilder) / JS ✅ (host GraalJS) / Native x86-64/riscv64/aarch64 ✅ (26/09); só o MCU/riscv32 freestanding = `PROC001`** — `DomainGapCodesTest` |
| `kof.config` | ✅ | `config.get/env/has`, `config.str/int/long/bool(name, fallback)`, `config.required`; interpolação `${key}`; `kof config gen` gera template; precedência `KOF_CONFIG` > env `KOF_<KEY>` > profile > `kof.config` — 3 targets (JVM/Native asm `/proc/self/environ`/JS) — `KofConfigE2ETest` (11) |
| **STDLIB** (`math`/`strings`/`encoding`/`uuid`/`validation`-ext/`time`-calendário/`net`; namespace via `KofStd`/`KofTime`/`KofValidation`) | ✅ S1–S8 (parcial nativos) | **plan-stdlib-expansion.** `math`: `clamp/abs/sign/min/max/isEven/isOdd/isPositive/isNegative/isZero` (Int, 4 alvos) + `sqrt(DOUBLE)->Double` (S1b, 10/09: PRIMEIRO Double — JVM/Script/JS/x86 `sqrtsd` + **riscv/aarch B32 `fsqrt.d` (MATH001 fechado 11/09)**; NaN em <0 = IEEE; bug 94 registra o `NaN==NaN` do interpretador) + `lerp(a,b,t)`/`percentage(part,total)` (Double->Double) + `isInteger`/`isDecimal(DOUBLE)->Bool` (S1b.1, 10/09: escalares Double **puros SSE2** — sem libm; 5 alvos — riscv/aarch B32 11/09; golden travado no oracle JVM medido, harness C isolado 18/18) + `roundTo(value, decimals)` (S1b.3, 14/09: meio-para-longe-do-zero por escala decimal determinística, sem libm; 5 alvos — riscv/aarch B32; `decimals` Int, pode ser negativo; contrato aritmético `roundTo(2.675,2)==2.68`; matriz `stdmathround`). `strings`: `isAlpha/isNumeric/isAlphaNumeric/isAscii/isUpperCase/isLowerCase/count/capitalize/uncapitalize (S11 — espelho do capitalize, 5 alvos)/reverse/repeat/truncate/padLeft/padRight` + `escapeHtml`/`escapeJson` (S3.1/S3.1c) + `removeWhitespace`/`normalizeWhitespace` (S3.2) + `indent(s, n)`/`dedent(s)` (S3.3, 5 alvos: JVM/Script/JS/x86/riscv64/aarch64 B37) + word-converters `toCamelCase/toPascalCase/toSnakeCase/toKebabCase/slugify` — **todos nos 4 alvos** (**STRN001 fechado 09/09**: port riscv B15 + diff golden no qemu). `encoding`: `hexEncode/Decode` + `urlEncode/Decode` (4 alvos); `base64Encode/Decode` + `base64UrlEncode/Decode` (JVM/Script/JS/x86 + **riscv/aarch — ENC002 fechado 09/09**: port riscv B23 + translator, spec tolerante idêntica). `uuid.v4` (JVM/x86/JS + **riscv/aarch — SECN000 fechado 09/09**: getrandom(2) via ecall 278 na fatia B25 + translator; R11 — só a primitiva do SO). `uuid.isUuid` (S3b-ext — shape canônico 36/hex/hífens fixos, **5 alvos — UUID001 fechado no merge beta→main 10/09**: fatia B25 + tradutor; não valida versão/variante). `uuid.v7` (S3b.2 10/09 — RFC 9562: unix-ts-ms 48 bits BE em b0..b5 + version='7' (char 14) + variante 10xx (char 19, máscara igual v4) + rand_a/rand_b; **5 alvos**: JVM/Script (SecureRandom+currentTimeMillis), JS (Date.now+randomBytesHex), x86_64 (RuntimeUuid), riscv64 B25b + aarch64 tradutor (getrandom+kof_time_now); ts<0=>null no riscv, ts>2^48 low-48; travado por KofUuidTest uuidV7{Jvm,Js,Native,CrossArch}). `random`: face beta `randomInt(bound)`/`randomBoolean` (S10a) + `randomString(n, alphabet)` (S10b) + face main `double()/boolean()/int(bound)/hex(n)` (S10, 10/09) — **duas faces convivem no dispatch** (retrocompat aditiva; `double`/`hex` riscv/aarch na fatia B27); **5 alvos**; entropia só do SO (x86 alias `kof_sec_random_int`/`hex`; riscv B27/B28 + translator; JS kof_platform/crypto; JVM SecureRandom); bordas lenientes (`b<=0→0`, `n<=0/alphabet vazio→""`, `hex n<=0→null` em JVM/JS). `validation` ext: BR `isCpf/isCnpj/isCep/isPis/isNis` (4) + `formatCpf/formatCep/formatCnpj` (S12/S12b — pontuação BR, 5 alvos, face leniente: nº errado de dígitos => original, nunca lança; formatPis fora — máscara 11-dígitos ambígua), rede `isIpv4/isIpv6/isMac/isPort` (4), Luhn `isCreditCard` (4), `isDomain` (4, RFC 1123 v1 sem ponto final/IDN). `time` calendário: `isLeapYear/daysInMonth/dayOfWeek/daysBetween` (4, sem gate) + `isWeekend` (S7-ext — wrapper dayOfWeek>=6, 5 alvos) + `addDays`/`diffDays` em data ISO (S7a JVM/Script via `java.time`, S7b JS algoritmo civil sem `Date`, S7c x86 asm `RuntimeTimeIso`, **riscv/aarch B33 — TIME002 fechado 11/09**; 5 alvos). `net` ext: 6 escalares `scheme/host/port/path/query/fragment(STR->STR)` + `queryEncode/queryDecode` (S8, decisão §4 do plano; RFC 3986 subset v1 — sem colchetes IPv6; ausente=>""; nunca lança) em JVM/Script/JS/x86 (RuntimeUri); riscv/aarch — **NET001 fechado 09/09** (B24 + translator). **Front de sockets `net` (D-KOF-NET, TCP+UDP) — superfície bindada 01/10; fatias 1–5 TODAS POUSADAS 02/10: JVM (`JvmRuntimeSockets`), Native x86-64 (`NativeNetFront`), Native riscv64/aarch64 (`NativeRiscvAsmNetCore`/`NetTcp`/`NetUdp`, aarch64 pelo tradutor), JS (GraalJS `KofJsNetBridge`, mesmo `java.net`) e Script (paridade por construção) rodam TCP+UDP reais sobre loopback; `NET002` aposentado para todo alvo de artefato** (`KofNet.supportedOn` aceita JVM/ANDROID/NATIVE/NATIVE_RISCV64/NATIVE_AARCH64/JS; plano `docs/stdlib/network-kofnet-plan.md`). Semântica travada nas matrizes `stdmath`/`stdsqrt`/`stdmathdouble`/`stdstrings*`/`stdenc`/`stdvalidation*`/`stdluhn`/`stdipv6`/`stddomain`/`stdescape`/`stdtime`/`stdtime2`/`stduuidform` (ConformanceMatrixTest; riscv/aarch executam sob qemu). Tutorial: `learn/39-stdlib.md`. Gaps abertos: NAT-STR01 (UTF-8 nos conversores nativos), S10c FECHADO 13/09 (decisão 6a: `random.randomBytesHex` alias de `hex`; `randomBytes` reservado; choice=idiom), bug 94 (`==` NaN do interpretador — semântica congelada). MATH001 FECHADO 11/09 (Double math riscv/aarch B32) · TIME002 FECHADO 11/09 (ISO add/diff B33). |

---

# 4. REGRAS DE DESIGN

1. **Intenção primeiro**: `passwords.verify(pw, hash)` — nunca primitivas
   soltas para a aplicação montar segurança.
2. **Secure by default**: escolhas seguras automáticas (PBKDF2 600k, HS256
   fixo, salt aleatório, comparação constant-time).
3. **Sem cerimônia**: sem injeção de container, sem annotations, sem
   configuração XML/yml obrigatória.
4. **Sem overhead escondido**: cada abstração precisa responder qual é seu
   custo em runtime (docs/architecture/performance.md §8).
5. **Diagnósticos claros**: gaps de target nunca silenciosos.
6. **Java/Spring continuam válidos** como interoperabilidade — nunca como
   dependência arquitetural.

---

# 5. AUDITORIA DO ECOSSISTEMA

A matriz completa de cobertura (inventário, gaps, dependências,
arquitetura, prioridade e estratégia) vive em **`docs/bugs-and-gaps/ecosystem-coverage.md`**
— resultado da auditoria da stdlib contra as capacidades de uma
plataforma moderna (checklist derivado do ecossistema Spring, usado como
matriz de capacidades, não como especificação de API).

Resumo executivo (0.5.0-beta, re-synced 17/09):

| Categoria | Estado |
|-----------|--------|
| core/collections/io/time/json | DONE (3 targets; 0.2.0 acrescenta `map/filter/reduce` + pattern matching + `String?`) |
| security (crypto, jwt, secrets, auth web + G9) | DONE (JVM/Native/JS core; web auth JVM; free-list Native 27/08) |
| web server (`web.app()`) + `kof.http` client | DONE (JVM; `kof.http` JVM+JS + retry/circuit; WebSocket JVM+JS (JS 30/12), SSE JVM+JS handler-scoped) |
| concurrency (`spawn` + `await`) | DONE (JVM + Native pthread (31/08) + JS event-loop (CONC003 03/09)) |
| test (`assert`, `kof test` `test "nome" {}`) | DONE (3 targets; a suíte oficial de equivalência `tests/run-golden.sh` é 90 casos / 360 checagens — ver `test-architecture-plan`) |
| observability | DONE (kof.observability: health/metrics/request IDs — JVM/Native/JS) |
| `KofScript` / `KofCcompiler` / targets riscv64/aarch64 | DONE (KofScript 8, KofC 5, riscv64 toolchain estável) |
| messaging (`kof.mq` 3 targets), scheduling (`scheduler` 3 targets — SCHED001 fechado 31/08), sessions, rate limiting, TLS, WebSocket/SSE (JVM+JS; Native x86-64 30/12 #1159), `kof.cache` (3 targets) | DONE (gaps reais: `WEB002` TLS Native, ws `WEB004` + SSE `WEB003` no Native cross, `stats()` `WEB001` no JS) |
| GC mark-sweep no Native | ✅ sweep real 03/09 (`kof_gc_mark` conservador stack+bss + `kof_gc_sweep` → free-list + `kof_gc_collect_now` manual; `KofGcE2ETest` 9/9, medido 11/10). ✅ **auto-collect na exaustão pousou 19/09** (D1-A, §260 FECHADO: blanket-spill dos 15 GPRs + gate `kof_spawn_count==0` + flag one-shot; `a904317e`) |

# 6. PRÓXIMAS ETAPAS (residual pós-0.2.0)

1. ~~Native aarch64 codegen completo~~ ✅ 03/09 (core completo, tradução linha-a-linha do riscv64; `NativeAarch64E2ETest` verde sob qemu — o "placeholder" era da era 0.2.6; a paridade total com o x86 em JSON/DB/HTTP/concorrência/UI/net é o resíduo, rastreado como `NATIVE002`)
2. ~~GC mark-sweep completo~~ ✅ 03/09 (KofGcE2ETest 3/3)
3. ~~MySQL/MariaDB native completo~~ — ✅ x86-64 fechado 22/09 (scramble + lenenc + handshake/query/prepared + as 13 faces ORM, F2d1–F2d7; cross riscv64/aarch64 aberto)
4. Query DSL tipada `User.query { where age > 18 }` (nível 3 DATABASE_VISION)
5. `kof fmt` (P5) + LSP completo + Debugger DWARF/JS source maps
6. tracing / OpenTelemetry (WebSocket/SSE ✅ JVM+JS e `kof.cache` ✅ 3 targets fechados 30/08)

Histórico fechado: G7 SECN004, G6 `kof.test` estruturado, G3 `kof.config` (JVM+Native), G2 `kof.http` (JVM+JS), G1 `kof.db`/`kof.orm` (SQLite + MySQL scramble), G4 `kof.validation`, G5 `kof.observability`, G8 `kof.time sleep/interval`, G10 security Native, G9 rateLimit/session/apiKey, G12 TLS, 0.2.0 pattern matching + `String?` + `List map/filter/reduce`.

Prioridades e estratégia completas: `docs/bugs-and-gaps/ecosystem-coverage.md` §7-§8.