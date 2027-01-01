[English](specification-status.md) | [Português](specification-status.pt_BR.md)

# Specification Status

**Version:** 1.0.0-RC-2 · **Date:** 06/09/2026 · **Re-synced 17/09/2026** against the applied SG-00x (`docs/bugs-and-gaps/specification-gaps.md`) and the #322/#330 fixes · **Re-synced 01/01/2027 (MISSÃO 1.0 B1)** against the formal conformance gate (`check_conformance_1_0.sh`, 107 locked cases), the frozen stdlib contract (`docs/stdlib/contracts.md`, 36 namespaces / 327 members) and the 1.0.0-RC line (live known-bugs 0).

Classification of each language feature. **Nothing here is "stable" out of
courtesy** — Stable requires frozen semantics (rule 0.2.6-beta) **and** a test
that proves it. Categories: **Stable · Experimental · Implementation-defined ·
Target-specific · Unspecified · Planned**.

---

## 1. Classification by feature

### Syntactic core
| Feature | Status | Test evidence |
|---|---|---|
| Lexer (tokens, literals, comments) | Stable | `Lexer` exercised by the whole suite |
| Recursive descent parser | Stable | `FunctionSyntaxTest`, `Parser` via E2E |
| Optional semicolon | Stable | probes + suite |
| Keywords (list) | Stable | `Lexer.java:13-74` |
| `sealed`/`permits` | **Stable** (contextual modifier before `class`/`record`/`interface`; `D-X5-SURFACE` X5.1, 21/09; exhaustive `switch` SEM080/SEM081) | `SealedTypeE2ETest`, conformance `sealedswitch` |
| `fn`/`fun`/`func` (prefix **and any name position**) | **Stable** (rejected with `PARSE085`, SG-001 resolved 06/09; #330 extended to names) | `FunctionSyntaxTest` (15) |
| Elvis `?:` (`a ?: b`) | **Stable** (D-ELVIS, #1108; precedence 0 right-assoc; left evaluated once) | `ElvisOperatorE2ETest` (10, JVM+JS parity) |

### Type system
| Feature | Status | Test evidence |
|---|---|---|
| 9 primitives | Stable | `Type.java`, suite |
| `string` as reference | Stable | `BuiltinTypes.java:11` |
| Implicit numeric widening | Stable | probes + `emitWideningIfNeeded` |
| Narrowing only via `as` | Stable | probe SEM021 |
| `bool→numeric` (=1/0) | **Implementation-defined** | probe (representation leaked) |
| Nullability `T?` | Stable | `KofPatternMatchingTest`, probes |
| Narrowing `if (x != null)` | Stable | probes |
| Deref `T?` without narrowing | Stable — deref without narrowing → `SEM049` | probe (SG-005) |
| Subtyping by inheritance | Stable — nominal; unrelated class → `SEM021` | probe (SG-009) |
| Generics (erasure) | Stable | `KofMapSetTest`, `PackagesE2ETest` |
| Variance (`out`/`in`, erased) and use-site projection (`List<out T>`/`List<in T>`) | **Stable** (`D-X5-SURFACE` X5.3/X5.4, 21/09) | `TypeVarianceE2ETest`, `UseSiteVarianceE2ETest`, conformance `variance`/`useproj` |
| Type-var bounds | **Planned/absent** | none |
| Ctor type-args inference | **Absent** | none |
| Elem check in `list.add`/`set`/`map.put` | Stable — wrong element type → `SEM056` | probe |
| `==` by type (content/identity) | Stable | probes + `CoreRegressionE2ETest` |
| Constructor overload (arity) | Stable | `SymbolTable.java:47` |
| Method overload (arity/types, same class) | Stable (since 13/09, §131) | `MethodCallTyper` (SG-011) |
| Default parameters | Stable | `lowerFunctionDefaults` |

### Functions and closures
| Feature | Status | Test evidence |
|---|---|---|
| 3 return forms | Stable | `FunctionSyntaxTest` |
| Expression body (`= expr`) | Stable | `FunctionSyntaxTest` |
| `main` (forms) | Stable | probes + `JvmE2ETest` |
| Direct recursion | Stable | probe `fact(5)` |
| TCO | **Absent** (not guaranteed) | none |
| Generic function | Stable | probe `idf<Int>` |
| Lambda (forms) | Stable | `LambdaE2ETest` |
| Snapshot capture | Stable | probe |
| Mutable capture (Box) | Stable | probe `n=2` |
| First-class function types | Stable | `KofHigherOrderTest` |
| Lambda param inference | Stable with **context** (`List` `map`/`filter`/`reduce`); without context → `SEM001` | `LambdaE2ETest`, probe (SG-012) |
| Nested function | Stable (hoisted to `outer__inner`) | `JvmE2ETest.execNestedFunction` (SG-011) |
| Trailing lambda | Stable | `LambdaE2ETest` |

### Classes and data types
| Feature | Status | Test evidence |
|---|---|---|
| Mutable class + constructor | Stable | `ClassFileE2ETest` |
| `class X(...)` = record | Stable | `AGENTS.md`, probes |
| Record (equals/hashCode/toString) | Stable | `KofPatternMatchingTest` |
| Enum (constants only, value=String) | Stable | `KofEnumTest`, `KofEnumSwitchTest` |
| Interface (default methods) | Stable | probe |
| Interface coverage (concrete class must implement) | Stable | `ImplementationChecker.checkInterfaceImplementation` `SEM043` (SG-015); `abstract` may defer, obligation transitive via abstract supers (#322) |
| Inheritance + virtual override | Stable | probes |
| `private`/`protected` at compile-time — **methods + fields**; `final` write | Stable | `SEM046`/`SEM065` (SG-013) |
| `private`/`protected` fields — compile-time (SG-013 resolved) | Stable | `FieldAccessControlTest` (`SEM046`/`SEM065`) |
| `abstract` non-instantiable | Stable | `SEM041` (SG-017) |
| Pattern matching (binding+destructuring) | Stable | `KofPatternMatchingTest` |
| Pattern with guard | **Stable** (guarded switch-expr, #199 fix) | `GuardedPatternSwitchExprE2ETest`; nested patterns remain **Absent** (SG-014) |
| Entity (ORM) | **Experimental** | `KofOrmE2ETest` |
| Nested classes | **Absent** (parse error `SEM042`) | `nestedClassGivesCleanDiagnostic` (SG-016) |
| Operator overload | **Absent** | none |

### Control flow
| Feature | Status | Test evidence |
|---|---|---|
| if/else (stmt + expr) | Stable | suite |
| while/do-while/for/for-in | Stable | suite |
| switch statement (no fallthrough) | Stable | `KofEnumSwitchTest` |
| switch expression (SYN001) | Stable | `KofSwitchExprE2ETest` 23/23 |
| break/continue (no label) | Stable | probes |
| Labeled break | **Absent** | probe (SG-002) |

### Modules and names
| Feature | Status | Test evidence |
|---|---|---|
| package | Stable | `PackagesE2ETest` |
| import (class) | Stable | `PackagesE2ETest` |
| import wildcard (brings decls) | Stable | `CompilerImports` |
| import wildcard (qualifies name) | **Absent** (does not qualify) | `:57` |
| qualifyDeep (type-args) | Stable | `PackagesE2ETest` (bug 32) |
| Ambiguous import (does not guess) | Stable | `CompilerTypes:102` |
| PKG002 (1 main) | Stable | probe |
| JVM interop (Java types) | **Target-specific** | `AndroidInteropE2ETest` |
| C FFI (`extern "<lib>"`) | **Partial** — JVM any scalar signature, free arity, `void`/`String` returns (18/09, `.18`); non-scalar = `FFI001` (**except the JVM 3.8b slice: `record` by value arg/return + scalar `T[]`→`ptr` ✅ 20–21/09**, `FfiStructE2ETest` 10/10, `FfiArrayE2ETest` 5/5); JS host runner = SAME scalar ABI (3.6.F2/F3 ✅ 18/09, `FfiE2ETest` 16/16 JVM↔JS byte-for-byte), non-scalar = `FFI002`, browser = runtime R7; **Native = scalar ABI DIRECT on x86-64/riscv64/aarch64** (#431 slices 1–2 ✅ 20/09, §369: link-by-use + `call sym@PLT`, no `dlopen`; `FfiNativeE2ETest` 16/16 + `FfiNativeCrossE2ETest` 6/6 qemu), non-scalar/missing `library()` = `FFI001` (R6, never silent), and **callbacks/upcalls bind on Native x86-64 + cross riscv64/aarch64** (11/10, M1 unidade-4 — a generated trampoline; `FfiNativeCallbackE2ETest`; a callback whose ABI mentions `String` (ARGUMENT or RETURN) binds on Native x86-64 AND cross riscv64/aarch64 (M1 unidade-4, 11/10: the arg bridges `char*`→`String` via `kof_ffi_from_cstr`; the return hands C the payload `char*` (obj+24) of the String the `invoke` produced)); numeric args are converted to the slot by the ordinary rule (§370/#549 ✅ 20/09, `FfiExternTypeConversionTest` 11/11 JVM/Native/JS-host) | measured 18/09 (`modules.md` §6; fmod/ldexp/strncmp/puts/getenv verbatims in `syntax.md`) (`IMPLEMENTATION-UNIVERSAL-PLATFORM.md`, #431). Re-synced 01/01/2027: by-value structs, callbacks, opaque `Handle` ('H') and copied-out arrays landed across JVM/Native/JS; unsupported shapes refuse FFI001/FFI002 per target (`docs/backend-parity.md` FFI row) |

### Concurrency
| Feature | Status | Test evidence |
|---|---|---|
| spawn (statement) | Stable | `KofConcurrency2Test` |
| spawn (expression → Handle) | Stable | probe |
| await | Stable | `KofAwaitTest` |
| awaitTimeout | Stable | probe |
| Channel | Stable | `KofConcurrency2Test` |
| Memory model | Defined — SC + 6 happens-before rules | `concurrency-memory-model.md` (SG-020) |
| `spawn { lambda }` with handle | **Stable** (bug 29 fixed 06/09; live known-bugs 0 on 01/01/2027) | `SpawnE2ETest`, conformance batch 3 (spawn/await cases) |

### Exceptions
| Feature | Status | Test evidence |
|---|---|---|
| throw String | Stable | `ExceptionsE2ETest` |
| try/catch/finally | Stable | `ExceptionsE2ETest` |
| `throws` clause names type-checked (`SEM045`) | Stable (since 09/09, SG-019) | `throwsUnknownTypeGivesCleanDiagnostic` |
| Per-target representation | **Target-specific** | `ExceptionsE2ETest` |

### Stdlib (`kof.*`)
| Feature | Status | Test evidence |
|---|---|---|
| json | Stable (3 targets) | `JsonCompleteE2ETest` |
| collections (List/Map/Set) | Stable | `KofMapSetTest` |
| string methods | Stable | `StringMethodRegistry` |
| http / web / db / orm / cache / mq / time / scheduler / log / config / security / validation / observability / ui / media / process | **Experimental** | E2E per area |
| `rng` (builtin namespace: `seed`/`int`/`boolean`/`double`/`string`) | **Experimental** — JVM+JS+NATIVE x86_64+ANDROID (ANDROID reuses the JVM runtime, issue #777); cross riscv64/aarch64 gap `RNG001` (honest, R6, X8 slice 3); same seed ⇒ same sequence every backend | `KofRngTest` (12): `deterministicJvm/JsMatchesOracle`, `jvmJsParity`, `reseedRestartsSequence{Jvm,Js}`, `contractJvm/Js`, `jvmNativeParityFullFace`, `nativeMatchesOracle`, `contractNative`, `crossStaysHonestGap`, `androidMatchesOracle` |
| Map/Set with class/record type-arg | **Stable** (record-in-collection by content; §104b closed; live known-bugs 0) | `ConformanceMatrixTest` (`collprint`/`map`/`setdedup`), §104b closure in `known-bugs.md` |

---

## 2. Conformance — what prevents a rigorous definition today

A conformance definition (accept valid, reject invalid, preserve
meaning) is now **mechanically gated** for the 1.0 surface:

- **Formal conformance gate:** `scripts/check_conformance_1_0.sh` (rc=0 on
  01/01/2027) joins the matrix (`docs/bugs-and-gaps/conformance-matrix.md`,
  5 batches, 107 named cases, each locked by `ConformanceMatrixTest`) with
  the residual accounting: every matrix cell names its case, every named
  case is locked by a test, every PARTIAL/UNSUPPORTED cell carries a named
  ref, and the golden suite `tests/run-golden.sh` runs 90 cases × 4 targets.
- **Stdlib surface contract:** `docs/stdlib/contracts.md` freezes the 36
  namespaces / 327 members / 319 recorded signatures with a canonical
  digest locked by `StdlibContractTest`; catalog ↔ typer/dispatcher parity
  is locked by `StdCatalogTest` + `StdCatalogSignaturesTest`.
- **Named residuals only:** every unimplemented face reports a diagnostic
  code or a known-bugs/decision ref (live known-bugs 0 on 01/01/2027); no
  silent fallback.

What remains intellectually open (honest limits, not defects):

1. **Extractive grammar:** the grammar here is extracted from the parser,
   not a normative formal grammar that decides membership a priori.
2. **Implementation-defined rules** that leak into observable behavior
   (`bool→int`=1/0, non-immutable `val`, evaluation order of `x++` in an
   expression, slot layout).
3. **Target-specific runtime characteristics** not formalized (JS
   short-circuit, exception representation, GC, extreme FP, Map order) are
   documented per target (see `docs/backend-parity.md`), not derived from
   the reference.
4. Any remaining *Unspecified* semantic question needs a maintainer
   decision (frozen semantics); none is left listed in this reference after
   the SG-013 (fields) closure.

---

## 3. Count summary

- **Stable**: core (syntax, primitive types, widening, basic nullability,
  generics erasure, `==`, functions, closures, classes/records/enums/interfaces,
  `sealed` + exhaustive `switch`, `out`/`in` variance + use-site projection,
  elvis `?:`, guarded patterns, `private`/`protected` compile-time checks on
  methods and fields, control flow, packages/imports, basic concurrency,
  exceptions, json, collections); the stdlib public surface is frozen by
  `docs/stdlib/contracts.md` (36 namespaces / 327 members).
- **Experimental**: domain stdlib semantics beyond the frozen surface
  contract (http/web/db/orm/ui/media/…; per-target gaps in
  `docs/backend-parity.md`).
- **Implementation-defined**: `bool→numeric`, `val`, frame layout,
  spawn mechanism.
- **Target-specific**: GC, extreme FP, exception (representation), JS
  short-circuit, interop (JVM only), Map order.
- **Unspecified**: none listed after the SG-013 (fields) closure; new
  semantic questions require a maintainer decision (frozen semantics).
- **Planned/Absent**: type-var bounds, operator overloading, nested
  patterns, labeled break, `~`, ternary, range, macros, traits, type alias,
  nested classes.
