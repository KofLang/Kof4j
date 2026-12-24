# Kof Quantum 2.0 — Simulação Avançada, Ruído e Análise

**Status:** implementado em Kof puro (`libs/quantum/`) · **Base:** `quantum.md`
**Prova:** `Quantum2E2ETest` (`kof-compiler`, JVM + Script) + os exemplos V2 em
`examples/quantum/` · **Base de código:** commit `09ab42206` (V1) — aditivo, V1 intacto.

O Quantum 2.0 estende o simulador de vetor de estado da V1 para uma plataforma de
estados mistos, ruído, métricas quânticas, portas multi-controladas gerais,
tomografia, arquitetura de backends extensível, orçamentos de memória e sementes
reprodutíveis. Continua **Kof puro** sobre `math` + `rng` (sem FFI, sem nova
primitiva, sem mudança de compilador; API V1 preservada).

## 1. Novos módulos

| Módulo (`libs/quantum/`) | Responsabilidade |
|---|---|
| `CMatrix.kf` | matriz complexa retangular + autossolver Hermitiano (`hermitianEigen`, Jacobi cíclico) |
| `DensityMatrix.kf` | `DensityMatrix` (Hermitiana, traço 1, PSD), construtores puro/misto, evolução unitária, traço parcial, transposto parcial, aplicação de Kraus |
| `Noise.kf` | canais de Kraus: depolarização (qubit e qutrit), phase damping, amplitude damping, amplitude damping generalizado, bit/phase/bit-phase flip, probabilístico; checagem de completeza, composição, lift de fio |
| `Metrics.kf` | fidelidade, trace distance, pureza, entropia de von Neumann, entropia linear, entropia relativa, matriz de densidade reduzida, entropia de emaranhamento, transposto parcial, negatividade, log negatividade, concorrência |
| `Optimizer2.kf` | fusão de portas numa única unitária, reordenação comutativa, análise de dependências, escalonamento em camadas, otimização de subcircuito, `optimizeAdvanced`/`optimizeAdvancedN` |
| `MultiControlled.kf` | portas multi-controladas gerais (controles positivos/negativos) + builders de circuito |
| `Tomography.kf` | tomografia de estado de 1 e 2 qubits (inversão linear na base de Pauli + projeção PSD) |
| `Backend.kf` | `BackendKind`, `BackendCapabilities`, checagens de compatibilidade, faces de execução vetor-de-estado / matriz-densidade / ruidoso |
| `Memory.kf` | `MemoryEstimate`, `MemoryBudget`, estimativa de memória por backend e recusa |
| `Reproducible.kf` | `seededDraws`, `DrawStream`, `ExperimentRecord`, comparação estatística chi-quadrado |
| `Bench.kf` | suíte de benchmarks reproduzível (`BenchResult`) |
| `Algorithms2.kf` | Bernstein-Vazirani, Estimativa de Fase Quântica, Teleporte, Superdense Coding, algoritmo de Simon |

Módulos V1 modificados (aditivos, retrocompatíveis): `Circuit.kf` (op `unitary`
fundida + tipo `multicontrol`), `SimulatorCore.kf` (`applyCircuit`/
`applyCircuitIndex`, builders de matriz multi-controlada), `Algorithms.kf`
(oráculos DJ/Grover generalizados), `Measurement.kf` (sample respeita ops fundidas).

## 2. Matriz densidade

`DensityMatrix` é uma matriz complexa d×d com as três invariantes de estado
quântico verificadas numericamente na construção:

- **Hermitiana** (`rho = rho†`, QNT033),
- **traço unitário** (`Tr rho = 1`, QNT034),
- **semidefinida positiva** (autovalores ≥ 0 via `hermitianEigen`, QNT035).

```kof
var rho = pureDensity(qubitPlus().state())
println(dmPurity(rho))            // 1.0  (puro: Tr(rho^2) = 1)
var mixed = mixedDensity(listOf(basisVector(2,0), basisVector(2,1)), listOf(0.5, 0.5))
println(dmPurity(mixed))          // 0.5  (I/2 é maximamente misto)
```

Faces: `pureDensity`, `mixedDensity`, `maximallyMixed`, `dmPurity`,
`dmIsPure`/`dmIsMixed`, `dmEigenvalues`, `densityToVector` (só rank-1, QNT036
em misto), `dmApplyUnitary`, `dmTensor`, `partialTraceKeep`,
`partialTraceSystem`, `partialTranspose` (retorna `CMatrix` pura — o transposto
parcial de um estado emaranhado não é positivo).

O solver `hermitianEigen` é o método de Jacobi cíclico com a rotação complexa
exata `G = [[c, s e^{iφ}], [-s e^{-iφ}, c]]` (φ = arg(apq)); reproduz
autovalores conhecidos (`[[2,1],[1,2]] → 1,3`, Pauli Y `→ ±1`, 4×4 emaranhado
`→ −1,−1,−1,3` até 1e-16).

## 3. Canais de ruído de Kraus

Cada canal é um `NoiseChannel` (lista de Kraus nomeada) que satisfaz a
condição de completeza `Σ Kᵢ†Kᵢ = I` (checada por `isKrausComplete`).

| Canal | Kraus | Parâmetros |
|---|---|---|
| `depolarizingQubit(p)` | `√(1−3p/4) I`, `√(p/4) X,Y,Z` | probabilidade de erro p ∈ [0,1]; p=1 → I/2 |
| `depolarizingQutrit(p)` | `√(1−8p/9) I` + 8 unitárias de Weyl `√(p/9) X₃^a Z₃^b` | p ∈ [0,1]; p=1 → I/3 |
| `phaseDamping(γ)` | `√(1−γ) I`, `√γ Z` | γ ∈ [0,1]; fora da diagonal → (1−2γ) |
| `amplitudeDamping(γ)` | `diag(1,√(1−γ))`, `[[0,√γ],[0,0]]` | γ ∈ [0,1] |
| `generalizedAmplitudeDamping(p,γ)` | 4 operadores de Kraus | térmico, p,γ ∈ [0,1] |
| `bitFlip(p)` / `phaseFlip(p)` / `bitPhaseFlip(p)` | `√(1−p) I`, `√p X`/`Z`/`Y` | p ∈ [0,1] |
| `probabilistic(pI,px,py,pz)` | `√pᵢ` em I,X,Y,Z | probabilidades somam 1 |

Aplicação e composição: `applyNoise(rho, channel, eps)`,
`composeChannels(E1, E2)` (E2∘E1), `liftChannelToWire`, `applyNoiseToWire`.
Parâmetros fora da faixa recusam `QNT040`; a completeza é re-verificada nos testes.

## 4. Métricas quânticas e emaranhamento

| Métrica | Fórmula | Notas |
|---|---|---|
| `fidelity(rho,sigma)` | `(Tr √(√rho sigma √rho))²` | [0,1], simétrica; = |⟨ψ|φ⟩|² para puro |
| `fidelityPure(psi,sigma)` | `⟨psi|sigma|psi⟩` | atalho barato para referência pura |
| `traceDistance(rho,sigma)` | `½‖rho−sigma‖₁` | [0,1] |
| `purity` / `dmPurity` | `Tr(rho²)` | 1 puro, 1/d maximamente misto |
| `linearEntropy` | `1 − Tr(rho²)` | |
| `vonNeumannEntropy` | `−Σ λᵢ log₂ λᵢ` | 0 log 0 = 0 |
| `relativeEntropy(rho,sigma)` | `Tr(rho(log rho − log sigma))` | só se supp(rho)⊆supp(sigma), senão QNT041 |
| `reducedDensity` | traço parcial | |
| `entanglementEntropy` | `S(rho_A)` | 1 para Bell, 0 para produto |
| `negativity` | `(Σ|λᵢ|−1)/2` de `rho^{T}` | > 0 certifica emaranhamento (necessário+suficiente só 2×2, 2×3) |
| `logNegativity` | `log₂(‖rho^{T}‖₁)` | |
| `concurrence(rho,count,d)` | Wootters `max(0,λ₁−λ₂−λ₃−λ₄)` | **só dois qubits** — recusa QNT042 fora disso |

**Limites das definições (documentados):** a negatividade Peres-Horodecki é
critério completo de emaranhamento só para 2×2 e 2×3; em dimensões maiores é só
necessária. A concorrência é específica de qubits e não generaliza para qutrits
— recusa entrada não-2-qubit com QNT042.

## 5. Otimizador 2.0

Novos passes sobre a IR de circuito, todos **exatos** (equivalência semântica
provada aplicando circuito original e otimizado a todos os estados de base):

- **Fusão de portas** (`fuseAdjacent`) — portas consecutivas no mesmo fio fundem
  numa op `unitary` com a matriz produto (B·A para A depois B).
- **Reordenação comutativa** (`commuteDisjoint`) — ops adjacentes em fios
  disjuntos trocam para agrupar trabalho do mesmo fio.
- **Análise de dependências** (`circuitDependencies`).
- **Escalonamento em camadas** (`scheduleLayers`, `rescheduleCircuit`).
- **Otimização de subcircuito** (`optimizeSubcircuit`).
- **`optimizeAdvanced`/`optimizeAdvancedN`** — compõe `optimizeCircuitN` da
  fase 8 + fusão + comutação + reescalonamento até ponto fixo.

`measure`/`reset`/`barrier` são barreiras de fusão/comutação. Uma op `unitary`
fundida é aplicada por `applyCircuit`/`applyCircuitIndex` (e o laço de
`sample`); ops simples continuam funcionando com o `applyOp` da V1.

## 6. Portas multi-controladas

`multiControlledMatrix(polarities, u)` constrói a unitária exata `2^(k+1)` de
uma porta de um qubit com k controles (polaridade 1 = exige |1>, 0 = exige |0>).
Os builders de circuito emitem uma op de IR `multicontrol` (nome
`<gate>|<polarities>`) para que `applyOp` funcione em todo circuito:

```kof
circuitMultiControlledX(c, controls, target)          // MCX (Toffoli generalizado)
circuitMultiControlledZ(c, controls, target)          // MCZ
circuitMultiControlledU(c, controls, target, "x", 0.0)
circuitMultiControlledNegU(c, controls, polarities, target, "x", 0.0)
```

Os oráculos de **Deutsch-Jozsa** (`djOracle`) e **Grover**
(`groverOracle`/`groverDiffusion`) agora usam estas portas — os limites n≤2 /
n≤3 da V1 foram removidos (verificado DJ n=1..4, Grover n=4 p=0.961).

## 7. Tomografia

`Tomography.kf` reconstrói uma matriz densidade a partir de contagens:

- **um qubit** (`singleQubitTomography`/`singleQubitRaw`) — inversão linear nas
  bases X, Y, Z: `rho = (I + ⟨X⟩X + ⟨Y⟩Y + ⟨Z⟩Z)/2`.
- **dois qubits** (`twoQubitTomography`) — inversão linear nas 9 configurações,
  15 coeficientes na base de Pauli.
- **medição numa base** (`tomographyBasisCounts`) — anexa a rotação de base
  (H para X, Sdg+H para Y) e amostra.
- **validade** (`tomographyProject`) — limita autovalores negativos a 0 e
  renormaliza para o estado físico mais próximo.
- **erro** (`tomographyErrorSigma`) — ruído binomial de shot
  `sqrt(1−⟨P⟩²)/sqrt(N)`; `tomographyFidelity` contra o estado verdadeiro.

**Escopo honesto:** são contagens dos sorteios de Born SIMULADOS, não medições
de hardware. Tomografia de qutrit NÃO está implementada (a base de Pauli de
qubit não generaliza direto; a base de Gell-Mann é uma fatia futura).

## 8. Backends

Todos os backends consomem a mesma IR e declaram capacidades
(`BackendCapabilities`); `backendCompatible` checa o circuito antes de executar
e recusa QNT047 em mismatch.

| Backend | Tipo | Capacidades | Notas |
|---|---|---|---|
| Vetor de estado | `StateVector` | até 20 fios, qubit+qutrit, medição | estados puros, exato |
| Matriz densidade | `DensityMatrix` | até 10 fios, misto, qubit+qutrit, medição | estados mistos, O(4ⁿ) |
| Ruidoso | `Noisy` | até 10 fios, misto, ruído | modelo depolarizante por porta |
| Hardware | `Hardware` | nada (recusado) | NÃO implementado; sem conexão física |

Faces: `backendCapabilities`, `backendSupported`, `backendCompatible`,
`runStateVector`, `runDensityMatrix`, `runNoisy`, `applyCircuitDensity`,
`applyNoisyCircuit`. Os backends de vetor de estado e de matriz densidade
concordam exatamente em estados puros (teste diferencial).

## 9. Escalabilidade e memória

`MemoryEstimate` (entradas, bytes, fios, níveis, backend) é calculado ANTES da
alocação; `MemoryBudget` (limites configuráveis: `maxStateVectorAmplitudes`
padrão 2^24, `maxDensityEntries` padrão 2^20, `maxBytes` padrão 256 MiB) recusa
com QNT049 quando excedido — sem OOM silencioso.

- `estimateStateVectorMemory(n,d)` — dⁿ amplitudes × 16 bytes.
- `estimateDensityMemory(n,d)` — d²ⁿ entradas × 16 bytes.
- `estimateNoisyMemory(n,d)` — densidade + Kraus levantado + conjunto de trabalho.

O `Register.MAX_AMPLITUDES = 2^24` da V1 é o padrão só do vetor de estado; o
backend de densidade tem o seu (menor) por causa do O(d²ⁿ).

## 10. Reprodutibilidade

- `seededDraws(count, seed)` / `DrawStream(seed)` (retrocedível, xorshift128
  determinístico — mesma seed ⇒ mesma sequência em todo backend).
- `ExperimentRecord` + `experimentSignature` — parâmetros de uma execução.
- `chiSquare` + `statisticalClose` — teste estatístico reproduzível contra a
  distribuição teórica (limiar documentado, não == exato).
- `listEqualsDouble` — igualdade de conteúdo dentro de eps (`==` de List na Kof
  é identidade).

O chamador continua dono dos sorteios (sem aleatoriedade oculta no simulador).

## 11. Novos algoritmos (`Algorithms2.kf`)

- **Bernstein-Vazirani** — `bernsteinVaziraniCircuit`/`bernsteinVaziraniSecret`
  recupera a string secreta em uma consulta (qualquer n; verificado n=2,3,4).
- **Estimativa de Fase Quântica** — `qpeCircuit`/`qpeEstimate` com t qubits de
  contagem; fases exatas para k=1..2^t−1 verificadas em t=4.
- **Teleporte Quântico** — `teleportCircuit`/`teleportState`; o estado do
  receptor iguala a entrada (verificado |+⟩, |1⟩, rotY geral).
- **Superdense Coding** — `superdenseCircuit`/`superdenseDecode`; 2 bits de um
  qubit (00→0, 01→1, 10→2, 11→3).
- **Algoritmo de Simon** — `simonOracleFromTable`/`simonCircuit`/`simonSample`
  (demo de n pequeno: amostras satisfazem y·s=0).

## 12. Códigos de erro (adições V2)

| Código | Significado |
|---|---|
| `QNT030` | matriz não quadrada / forma inválida onde exige quadrada |
| `QNT031` | formas de matriz não conferem (add/mul/apply/fidelidade/…) |
| `QNT032` | `hermitianEigen` exige matriz Hermitiana |
| `QNT033` | matriz densidade não é Hermitiana |
| `QNT034` | traço da matriz densidade ≠ 1 / pesos mistos inválidos |
| `QNT035` | matriz densidade tem autovalor negativo (não PSD) |
| `QNT036` | estado misto não tem representação em vetor de estado |
| `QNT037` | dimensão da matriz densidade não confere com count × níveis |
| `QNT038` | dimensão do operador de Kraus não confere com a matriz densidade |
| `QNT039` | canal de ruído precisa de ≥1 Kraus / mesma dimensão quadrada |
| `QNT040` | probabilidade de ruído fora de [0, 1] (ou pesos não somam 1) |
| `QNT041` | entropia relativa indefinida (supp(rho) ⊄ supp(sigma)) |
| `QNT042` | concorrência só é definida para estado de dois qubits |
| `QNT043` | `sqrtm` de matriz com autovalor negativo |
| `QNT044` | `logm` de matriz com autovalor não positivo |
| `QNT045` | porta multi-controlada precisa de alvo 2×2 / fios duplicados |
| `QNT046` | tomografia: base desconhecida / contagens vazias / configurações inválidas |
| `QNT047` | backend incompatível (não suportado / fios / ruído / qutrit) |
| `QNT048` | apply de densidade exige circuito só unitário (sem measure/reset) |
| `QNT049` | orçamento de memória excedido |
| `QNT050` | comparação estatística: histogramas de tamanhos diferentes |
| `QNT051` | estimativa de fase controla uma unitária de um qubit |

## 13. Benchmarks

Suíte reproduzível (`Bench.kf`, `runBenchmarks`/`benchReport`, medido com
`time.now()` ms). Baseline nesta máquina (referência Kof puro):

| Cenário | n | iters | JVM | Script (interpretador) |
|---|---|---|---|---|
| `applyCircuit` (Hⁿ + anel CNOT + RX) | 8 | 100 | ~198 ms | ~26.6 s |
| Aplicação da QFT | 8 | 20 | ~85 ms | ~14.4 s |

Todas as checagens de correção (`correct=true`) passam. **O backend Kof puro é
a referência e NÃO é substituído por FFI**: um núcleo SIMD/Rust futuro deve ser
justificado por estes números e permanecer opcional (o caminho Kof continua
funcional independentemente).

## 14. Estimativas de memória (por backend)

| Backend | entradas | bytes (16 B/entrada) |
|---|---|---|
| vetor de estado, n qubits | 2ⁿ | 2ⁿ × 16 |
| matriz densidade, n qubits | 4ⁿ | 4ⁿ × 16 |
| ruidoso, n qubits | ~6 × 4ⁿ | ~6 × 4ⁿ × 16 |
| vetor de estado, n qutrits | 3ⁿ | 3ⁿ × 16 |
| matriz densidade, n qutrits | 9ⁿ | 9ⁿ × 16 |

Orçamentos padrão: vetor de estado 2^24 amplitudes (≈256 MiB), densidade 2^20
entradas (≈16 MiB), 256 MiB total. `safeStateVectorWires` informa o maior n que
cabe no orçamento.

## 15. Limitações (honestas)

- **Sem tomografia de qutrit** (só base de Pauli de qubit; base de Gell-Mann futura).
- **Sem backend de hardware físico** — o tipo `Hardware` é declarado mas
  `backendSupported` o recusa (QNT047); sem alegação de hardware simulado.
- **Modelo de ruído** é o modelo depolarizante-por-porta documentado (backend
  Noisy) mais os canais de Kraus; não é modelo de dispositivo calibrado.
- **Os builders de oráculo DJ/Grover** agora escalam (MCX/MCZ gerais), mas o
  *simulador* ainda para no orçamento de memória (exponencial).
- **Concorrência** é só dois qubits; **negatividade** é critério completo só
  em 2×2 / 2×3.
- **Tomografia** usa contagens simuladas, não medições de dispositivo.
- A implementação Kof pura é a referência; nenhuma aceleração Rust/SIMD está
  entregue (adiada até benchmarks justificarem).
