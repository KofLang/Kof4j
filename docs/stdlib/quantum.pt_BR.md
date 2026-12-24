# Kof Quantum (`kof.quantum`) — Computação Quântica Nativa

**Status:** implementado em Kof puro (`libs/quantum/`, tier experimental)
**Versão:** linha 0.8.1
**Prova:** `QuantumE2ETest` + `Quantum2E2ETest` (`kof-compiler`, JVM + Script;
JS medido nas probes de landing) + os exemplos executáveis em `examples/quantum/`.
**Quantum 2.0** (matrizes densidade, ruído de Kraus, métricas quânticas,
otimizador 2.0, portas multi-controladas gerais, tomografia, backends,
orçamentos de memória, sementes reprodutíveis, mais algoritmos): ver
`docs/stdlib/quantum2.pt_BR.md`.

`kof.quantum` é a infraestrutura nativa de computação quântica da Kof:
aritmética complexa, vetores de estado, matrizes complexas, qubits, qutrits,
registradores quânticos, catálogos de portas binárias e ternárias, uma
representação intermediária de circuitos (IR), um simulador por vetor de
estado com medição realizando a regra de Born e colapso de verdade, uma ponte
explícita com o `Troolean`, os algoritmos de referência (Deutsch-Jozsa,
Grover, QFT) e um otimizador de circuitos.

Tudo é **Kof puro** sobre as primitivas `math` existentes e o `rng` semeável —
sem FFI, sem nova primitiva de linguagem, sem nova keyword, sem mudança no
compilador. A biblioteca é importada como qualquer biblioteca oficial Kof pura:

```kof
import quantum.Complex
import quantum.VectorMatrix
import quantum.States
import quantum.Gates
import quantum.MultiGates
import quantum.TernaryGates
import quantum.Register
import quantum.Circuit
import quantum.SimulatorCore
import quantum.Measurement
import quantum.TrooleanBridge
import quantum.Algorithms
import quantum.Optimizer
```

## 1. Arquitetura

| Módulo (`libs/quantum/`) | Responsabilidade |
|---|---|
| `Complex.kf` | números complexos (`Complex` value record, soma/sub/mul/div, conjugado, módulo, argumento, polar/exp) |
| `VectorMatrix.kf` | `StateVector` e `ComplexMatrix`, produto tensorial, produto matricial, `mIsUnitary` |
| `States.kf` | `Qubit`, `Qutrit` (estados normalizados, construtores base/superposição) |
| `Gates.kf` | portas 2×2: I, X, Y, Z, H, S, T, Sdg, Tdg, RX/RY/RZ, phase; provas de unitariedade |
| `MultiGates.kf` | CNOT, CZ, CY, SWAP, Toffoli, Fredkin, controlled-U |
| `TernaryGates.kf` | portas de qutrit: TShift, TClock, Pauli generalizado, Fourier ternária, controlled ternary |
| `Register.kf` | `Register` (n sistemas, um vetor de estado), composição tensorial, helpers de índice de base, o limite de 2^24 amplitudes |
| `Circuit.kf` | a IR do circuito: `CircuitOp`, builder `Circuit`, validação, profundidade |
| `SimulatorCore.kf` | evolução de estado: portas de uma wire por stride, portas multi-wire gerais |
| `Measurement.kf` | sorteios de Born, colapso total e parcial, shots, `Histogram` |
| `TrooleanBridge.kf` | a ponte explícita e unidirecional entre medição e `Troolean` |
| `Algorithms.kf` | QFT / QFT⁻¹, Deutsch-Jozsa, Grover |
| `Optimizer.kf` | passes exatos da IR: cancelamento de pares, fusão de rotações |

O fluxo é em camadas, para que qualquer camada possa ser reusada por outro
backend:

```
Complex / VectorMatrix        (a álgebra linear)
        │
   States / Gates / Register   (o vocabulário físico)
        │
   Circuit (IR) ── Optimizer  (programa independente de backend)
        │
   SimulatorCore / Measurement (o backend de vetor de estado + medição de Born)
```

## 2. Fundamentos matemáticos

**Números complexos.** `Complex(re, im)` é um `value record` (igualdade
estrutural — dois complexos com mesmas partes SÃO o mesmo número). `cAbs` é
`sqrt(re² + im²)`, `cNormSq` é `re² + im²` (o peso de Born — separado para que
`|alpha|²` nunca eleve uma raiz ao quadrado), `cArg` é `atan2(im, re)`.

**Vetor de estado.** `|psi> = sum a_i |i>` é um vetor unitário em C^d:
`vNormSq(psi) = 1`. `vIsNormalized(v, eps)` verifica; `vNormalize` normaliza e
recusa `QNT004` no vetor zero (não tem direção).

**Operadores.** Portas são matrizes unitárias `U` com `U-dagger U = I`;
`mIsUnitary(U, eps)` prova numericamente em 1e-9. `assertUnitary` recusa
`QNT008` caso contrário. `mConjugateTranspose` é o adjunto.

**Produto tensorial.** `vTensor(a, b)` tem dimensão `|a|·|b|` com amplitude
`(i, j) -> a_i · b_j` em `i·|b| + j`. **A composição de registradores é o
produto tensorial** — por isso a dimensão cresce exponencialmente.

**Convenção de índice (big-endian).** A wire 0 é o dígito mais significativo do
índice de base, igual ao `vTensor` e às matrizes das portas. Para dois qubits
`|q0 q1>`: `|00>=0, |01>=1, |10>=2, |11>=3`. `qubitsToIndex` / `qutritsToIndex`
/ `indexDigits` / `digitsToString` convertem entre padrões e índices.

**Álgebra ternária.** Um qutrit é um vetor unitário em C^3 e suas portas são a
álgebra Z₃: `TShift` (X₃, incremento cíclico mod 3), `TClock` (Z₃ =
diag(1, ω, ω²), ω = e^{2πi/3}), os 9 Paulis generalizados `X₃^a·Z₃^b`, e a
Fourier simétrica `F₃[j][k] = ω^{jk}/√3`. As definições são as matrizes exatas
do livro-texto; todas passam pela checagem de unitariedade. `F₃` satisfaz
`F₃⁴ = I` (F₃² é a permutação de reversão) e `F₃ X₃ F₃-dagger = Z₃` (diagonal
até 1e-16).

## 3. Sistema de tipos

`kof.quantum` não adiciona tipo à linguagem; é construído com tipos Kof
existentes:

- `Complex`, `CircuitOp` — `value record`s (igualdade estrutural);
- `StateVector`, `ComplexMatrix`, `Qubit`, `Qutrit`, `Register`, `Circuit`,
  `Histogram` — classes (mutáveis onde o simulador/medição muta);
- `GateName`, `TwoQubitGate` — enums;
- retornos nuláveis (`CircuitOp?`, `Troolean`) usam o narrowing `T?`/`Troolean`
  da Kof.

**A distinção Troolean / superposição é uma lei de tipo, não uma identidade:**

- `Troolean` é um valor de verdade **clássico** de três estados
  (`true/false/unknown`, lógica de Kleene do D-TROOL). `UNKNOWN` é **epistêmico**.
- Uma **superposição** é um estado **físico** com amplitudes complexas que
  interferem. Não existe função que converta um estado em `Troolean`, nem que
  converta `Troolean` em qubit.

`TrooleanBridge` torna a travessia explícita e unidirecional:

```kof
certaintyTroolean(register, outcome, eps)  // probabilidade de Born -> veredito epistêmico
probabilityTroolean(p, eps)               // p==1 TRUE, p==0 FALSE, senão UNKNOWN
wireTroolean(register, wire, level, eps)  // probabilidade marginal de uma wire
measuredTroolean(digit)                   // resultado clássico medido -> TRUE/FALSE
measuredQutritTroolean(digit)             // 0 FALSE, 1 TRUE, 2 UNKNOWN (convenção de codificação)
trooleanGate(t)                           // TRUE aplica, FALSE pula, UNKNOWN -> QNT024
deterministicTroolean(state)              // a medição é certa? (epistêmico)
```

## 4. Semântica de execução

**Construir um circuito.** `Circuit.qubitCircuit(n)` ou `Circuit.qutritCircuit(n)`
devolve um `Circuit` (lista de `CircuitOp`). Builders: `x/y/z/h/s/t`,
`rotX/Y/Z`, `phase`, `cnot`, `cz`, `cy`, `swap`, `toffoli`, `fredkin`,
`controlledU`, `ternary`, `controlledTernary`, `measure`, `reset`, `barrier`.
`validate()` checa wires e aridade (`QNT019`); `depth()` reporta camadas
sequenciais.

**Executar um circuito.** O simulador evolui o vetor de estado do `Register`
aplicando cada op:

- porta de uma wire usa a **fórmula de stride** `applyWireGate` — O(d^n) por
  porta, sem materializar a matriz completa;
- porta multi-wire constrói a matriz d^k × d^k (`buildGateMatrix`) e aplica
  pela permutação de wires (`applyMultiWire`);
- `applyOp` despacha; `measure` e `reset` são tratados em `Measurement`.

**Medição.** `sample(circuit, shots, eps, draws)` roda o laço de shots: cada
shot parte de |0…0⟩, aplica cada op, mede o registrador inteiro e registra o
resultado. **A fonte de aleatoriedade é do chamador**: `draws.get(shot)` é um
`u ∈ [0,1)` — uma sequência de `rng.double()` semeada para testes determinísticos
reproduzíveis, ou `random.double()` para entropia real.

- `measureRegister(register, eps, u)` — medição projetiva total: escolhe o
  resultado pela regra de Born e colapsa o registrador em `|resultado>`.
- `measureWire(register, pos, eps, u)` — medição parcial de uma wire: colapsa
  no subespaço correspondente e renormaliza.
- `partialDistribution` / `partialProbability` — probabilidades marginais de Born.

## 5. API pública (resumo)

- Complex: `cAdd cSub cMul cDiv cNeg cScale cConj cAbs cNormSq cArg cExp cPolar cIsZero cApproxEq cStr`.
- Vetores/matrizes: `StateVector`, `stateVector`, `stateVectorOf`, `basisVector`,
  `zeroVector`, `vNormSq vNorm vIsNormalized vNormalize vAdd vScale vInner vTensor`;
  `ComplexMatrix`, `identityMatrix`, `zeroMatrix`, `matrixFrom`, `mAdd mScale
  mConjugateTranspose mMul mApply mIsUnitary assertUnitary`.
- Estados: `Qubit(alpha, beta)`, `Qubit.from`, `qubitZero/One/Plus/Minus/From`;
  `Qutrit(a, b, c)`, `Qutrit.from`, `qutritZero/One/Two/Uniform/From`.
- Portas: `gateIdentity gateX gateY gateZ gateH gateS gateT gateSdg gateTdg
  gatePhase gateRX gateRY gateRZ gateByName gateMatrixFor gateApply gDouble
  gIsIdentity gCommute`.
- Multi-qubit: `gateCNOT gateCZ gateCY gateSWAP gateToffoli gateFredkin
  controlledU2 controlledU gateByTwoName gateArity`.
- Ternário: `omega3 omega3Pow gateTShift gateTShiftDag gateTClock gateTClockDag
  gateTPauli gateTFourier gateTFourierDag controlledTernary controlledTShift
  controlledTClock tApply tTransfer ternaryGateByName`.
- Register: `Register(count, d)`, `Register.fromState`, `register`,
  `registerTernary`, `registerCombine`, `registerSeparate`, `basisIndex`,
  `qubitsToIndex`, `qutritsToIndex`, `indexDigit`, `indexDigits`,
  `digitsToString`, `registerDimension`.
- Circuito: `Circuit(wires, d)`, `Circuit.qubitCircuit`, `Circuit.qutritCircuit`
  + os builders, `opCount`, `op`, `validate`, `depth`, `compose`, `sub`.
- Simulador: `applyWireGate`, `applyMultiWire`, `applyOp`, `buildGateMatrix`,
  `wireStride`.
- Medição: `probabilities probabilitySum drawOutcome collapseTo
  collapsePartial partialProbability partialDistribution measureRegister
  measureWire sample Histogram resetWire`.
- Troolean: ver §3.
- Algoritmos: `qftCircuit qftInverseCircuit djOracle deutschJozsaCircuit
  deutschJozsaVerdict measureInputRegister groverOracle groverDiffusion
  groverCircuit groverIterations`.
- Otimizador: `optimizeCircuit optimizeCircuitN fusedAngle`.

## 6. Códigos de erro

| Código | Significado |
|---|---|
| `QNT001` | divisão complexa por zero |
| `QNT002` | listas de amplitude com tamanhos diferentes / vetor de estado vazio |
| `QNT003` | dimensão de estado ≤ 0 / índice de base fora da faixa |
| `QNT004` | não é possível normalizar o vetor zero |
| `QNT005` | dimensões de vetor não conferem |
| `QNT006` | tamanho de matriz não positivo / entradas não preenchem matriz quadrada |
| `QNT007` | tamanhos de matriz não conferem (soma/mul/apply) |
| `QNT008` | matriz não é unitária |
| `QNT009` | amplitudes de qubit não normalizadas |
| `QNT010` | amplitudes de qutrit não normalizadas |
| `QNT011` / `QNT015` | nome de porta de um qubit / ternária desconhecido |
| `QNT012` / `QNT014` | alvo de controlled-U / nível de controle ternário inválido |
| `QNT013` | expoente de Pauli ternário fora de {0,1,2} |
| `QNT016` | dimensão do registrador excede `MAX_AMPLITUDES` (2^24) |
| `QNT017` | formato de registrador/estado incompatível |
| `QNT018` | wire count / família de nível inválidos no circuito |
| `QNT019` | wire fora do circuito / aridade / tipo de op desconhecido |
| `QNT020` | estado não normalizado |
| `QNT021` | sorteio de medição fora de [0, 1) |
| `QNT022` | resultado medido tem probabilidade zero |
| `QNT023` | shots não positivo / draws curtos |
| `QNT024` | UNKNOWN não é decisão de circuito (porta Troolean) |
| `QNT025` | probabilidade fora de [0, 1] |
| `QNT026` | dígito de qutrit fora de {0,1,2} |
| `QNT027` | QFT precisa de ao menos um qubit |
| `QNT028` | formato/escopo do oráculo de Deutsch-Jozsa |
| `QNT029` | formato/escopo do oráculo de Grover |

## 7. Exemplos (`examples/quantum/`)

| Arquivo | Tópico |
|---|---|
| `01-first-qubit.kf` | estados de base, amplitudes, probabilidades de Born |
| `02-hadamard-superposition.kf` | H, H² = I, unitariedade |
| `03-bell-state.kf` | H + CNOT → (|00⟩ + |11⟩)/√2 |
| `04-measurement-collapse.kf` | regra de Born, colapso, histograma |
| `05-registers-tensor.kf` | produto tensorial, dimensão exponencial, o limite |
| `06-circuit.kf` | construir e executar um circuito de 3 qubits |
| `07-qutrit.kf` | o qutrit, shift/clock/Fourier |
| `08-ternary-transforms.kf` | Pauli generalizado, controlled ternary, F X F-dagger |
| `09-troolean-integration.kf` | a ponte explícita com o Troolean |
| `10-deutsch-jozsa.kf` | constante-vs-balanceado em uma consulta |
| `11-grover.kf` | amplificação de amplitude (n=2 exato, n=3 ~0.945) |
| `12-quantum-fourier-transform.kf` | QFT |000⟩ uniforme, QFT⁻¹·QFT = I |
| `13-optimizer.kf` | reduções exatas de circuito |
| `14-full-program.kf` | Bell + 100 shots semeados + veredito Troolean |

Rode qualquer exemplo depois de instalar as bibliotecas (ver §10):

```sh
kof run examples/quantum/03-bell-state.kf
```

Cada arquivo documenta a matemática e a saída esperada exata.

## 8. Otimização

`Optimizer.kf` trabalha na IR com identidades **exatas** apenas:

- uma porta auto-inversa idêntica em sequência cancela (`X·X = I`, `H·H = I`, `Y·Y = I`, `Z·Z = I`);
- um par inverso cancela (`S·Sdg = I`, `T·Tdg = I`);
- rotações no mesmo eixo e na mesma wire fundem (`RX(a)·RX(b) = RX(a+b)`).

`optimizeCircuit` é um passe; `optimizeCircuitN` itera até um ponto fixo
(garantido: toda mudança reduz estritamente a contagem de ops). Os testes
verificam equivalência semântica aplicando o circuito original e o otimizado a
todos os estados de base e comparando os vetores de estado.

**Complexidade.** A simulação por vetor de estado é O(2^n) memória e
O(#portas · 2^n) tempo para portas de uma wire (a fórmula de stride). Portas
multi-wire adicionam um fator `d^k` sobre o subespaço local. O limite rígido
`Register.MAX_AMPLITUDES = 2^24` (16,7 M amplitudes ≈ 256 MB para duas
`List<Double>`) é verificado e recusado (`QNT016`) — o simulador nunca aloca
além disso em silêncio.

**Desempenho futuro.** Um núcleo Rust/SIMD poderia acelerar os laços quentes
atrás da mesma API Kof, mas isso é explicitamente adiado até que benchmarks
o justifiquem (e condicionado à arquitetura multiplataforma da Kof; nenhuma
dependência externa é introduzida agora).

## 9. Backends

O módulo separa a **IR** (`Circuit`/`CircuitOp`) do **executor**:

- **Kof Simulator** (`SimulatorCore` + `Measurement`) — o backend de software
  por vetor de estado, roda em todo alvo Kof que suporte `math` + `rng`
  (JVM, Script, JS e os alvos nativos com essas primitivas).
- **Kof State Vector** — este simulador É o backend de vetor de estado.
- **Kof Backend Interface** — o contrato é a IR: qualquer backend futuro
  (hardware, um QPU, um serviço remoto) consome a mesma lista de `CircuitOp`.
  Não há conexão simulada com hardware nem alegação de suporte físico: um
  backend futuro precisa ser implementado e validado antes de ser declarado.

## 10. Execução

A biblioteca é uma biblioteca oficial Kof pura instalada em
`<install>/lib/kof-libs/quantum/`:

```sh
# da distribuição empacotada: lib/kof-libs/quantum já está no lugar
kof run programa.kf

# de um checkout do repo, aponte para um diretório contendo lib/kof-libs/quantum
mkdir -p /tmp/kof-libs/lib/kof-libs
cp -r libs/quantum /tmp/kof-libs/lib/kof-libs/
java -Dkof.install.dir=/tmp/kof-libs -jar lib/kof.jar run programa.kf
```

## 11. Limitações (honestas)

- **Apenas simulador por vetor de estado** — memória exponencial. Sem backend
  de rede tensorial nem de matriz densidade ainda; sem modelo de ruído; sem
  estados mistos.
- **A construção dos oráculos de Grover e Deutsch-Jozsa** suporta n ≤ 2 / n ≤ 3
  respectivamente nesta fatia (o multi-controlado-X/Z além disso precisa de uma
  cadeia de porta multi-controlada geral, registrada como follow-up). Os
  circuitos e o simulador são gerais; só os builders de oráculo são limitados.
- **A aleatoriedade da medição** vem dos `draws` do chamador; o laço de sample
  usa `u` por shot para a medição total final (e reusa o mesmo draw para ops
  `measure` intermediárias dentro do shot). Um `u` não é re-sorteado; quem
  precisa de draws independentes por medição passa uma sequência nova.
- **Nenhum hardware físico** está integrado; a interface de backend é a IR.
- **`measuredQutritTroolean`** é uma codificação deliberada de 0/1/2 em
  FALSE/TRUE/UNKNOWN — convenção dessa função, não uma identidade.
- Uma "porta de circuito condicionada a `Troolean`" recusa `UNKNOWN` (`QNT024`)
  em vez de coagir; o chamador resolve a condição primeiro.

## 12. Próximos passos

- Um backend de matriz densidade / ruído atrás da mesma IR.
- Portas multi-controladas gerais para que os oráculos de DJ/Grover escalem
  além dos escopos de pequeno n.
- Um laço quente Rust/SIMD quando benchmarks mostrarem que vale.
- Um passe de fusão de portas que funda portas adjacentes numa única matriz
  (os passes atuais só cancelam e fundem rotações no mesmo eixo).
