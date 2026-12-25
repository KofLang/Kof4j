# Kof Quantum (`kof.quantum`) — Native Quantum Computing

**Status:** implemented in pure Kof (`libs/quantum/`, experimental tier)
**Version:** 0.8.1 line
**Proof:** `QuantumE2ETest` + `Quantum2E2ETest` (`kof-compiler`, JVM + Script;
JS measured in the landing probes) + the runnable examples in `examples/quantum/`.
**Quantum 2.0** (density matrices, Kraus noise, quantum metrics, optimizer 2.0,
general multi-controlled gates, tomography, backends, memory budgets,
reproducible seeding, more algorithms): see `docs/stdlib/quantum2.md`.

`kof.quantum` is Kof's native quantum computing infrastructure: complex
arithmetic, state vectors, complex matrices, qubits, qutrits, quantum
registers, the binary and ternary gate catalogs, a circuit IR, a state-vector
simulator with real Born-rule measurement and collapse, an explicit Troolean
bridge, the reference algorithms (Deutsch-Jozsa, Grover, QFT) and a circuit
optimizer.

Everything is **pure Kof** over the existing `math` primitives and the seedable
`rng` — no FFI, no new language primitive, no new keyword, no compiler change.
The library is imported like any other official pure-Kof library:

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

## 1. Architecture

| Module (`libs/quantum/`) | Responsibility |
|---|---|
| `Complex.kf` | Complex numbers (`Complex` value record, add/sub/mul/div, conjugate, modulus, argument, polar/exp) |
| `VectorMatrix.kf` | `StateVector` and `ComplexMatrix`, tensor product, matrix product, `mIsUnitary` |
| `States.kf` | `Qubit`, `Qutrit` (normalized states, basis/superposition constructors) |
| `Gates.kf` | 2×2 gates: I, X, Y, Z, H, S, T, Sdg, Tdg, RX/RY/RZ, phase; unitarity proofs |
| `MultiGates.kf` | CNOT, CZ, CY, SWAP, Toffoli, Fredkin, controlled-U |
| `TernaryGates.kf` | qutrit gates: TShift, TClock, generalized Pauli, ternary Fourier, controlled ternary |
| `Register.kf` | `Register` (n systems, one state vector), tensor composition, basis-index helpers, the 2^24 amplitude bound |
| `Circuit.kf` | the circuit IR: `CircuitOp`, `Circuit` builder, validation, depth |
| `SimulatorCore.kf` | state evolution: stride-index single-wire gates, general multi-wire gates |
| `Measurement.kf` | Born-rule draws, full and partial collapse, shots, `Histogram` |
| `TrooleanBridge.kf` | the explicit, one-directional bridge between measurement and `Troolean` |
| `Algorithms.kf` | QFT / QFT⁻¹, Deutsch-Jozsa, Grover |
| `Optimizer.kf` | exact IR passes: cancelling pairs, fusing rotations |

The flow is layered so any layer can be reused by another backend:

```
Complex / VectorMatrix        (the linear algebra)
        │
   States / Gates / Register   (the physics vocabulary)
        │
   Circuit (IR) ── Optimizer  (backend-independent program)
        │
   SimulatorCore / Measurement (the state-vector backend + Born measurement)
```

## 2. Mathematical foundations

**Complex numbers.** `Complex(re, im)` is a `value record` (structural equality
— two complex numbers with the same parts ARE the same number). `cAbs` is
`sqrt(re² + im²)`, `cNormSq` is `re² + im²` (the Born weight — kept separate
so `|alpha|²` never squares a sqrt), `cArg` is `atan2(im, re)`.

**State vector.** `|psi> = sum a_i |i>` is a unit vector in C^d: `vNormSq(psi) = 1`.
`vIsNormalized(v, eps)` checks it; `vNormalize` scales to unit norm and refuses
`QNT004` on the zero vector (it has no direction).

**Operators.** Gates are unitary matrices `U` with `U-dagger U = I`;
`mIsUnitary(U, eps)` proves it numerically at 1e-9. `assertUnitary` refuses
`QNT008` otherwise. `mConjugateTranspose` is the adjoint.

**Tensor product.** `vTensor(a, b)` has dimension `|a|·|b|` with amplitude
`(i, j) -> a_i · b_j` at `i·|b| + j`. **Composition of registers is the tensor
product**, which is why the dimension grows exponentially.

**Index convention (big-endian).** Wire 0 is the most significant digit of the
basis index, matching `vTensor` and the gate matrices. For two qubits
`|q0 q1>`: `|00>=0, |01>=1, |10>=2, |11>=3`. `qubitsToIndex` / `qutritsToIndex`
/ `indexDigits` / `digitsToString` convert between patterns and indices.

**Ternary algebra.** A qutrit is a unit vector in C^3 and its gates are the
Z₃ algebra: `TShift` (X₃, cyclic increment mod 3), `TClock` (Z₃ =
diag(1, ω, ω²), ω = e^{2πi/3}), the 9 generalized Paulis `X₃^a·Z₃^b`, and the
symmetric Fourier `F₃[j][k] = ω^{jk}/√3`. The definitions are exact
textbook matrices; all are unitarity-checked. `F₃` satisfies `F₃⁴ = I` (F₃² is
the reversal permutation) and `F₃ X₃ F₃-dagger = Z₃` (diagonal up to 1e-16).

## 3. Type system

`kof.quantum` adds no language type; it is built from existing Kof types:

- `Complex`, `CircuitOp` — `value record`s (structural equality);
- `StateVector`, `ComplexMatrix`, `Qubit`, `Qutrit`, `Register`, `Circuit`,
  `Histogram` — classes (mutable where the simulator/measurement mutates);
- `GateName`, `TwoQubitGate` — enums;
- nullable returns (`CircuitOp?`, `Troolean`) use Kof's `T?`/`Troolean`
  narrowing.

**The Troolean / superposition distinction is a type-level law, not an
identity:**

- `Troolean` is a **classical** three-state truth value (`true/false/unknown`,
  Kleene logic from D-TROOL). `UNKNOWN` is **epistemic**.
- A **superposition** is a **physical** state with complex amplitudes that
  interfere. There is no function that converts a state into `Troolean`, and
  none that converts `Troolean` into a qubit.

`TrooleanBridge` makes the crossing explicit and one-directional:

```kof
certaintyTroolean(register, outcome, eps)  // Born probability -> epistemic verdict
probabilityTroolean(p, eps)               // p==1 TRUE, p==0 FALSE, else UNKNOWN
wireTroolean(register, wire, level, eps)  // one wire's marginal probability
measuredTroolean(digit)                   // a classical measurement outcome -> TRUE/FALSE
measuredQutritTroolean(digit)             // 0 FALSE, 1 TRUE, 2 UNKNOWN (a coding convention)
trooleanGate(t)                           // TRUE apply, FALSE skip, UNKNOWN -> QNT024
deterministicTroolean(state)              // is a measurement certain? (epistemic)
```

## 4. Execution semantics

**Building a circuit.** `Circuit.qubitCircuit(n)` or `Circuit.qutritCircuit(n)`
returns a `Circuit` (a `CircuitOp` list). Builders: `x/y/z/h/s/t`, `rotX/Y/Z`,
`phase`, `cnot`, `cz`, `cy`, `swap`, `toffoli`, `fredkin`, `controlledU`,
`ternary`, `controlledTernary`, `measure`, `reset`, `barrier`. `validate()`
checks wires and arity (`QNT019`); `depth()` reports sequential layers.

**Running a circuit.** The simulator evolves a `Register`'s state vector by
applying each op:

- a one-wire gate uses the **stride formula** `applyWireGate` — O(d^n) per
  gate, no full-matrix materialization;
- a multi-wire gate builds the d^k × d^k gate matrix (`buildGateMatrix`) and
  applies it through the wire permutation (`applyMultiWire`);
- `applyOp` dispatches; `measure` and `reset` are handled by `Measurement`.

**Measurement.** `sample(circuit, shots, eps, draws)` runs the shot loop: each
shot starts from |0…0⟩, applies every op, measures the whole register, and
records the outcome. **The random source is the caller's**: `draws.get(shot)`
is a `u ∈ [0,1)` — a seeded `rng.double()` sequence for deterministic
reproducible tests, or `random.double()` for real entropy.

- `measureRegister(register, eps, u)` — full projective measurement: picks the
  outcome by the Born rule, collapses the register onto `|outcome>`.
- `measureWire(register, pos, eps, u)` — partial measurement of one wire:
  collapses to the matching subspace and renormalizes.
- `partialDistribution` / `partialProbability` — marginal Born probabilities.

## 5. Public API (summary)

- Complex: `cAdd cSub cMul cDiv cNeg cScale cConj cAbs cNormSq cArg cExp cPolar cIsZero cApproxEq cStr`.
- Vectors/matrices: `StateVector`, `stateVector`, `stateVectorOf`, `basisVector`,
  `zeroVector`, `vNormSq vNorm vIsNormalized vNormalize vAdd vScale vInner vTensor`;
  `ComplexMatrix`, `identityMatrix`, `zeroMatrix`, `matrixFrom`, `mAdd mScale
  mConjugateTranspose mMul mApply mIsUnitary assertUnitary`.
- States: `Qubit(alpha, beta)`, `Qubit.from`, `qubitZero/One/Plus/Minus/From`;
  `Qutrit(a, b, c)`, `Qutrit.from`, `qutritZero/One/Two/Uniform/From`.
- Gates: `gateIdentity gateX gateY gateZ gateH gateS gateT gateSdg gateTdg
  gatePhase gateRX gateRY gateRZ gateByName gateMatrixFor gateApply gDouble
  gIsIdentity gCommute`.
- Multi-qubit: `gateCNOT gateCZ gateCY gateSWAP gateToffoli gateFredkin
  controlledU2 controlledU gateByTwoName gateArity`.
- Ternary: `omega3 omega3Pow gateTShift gateTShiftDag gateTClock gateTClockDag
  gateTPauli gateTFourier gateTFourierDag controlledTernary controlledTShift
  controlledTClock tApply tTransfer ternaryGateByName`.
- Register: `Register(count, d)`, `Register.fromState`, `register`,
  `registerTernary`, `registerCombine`, `registerSeparate`, `basisIndex`,
  `qubitsToIndex`, `qutritsToIndex`, `indexDigit`, `indexDigits`,
  `digitsToString`, `registerDimension`.
- Circuit: `Circuit(wires, d)`, `Circuit.qubitCircuit`, `Circuit.qutritCircuit`
  + the builders, `opCount`, `op`, `validate`, `depth`, `compose`, `sub`.
- Simulator: `applyWireGate`, `applyMultiWire`, `applyOp`, `buildGateMatrix`,
  `wireStride`.
- Measurement: `probabilities probabilitySum drawOutcome collapseTo
  collapsePartial partialProbability partialDistribution measureRegister
  measureWire sample Histogram resetWire`.
- Troolean: see §3.
- Algorithms: `qftCircuit qftInverseCircuit djOracle deutschJozsaCircuit
  deutschJozsaVerdict measureInputRegister groverOracle groverDiffusion
  groverCircuit groverIterations`.
- Optimizer: `optimizeCircuit optimizeCircuitN fusedAngle`.

## 6. Error codes

| Code | Meaning |
|---|---|
| `QNT001` | complex division by zero |
| `QNT002` | amplitude lists have different lengths / empty state vector |
| `QNT003` | state dimension ≤ 0 / basis index out of range |
| `QNT004` | cannot normalize the zero vector |
| `QNT005` | vector dimensions do not match |
| `QNT006` | matrix size not positive / entries do not fill a square matrix |
| `QNT007` | matrix sizes do not match (add/mul/apply) |
| `QNT008` | matrix is not unitary |
| `QNT009` | qubit amplitudes not normalized |
| `QNT010` | qutrit amplitudes not normalized |
| `QNT011` / `QNT015` | unknown one-qubit / ternary gate name |
| `QNT012` / `QNT014` | bad controlled-U target / ternary control level |
| `QNT013` | ternary Pauli exponent outside {0,1,2} |
| `QNT016` | register dimension exceeds `MAX_AMPLITUDES` (2^24) |
| `QNT017` | register/state shape mismatch |
| `QNT018` | bad circuit wire count / level family |
| `QNT019` | wire out of a circuit / arity / unknown op kind |
| `QNT020` | state is not normalized |
| `QNT021` | measurement draw outside [0, 1) |
| `QNT022` | measured outcome has zero probability |
| `QNT023` | shots not positive / draws too short |
| `QNT024` | UNKNOWN is not a circuit decision (Troolean gate) |
| `QNT025` | probability outside [0, 1] |
| `QNT026` | qutrit digit outside {0,1,2} |
| `QNT027` | QFT needs at least one qubit |
| `QNT028` | Deutsch-Jozsa oracle shape/scope |
| `QNT029` | Grover oracle shape/scope |

## 7. Examples (`examples/quantum/`)

| File | Topic |
|---|---|
| `01-first-qubit.kf` | basis states, amplitudes, Born probabilities |
| `02-hadamard-superposition.kf` | H, H² = I, unitarity |
| `03-bell-state.kf` | H + CNOT → (|00⟩ + |11⟩)/√2 |
| `04-measurement-collapse.kf` | Born rule, collapse, histogram |
| `05-registers-tensor.kf` | tensor product, exponential dimension, the bound |
| `06-circuit.kf` | building and running a 3-qubit circuit |
| `07-qutrit.kf` | the qutrit, shift/clock/Fourier |
| `08-ternary-transforms.kf` | generalized Pauli, controlled ternary, F X F-dagger |
| `09-troolean-integration.kf` | the explicit Troolean bridge |
| `10-deutsch-jozsa.kf` | constant-vs-balanced in one query |
| `11-grover.kf` | amplitude amplification (n=2 exact, n=3 ~0.945) |
| `12-quantum-fourier-transform.kf` | QFT |000⟩ uniform, QFT⁻¹·QFT = I |
| `13-optimizer.kf` | exact circuit reductions |
| `14-full-program.kf` | Bell + 100 seeded shots + Troolean verdict |

Run any example after installing the libraries (see §10):

```sh
kof run examples/quantum/03-bell-state.kf
```

Each file documents the mathematics and the exact expected output.

## 8. Optimization

`Optimizer.kf` works on the IR with **exact** identities only:

- an identical self-inverse gate in a row cancels (`X·X = I`, `H·H = I`, `Y·Y = I`, `Z·Z = I`);
- an inverse pair cancels (`S·Sdg = I`, `T·Tdg = I`);
- same-axis rotations on the same wire fuse (`RX(a)·RX(b) = RX(a+b)`).

`optimizeCircuit` is one pass; `optimizeCircuitN` iterates to a fixed point
(guaranteed: every change strictly reduces the op count). The tests verify
semantic equivalence by applying both the original and the optimized circuit
to every basis state and comparing state vectors.

**Complexity.** State-vector simulation is O(2^n) memory and O(#gates · 2^n)
time for one-wire gates (the stride formula). Multi-wire gates add a `d^k`
factor over the local subspace. The hard bound `Register.MAX_AMPLITUDES = 2^24`
(16.7 M amplitudes ≈ 256 MB for two `List<Double>`) is checked and refused
(`QNT016`) — the simulator never allocates past it silently.

**Future performance.** A Rust/SIMD core could accelerate the hot loops
behind the same Kof API, but that is explicitly deferred until benchmarks
justify it (and conditional on Kof's multi-platform architecture; no external
dependency is introduced now).

## 9. Backends

The module separates the **IR** (`Circuit`/`CircuitOp`) from the **executor**:

- **Kof Simulator** (`SimulatorCore` + `Measurement`) — the landed state-vector
  software backend, runs on every Kof target that supports `math` + `rng`
  (JVM, Script, JS, and the native targets with those primitives).
- **Kof State Vector** — this simulator IS the state-vector backend.
- **Kof Backend Interface** — the contract is the IR: any future backend
  (hardware, a QPU, a remote service) consumes the same `CircuitOp` list.
  There is no simulated hardware connection and no claim of physical support:
  a future backend must be implemented and validated before it is declared.

## 10. Running

The library is an official pure-Kof library installed under
`<install>/lib/kof-libs/quantum/`:

```sh
# from the packaged distribution: lib/kof-libs/quantum is already in place
kof run program.kf

# from a repo checkout, point at a directory containing lib/kof-libs/quantum
mkdir -p /tmp/kof-libs/lib/kof-libs
cp -r libs/quantum /tmp/kof-libs/lib/kof-libs/
java -Dkof.install.dir=/tmp/kof-libs -jar lib/kof.jar run program.kf
```

## 11. Limitations (honest)

- **State-vector (V1) and density-matrix/noisy (V2) backends** — exponential
  memory; no tensor-network backend. The V1 model is pure-state only; mixed
  states and noise live in Quantum 2.0 (`docs/stdlib/quantum2.md`).
- **Grover and Deutsch-Jozsa oracle construction** now use the general
  multi-controlled gates (Quantum 2.0) — no small-n scope limit (DJ verified to
  n=4, Grover to n=4).
- **Measurement randomness** comes from the caller's `draws`; the sample loop
  uses `u` per shot for the final full measurement (and reuses the same draw
  for intermediate `measure` ops within a shot). A drawn `u` is not
  re-drawn; callers needing independent draws per measurement pass a fresh
  sequence.
- **No physical hardware** is integrated; the backend interface is the IR.
- **`measuredQutritTroolean`** is a deliberate coding of 0/1/2 onto
  FALSE/TRUE/UNKNOWN — a convention of that function, not an identity.
- A "circuit gate conditional on `Troolean`" refuses `UNKNOWN` (`QNT024`)
  rather than coercing it; the caller must resolve the condition first.

## 12. Next steps

- A density-matrix / noise backend behind the same IR.
- General multi-controlled gates so the DJ/Grover oracles scale beyond the
  small-n scopes.
- A Rust/SIMD hot loop when benchmarks show it pays.
- A gate-fusion pass that merges adjacent gates into a single matrix (the
  current passes cancel and fuse only same-axis rotations).
