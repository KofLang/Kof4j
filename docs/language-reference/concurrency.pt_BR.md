[English](concurrency.md) | [Português](concurrency.pt_BR.md)

# CONCURRENCY.md — Modelo de Concorrência Kof

**Status:** Implementado nos 3 targets, concorrência real nos 3 (JVM virtual threads + JS async/await/Promise + Native pthread) — 0.2.6-beta 03/09
**Versão:** 0.6.7
**Data:** 3 de setembro de 2026 (CONC003 fechado — JS deixa de ser sequencial)

---

## 0. Implementado (0.2.6-beta)

### `spawn` — statement

```kof
spawn processarFila()      // chamada de função como tarefa
spawn {                    // bloco inline (lambda sem capturas)
    println("background")
}
```

Semântica implementada:

- a tarefa roda concorrentemente (JVM: virtual threads; Native: OS threads via `pthread_create`);
- o programa **espera as tarefas antes de sair** (join implícito — contador +
  shutdown hook no JVM; `pthread_join` no Native);
- o valor de retorno da função é descartado (fire-and-forget);
- exceções na tarefa são impressas em stderr (não derrubam o programa);
- ~~**Native**: diagnostic `CONC001`~~ — ✅ fechado 31/08: `pthread_create` +
  trampoline + `await`/`pthread_join` + allocator thread-safe (lock futex) +
  join implícito no main (histórico: "spawn: not supported on the Native
  target yet" — gap documentado, nunca mascarado);
- isolamento por valor: a tarefa recebe os argumentos; sem estado
  compartilhado primitivo na linguagem.

### Implementado 0.1.0 → 0.2.6-beta

- `spawn` statement + `val r = spawn f()` + `await r` com `Handle<T>` tipado e unboxing (`KofAwaitTest` 7/7, `KofConcurrency2Test` 10/10) — JVM; JS **async real** via `async`/`await`/`Promise` do GraalJS, fechado 03/09 (`CONC003`, ver seção 4); Native pthread completo (CONC001 fechado)
- `done(h)`/`poll(h)` não-bloqueantes, `cancel(h)`/`cancelled()` (cancel cooperativo) e `selectAny(h1, h2, …)` — JVM + Native (polling 1ms, `KofConcurrency2Test`); JS via handle `{done,value,error,promise}` + `Promise.race` (`cancelled()` sempre `0` no JS — sem thread-local, ver seção 4); Android segue `AND001`
- `awaitTimeout(r, ms)` — valor se a task terminar no prazo; senão lança exceção (capturável via `try/catch`) — JVM (`Future.get(ms)`) + Native (polling 1ms com deadline) + JS (polling cooperativo via `await Promise.resolve()`, dispara de verdade contra task mais lenta — `KofConcurrency2Test.awaitTimeoutSlowTaskJs`)
- `channel<T>()` — FIFO thread-safe com `c.send(v)`/`c.receive()` — JVM (`LinkedBlockingQueue`, `put`/`take` bloqueantes) + Native (lista ligada + mutex futex + polling 1ms) + JS (fila de resolvers pendentes — `receive()` em canal vazio bloqueia de verdade até um `send()` posterior, `KofConcurrency2Test.channelBlocksBeforeSendJs`)
- Lambdas com captura via `BoxN` já suportam `spawn { println(x) }` — inclusive captura de variável mutada de escopo externo, nos 3 targets
- `kof.mq` publish/subscribe/queue — **3 targets** (JVM in-memory; Native asm 01/09, MQ001 fechado; JS in-process); `kof.time interval/cancel` — JVM+Native+JS (TIME001 fechado)

### Não exposto

Nenhuma API de plataforma (Thread/Runnable/Executor) é visível na linguagem.
`Thread.startVirtualThread` é detalhe interno do runtime JVM.

### Próximas iterações (P2)

- ~~filas produtor/consumidor tipadas (`kof.concurrent.Queue`)~~ — ✅ 31/08, canal com bloqueio real 03/09: `channel<T>()` com `send`/`receive` (JVM `LinkedBlockingQueue` bloqueante + Native FIFO futex + JS fila de resolvers pendentes);
- ~~`CONC003` — async real no target JS~~ — ✅ 03/09: `async`/`await`/`Promise` do GraalJS, `KofJsRunner` drena a fila de microtasks (`kofActiveTasks`), ver seção 4;
- scheduler nativo (threads no target Native — depende de futex/clone);
- `select` múltiplo com timeout (`selectAny` já ✅ sem timeout; a combinação com deadline é o próximo passo);
- `cancelled()` real no JS — hoje sempre `0` (limitação conhecida: sem thread-local para contexto "task atual" em async functions intercaladas no GraalJS embutido, ver seção 4).

Concorrência é uma capacidade da **linguagem/stdlib**, não uma coleção de
APIs da plataforma.

O programador expressa **intenção**:

```text
tarefas concorrentes
```

e não:

```text
Thread / ExecutorService / CompletableFuture / pthread / epoll / libuv
```

A decisão de como executar (virtual thread, platform thread, event loop,
worker) pertence ao **target/runtime**.

---

## 2. Semântica (o que a linguagem promete)

### 2.1 Tarefas

Uma tarefa é uma unidade de execução concorrente com:

- início explícito (função ou bloco);
- terminação implícita (fim do corpo);
- resultado opcional (valor de retorno observável);
- falha propagável (exceção da tarefa é observável).

Conceitualmente:

```text
task
```

### 2.2 Isolamento

O modelo Kof proposto é **isolamento por valor** (como o modelo de atores,
sem a cerimônia):

- cada tarefa possui seu próprio contexto de execução;
- comunicação ocorre por **valores trocados explicitamente** (parâmetros,
  retornos, filas);
- **sem memória compartilhada mutável** como modelo primário (elimina data
  races por construção);
- o runtime pode escalar tarefas livremente entre OS threads.

Isso NÃO é decidido ainda — é a direção proposta. Alternativa considerada:
memória compartilhada com sincronização explícita (rejeitada como modelo
primário por reproduzir a complexidade de threads).

### 2.3 Comunicação

Troca de valores entre tarefas através de:

- parâmetros e retornos (estilo "join");
- filas (produtor/consumidor) — implementadas como `channel<T>()` (`c.send(v)`/`c.receive()`,
  `take` bloqueante); o plano original chamava de `kof.concurrent.Queue`;
- callbacks estruturados (não como modelo primário).

### 2.4 Sincronização

- Por construção (isolamento);
- por valores (retorno/fila);
- nunca por locks como API primária.

---

## 3. Sintaxe (escolhida: `spawn` — 0.2.6-beta)

**Implementada nos 3 targets, concorrência real em todos:**

```kof
spawn task()
spawn { println("background") }
val handle = spawn tarefa()   // Handle<T> tipado — 0.1.0
val result = await handle      // unboxing + exceção limpa — 0.1.0
```

`spawn`/`await` funcionam em JVM (virtual threads), JS (`async`/`await`/`Promise` do GraalJS, 03/09) e Native (OS threads via `pthread_create`, 31/08).

**Restrição só-JS (`CONC003-JS-01`):** uma lambda comum passada para
`list.map`/`filter`/`reduce` (ou handler de UI/timer/mq) não pode usar
`await`/`spawn expr`/`channel.receive()` — só o corpo de um `spawn { ... }`
pode. É erro de compilação, não um comportamento silenciosamente errado:
o motivo é que `Array.prototype.map/filter/reduce` do JS é síncrono e não
sabe lidar com um callback que devolve `Promise` — sem essa restrição, o
resultado viraria `Array<Promise<T>>` mascarado de `List<T>`, corrompendo
dado sem erro nenhum. JVM/Native não têm essa restrição.

Rejeitadas: `async { }` (confunde com async/await).

Decisões pendentes:

- como expressar filas/pub-sub (`kof.concurrent.Queue` planned);
- modelo de erro (exceção já propaga via `await` com unwrap `ExecutionException` — ver `KofAwaitTest`).

**Não implementar sintaxe antes da semântica acima ser validada.** — validada 0.1.0.

---

## 4. Mapeamento por Target (0.2.6-beta)

A mesma semântica Kof utiliza implementações diferentes:

| Target | Implementação | Status |
|--------|---------------|--------|
| JVM 21+ | Virtual Threads (scheduler da JVM) | ✅ `await`/`Handle<T>` + `kof.mq` |
| Native x86_64 | OS threads: `pthread_create` + trampoline + `await`/`pthread_join` + `done`/`poll`/`cancel`/`cancelled`/`selectAny` + allocator thread-safe (futex) | ✅ 31/08 (`CONC001` fechado) |
| Native riscv64/aarch64 | OS threads: `clone(220)` + stack por `mmap` + espera por futex em `handle->done` (`nat/NativeRiscvSpawn.java`) + helpers `kof_poll`/`kof_done`/`kof_cancel`/`kof_select_any`/`kof_await_timeout` (`nat/NativeRiscvAsmRtB48.java`) | ✅ 15/09 (helpers `CONC001` fechados — `e8364c97`, cancel por TID real; prova `KofConcurrency2Test.crossNativeConcurrencyHelpersRun` sob qemu, duas arches) |
| JS (GraalJS) | `async`/`await`/`Promise` nativos — coloração async por fixpoint no compilador (`JsBackend.computeAsyncColoring`), handle `{done,value,error,promise}`, canais com fila de resolvers pendentes, `KofJsRunner` drena a fila de microtasks (`kofActiveTasks`) | ✅ 03/09 (`CONC003` fechado) |
| KofScript | JVM via KofScriptGlobals | ✅ |

O código Kof não muda entre targets; no x86_64 não há mais gap de
`spawn`/`await` nem dos auxiliares (`poll`/`done`/`cancel`/`cancelled`/
`selectAny`/`awaitTimeout` — `CONC001` fechado, incluindo o residual), nem
no JS (`CONC003` fechado). Em riscv64/aarch64 o `spawn`/`await` existe
(`clone` 220 + futex) e os auxiliares também: o `CONC001` foi fechado em
15/09 portando os símbolos (`e8364c97` — fatia `NativeRiscvAsmRtB48`, cancel
por TID real via `gettid(178)` gravado no ctid do `clone`). Nota histórica:
entre 11/09 e 15/09 a ausência era um gate R6 honesto —
`ExpressionStaticCallLowerer` emitia **`CONC001`** em compile-time para
`poll`/`done`/`cancel`/`cancelled`/`selectAny`/`awaitTimeout` nesses alvos
(issue #91; antes não havia gate — a call caía no `sanitizeName` genérico de
`NativeRiscvCrossOps.resolveCalleeNameRiscv` e o erro aparecia só no
**link**, como símbolo indefinido, o mesmo padrão do bug 59); o gate foi
removido com o port. Prova:
`KofConcurrency2Test.crossNativeConcurrencyHelpersRun` e
`crossNativeCancelDuringRunningWorker` (qemu, duas arches). O supervisor OTP
também roda no cross desde 19/09 (port do §129 — cadeia de handlers por-TID
`kof_exc_slots`; `OTP001` removido), não só os helpers (lane Native).

No JS especificamente: só lambdas criadas direto num site de `spawn`
("task-lambdas") podem virar `async function`; ver restrição
`CONC003-JS-01` na seção 3. `cancelled()` no JS sempre retorna `0`
(limitação conhecida, sem thread-local equivalente para "task atual" em
async functions intercaladas no GraalJS embutido).

---

No riscv64/aarch64, uma chamada `extern` feita DIRETO num corpo `spawn` é
recusada em compile-time com **CONC0xx**: os TCBs de workers de clone cru
corrompem o heap do glibc quando o caminho do extern toca stdio/IO
concorrentemente (medido, known-bugs §1282-§1286, issue #1172). Chame o extern
do `main` ou mantenha o worker livre de IO. A recusa é **transitiva** (issue #1221, opção 1): um extern alcançado
por um helper chamado de um worker também é recusado na aresta
worker→callee (a mesma análise sobre o grafo de chamadas resolvido), então uma
chamada do `main` ao mesmo helper continua permitida. Nenhum outro alvo tem
essa restrição (o spawn do JVM, JS e Native x86-64 é thread-safe).

---

## 4.5 Supervisor (kof.supervisor — issue #83, 11/09, experimental)

Núcleo de supervisão OTP escrito **em Kof** (host injetado pelo
`import kof.supervisor` — mecanismo do `android-host`, zero mudança de VM):

```kof
import kof.supervisor

supervisor("net")                       // objeto novo por sistema
    .child("conn", Fabrica(), "permanent")  // permanent|transient|temporary
    .restartLimit(5)                    // máximo de reinícios antes de escalar
    .escalate(Handler)                  // callback KofEscalate (opcional)
    .start()                            // dispara os workers
    .stop(2000)                         // encerra controlado (cancel + deadline)
    .stats()                            // KofSupStats(started,restarts,dropped,vivos)
```

- **Observação de falha:** um laço `vigiar` por filho (`spawn` dedicado) faz
  `await` do handle do worker dentro de `try/catch (String)` — a causa original
  chega ao supervisor (`done()`+poll não é usado: polling de handle-falha é
  frágil nos alvos sem preempção).
- **Reinício individual com estado limpo:** a `KofWorkerFactory` fabrica um
  `KofWorker` **novo** a cada reinício (DD-OTP-06) — nunca re-corre o objeto que
  falhou.
- **Políticas (DD-OTP-04):** `permanent` cai→sempre reinicia (terminar normal é
  anomalia); `transient` termina-normal→para, falha→reinicia; `temporary`
  nunca reinicia (descartado).
- **Limite + escala (DD-OTP-07/08):** `restartLimit(max)` → ao estourar, chama
  `escalate.disparou(id,motivo,reinicios)`; sem handler, PARA de reiniciar e
  avisa no stdout (R6 — nunca loop infinito silencioso).
- **Encerramento controlado:** `stop(deadlineMs)` cancela cooperativamente
  (flag `cancelled()` nos targets com threads) e espera o deadline; filhos que
  ignoram o cancel são reportados.
- **Paridade (regra 6):** JVM ✅ · KofScript ✅ · Native x86 ✅ (desde o §129
  fechado, 15/09: o handler chain é TLS por thread e um `throw` em task publica a
  causa no handle; `await`/`selectAny` a relançam no consumidor —
  `selectAny` resolve o handle que conclui primeiro **no tempo** (wall-clock,
  oráculo `anyOf`); não há tie-break por ordem de argumento, então programas não
  devem depender de qual de dois handles instantâneos vence (§291)) · Native
  riscv64/aarch64 ✅ desde 19/09 (port do §129 — cadeia de handlers por-TID
  `kof_exc_slots`; `OTP001` removido) · JS ✅ desde 18/09 (§132 resolvido:
  `time.sleep` é ponto de await — sleep cooperativo async dirigido pela bomba do host
  `KofJsRunner` — então o worker do supervisor dispara e `OTP002` foi levantado;
  nenhum target bloqueia mais no compile-time).

## 5. I/O Concorrente

Código como:

```kof
loadUser(id: UUID): User {
    return database.users.find(id)
}
```

não exige que o usuário saiba se internamente foi usado:

```text
blocking I/O
non-blocking I/O
virtual thread
epoll
event loop
worker
```

Essa decisão pertence ao target/runtime.

---

## 6. Dependências (0.2.6-beta)

- ✅ Lambdas com captura via `BoxN` — implementado (necessário para `spawn { ... }` idiomático);
- ✅ filas (produtor/consumidor) — implementadas como `channel<T>()` (send/receive, bloqueio real 03/09); `kof.mq` também fornece pub/sub. O nome `kof.concurrent.Queue` do plano realizou-se como `channel<T>()`;
- modelo de exceção por tarefa — ✅ unwrap `ExecutionException` no `await` (JVM);
- ✅ OS threads no Native — `pthread_create` + trampoline + futex (31/08, `CONC001` fechado no x86_64); scheduler `scheduler.every/at` no Native segue `SCHED001`.

## 7. Fases de Implementação

1. Semântica validada (este documento);
2. Primitive `spawn`/`async` no JVM (virtual threads quando disponíveis) — ✅;
3. Scheduler Native — ✅ (pthread, `CONC001` fechado);
4. Filas/pub-sub na stdlib — ✅ (`channel<T>()`, `kof.mq`);
5. KofJS — ✅ 03/09 (`CONC003` fechado, ver seção 4).

## 8. Não-Fazer

- Expor `Thread`, `ExecutorService`, `pthread`, `epoll` como API da linguagem;
- locks como modelo primário;
- `CompletableFuture`-style APIs vazando para o usuário.