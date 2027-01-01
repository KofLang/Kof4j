[English](universal-platform.md) | [Português](universal-platform.pt_BR.md)

last: 05/11/2026 — CONCLUÍDO EM KOF PURO e PROMOVIDO para `docs/universal-platform.md` (+EN) pela autorização da mantenedora; a ÚLTIMA fatia (o middleware HTTP da 5.9 `libs/sentinel/Http.kf`) pousou 2/2 JVM+Script depois do conserto de emissor da #1080 (a tipagem do lambda pelo tipo declarado, do PR #1092) e da ponte do interpretador `kof_web_use`; cada pouso que este plano produziu carrega sua E2E
doing: as Fases 4–7 são o plano de desenvolvimento CORRENTE — TODA face pure-Kof das Fases 4–7 está FEITA com prova E2E (4.6 experiments, a metade descritiva da 4.3 + as faces exatas da metade de probabilidade `libs/stats/Probability.kf` 07/11 (sobre `random.double()`; as faces contínuas esperam os primitivos ausentes `math.log`/`math.exp`), a metade escritora da 4.5, o núcleo de detecção da 5.9 + a bomba de ingestão de log `libs/sentinel/LogPump.kf` + a FIAÇÃO POR MIDDLEWARE HTTP `libs/sentinel/Http.kf` 05/11 (destravada pelo conserto de emissor da #1080 + a ponte `kof_web_use` do interpretador), a cadeia de auditoria da 5.10 + o seu export de observability `libs/audit/Observability.kf`, os leitores textuais da 7.1 + o follow-up VCF, o pipeline de QC da 7.3 + a sua orquestração workflow `libs/bio/Workflow.kf`); toda linha restante precisa de R3 (FFI), Arrow, um primitivo matemático ausente, uma decisão da mantenedora ou a ordem de estágios do R12 (registrada linha a linha abaixo). **O PLANO ESTÁ CONCLUÍDO EM KOF PURO E PROMOVIDO para `docs/universal-platform.md` 05/11 pela autorização da mantenedora ("eu autorizo a concluir tudo que ta aberto. finaliza todos os planos e gaps")**
next: nada em Kof puro — as linhas restantes do plano promovido são os follow-ups registrados (R3/Arrow/decisões/a ordem de estágios do R12); o re-gatilho age sobre uma designação da mantenedora de uma linha FFI (libpcap+Vulkan estão instalados neste host), uma decisão, ou trabalho novo da triagem
location: docs
state: implemented
dona: 192.168.100.14:0, flatt CLI, sem servidor opencode neste host; porta n/a

intent: universal-platform-stages-4-7

**Gate da regra 6 — SATISFEITO 03/11/2026.** A mantenedora ordenou diretamente: "pega o universal platform de future". Essa ordem É a decisão da regra 6 para este plano (o mesmo padrão da promoção do plano TLS). O contrato congelado que ele precisa respeitar segue intacto: nenhum primitivo novo de núcleo, nenhuma sintaxe nova, nada de semântica congelada.

**Origem:** `docs/architecture/IMPLEMENTATION-UNIVERSAL-PLATFORM.md` (Fases 1–3 + 8, `EM DESENVOLVIMENTO` desde 17/09 sob `D-UNIVERSAL`) separou as Fases 4–7 para `future/` pela regra dos três estados. Este documento é essa metade, agora promovida de volta ao trabalho corrente pela ordem da mantenedora.

---

# IMPLEMENTATION-UNIVERSAL-PLATFORM — Fases 4–7 (DATA / SECURITY-expansão / CIENTÍFICO / BIO)

## Status medido na promoção (03/11/2026)

Cada linha é o item do próprio plano verificado contra a árvore, não contra a prosa do plano.

| Item | O plano diz | Medido hoje | Veredito |
|---|---|---|---|
| 4.1 `dataframe` tipado | 🔵 precisa R3 | nenhum dataframe, nenhum Arrow em `libs/`/compilador | BLOQUEADO — primitivo novo de núcleo + Arrow |
| 4.2 Arrow/Parquet via FFI | 🔵 precisa R3 | zero código Arrow/Parquet | BLOQUEADO — dependência FFI (R3) |
| 4.3 estatística via FFI | 🔵 precisa R3 | `libs/vision` só tem histograma/equalização | PARCIAL — uma fatia de estatística descritiva em Kof puro é expressável; a metade FFI (distribuições/álgebra linear) não |
| 4.4 inferência `kof.ml` | 🔵 precisa R3 | nada | BLOQUEADO — FFI ONNX/libtorch |
| 4.5 visualização leve | 🟡 "kof.ui existe" | `kof.ui` existe como superfície do COMPILADOR; **AGORA há escritor SVG** (`libs/svg/Svg.kf`, pousou 03/11) | PARCIAL — a metade escritora POUSOU (`SvgE2ETest` 2/2); bindings de gráficos a um engine seguem 🔵 (FFI/pacote oficial) |
| **4.6 registro de experimentos** | 🔵 precisa 3.4 | `kof.db` + `kof.io` pousaram; o padrão `DbLedger` prova linhas-sobre-db | **✅ FEITO neste ciclo** |
| 4.7 profiling de pipeline | 🔵 precisa 4.1 | depende do dataframe | BLOQUEADO pela 4.1 |
| 5.1 Secret/KeyHandle | ✅ | pousou 21/09 (`D-SECRETS`) | FEITO |
| 5.2 `keys.*` | ✅ | generate/derive/rotate/store/load sobre JCA com `KeyHandle` opaco (`D-KEYS-STORE-0101`, 01/01/2027) | FEITO — `KeysStoreE2ETest` 2/2; JVM/Android, SECN008 nos demais |
| 5.3 cripto assimétrica FFI | 🟡 JWT RS/ES na JVM | JWT RS/ES pousou; X.509/TLS pendentes | PARCIAL — a metade TLS POUSOU pelo plano TLS; o parse de X.509 é trabalho de FFI/primitivo |
| 5.4–5.6 PQC/híbrido/secure.channel | 🔵 precisa R3 + `liboqs` | zero código PQC | BLOQUEADO — FFI de `liboqs` auditado (nunca cripto caseira) |
| 5.7 FFI `libpcap` | 🔵 precisa R3 | nada | BLOQUEADO — FFI |
| 5.8 forense | 🔵 precisa 5.7 | nada | BLOQUEADO pela 5.7 |
| 5.9 automação de segurança | 🔵 precisa Fase 2 | `kof.http` + `spawn` + `kof.log` existem; **o núcleo de detecção está AGORA na árvore** (`libs/sentinel/Sentinel.kf`, pousou 04/11) | PARCIAL — o núcleo de explosão/alerta POUSOU (`SentinelE2ETest` 2/2); **a FIAÇÃO POR MIDDLEWARE HTTP POUSOU 05/11** — `libs/sentinel/Http.kf`: `sentinelHttp(sent)` devolve o middleware observador `() -> String?` (um `addEvent(path(), "request", time.now())` por requisição, devolve null — nunca bloqueia, nunca muta); prova `SentinelHttpE2ETest` **2/2** (JVM + Script) depois do conserto de emissor da #1080 (a tipagem do lambda pelo tipo declarado, do PR #1092) + a ponte do interpretador estendida a `kof_web_use` (o middleware ficava um KofObj cru e o dispatch dava 500) → a bomba de log (`LogPumpE2ETest` 2/2) |
| 5.10 monitoração defensiva | 🟡 peças existem | observabilidade + log + db pousados; **a cadeia de auditoria está AGORA na árvore** (`libs/audit/Audit.kf`, pousou 04/11) | FEITA em Kof puro — a cadeia à prova de adulteração SHA-256 POUSOU (`AuditE2ETest` 2/2) E o export de observability TAMBÉM (`libs/audit/Observability.kf`, pousou 05/11 — `AuditObservabilityE2ETest` 2/2; o snapshot de métricas entra na história à prova de adulteração) |
| 6.1 BLAS/LAPACK FFI | 🔵 precisa R3 | nada | BLOQUEADO — FFI |
| 6.2 pesquisa SIMD | 🔵 lane nativa | a lane nativa é uma lane VIVA | NÃO É MINHA |
| 6.3 GPU | 🟡 Vulkan existe | compute Vulkan pousou (`libs/game`); CUDA/OpenCL pendentes | PARCIAL — CUDA/OpenCL são trabalho de FFI |
| **6.5 recursos escopados** | 🟡 lane compilador | `using` pousou 28/09 (`D-SCOPED-RESOURCES-GO`), plano CONCLUÍDO | **FEITO (em outro lugar)** |
| 6.6 MPI | 🔵 precisa R3 | nada | BLOQUEADO — FFI |
| 6.7 profiling HPC | 🔵 precisa 6.1 | nada | BLOQUEADO pela 6.1 |
| 7.1 `kof-bio` FASTA/FASTQ/VCF/BAM | 🔵 precisa R3/R5 | **os leitores FASTA/FASTQ estão AGORA na árvore** (`libs/bio/Bio.kf`, pousou 04/11) | PARCIAL — a metade textual POUSOU (`BioE2ETest` 2/2); **o leitor VCF está AGORA na árvore** (`libs/bio/Vcf.kf`, pousou 04/11), BAM 🔵 FFI binária |
| 7.2 BLAST/htslib | 🔵 precisa R3 | nada | BLOQUEADO — FFI/CLI |
| 7.3 pipelines genômicos | ✅ | `kof.workflow` pousou; **o pipeline de QC está AGORA na árvore** (`libs/bio/Pipeline.kf`, pousou 04/11) E **a orquestração workflow TAMBÉM** (`libs/bio/Workflow.kf`, pousou 05/11 — a DAG real com artefatos TSV duráveis por stage) | FEITA em Kof puro — `PipelineE2ETest` 2/2 + `PipelineWorkflowE2ETest` 2/2 (os hooks de ck-persistência durável seguem capacidade do host, opt-in do chamador) |
| 7.4 HPC | 🔵 precisa 6.1 | nada | BLOQUEADO pela 6.1 |
| 7.5 automação de laboratório | 🟡 peças existem | `kof.http` existe; a face nativa de `kof.process` é `PROC001` | PARCIAL |

**A conclusão medida:** a própria cadeia de dependências do plano (Fases 1–3 → 4 → 6 → 7, e R3/FFI por toda parte) deixa só um conjunto estreito de itens implementáveis em Kof puro hoje. A 4.6 era um deles e está FEITA. Os próximos candidatos são 4.3 (estatística descritiva), 4.5 (escritor SVG), 5.9, 5.10, 7.1 (formatos textuais) e 7.3 — cada um expressível como biblioteca sobre primitivos existentes, um por ciclo.

---

## Como terminar

1. Pegue a próxima linha CANDIDATO (medida acima), uma por ciclo.
2. Implemente como biblioteca Kof pura em `libs/<domínio>/` — nunca um primitivo novo de compilador, nunca um stub, nunca cripto caseira.
3. Prova RED-first: um `*E2ETest` que compila + roda a biblioteca na JVM e no Script (e no Nativo onde a superfície permitir), com a falha capturada antes de o código existir.
4. Docs EN+PT no mesmo commit; atualize a linha acima para `✅` com a prova.
5. Qualquer item que precise de primitivo novo de núcleo, dependência FFI (R3), Arrow ou decisão da mantenedora fica 🔵 com o motivo nesta tabela.

---

# Estágio 4 — DATA (data engineering / science / ML)

**Objetivo:** uma camada científica **orquestrada** (não reimplementada).
**Dependências:** Estágios 1–3; R3 (FFI); Arrow como padrão de troca.
**NÃO fazer:** **não construir um framework de ML/NumPy em Kof** — Kof fornece
o *wrapper tipado + pipeline*, o *motor* fica fora.

| # | Item | Status | Dono | Depende de |
|---|------|--------|------|------------|
| 4.1 | `dataframe` tipado (lazy, colunar) | 🔵 | — | R3 |
| 4.2 | **Arrow/Parquet via FFI** (wrapper tipado) | 🔵 | — | R3 |
| 4.3 | Estatística/probabilidade via FFI | 🟡 | `192.168.100.14:0` | **a metade descritiva POUSOU 03/11** — `libs/stats/Stats.kf` (Kof puro): `mean`/`median`/`minimum`/`maximum`/`pvariance` (populacional)/`stddev` (sobre `math.sqrt`, MATH001 honesto no cross nativo)/`percentile` (interpolação linear; STATS001 vazio, STATS002 fora de faixa). Prova: `StatsE2ETest` **2/2** (JVM + Script) RED-first. **As faces EXATAS da metade de probabilidade POUSARAM 07/11** — `libs/stats/Probability.kf` (Kof puro sobre `random.double()`, o primitivo S10 de entropia do SO): `uniform(min,max)` → [min,max) (STATS003 em min≥max), `bernoulli(p)` (STATS004 fora de [0,1]; as bordas são exatas — p=0 sempre false, p=1 sempre true), `binomial(n,p)` (STATS005 em n<0; a soma exata de ensaios, n=0 → 0). Prova: `ProbabilityE2ETest` **2/2** (JVM + Script) RED-first (PKG006), as faces estatísticas afirmadas por intervalos largos (≥11σ — o primitivo de entropia é insemeável por contrato). **MEDIDO 07/11: o anterior "segue 🔵 (FFI/R3)" estava ERRADO — as faces discretas não precisavam de FFI nenhuma (a QUARTA instância de bloqueado-sem-medir). A metade CONTÍNUA estava bloqueada nos primitivos AUSENTES `math.log`/`math.exp` — e esse bloqueio foi REMOVIDO: MATH-LOG-EXP pousou os dois primitivos em todos os alvos (JVM/Script `Math.log`/`Math.exp`, shims libm x86 + cross com `-lm` por uso, JS `Math.*`; os kernels fdlibm do WASM `__ieee754_log`/`__ieee754_exp` POUSARAM 07/11 — `WasmLogKernel`/`WasmExpKernel`, o módulo valida com wasm-tools e o stdout do wasmtime casa o oráculo JVM, então o primitivo está nos CINCO alvos), então `normal(mean,stddev)` (Box-Muller) e `exponential(rate)` (CDF inversa) POUSARAM na mesma biblioteca, `ProbabilityE2ETest` estendido a 14 faces. Poisson/geométrica restam (precisam de superfície de fatorial/laço, não de primitivo novo). **01/01/2027 (MISSÃO 1.0 A10): `poisson(lambda)` (multiplicação de Knuth, STATS008 para lambda < 0 ou > 700 o limite de underflow do exp) e `geometric(p)` (CDF inversa, ensaios até o sucesso, STATS009 para p fora de (0,1] ou sorteio que excede o Int) POUSARAM em `libs/stats/Probability.kf`; a família está completa (uniform/bernoulli/binomial/normal/exponential/poisson/geometric), `ProbabilityE2ETest` 2/2 (24 tokens, JVM+Script)** |
| 4.4 | `kof.ml` — inferência via FFI (ONNX/libtorch); treino orquestrado | 🔵 | — | R3 |
| 4.5 | Visualização leve (SVG/`kof.ui` + FFI) | ✅ | `192.168.100.14:0` | **AS DUAS METADES POUSARAM** — (1) o ESCRITOR 03/11: `libs/svg/Svg.kf` (`svgDocument`/`svgRect`/`svgLine`/`svgText` com escape XML + `barChart` com geometria quantizada em Int; `SvgE2ETest` 2/2); (2) **o MOTOR 07/11: `libs/svg/Render.kf`** — `renderSvgToPng(svgText, outPath, w, h): Bool` sobre **librsvg 2.62.4 + cairo** (ambos NESTE HOST): `rsvg_handle_new_from_file` → `cairo_image_surface_create(ARGB32)` → `cairo_create` → `rsvg_handle_render_cairo` → `cairo_surface_write_to_png`, com os handles opacos carregados como **`Long`** (um extern devolve o ponteiro como inteiro, o slot `j`) — o padrão criar→usar→destruir sobre as fatias FFI POUSADAS, **SEM primitivo novo**; prova `SvgRenderE2ETest` **2/2** (JVM + nativo x86_64) RED-first (PKG006), a magic PNG verificada no disco. A lição medida: a metade do motor foi declarada "bloqueada por uma dependência FFI" SEM testar o host — cairo/rsvg estavam instalados o tempo todo (a terceira instância desse erro; o host agora é medido primeiro). O campo library ficou portátil 01/01/2027 (A10: `library "rsvg-2"` / `"cairo"`) — a resolução por alvo (`FfiLibraryResolve`) resolve para librsvg-2.so.2 / libcairo.so.2 neste host (`SvgRenderE2ETest` 2/2) |
| 4.6 | Rastreamento de experimentos (leve, sobre `kof.db`/`kof.io`) | ✅ | `192.168.100.14:0` | **POUSOU 03/11** — `libs/experiments/Experiments.kf`: `initExperiments`, `startRun`/`finishRun`, `logMetric`/`logParam`, `metricAt`/`lastMetric`/`metricCount`, `exportRun` (JSON Lines sobre `kof.io`). Linhas sobre `kof.db`; o leitor decodifica a linha JSON crua com `json.decode<Row>` porque o `db.query<Rec>` tipado perde um record definido em LIB (`known-bugs` §727). Prova: `ExperimentsE2ETest` **2/2** (JVM + Script), RED-first com 4 diagnósticos reais (`null` não atribuível, `integer` não é tipo, receivers nuláveis, `readText` devolve `String?`) |
| 4.7 | Tooling: profiling de pipeline | 🔵 | — | 4.1 |

---

# Estágio 5 — SECURITY (expansão)

**Objetivo:** de "segurança de aplicação" (já forte) para **segurança de
plataforma** (rede, forense, defensiva) — mais uma **camada criptográfica
moderna + pós-quântica** (visão §4.8.1).
**Regra absoluta:** **nunca** cripto caseira — toda primitiva nova (incl. PQC) é
FFI para lib auditada; API idêntica entre alvos; gap = diagnóstico
(`SECN00x`/`SECPQ`), nunca stub fraco.
**Dependências:** Estágios 1–3; R3 (FFI).
**NÃO fazer:** reimplementar stacks de cripto auditadas; trabalho ofensivo sem
contexto legítimo/controlado; defender *primeiro*.

| # | Item | Status | Dono | Depende de |
|---|------|--------|------|------------|
| 5.1 | S2 — tipo `Secret` + `KeyHandle` (redação forçada) | ✅ | lane security | R3; **POUSADO 21/09 (`D-SECRETS`)**: `secrets-plan.md` fechado e movido para `docs/architecture/`, todas as faces pousadas (`Secret`, redação P2, `KeyHandle`), incremental com prova |
| 5.2 | S3 — `keys.*` (generate/derive/rotate/store) | ✅ | lane security | **POUSADO 01/01/2027 (`D-KEYS-STORE-0101`)**: `keys.generate/derive/rotate/store/load` sobre JCA (SecureRandom, HKDF-SHA256, PKCS12 KeyStore) com `KeyHandle` opaco; JVM+Android, SECN008 nos demais; `KeysStoreE2ETest` 2/2, `KeyHandleE2ETest` 6/6 |
| 5.3 | S4 — cripto assimétrica (RSA/ECC/X.509/TLS) via FFI | 🟡 | lane security | JWT RS/ES já no JVM; X.509/TLS pendentes |
| 5.4 | S5 — **PQC** híbrido (ML-KEM-768 + ML-DSA-65 + HKDF + AES-256-GCM) via `liboqs` | 🔵 | lane security | R3; código de gap `SECPQ` |
| 5.5 | S6 — KEM+KDF+AEAD híbrido | 🔵 | lane security | 5.4 |
| 5.6 | S7 — `secure.channel` (KEM+KDF+AEAD+auth+replay) | 🔵 | lane security | 5.5 |
| 5.7 | `kof.net` / parsing de pacotes (FFI para `libpcap`) | 🟡 | `192.168.100.14:0` | **o TESTE DE VERDADE DE LINK PASSOU 05/11** — `libs/net/Pcap.kf`: um `foreign module pcap` com `library "libpcap.so.1"` + `extern pcap_lib_version(): String`; prova `PcapVersionE2ETest` — a string de versão contém "libpcap" em **JVM (FFM) E nativo x86_64 (o input do ld)**: toda a cadeia funciona (parse → binding do extern → biblioteca de sistema real → marshaling `char*`↔`String` → link → carga); **o rótulo "R3" estava VELHO** — as fatias FFI escalar + `char*` estão pousadas e bindam bibliotecas de sistema reais. A FACE DE CAPTURA RESTANTE ESTÁ MEDIDA: a API do pcap é pointer-heavy (handles `pcap_t*`, out-params `pcap_pkthdr**`) e as fatias FFI pousadas cobrem escalar/`char*`/record-por-valor/arrays/callbacks — **out-params ponteiro-para-struct são o gap honesto restante** (medido, não adivinhado). **01/01/2027 (A9/A10): a face de CAPTURA POUSOU** — o `Handle` opaco (ciclo `pcap_open_dead`, `PcapHandleLifecycleE2ETest` 3/3 JVM/nativo/JS), o out-param emprestado `Handle[]` (`pcap_next_ex`, `PcapNextExDeadE2ETest` 3/3 JVM/nativo/JS) e a `library "pcap"` portátil resolvida por alvo (libpcap.so.0.8 neste host — `PcapVersionE2ETest` 2/2, sem skip). Nenhuma captura de dispositivo ao vivo é tentada (lei defensiva); `libs/interop` é a referência de idioma |
| 5.8 | Forense (FFI para libs de parsing + pipelines Kof) | 🔵 | — | 5.7, Estágio 2 |
| 5.9 | Automação de segurança / threat-intel (`kof.http` + `spawn`/`channel` + `kof.log`) | 🟡 | `192.168.100.14:0` | **o NÚCLEO DE DETECÇÃO POUSOU 04/11** — `libs/sentinel/Sentinel.kf` (Kof puro, classe + record + List): um anel de eventos com poda por janela (`addEvent`), contagem por (fonte, tipo) (`count`), a regra de explosão (`bursting`, contagem >= limite) e um emissor de alerta JSON (`alert` devolve `String?`; o chamador estreita e anexa com os escritores `kof.io` existentes). Defensivo apenas (detectar + reportar, nunca contactar/bloquear). Prova: `SentinelE2ETest` **2/2** (JVM + Script) RED-first (`libs/sentinel not found`), faces de explosão/não-explosão/outra-fonte/poda/outro-tipo/alerta-JSON. **a FIAÇÃO POR MIDDLEWARE HTTP POUSOU 05/11** — `libs/sentinel/Http.kf`: `sentinelHttp(sent)` devolve o middleware observador `() -> String?` (um `addEvent(path(), "request", time.now())` por requisição, devolve null — nunca bloqueia, nunca muta); prova `SentinelHttpE2ETest` **2/2** (JVM + Script) depois do conserto de emissor da #1080 (a tipagem do lambda pelo tipo declarado, do PR #1092) + a ponte do interpretador estendida a `kof_web_use` (o middleware ficava um KofObj cru e o dispatch dava 500) → a bomba de log (`LogPumpE2ETest` 2/2) |
| 5.10 | Defensiva (monitoramento/detecção/auditoria sobre `kof.observability` + `kof.log` + `kof.db`) | 🟡 | `192.168.100.14:0` | peças existem (1.6); **a CADEIA DE AUDITORIA POUSOU 04/11** — `libs/audit/Audit.kf` (Kof puro sobre o `crypto.sha256` auditado): uma cadeia append-only (`digest = sha256(prev|event|at)`, raiz genesis) + o `verifyChain(entries): Bool` puro (cada digest recomputado, cada elo checado — uma entrada deletada/reordenada/editada/emendada quebra a verificação). NÃO é cripto caseira: o digest é o primitivo da stdlib; a biblioteca É a CADEIA. Prova: `AuditE2ETest` **2/2** (JVM + Script) RED-first (`libs/audit not found`), faces de íntegra-true/elo-quebrado-false/digest-trocado-false. **o EXPORT DE OBSERVABILITY POUSOU 05/11** — `libs/audit/Observability.kf`: `metricsToEntries(text, startSeq, prevDigest, atMillis)` (a face pura de parse+vínculo — cada linha de amostra Prometheus de um snapshot `observability.metrics()` vira UMA entrada cujo evento carrega `obs:<nome>=<valor>` VERBATIM, sem conversão numérica; linhas `#` e vazias puladas; amostra malformada recusa OBS001) + `exportMetrics(trail, atMillis)` (a face escritora — anexa o snapshot inteiro a um AuditTrail vivo, devolve a contagem). O estado das métricas entra na história à prova de adulteração: o `verifyChain` vale sobre o trail exportado e uma entrada EDITADA o quebra. Prova: `AuditObservabilityE2ETest` **2/2** (JVM + Script) RED-first (PKG006 `import 'audit.Observability' not found`) |

---

# Estágio 6 — SCIENTIFIC COMPUTING (numérico / HPC)

**Objetivo:** Kof como **linguagem de orquestração científica tipada** + zona
numérica via FFI.
**Dependências:** Estágios 1–4; R3 (FFI); GC mark-sweep (1.2).
**NÃO fazer:** reimplementar BLAS/LAPACK/NumPy; ownership/borrowing no core
(a zona não-GC é via FFI para C/Rust).

| # | Item | Status | Dono | Depende de |
|---|------|--------|------|------------|
| 6.1 | Álgebra linear via **FFI para BLAS/LAPACK** (wrapper) | 🟡 | `192.168.100.14:0` | **`libopenblas.so.0` está NESTE HOST (262 símbolos BLAS medidos) e a FAMÍLIA NÍVEL-1 ESTÁ COMPLETA (precisão dupla + simples)** — `libs/linalg/Linalg.kf`: (1) `ddot(x, y): Double` sobre `ddot_` (`LinalgDdotE2ETest` 2/2); (2) `dnrm2(x): Double`, `dasum(x): Double`, `idamax(x): Int` (o índice BASE-1 do max-abs) sobre `foreign module openblas_l1` (`LinalgBlasLevel1E2ETest` 2/2); (3) **as irmãs de PRECISÃO SIMPLES `snrm2f(x): Float`, `dasumf(x): Float`, `idamaxf(x): Int` e `sdotf(x, y): Float` sobre `foreign module openblas_s` 06/11** (`LinalgBlasFloatE2ETest` **2/2** JVM+nativo, RED-first SEM015; faces binário-exatas `snrm2f([3,4])==5.0`, `sdotf==25.0`). **O ABI FORTRAN casa exatamente com as fatias POUSADAS** (todo argumento um in-pointer = o copy-in de array escalar, `Float` no slot `f`; um retorno escalar) — sem fatia nova. A PAREDE MEDIDA (quantificada 06/11): `axpy_`/`gemm_`/`dscal_` ESCREVEM nos seus argumentos de matriz — e DUAS capacidades de compilador faltam para eles, AMBAS medidas ausentes: (1) o marshal de arrays do FFI é SÓ COPY-IN (`kof_ffi_copy_in`; sem `copy_out` — o array escrito pelo callee nunca volta para Kof), e (2) a stdlib NÃO TEM primitivo de reinterpret Double↔bits (o `poke64` aceita Long/Int; o `doubleToLongBits` existe só dentro do emissor de records) então um Double nem pode ser empacotado no `Buffer(U8)` que suporta copy-back. A face Buffer(U8) INOUT ESTÁ pousada (D6-3, copy-in+copy-back) — o que falta é levar os bits do Double PARA o buffer. Ambas as fatias são território do compilador (`.30:9092`) — registradas, não reivindicadas. **01/01/2027 (A10): a metade copy-out JÁ POUSOU** (dscal/axpy 15/11 + CBLAS gemm 15/11 — `LinalgBlasLevel2E2ETest`/`LinalgBlasLevel3E2ETest` 2/2), e `library "openblas"` ficou portátil (resolução por alvo); sem openblas neste host as faces são skips ambientais nomeados |
| 6.2 | SIMD/vectorização (Native — pesquisa) | 🔵 | lane native | 1.2 |
| 6.3 | GPU — Vulkan via FFI (existe); CUDA/OpenCL via FFI | 🟡 | — | Vulkan compute existe; CUDA/OpenCL pendentes |
| 6.4 | Data-parallel (pesquisa) | 🔵 | — | 6.2 |
| 6.5 | Scoped resources (GPU/arquivos/conexões) | 🟡 | lane compiler | `docs/scoped-resources-plan.md` (CONCLUÍDO 28/09 — `using (x = init, closer) { }` landou, `D-SCOPED-RESOURCES-GO`); **D5-B ✅ 19/09**: sem sintaxe nova — padrão `close()` + `try/finally` |
| 6.6 | Distribuído (FFI para MPI + orquestração Kof) | 🔵 | — | R3, 2.1 |
| 6.7 | Tooling: profiling HPC | 🔵 | — | 6.1 |

---

# Estágio 7 — BIOINFORMATICS

**Objetivo:** uma plataforma tipada para **pipelines científicos/genômicos**.
**Dependências:** Estágios 2, 4, 6.
**NÃO fazer:** transformar o Kof numa linguagem exclusiva de biologia;
reimplementar aligners/variant callers.

| # | Item | Status | Dono | Depende de |
|---|------|--------|------|------------|
| 7.1 | `kof-bio` (pacote oficial): FASTA/FASTQ/VCF/BAM como records tipados | 🟡 | `192.168.100.14:0` | **a metade TEXTUAL POUSOU 04/11** — `libs/bio/Bio.kf` (Kof puro): `FastaRecord(header, sequence)` / `FastqRecord(header, sequence, quality)` tipados parseados de texto, `gcContent` (a face clássica de computação), recusas honestas (BIO001 sequência FASTA vazia, BIO002 comprimento de qualidade divergente). Prova: `BioE2ETest` **2/2** (JVM + Script) RED-first (`libs/bio not found`), faces de dois-registros-FASTA/GC/um-registro-FASTQ/ambas-as-recusas. **o LEITOR VCF POUSOU 04/11** — `libs/bio/Vcf.kf`: `VcfRecord(chrom, pos, id, ref, alt, qual)` tipado a partir das linhas de 8 colunas, `##`/`#CHROM` pulados, um QUAL ausente (`.`) é `Double?` null, <8 colunas recusa BIO003; prova `VcfE2ETest` **2/2** JVM+Script; o tab pelo escape `"\t"` — o cast Java `(char) n` é RECUSADO (PARSE041); **BAM POUSOU 01/01/2027 (MISSÃO 1.0 A10)** — `libs/bio/Bam.kf`: leitor em Kof puro sobre `archive.gzipRead` (BGZF = gzip multi-membro, CRC/ISIZE por bloco, teto de bytes do chamador): `BamFile(header, refNames, alignments)` + `BamAlignment(name, flag, refId, pos, mapq, cigar, sequence, qualities)` (pos SAM 1-based, CIGAR texto `MIDNSHP=X`, sequência 4-bit `=ACMGRSVTWYHKDBN`, qualidades phred com 0xFF → -1; recusas BAM001/BAM002); prova `BamE2ETest` **2/2** (JVM+Script, fixture BGZF real construída byte a byte no teste) |
| 7.2 | Alinhamento/variantes via **FFI/CLI** (BLAST/htslib — não reimplementar) | 🔵 | — | 7.1, R3 |
| 7.3 | Pipelines genômicos (modelo `workflow` da Fase 2 + checkpointing) | ✅ | `192.168.100.14:0` | **o PIPELINE DE QC POUSOU 04/11** — `libs/bio/Pipeline.kf` (Kof puro): `sequenceStats(records)` (header/comprimento/gc por registro), `qcFilter(stats, minLen, minGc)` (o passo com os dois limiares em E) e `qcReport(stats)` (contagem/meanLength/meanGc; vazio recusa QC001) — a forma stats → filtro → relatório sobre os leitores da 7.1. Prova: `PipelineE2ETest` **2/2** (JVM + Script) RED-first (SEM015 funções indefinidas; uma lição de Kof: o import é POR ARQUIVO — `import bio.Pipeline`, não só `bio.Bio`). **a ORQUESTRAÇÃO WORKFLOW POUSOU 05/11** — `libs/bio/Workflow.kf`: `qcWorkflow(workDir, records, minLen, minGc)` constrói o pipeline QC como uma DAG `kof.workflow` REAL (`job`/`after`/`run` → `KofWfReport`) cujos stages carregam os dados por artefatos TSV duráveis no diretório de trabalho do chamador (o carrier medido: `File.writeText`/`readText` + `split` + `String.toInt/toDouble` — sem round-trip JSON de record de lib, que os decoders tipados perdem por §727); lista de records vazia recusa QC001 no BUILD, desfecho de FILTRO-VAZIO é resultado legítimo `count=0` (a camada de orquestração registra; o qcReport da camada pipeline segue recusando fabricar), e um throw no corpo (BIO001 em sequência vazia) põe o job em `failed` com os dependentes `skipped` — o run() do host captura throws de corpo. Prova: `PipelineWorkflowE2ETest` **2/2** (JVM + Script) RED-first (PKG006 `import 'bio.Workflow' not found`); a injeção do `import kof.workflow` por arquivo de LIB medida FUNCIONANDO (sem conflito de injeção dupla com o import do chamador). A superfície pure-Kof da linha está FEITA (os hooks de ck-persistência durável seguem capacidade do host, opt-in do chamador) |
| 7.4 | HPC (Estágio 6) | 🔵 | — | 6.1 |
| 7.5 | Automação de laboratório (`kof.http` REST + `kof.process` via FFI) | 🟡 | — | peças existem |

---

