# Kof Quantum — examples

Fourteen self-contained Kof programs exercising `kof.quantum` (see
`docs/stdlib/quantum.md`). Each file states the mathematics and the exact
expected output.

## Running

The examples import the official pure-Kof library `quantum` installed under
`<install>/lib/kof-libs/quantum/`.

```sh
# packaged distribution (lib/kof-libs/quantum already installed)
kof run examples/quantum/03-bell-state.kf

# from a repository checkout
mkdir -p /tmp/kof-libs/lib/kof-libs
cp -r libs/quantum /tmp/kof-libs/lib/kof-libs/
java -Dkof.install.dir=/tmp/kof-libs -jar lib/kof.jar run examples/quantum/03-bell-state.kf
```

## Contents

| # | File | Concept |
|---|------|---------|
| 1 | `01-first-qubit.kf` | basis states, amplitudes, Born probabilities |
| 2 | `02-hadamard-superposition.kf` | Hadamard, H² = I, unitarity |
| 3 | `03-bell-state.kf` | Bell state (H + CNOT) |
| 4 | `04-measurement-collapse.kf` | Born rule, collapse, histogram |
| 5 | `05-registers-tensor.kf` | tensor product, dimension bound |
| 6 | `06-circuit.kf` | circuit IR, validation, depth |
| 7 | `07-qutrit.kf` | qutrit, shift/clock/Fourier |
| 8 | `08-ternary-transforms.kf` | generalized Pauli, controlled ternary |
| 9 | `09-troolean-integration.kf` | the explicit Troolean bridge |
| 10 | `10-deutsch-jozsa.kf` | Deutsch-Jozsa |
| 11 | `11-grover.kf` | Grover search |
| 12 | `12-quantum-fourier-transform.kf` | QFT and its inverse |
| 13 | `13-optimizer.kf` | exact circuit reductions |
| 14 | `14-full-program.kf` | Bell + 100 seeded shots + Troolean verdict |
