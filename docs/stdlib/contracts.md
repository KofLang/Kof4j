[English](contracts.md) | [Português](contracts.pt_BR.md)

# Standard Library — 1.0 Contract (frozen surface)

**Status:** FROZEN 01/01/2027 (MISSÃO 1.0 item A3) · **Lock:** `StdlibContractTest`
· **Source of truth:** the compiler dispatch tables published by
`StdCatalog` (backed by `StdCatalogTest` + `StdCatalogSignaturesTest`) and
[`stdlib.md`](stdlib.md) (module states and target gaps).

## 1. What is frozen

The 1.0 stdlib contract is the **public Kof surface** of the `kof.*`
namespaces and the rule that every face is either implemented on a target or
refuses with a **named diagnostic** (never a silent fallback — R6):

- **37 namespaces / 332 members** (`StdCatalog.namespaces()` /
  `membersOf`), each locked against the real typer `switch (name)` by
  `StdCatalogTest` (no phantom member, no hidden case literal).
- **324 recorded signatures** (`StdCatalog.signaturesOf`), locked
  behaviorally against the real dispatchers by `StdCatalogSignaturesTest`.
- The **8 members without a recorded signature string** are named honestly
  (`buffer.alloc/peek8/peek32/peek64/poke8/poke32/poke64`, `image.decode`):
  their behavior is locked by the typer tests, and no signature string is
  invented (R6).
- **Frozen canonical digest** (SHA-256 of the canonical dump described in
  §2): `5e36eae24933f0fa574f8df60651772f9997afefe312e859d95910379b19ecbd`

## 2. Canonical dump and verification

`StdlibContractTest` builds the canonical text exactly like this: for each
namespace in ascending lexicographic order emit `[ns]`, then for each member
in declared typer order emit `  member : sig1 | sig2` (or `  member : -` when
no signature is recorded). SHA-256 over the UTF-8 bytes must equal the frozen
digest above; namespace/member/with-signature counts must be 37 / 332 / 324.

Any member addition/removal/rename or signature change changes the digest and
fails the test — the change must update this document, the digest and the
owning module doc in the same commit (maintainer decision required for a
breaking change: frozen semantics, D-*).

## 3. Change rules on the 1.0 line

1. **Additive only** on the 1.0 line: new members/namespaces may be added
   with docs + tests; existing names and arities are not removed or changed
   without a maintainer decision (`DECISIONS.md`), version bump and
   migration note.
2. Every member either runs on the target or reports its named gap code
   (e.g. `MEDIA001`, `WEB002`, `STR003`); silent degradation is a bug.
3. Error contracts follow the owning module doc (`docs/stdlib/*.md`);
   exceptions are Kof `String` values with the module's code prefix.
4. Semantics are locked by the conformance matrix (`ConformanceMatrixTest`)
   and the E2E suites; this document freezes the *surface*.

## 4. Namespace inventory (37 namespaces, 332 members)

| Namespace | Members |
|---|---|
| `Audio` | 1 |
| `Image` | 1 |
| `Mic` | 2 |
| `Video` | 1 |
| `auth` | 9 |
| `buffer` | 7 |
| `cache` | 5 |
| `config` | 8 |
| `crypto` | 13 |
| `db` | 5 |
| `encoding` | 8 |
| `gpu` | 13 |
| `http` | 12 |
| `image` | 1 |
| `json` | 2 |
| `jwt` | 3 |
| `keyExchange` | 4 |
| `keys` | 5 |
| `log` | 4 |
| `math` | 39 |
| `mq` | 7 |
| `net` | 12 |
| `observability` | 15 |
| `orm` | 12 |
| `passwords` | 3 |
| `process` | 3 |
| `random` | 8 |
| `rng` | 5 |
| `secrets` | 8 |
| `security` | 20 |
| `shell` | 5 |
| `ssh` | 3 |
| `strings` | 27 |
| `tetris` | 1 |
| `time` | 28 |
| `uuid` | 3 |
| `validation` | 29 |

Version 1.0.0-RC line. Leave requests and comments on the repository issue
tracker (the public site is a mirror only).
