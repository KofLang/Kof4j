# Kof Quantum 2.0 — Advanced Simulation, Noise and Analysis

**Status:** implemented in pure Kof (`libs/quantum/`) · **Rides on:** `quantum.md`
**Proof:** `Quantum2E2ETest` (`kof-compiler`, JVM + Script) + the V2 examples
in `examples/quantum/` · **Base:** commit `09ab42206` (V1) — additive, V1 unchanged.

Quantum 2.0 extends the V1 state-vector simulator into a platform for
mixed states, noise, quantum metrics, general multi-controlled gates,
tomography, an extensible backend architecture, memory budgets and
reproducible seeding. Everything is still **pure Kof** over `math` + `rng`
(no FFI, no new primitive, no compiler change, V1 API preserved).

## 1. New modules

| Module (`libs/quantum/`) | Responsibility |
|---|---|
| `CMatrix.kf` | rectangular complex matrix + Hermitian eigensolver (`hermitianEigen`, cyclic Jacobi) |
| `DensityMatrix.kf` | `DensityMatrix` (Hermitian, trace 1, PSD), pure/mixed constructors, unitary evolution, partial trace, partial transpose, Kraus application |
| `Noise.kf` | Kraus channels: depolarizing (qubit & qutrit), phase damping, amplitude damping, generalized amplitude damping, bit/phase/bit-phase flip, probabilistic; completeness check, composition, wire lift |
| `Metrics.kf` | fidelity, trace distance, purity, von Neumann entropy, linear entropy, relative entropy, reduced density matrix, entanglement entropy, partial transpose, negativity, log negativity, concurrence |
| `Optimizer2.kf` | gate fusion into a single unitary, commuting reordering, dependency analysis, layer scheduling, sub-circuit optimization, `optimizeAdvanced`/`optimizeAdvancedN` |
| `MultiControlled.kf` | general multi-controlled gates (positive/negative controls) + circuit builders |
| `Tomography.kf` | single-qubit and two-qubit state tomography (Pauli-basis linear inversion + PSD projection) |
| `Backend.kf` | `BackendKind`, `BackendCapabilities`, compatibility checks, state-vector / density-matrix / noisy run faces |
| `Memory.kf` | `MemoryEstimate`, `MemoryBudget`, per-backend memory estimation and refusal |
| `Reproducible.kf` | `seededDraws`, `DrawStream`, `ExperimentRecord`, chi-square statistical comparison |
| `Bench.kf` | reproducible benchmark suite (`BenchResult`) |
| `Algorithms2.kf` | Bernstein-Vazirani, Quantum Phase Estimation, Teleportation, Superdense Coding, Simon's algorithm |

Modified V1 modules (additive, backwards compatible): `Circuit.kf`
(fused `unitary` op + `multicontrol` op kind), `SimulatorCore.kf`
(`applyCircuit`/`applyCircuitIndex`, multi-controlled matrix builders),
`Algorithms.kf` (DJ/Grover oracles generalized), `Measurement.kf` (sample
honours fused ops).

## 2. Density matrix

`DensityMatrix` is a d×d complex matrix with the three quantum-state
invariants checked numerically at construction:

- **Hermitian** (`rho = rho†`, QNT033),
- **unit trace** (`Tr rho = 1`, QNT034),
- **positive semidefinite** (eigenvalues ≥ 0 via `hermitianEigen`, QNT035).

```kof
var rho = pureDensity(qubitPlus().state())
println(dmPurity(rho))            // 1.0  (pure: Tr(rho^2) = 1)
var mixed = mixedDensity(listOf(basisVector(2,0), basisVector(2,1)), listOf(0.5, 0.5))
println(dmPurity(mixed))          // 0.5  (I/2 is maximally mixed)
```

Faces: `pureDensity`, `mixedDensity`, `maximallyMixed`, `dmPurity`,
`dmIsPure`/`dmIsMixed`, `dmEigenvalues`, `densityToVector` (rank-1 only,
QNT036 on mixed), `dmApplyUnitary`, `dmTensor`, `partialTraceKeep`,
`partialTraceSystem`, `partialTranspose` (returns a bare `CMatrix` — the
partial transpose of an entangled state is not positive).

The `hermitianEigen` solver is the cyclic Jacobi method with the exact
complex rotation `G = [[c, s e^{iφ}], [-s e^{-iφ}, c]]` (φ = arg(apq)); it
reproduces known eigenvalues (`[[2,1],[1,2]] → 1,3`, Pauli Y `→ ±1`,
4×4 entangled `→ −1,−1,−1,3` to 1e-16).

## 3. Kraus noise channels

Every channel is a `NoiseChannel` (a named Kraus list) that satisfies the
completeness condition `Σ Kᵢ†Kᵢ = I` (checked by `isKrausComplete`).

| Channel | Kraus | Parameters |
|---|---|---|
| `depolarizingQubit(p)` | `√(1−3p/4) I`, `√(p/4) X,Y,Z` | error probability p ∈ [0,1]; p=1 → I/2 |
| `depolarizingQutrit(p)` | `√(1−8p/9) I` + 8 Weyl unitaries `√(p/9) X₃^a Z₃^b` | p ∈ [0,1]; p=1 → I/3 |
| `phaseDamping(γ)` | `√(1−γ) I`, `√γ Z` | γ ∈ [0,1]; off-diagonal → (1−2γ) |
| `amplitudeDamping(γ)` | `diag(1,√(1−γ))`, `[[0,√γ],[0,0]]` | γ ∈ [0,1] |
| `generalizedAmplitudeDamping(p,γ)` | 4 Kraus operators | thermal, p,γ ∈ [0,1] |
| `bitFlip(p)` / `phaseFlip(p)` / `bitPhaseFlip(p)` | `√(1−p) I`, `√p X`/`Z`/`Y` | p ∈ [0,1] |
| `probabilistic(pI,px,py,pz)` | `√pᵢ` on I,X,Y,Z | probabilities sum to 1 |

Application and composition: `applyNoise(rho, channel, eps)`,
`composeChannels(E1, E2)` (E2∘E1), `liftChannelToWire`, `applyNoiseToWire`.
Out-of-range parameters refuse `QNT040`; completeness is re-verified by tests.

## 4. Quantum metrics and entanglement

| Metric | Formula | Notes |
|---|---|---|
| `fidelity(rho,sigma)` | `(Tr √(√rho sigma √rho))²` | [0,1], symmetric; = |⟨ψ|φ⟩|² for pure |
| `fidelityPure(psi,sigma)` | `⟨psi|sigma|psi⟩` | cheap pure-reference shortcut |
| `traceDistance(rho,sigma)` | `½‖rho−sigma‖₁` | [0,1] |
| `purity` / `dmPurity` | `Tr(rho²)` | 1 pure, 1/d max mixed |
| `linearEntropy` | `1 − Tr(rho²)` | |
| `vonNeumannEntropy` | `−Σ λᵢ log₂ λᵢ` | 0 log 0 = 0 |
| `relativeEntropy(rho,sigma)` | `Tr(rho(log rho − log sigma))` | defined only if supp(rho)⊆supp(sigma), else QNT041 |
| `reducedDensity` | partial trace | |
| `entanglementEntropy` | `S(rho_A)` | 1 for Bell, 0 for product |
| `negativity` | `(Σ|λᵢ|−1)/2` of `rho^{T}` | > 0 certifies entanglement (necessary+sufficient 2×2, 2×3 only) |
| `logNegativity` | `log₂(‖rho^{T}‖₁)` | |
| `concurrence(rho,count,d)` | Wootters `max(0,λ₁−λ₂−λ₃−λ₄)` | **two qubits only** — refuses QNT042 otherwise |

**Definition limits (documented):** the Peres-Horodecki negativity is a
complete entanglement criterion only for 2×2 and 2×3 systems; in higher
dimensions it is necessary only. Concurrence is qubit-specific and does not
generalize to qutrits — it refuses a non-2-qubit input with QNT042.

## 5. Optimizer 2.0

New passes over the circuit IR, all **exact** (semantic equivalence proved
by applying original and optimized circuits to every basis state):

- **Gate fusion** (`fuseAdjacent`) — consecutive gates on the same wire merge
  into one `unitary` op holding the product matrix (B·A for A then B); chains
  an already-fused unitary with a following gate.
- **Commuting reordering** (`commuteDisjoint`) — adjacent ops on disjoint
  wires swap to group same-wire work.
- **Dependency analysis** (`circuitDependencies`) — per-op index of the most
  recent shared-wire predecessor.
- **Layer scheduling** (`scheduleLayers`, `rescheduleCircuit`) — greedy
  list-scheduler; rewrites the op order into layer order (minimum depth).
- **Sub-circuit optimization** (`optimizeSubcircuit`).
- **`optimizeAdvanced` / `optimizeAdvancedN`** — composes the phase-8
  `optimizeCircuitN` + fusion + commutation + reschedule to a fixed point.

`measure`/`reset`/`barrier` are fusion/commutation barriers. A fused
`unitary` op is applied through `applyCircuit`/`applyCircuitIndex` (and the
`sample` loop); plain ops still work with the V1 `applyOp`.

## 6. Multi-controlled gates

`multiControlledMatrix(polarities, u)` builds the exact `2^(k+1)` unitary of
a k-controlled single-qubit gate (polarity 1 = require |1>, 0 = require |0>).
Circuit builders emit a plain `multicontrol` IR op (name `<gate>|<polarities>`)
so `applyOp` works on every circuit:

```kof
circuitMultiControlledX(c, controls, target)          // MCX (Toffoli generalized)
circuitMultiControlledZ(c, controls, target)          // MCZ
circuitMultiControlledU(c, controls, target, "x", 0.0)
circuitMultiControlledNegU(c, controls, polarities, target, "x", 0.0)
```

The **Deutsch-Jozsa oracle** (`djOracle`) and **Grover oracle**
(`groverOracle`/`groverDiffusion`) now use these — the V1 n≤2 / n≤3 limits
are removed (verified DJ n=1..4, Grover n=4 p=0.961 ≈ sin²(7·arcsin(1/4))).

## 7. Tomography

`Tomography.kf` reconstructs a density matrix from measurement counts:

- **single qubit** (`singleQubitTomography`/`singleQubitRaw`) — linear
  inversion over the X, Y, Z bases: `rho = (I + ⟨X⟩X + ⟨Y⟩Y + ⟨Z⟩Z)/2`.
- **two qubits** (`twoQubitTomography`) — linear inversion over the 9
  settings (each qubit in X/Y/Z), 15 Pauli-basis coefficients.
- **measuring in a basis** (`tomographyBasisCounts`) — appends the basis
  rotation (H for X, Sdg+H for Y) and samples.
- **validity** (`tomographyProject`) — clamps negative eigenvalues to 0 and
  renormalizes to the nearest physical state.
- **error estimate** (`tomographyErrorSigma`) — binomial shot noise
  `sqrt(1−⟨P⟩²)/sqrt(N)`; `tomographyFidelity` vs the true state.

**Honest scope:** these are counts from the SIMULATED Born draws, not
hardware measurements. Qutrit tomography is NOT implemented (the qubit Pauli
basis does not directly generalize; the Gell-Mann basis is a future slice).

## 8. Backends

All backends consume the same circuit IR and declare their capabilities
(`BackendCapabilities`); `backendCompatible` checks a circuit before running
and refuses QNT047 on a mismatch.

| Backend | Kind | Capabilities | Notes |
|---|---|---|---|
| State vector | `StateVector` | up to 20 wires, qubit+qutrit, measurement | pure states, exact |
| Density matrix | `DensityMatrix` | up to 10 wires, mixed, qubit+qutrit, measurement | mixed states, O(4ⁿ) |
| Noisy | `Noisy` | up to 10 wires, mixed, noise | depolarizing-per-gate model |
| Hardware | `Hardware` | nothing (refused) | NOT implemented; no physical connection |

Faces: `backendCapabilities`, `backendSupported`, `backendCompatible`,
`runStateVector`, `runDensityMatrix`, `runNoisy`, `applyCircuitDensity`,
`applyNoisyCircuit`. The state-vector and density-matrix backends agree
exactly on pure states (differential test).

## 9. Scalability and memory

`MemoryEstimate` (entries, bytes, wires, levels, backend) is computed BEFORE
allocation; `MemoryBudget` (configurable limits: `maxStateVectorAmplitudes`
default 2^24, `maxDensityEntries` default 2^20, `maxBytes` default 256 MiB)
refuses with QNT049 when exceeded — no silent OOM.

- `estimateStateVectorMemory(n,d)` — dⁿ amplitudes × 16 bytes.
- `estimateDensityMemory(n,d)` — d²ⁿ entries × 16 bytes.
- `estimateNoisyMemory(n,d)` — density + lifted Kraus + unitary working set.

The V1 `Register.MAX_AMPLITUDES = 2^24` is the state-vector default only;
the density backend has its own (smaller) default because of its O(d²ⁿ).

## 10. Reproducibility

- `seededDraws(count, seed)` / `DrawStream(seed)` (rewindable, deterministic
  xorshift128 — same seed ⇒ same sequence on every backend).
- `ExperimentRecord` + `experimentSignature` — parameters of a run.
- `chiSquare` + `statisticalClose` — reproducible statistical test against
  the theoretical distribution (documented threshold, not an exact ==).
- `listEqualsDouble` — content equality within eps (Kof `List ==` is identity).

The caller still owns the draws (no hidden randomness in the simulator).

## 11. New algorithms (`Algorithms2.kf`)

- **Bernstein-Vazirani** — `bernsteinVaziraniCircuit`/`bernsteinVaziraniSecret`
  recovers the secret string in one query (any n; verified n=2,3,4).
- **Quantum Phase Estimation** — `qpeCircuit`/`qpeEstimate` with t counting
  qubits; exact phases for k=1..2^t−1 verified at t=4.
- **Quantum Teleportation** — `teleportCircuit`/`teleportState`; the receiver
  state equals the input (verified |+⟩, |1⟩, rotY general state).
- **Superdense Coding** — `superdenseCircuit`/`superdenseDecode`; 2 bits from
  one qubit (00→0, 01→1, 10→2, 11→3).
- **Simon's algorithm** — `simonOracleFromTable`/`simonCircuit`/`simonSample`
  (small-n demo: samples satisfy y·s=0).

## 12. Error codes (V2 additions)

| Code | Meaning |
|---|---|
| `QNT030` | non-square matrix / bad shape where square required |
| `QNT031` | matrix shapes do not match (add/mul/apply/fidelity/…) |
| `QNT032` | `hermitianEigen` needs a Hermitian matrix |
| `QNT033` | density matrix is not Hermitian |
| `QNT034` | density matrix trace ≠ 1 / bad mixed weights |
| `QNT035` | density matrix has a negative eigenvalue (not PSD) |
| `QNT036` | a mixed state has no single state-vector representation |
| `QNT037` | density matrix dimension does not match count × levels |
| `QNT038` | Kraus operator dimension does not match the density matrix |
| `QNT039` | a noise channel needs ≥1 Kraus op / same square dimension |
| `QNT040` | noise probability outside [0, 1] (or weights do not sum to 1) |
| `QNT041` | relative entropy undefined (support(rho) ⊄ support(sigma)) |
| `QNT042` | concurrence is defined only for a two-qubit state |
| `QNT043` | `sqrtm` of a matrix with a negative eigenvalue |
| `QNT044` | `logm` of a matrix with a non-positive eigenvalue |
| `QNT045` | multi-controlled gate needs a 2×2 target / duplicate wires |
| `QNT046` | tomography: unknown basis / empty counts / bad setting count |
| `QNT047` | backend incompatible (not supported / wires / noise / qutrit) |
| `QNT048` | density apply needs a unitary-only circuit (no measure/reset) |
| `QNT049` | memory budget exceeded |
| `QNT050` | statistical compare: histogram lengths differ |
| `QNT051` | phase estimation controls a single-qubit unitary |

## 13. Benchmarks

Reproducible suite (`Bench.kf`, `runBenchmarks`/`benchReport`, timed with
`time.now()` ms). Baseline on this machine (pure-Kof reference):

| Scenario | n | iters | JVM | Script (interpreter) |
|---|---|---|---|---|
| `applyCircuit` (Hⁿ + CNOT ring + RX) | 8 | 100 | ~198 ms | ~26.6 s |
| QFT apply | 8 | 20 | ~85 ms | ~14.4 s |

All correctness checks (`correct=true`) pass. **The pure-Kof backend is the
reference and is NOT replaced by FFI**: a future SIMD/Rust core must be
justified by these numbers and remain optional (the Kof path stays functional
independently).

## 14. Memory estimates (per backend)

| Backend | entries | bytes (16 B/entry) |
|---|---|---|
| state-vector, n qubits | 2ⁿ | 2ⁿ × 16 |
| density-matrix, n qubits | 4ⁿ | 4ⁿ × 16 |
| noisy, n qubits | ~6 × 4ⁿ | ~6 × 4ⁿ × 16 |
| state-vector, n qutrits | 3ⁿ | 3ⁿ × 16 |
| density-matrix, n qutrits | 9ⁿ | 9ⁿ × 16 |

Default budgets: state-vector 2^24 amplitudes (≈256 MiB), density 2^20
entries (≈16 MiB), 256 MiB total. `safeStateVectorWires` reports the
largest n fitting the budget.

## 15. Limitations (honest)

- **No qutrit tomography** (qubit Pauli-basis only; Gell-Mann basis future).
- **No physical hardware backend** — the `Hardware` kind is declared but
  `backendSupported` refuses it (QNT047); no simulated hardware claim.
- **Noise model** is the documented depolarizing-per-gate model (Noisy
  backend) plus the Kraus channels; not a calibrated device model.
- **Grover/DJ oracle builders** now scale (general MCX/MCZ) but the
  *simulator* still caps at the memory budget (exponential).
- **Concurrence** is two-qubit only; **negativity** is a complete criterion
  only in 2×2 / 2×3.
- **Tomography** uses simulated counts, not measurements from a device.
- The pure-Kof implementation is the reference; no Rust/SIMD acceleration is
  landed (deferred until benchmarks justify it).
