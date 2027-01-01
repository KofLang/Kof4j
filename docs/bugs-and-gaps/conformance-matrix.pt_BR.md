[English](conformance-matrix.md) | [Português](conformance-matrix.pt_BR.md)

# Conformance Matrix — Feature × Target (Phase 9, platform plan)

> **Created:** 07/09/2026 · **Owner:** KOFSCRIPT lane (fixes-for-kofagent)
> **Plan:** Phase 9 (ex-PLATFORM-PLAN; decision recorded in `docs/development/DECISIONS.md` §D-PLATFORM) ·
> **Roadmap-audit:** line 12 "Conformance Suite — NOT STARTED (BackendParityTest is a proxy)" + P4 queue.
>
> **Rule:** each cell is locked by a test in `ConformanceMatrixTest`
> (kof-compiler/src/test). **DONE** = the 4 targets agree with the expected
> output. **PARTIAL** = divergence with a bug recorded in
> `docs/bugs-and-gaps/known-bugs.md` (ref in the cell). **UNSUPPORTED** = honest
> gap (R6: diagnostic, never a silent stub).
>
> Targets: **JVM** (compiled bytecode), **Native** (x86_64 ELF; riscv64/
> aarch64 via qemu = follow-up), **Script** (IR interpreter — the direct
> execution target), **KofJS** (GraalJS). Deterministic cases only:
> (a) language without side effects; (b) concurrency with order guaranteed
> by `await`/FIFO (batch 3). What has NON-guaranteed order (fire-and-forget
> without `await`) and what depends on real time (sleep/interval) stay in
> `KofConcurrency2Test`/`KofTimeE2ETest`/`KofMqE2ETest` with loose
> assertions — they do not enter the matrix.

## Matrix (batch 1 — core language)

| Feature | Expected output | JVM | Native | Script | KofJS | Case (ConformanceMatrixTest) |
|---|---|---|---|---|---|---|
| int arithmetic + overflow | `-2147483648` / `-1` / `1` | DONE | DONE | DONE | DONE | `arith` |
| long div/mod | `3333333333` / `4` | DONE | DONE | DONE | DONE | `longdiv` |
| numeric conversion in primitive `n.toInt()/toLong()/toDouble()/toFloat()` (§89, decision 3a) | `true` / `3` / `-2` / `5` / `2.5` | DONE | DONE (out-of-range residual §181 ✅ 13/09) | DONE | DONE (out-of-range residual §181 ✅ 13/09) | `numconv` |
| `Double %` (mod of variables; + NaN/±Inf) | `1.5` / `1.0` / `0.5` / `-1.5` / `NaN` | DONE | DONE (bug 146 ✅ 12/09 `718ae5cf` — `NativeX86Arith` emits the real fmod) | DONE | DONE (§264 16/09 — era parcial: JS `String(1.0)`=`1`; agora `kofNumFmt` formata o contrato JDK) | `doublemod` |
| cast `d as Int` / `L as Int` / `66 as Char` | `9` / `70000` / `B` | DONE | DONE | DONE | DONE | `cast` |
| float println | `0.3333333333333333` / `5.0` / `3.5` | DONE | DONE (bug 44 ✅ 10/09 x86) | DONE | DONE (§264 16/09 — era parcial: JS `String(5.0)`=`5`; agora `kofNumFmt` contrato JDK) | `floatprint` |
| double println shortest-repr + scientific | `0.30000000000000004` / `1.0E7` / `1.0E-5` / `33.333333333333336` / `0.33333334` / `1.0E20` / `NaN` / `0.001` / `1.0E-4` / `3.4028235E38` / `-0.0` | DONE | DONE (bug §180 ✅ 14/09 x86_64 — `kof_dtoa` loop `%.*e`+`strtod` p/ o shortest round-trip + reformat Java; Float mantém a forma própria; **FLT001 FECHADO no riscv/aarch 15/09** — o mesmo `kof_dtoa` portado como fatia `RtB45` consome libc `snprintf`/`strtod` pelo link dinâmico sob demanda, `NativeRiscvDtoaTest` oracle nos 2 arches) | DONE | DONE (§264 16/09 — era parcial: `Number.toString` nao emite `.0`/cientifica no limiar JDK; `kofNumFmt` implementa o contrato) | `doubleprint` |
| infinity/NaN println+String.valueOf | `Infinity` / `-Infinity` / `NaN` | DONE | DONE (bug 44 residual ✅ 11/09 x86) | DONE | DONE (§264 16/09 — era parcial: `5` vs `5.0`) | `infinityprint` |
| String.equals(non-String) → false | `true` / `false` / `false` / `false` | DONE | DONE (bug 100 ✅ 11/09 x86 — was SIGSEGV/empty) | DONE | DONE (fold `false`) | `equalsfold` |
| indexOf/lastIndexOf/startsWith `from` | `-1` / `3` / `-1` / `2` / `true` / `false` | DONE | DONE (bug 102 ✅ 11/09 x86 — was ignored) | DONE | DONE (native) | `searchfrom` |
| record in collection (contains/set/map/toString by content) | `true` / `true` / `7` / `[Point[x=1, y=2]]` | DONE | DONE (§104b-i FIXED 11/09; §104b-ii CLOSED 24/09 — record-in-collection by CONTENT on the 3 natives; `ConformanceMatrixTest#objmethods` asserts all 4) | DONE (bug 104a ✅ 11/09 — KofObj without override → identity) | DONE (bug 104c ✅ 11/09 — `kofValEq` content for record via synthetic `.equals`; Map/Set/List lookup by content) | `objmethods` |
| `println(collection)` container format | `[1, 2]` / `[a, b]` / `[1.5, 2.25]` / `{k=1}` / `[1]` / `[Point[..], Point[..]]` / `[[1], [2]]` | DONE | DONE (**bug 107 FIXED 12/09** scalars + **record/nested x86 FIXED 19/09** + **§104b-ii CLOSED 24/09**; `kof_{list,set,map}_to_string` on the 3 natives, JVM golden byte-identical; FP-collection on cross WORKS (tags 4/5, FLT001 closed 15/09). Cross riscv64/aarch64 record-in-list still `?` (§107, own cross suites); `ConformanceMatrixTest#collprint` asserts all 4) | DONE | DONE (bug 107-JS ✅ 11/09 — `kofFormat` mirrors ArrayList/HashMap/HashSet.toString) | `collprint` |
| `println(array primitivo)` formato de container (§388-B, voto 21/09) | `[65, 66]` / `[[65, 66]]` / `[]` / `[x]` — mesma gramática §107, oracle `ArrayList.toString`; passar `List` numa bytes-face é `SEM099` (§388-A) | DONE (antes era identidade `[I@…` até 20/09) | DONE (mesmo helper, via reflexão no KofRuntime) | DONE (antes `String()` sem colchetes; `kofFormat` reroteado pelo tipo estático) | DONE x86 medido 21/09 (`kof_array_to_string`); goldens riscv64/aarch64 no mesmo commit, medidos por CI/qemu (antes: só o elem[0] saía como char) | `arrayprint` |
| non-record class: `equals`/`==` by identity | `false` / `true` / `false` / `true` | DONE | DONE (bug 104b-i ✅ 11/09 — was LINK_FAIL: inherited `Object.equals` without symbol; identity synthesis) | DONE | DONE (native JS) | `classequals` |
| `map.get` with primitive value (unbox guard) | `true`/`true`/`8`/`9000000001`/`true`/`a`/`null` | DONE (bug 109 ✅ 11/09 — was JVM CRASH: `Boolean.intValue()Z` → `NoSuchMethodError`; `unboxMethodName` only handled ClassType; §104b-ii JVM 11/09: char stored `Integer` but unbox called nonexistent `charValue()/()C` — unbox now consistent with the box. D-NULL-INTENT #278 18/09: the last cell (Bool? of an absent key) now prints `null`, superseding §125 opt. A) | DONE (D-NULL-INTENT #278 phase 2 LANDED 23/09 — last cell real `null`; §284-map × #259/N2 FIXED 30/09: the Bool/Double/Float Map-value slot was stored RAW while the tag-7 descriptor read it as a boxed MAGIC pointer → SIGSEGV rc=139 (`println(mapOf("t",true).get("t"))`); the writer now boxes the whole family (`mapBoxablePrim`), 4/4) | DONE (bug 104b-ii ✅ 11/09 — was SIGSEGV/`a`: `println(char-in-collection)`; `ExpressionPrintLowerer` mapped char→Int only for raw CHAR, never `Nullable(CHAR)`; cast `as Char` pinned `Unknown` in `mapOf` — SemExpressionTyper now mirrors the ExpressionTyper repair. D-NULL-INTENT #278: last cell now `null`) | DONE (`d*2`→predicate `d>1.0` to avoid colliding with floatprint §44; D-NULL-INTENT #278: last cell now `null` — `kofBoolValueOf` null-safe) | `mapgetprim` |
| signed zero (`-0.0` literal/negated/folded) | `0.0` / `-0.0` / `-0.0` / `-0.0` / `-0.0` / `true` | DONE (bug 110 ✅ 11/09 — was `0.0`: `emitLoadDouble/Float` collapsed -0.0 into `DCONST_0` via IEEE `value == 0.0`) | DONE (raw bits guard always present) | DONE | DONE (§264 16/09 — era parcial: doc §44, JS `String(-0.0)` = `0` without `.0`) | `negzero` |
| `split` removes trailing-empties (Java, not JS) + `substring(0,0)` | `1` / `0` / `2` / `1` / `3` / `0` / `llo` / `0` | DONE (Java oracle) | DONE (bug 111 ✅ 11/09 x86 — was `2`/`3`/`3`; trim in `.Lkof_split_done`; substring sentinel 0→-1) | DONE | DONE (bug 111 ✅ 11/09 — was trailing-preserve JS; helper `kofSplit`) | `strsplit` |
| `put`/`remove` return prev (null-safe for primitive) + `set.add` | `false/true/3/true/false/1/2/2/null/0` | DONE (bug 112 ✅ 11/09 — was **VerifyError** in put and **NPE** in remove-miss; `emitPrevValueUnbox` guard. D-NULL-INTENT #278 18/09: `emitPrevValueUnbox` removed — `remove` of an absent key now returns real `null` instead of the primitive default, superseding §112/§125 opt. A) | DONE (bug 112 ✅ 11/09; D-NULL-INTENT #278 phase 2 LANDED 23/09 — `remove`-miss returns real `null`; `ConformanceMatrixTest#mapmutret` asserts all 4) | DONE (bug 112 ✅ 11/09 — `s.add` already-present returned **true** (add+contains) and NPE on remove-miss; `prevOrDefault` + real `HashSet.add`. D-NULL-INTENT #278: `prevOrDefault` removed — `remove`-miss now real `null`) | DONE (bug 112-JS ✅ 11/09 — was `null`: absent prev wrapped in `?? default` in the map handler + `KofPop` extended to preserve the wrapped side-effect. D-NULL-INTENT #278: the `?? default` coalesce now only fires for bare (non-Nullable) primitives — `remove`-miss goes back to real `null`, on purpose) | `mapmutret` |
| string unicode length/charAt | `4` / `é` / `café!` | DONE | DONE (bug 43 ✅ 10/09 x86) | DONE | DONE | `unicode` |
| string unicode astral (surrogate pair) | `4` / `55357` / `56832` / `98` | DONE | DONE (bug 43 ✅ 10/09 x86) | DONE | DONE | `unicode-astral` |
| string unicode substring (code units, well-formed boundaries) | `afé` / `é` / `😀` / `3` / `b` | DONE | DONE (bug 43 ✅ 10/09 x86) | DONE | DONE | `unicode-substring` |
| string unicode indexOf/lastIndexOf (code units) | `6` / `-1` / `4` / `3` | DONE | DONE (bug 43 ✅ 10/09 x86) | DONE | DONE | `unicode-indexof` |
| string ops split/toLowerCase/trim | `4` / `hello world` / `x\|` | DONE | DONE | DONE | DONE | `strops` |
| `String.isEmpty()` (+ compound-trim, `!isEmpty` in if) | `false` / `false` / `true` / `ok` | DONE (bug 145 ✅ 12/09 `718ae5cf` — `isEmpty` in the String registry) | DONE | DONE | DONE | `strisempty` |
| map put/get/size | `1` / `2` | DONE | DONE | DONE | DONE | `map` |
| `Set.remove` by value (String at index 0 + Int) | correct dedup + `true`/`false`/size | DONE | DONE (bug 129 ✅ 11/09 — was silent-corruption: `kof_set_remove` passed the TAG (r13) as index to `kof_list_remove`, erasing the neighbor) | DONE | DONE | `setdedup` |
| `Map<Int,V>` put/get/remove + get-miss `null` | `um`/`dois`/`2`/`um`/`null` | DONE | DONE (bug 123 ✅ 11/09 — was **SIGSEGV**: `kof_map_find` with `kof_string_equals` on an Int key → pointer; key tag in header off 40, mirroring the Set) | DONE (bug 124 ✅ 11/09 — was NPE "value is null": `println` of the miss lowered `valueOf(Unknown)`, the `invokeExternal` scorer tied `valueOf(char[])`/`valueOf(Object)` and picked the array) | DONE | `mapint` |
| wrong key as query ARG (Map/Set/List) | `null`/`false`/`false`/`null` | DONE (D-NULL-INTENT #278 18/09: the last cell — wrong-type key miss on `Map<String,Int>` — now real `null`, superseding bug 127/§125 opt. A) | DONE (bug 126 ✅ 11/09 SIGSEGV fixed; D-NULL-INTENT #278 phase 2 LANDED 23/09 — last cell real `null`; `ConformanceMatrixTest#wrongkey` asserts all 4) | DONE (D-NULL-INTENT #278: last cell now real `null`) | DONE (bug 127 ✅ 12/09 — get-miss of a primitive value wraps `?? default` in lowering; Bool-miss now `false`, not `0`. D-NULL-INTENT #278 18/09: the `?? default` coalesce now only fires for bare primitives — last cell back to real `null`, on purpose) | `wrongkey` |
| `println(f())` w/ `T? f()` null + `f()==null` direct (primitive) + null branch if/switch (`Int? f() = if(c) x else null`) + nullable `"a" + f()` | `null` / `null` / `null` / `6` / `true` ×5 + `7/null/null/null` + `anull/nullb` | DONE (D-NULL-INTENT #278 18/09 — SUPERSEDES bug 125/§125 opt. A below: `return null`/if-switch-null-branch/String-concat of `Nullable(primitive)` now carry a real boxed `null` (`ARETURN`/`ASTORE` of `Integer`/`Boolean`/etc., never the primitive default) — `foldNullablePrimBranches` only fires on Native now (phase 2); `emitWideningIfNeeded`'s Object→primitive erasure-unbox shortcut is skipped for a `Nullable(primitive)` destination (was `NoSuchMethodError Object.intValue()Integer;` on the switch-null-branch case, found by the full-suite diff). HISTORY (bug 125 ✅ 12/09, decision A, now superseded) — was VerifyError: `Int? f(){...}` emitted descriptor `I` + `ARETURN` + `aconst_null.intValue`; the return of `Nullable(primitive)` used to erase to the primitive default, same precedent as map-miss SG-008; isDoubleWidth unwraps Nullable for correct POP2 on `Long?`/`Double?`) | DONE (D-NULL-INTENT #278 phase 2 LANDED 23/09 — Native migrated to the boxed `Absent/Present(T)`; `ConformanceMatrixTest#nullableprint` asserts all 4) | DONE (D-NULL-INTENT #278 18/09 — same supersede as JVM; HISTORY: bug 125 ✅ 12/09 — was NoSuchMethodError `Integer.valueOf/1` in the null boxing) | DONE (D-NULL-INTENT #278 18/09 — same supersede; `Boolean.valueOf(Z)` in `JsCallEmitter` now dispatches through the null-safe `kofBoolValueOf` helper instead of the raw `x ? true : false` ternary, which collapsed `null` to `false`. HISTORY: bug 125 ✅ 12/09 — printed `null`, now `0` at the time; the PRINT of `Double?` stays out of the cell = floatprint §44, correct value. bug 139 ✅ 12/09 — was COMP002 "stack underflow" in the DIRECT form `f() == null`: the `call;POP;false` fold had no counterpart in the JS parser; mid-expression discard now consumes the top and preserves the side-effect in the preamble) | `nullableprint` |
| list empty/isEmpty/contains | `true` / `0` / `false` | DONE | DONE | DONE | DONE | `emptylist` |
| blessed widening §126 on pinned List write (`listOf(1L).add(3)` / `.set`) | `3` / `4` / `3` | DONE (bug 143 ✅ 12/09 — was VerifyError: the store box used the PINNED type over a raw width-1 arg; `coerceStoreWiden` applies the §121/array-store to collection) | DONE (bug 143 ✅ 12/09 — native heap already 8-byte, I2L is a semantic no-op; printed correctly) | DONE (bug 143 ✅ 12/09 — already gave `[1,2,3]`; now 4/4 identical) | DONE (bug 143 ✅ 12/09) | `collwiden` |
| widening in the VALUE of a pinned `Map.put` (`mapOf(_,Long).put(_,Int)`) | `2` / `1` | DONE (bug 143 ✅ 12/09 — was VerifyError/CCE on get; coercion + paramTypes adjusted to the pinned type) | DONE (bug 143 ✅ 12/09 + bug 142 ✅ 12/09 — native widening was already a no-op, but `put` as a statement discarded the prev `Long` with a 16-byte POP2 over 1 pushed qword → stomped local `m` = SIGSEGV; native POP2 now discards 1 qword) | DONE (bug 143 ✅ 12/09) | DONE (bug 143 ✅ 12/09) | `mapwiden` |
| empty `mapOf()` + 1st `put` of `Long` value (pin-aligns, §157) | `9000000001` / `1` | DONE | DONE | DONE | DONE | `mapputlong` |
| `Long`/`Double` expression discard (native POP2) | `2` / `false` / `false` | DONE | DONE (bug 142 ✅ 12/09 — was SIGSEGV: `m.put(_,2L)` statement and `d==null`/`x==null`; POP2 inherited from the JVM discarded 2 qwords on a stack where every value is 1 qword) | DONE | DONE | `longdiscard` |
| `null == null` / `!=` | `true` / `false` | DONE | DONE | DONE | DONE | `nulleq` |
| if-expr null short-circuit | `iguais` / `nao-ne` | DONE | DONE | DONE | DONE | `nulleqshortcut` |
| set dedup/contains | `3` / `true` / `false` | DONE | DONE | DONE | DONE | `setdedup` |
| nested if-expression | `small` | DONE | DONE | DONE | DONE | `nestedif` |
| switch-expression `case ->` | `three` | DONE | DONE | DONE | DONE | `switchexpr` |
| heterogeneous if-expr Int/String (issue #57) | `1` | DONE | DONE | DONE | DONE (bug 69 fixed) | `ifexpr-heterogeneous-direct` |
| heterogeneous if-expr Int/String, false branch (§205) | `s` | DONE | DONE | DONE | DONE | `ifexpr-heterogeneous-direct-else` |
| heterogeneous switch-expr Int/String (issue #57) | `1` | DONE | DONE | DONE | DONE (bug 69 fixed) | `switchexpr-heterogeneous-direct` |
| heterogeneous switch-expr Int/String, false branch (§205) | `s` | DONE | DONE | DONE | DONE | `switchexpr-heterogeneous-direct-else` |
| heterogeneous switch-expr multi-arms (§205) | `2` | DONE | DONE | DONE | DONE | `switchexpr-heterogeneous-multi` |
| heterogeneous switch-expr multi-arms, default (§205) | `d` | DONE | DONE | DONE | DONE | `switchexpr-heterogeneous-multi-default` |
| heterogeneous if-expr Int/Long (§70, join crash) | `1` | DONE | DONE | DONE | DONE (bug 69 fixed) | `ifexpr-intlong-direct` |
| heterogeneous if-expr Long/Double (§70) | `2` | DONE | DONE | DONE | DONE (bug 69 fixed) | `ifexpr-longdouble-direct` |
| `if` with `throw` branch + `else` (method epilogue after the if) | `else` / `after` | DONE | DONE | DONE | DONE (bug 147 ✅ 12/09 `718ae5cf` — `JsIfThrowElse` isolates the epilogue) | `ifthrowelse` |
| heterogeneous if-expr Int/null (§70) | `1` | DONE | DONE | DONE | DONE (bug 69 fixed) | `ifexpr-intnull-direct` |
| for-in + break/continue | `4` | DONE | DONE | DONE | DONE | `breakcont` |
| record `==` content + toString + accessor | `true` / `P[x=1, y=2]` / `1` | DONE | DONE | DONE | DONE | `record` |
| record `hashCode()` equal | `true` | DONE | DONE (bug 42 Native fixed) | DONE | DONE (bug 42 JS fixed `1ecfb3d`) | `recordhash` |
| record with String field `==` by content (null-safe) | `true` / `false` / `true` / `false` | DONE | DONE (bug 114 ✅ 11/09 Native — was **pointer** (`S("ab")==S("ab")` false); String field now via `kof_string_equals`; nested record field/hash-ref/collection remain §104b-ii) | DONE | DONE | `recordstrfield` |
| lambda filter/map/reduce | `90` | DONE | DONE | DONE | DONE | `lambdachain` |
| function type as generic argument `List<(Int) -> Int>` (§155) | `6` | DONE | DONE | DONE | DONE | `fntypegeneric` |
| heterogeneous list of lambdas (same signature, §156) | `10` / `6` | DONE | DONE | DONE | DONE | `lambdalisthet` |
| cast to function type `x as () -> Int` (§127-JVM) | `true` | DONE | DONE | DONE | DONE | `castfn` |
| class method overload by signature (§131, decision 10a) | `42` / `7` | DONE | DONE | DONE | DONE | `methodoverload` (somente instância; face overload ESTÁTICO NÃO coberta — chamada omitida do IR, `§227`/issue #235 em aberto) |
| method overload with SAME arity and different types (§131-residual) | `42` / `abab` | DONE | DONE | DONE | DONE | `methodoverloadtype` |
| wide parameter (`Long`) not first in the interpreter (§163) | `10000000002` / `10000000007` / `10000000000` / `10000000005` | DONE | DONE | DONE | DONE | `wideparams` |
| mutable capture lambda | `3` | DONE | DONE | DONE | DONE | `lambdacapture` |
| 2D/3D array: alloc + length + store/load + zero-fill | `60`/`3`/`2`/`3`/`0`/`7`/`2`/`2`/`9`/`0` | DONE | DONE (bug 113 ✅ 11/09 x86 — `new Int[a][b]` allocated NOTHING: `KofNewMultiArray` fell into `default->{}` → SIGSEGV; now recursive `kof_multi_alloc`; riscv/aarch faces ✅ 11/09 — slice B37 + cross routing, JVM golden under qemu) | DONE (B37, port 0.3.0→0.4.0 ✅) | DONE (translator, ✅) | `array2d` |
| store `Int` in `Long[]` slot (widening, 1-D and 2-D) | `9` / `3` / `0` | DONE (bug 121 ✅ 11/09 — was **frame crash** in `COMPUTE_FRAMES`: the conversion block of `ExpressionAssignmentLowerer` was an `if {}` that only commented the promise, never emitted `I2L`) | DONE | DONE | DONE | `arrlongstore` |
| store in `Byte[]`/`Short[]` OUT of range (signed 8/16-bit narrowing) — §184 | `-126` / `4464` | DONE | DONE | DONE | DONE (bug §184 ✅ 15/09 — `kofArraySet` now narrows: kind byte→i2b, short→i2s; `b[0]=130`→`-126`) | `narrowarr` |
| store into `Char[]`/`Bool[]` element — §185 | `A` / `B` / `true` / `false` | DONE (D-PRINT 15/09: char prints the character) | DONE | DONE (§185 FIXED 15/09 — `KofInterpreterValues.coerceFor` produces the slot's REAL type `Character`/`Boolean`; `KofInterpreterParityTest#charBoolArrayStore`) | DONE | `chararr` |
| `Char[]` out of range (`c[0]=70000`, `c[1]=-1`) in 1-D and 2-D + control `Short[] -1` — §187 | `4464` / `65535` / `4464` / `65535` / `-1` | DONE | DONE | DONE (§185 FIXED 15/09 — the interpreter store no longer crashes; the `Char[]` case now matches the other three targets) | DONE (bug §187 ✅ 15/09 JS face — `kofArraySet` kind char→`& 0xFFFF`; `c[0]=70000`→`4464`, `c[1]=-1`→`65535`) | `charnarrow` |
| `static` initializer of CONSTANT expression (`-1`, `2+3`, `-7L`, `-1.5`, `"a"+"b"`, `!false`) — §186 ✅ 13/09 | `-1` / `5` / `-7` / `-1.5` / `ab` / `true` / `7` | DONE | DONE | DONE | DONE | `staticinit` |
| static field + bump | `1` / `2` / `2` | DONE | DONE (bug 41 fixed 07/09) | DONE | DONE | `staticfield` |
| escrita de campo nullable-primitivo + leitura (`b.n = 42`) — §361 FECHADO | `42` | CONCLUIDO (`e293c4a5`) | CONCLUIDO | CONCLUIDO | CONCLUIDO | `NullablePrimitiveFieldWriterE2ETest` 9/9; face char resolvida pelo gate §368 (SEM012 em store invalido; idiom `y.c = 'x'` verde nos 4 alvos, re-verificacao 20/09 jar limpo) |
| gate de atributibilidade no store de campo — §368 | SEM012 no call-site | CONCLUIDO (`5cd078c1`) | CONCLUIDO | CONCLUIDO | CONCLUIDO | `FieldAssignabilityPhantomE2ETest` 8/8; medido 20/09: `x.n = "s"`(Int) e `y.c = "x"`(Char?) -> SEM012 em check+build; `y.c = 'x'` imprime `x` nos 4 alvos |
| aridade/tipo de construtor no call-site (`Class(args)` sem `new`) — §362 | `SEM023 no call-site` | CONCLUIDO (`57a0d5f0`) | CONCLUIDO | N/D (frontend compartilhado) | CONCLUIDO | `ConstructorPhantomE2ETest` 7/7 |
| `List` bare em campo declarado (`List items = listOf(1,2)`; `b.items.size`) — §373 FECHADO | `2` | CONCLUIDO (`d969bc3a`) | CONCLUIDO | CONCLUIDO | CONCLUIDO | `BareCollectionFieldE2ETest` 8/8 (RED 6/8 pre-fix); controles gemeos: colecao tipada + classe homonima do usuario intactos; caca Q4 abriu §374/#553 |
| argumento primitivo em `add`/`set` de colecao builtin BARE (`List xs = listOf(1)` + `xs.add(2)`; `println(xs.size)`+`println(xs.get(1))`) — §374 FECHADO | `2` / `2` | CONCLUIDO (`238d1a35`) | CONCLUIDO | CONCLUIDO | CONCLUIDO | `BareCollectionPrimitiveArgE2ETest` 13/13 (RED 4/4 pre-fix); espelha bug-35/#382 box-por-ARG; caminhos tipados/Set/Map byte-identicos |
| static field `+=` | `2` / `4` / `4` | DONE | DONE (bug 41) | DONE | DONE | `staticpluseq` |
| concat string+num (order) | `n=42` / `3x` / `x12` | DONE | DONE | DONE | DONE | `concat` |
| boolean logic + comparison | `false` / `true` / `false` / `true` | DONE | DONE | DONE | DONE | `boollogic` |
| bitwise & \|\| ^ << >> | `2` / `7` / `5` / `16` / `64` | DONE | DONE | DONE | DONE | `bitwise` |
| bitwise/shift with mixed `Long` + 64-bit overflow (§167 ✅ 13/09) | `1` / `7` / `6` / `5` / `4294967295` / `320` / `2` / `-9223372036854775808` / `705032704` … | DONE | DONE | DONE | DONE | `bitwise` (extended) |
| increment `++`/`--`/compound in `Long`/`Double`/`Float` + array element (§173 ✅ 13/09) | `2` / `3` / `2` / `2.5` / `3.5` / `2.5` / `2.5` / `6` / `33` / `35` / `1.25` / `-9223372036854775808` / `8` / `9` / `39` / `8` / `8` / `7` | DONE | DONE | DONE | DONE | `increment` |
| compound shift `<<=`/`>>=`/`>>>=` with wide RHS (§172 ✅ 13/09) | `24` / `6` / `2147483644` / … / `1099511627776` | DONE | DONE | DONE | DONE | `compound-shift` |
| **`value record`** (TIER 2.7: `value record Vec2(Int x, Int y)` — campos, `==` estrutural, toString, boxado em `List`; 2.7.1 keyword de front-end + 2.7.2 ABI JVM (classe record comum, `ClassSymbol.isValueRecord`) + 2.7.3 Native (heap atual, pass-by-value adiado) + 2.7.4 JS (Object.freeze)) | `1` / `2` / `true` / `false` / `Vec2[x=1, y=2]` / `2` / `3` | DONE | DONE | DONE | DONE | `valuerecord` |
| stdlib kof.math (S1: clamp/abs/sign/min/max/isEven/isOdd/isZero + `==true`/`==false` §93) | `10` / `0` / `7` / `-1` / `3` / `8` / `true` / `false` / `true` / `true` / `false` | DONE | DONE | DONE | DONE | `stdmath` |
| stdlib kof.math (S1b: sqrt — first Double; Bool comparisons, NaN in <0 = IEEE; riscv/aarch = B32 `fsqrt.d`, MATH001 closed 11/09; §94 closed 13/09 — interp now IEEE) | `true` / `true` / `true` / `true` / `false` / `true` | DONE | DONE | DONE | DONE | `stdsqrt` |
| stdlib kof.math (S1b.1: lerp/percentage/isInteger/isDecimal — pure Double, SSE2; deterministic subset, NaN only in the compiled ones via KofMathTest; riscv/aarch = B32, MATH001 closed 11/09) | `true` ×15 | DONE | DONE | DONE | DONE | `stdmathdouble` |
| stdlib kof.math (S1b.2: `pow` — libm no native `pow@PLT` + `-lm` **por uso**; JVM/JS `Math.pow`; riscv/aarch agora também no cross — **row 10 fechada 27/09** (`e69ea2bc6`): `-lm` só quando o texto PODADO ainda chama `pow`, então um programa sem `pow` fica libm-free) | `true` ×10 | DONE | DONE | DONE | DONE | `stdmathpow` |
| stdlib kof.math (MATH-D: arredondamento `floor`/`ceil` + escalares double `dabs`/`dmin`/`dmax`/`dclamp`/`dsign` — JVM/JS/Script exatos (Math.floor/ceil, SSE2); **NATIVE POUSADO 16/11 (#1169): x86-64 SSE/SSE4.1** (`RuntimeMathD`: roundsd $9/$10, btrq abs, as cadeias branchy exatas do JDK em min/max/clamp/sign) **+ o cross riscv64/aarch64 via o asm B32 riscv + o tradutor** (as cadeias exatas do JDK, feq/fle/fgt + os testes de bits; o trunc fcvt rtz + o dispatch de exp para floor/ceil — o -0.0 do ceil(-|v|<1) incluso); WASM tem as IEEE 0x9c/0x9b; trig (`sin`/`cos`/…) recusada MATH001 em TODOS os nativos por §621) | `2.0`/`3.0`/`-3.0`/`-2.0`/`-1.0`/`-0.0`/`3.5`… byte-idêntico nos CINCO alvos (o probe: MathDNativeE2ETest + MathDParityE2ETest 4/4, as arestas ±0/NaN/subnormal dentro) | DONE | DONE | DONE | DONE | pousado docs/lab 16/11 (o golden existe) |
| stdlib kof.math (S1b.3: `roundTo(value, decimals)` — half-away-from-zero by deterministic decimal scaling, no libm (`p=10^\|d\|` by repeated multiply → byte-identical 5 targets); decimals may be negative (rounds to tens/hundreds); Bool via == bug 44; cross-arch = B32 under qemu in KofMathTest.roundToCrossArch; **arithmetic contract**: `2.675` → `2.68`) | `true` ×10 | DONE | DONE | DONE | DONE | `stdmathround` |
| stdlib kof.math (S13a: `parseInt`/`parseLong`/`parseDouble` — namespace facade over the EXISTING runtime fns `kof_string_to_*` in the 4 backends (rule 2, zero new runtime); JDK contract with trim, invalid/overflow throws; Long > 2^53 proves real Long after §81 BigInt; Double via == Bool bug 44; cross-arch = B30/B31, byte-identical golden under qemu in KofMathTest.parseCrossArch) | `42` / `-7` / `13` / `0` / `-2147483648` / `9007199254740993` / `-9223372036854775807` / `true` ×3 / `T1`–`T5` | DONE | DONE (narrow coverage — hex-float/`d`-suffix rejected, bug 82 boundary) | DONE | DONE (narrow coverage — hex-float/`d`-suffix rejected) | `stdmathparse` |
| stdlib kof.math (S13b: `parse*OrDefault` — briefing §43: parse failure RETURNS the default, never throws; backends = JVM try/catch, JS wrapper, x86 wrapper w/ handler in exc_chain, riscv B41 + aarch translator; Int literal in Long param proves I2L widening of KofStd; `""` line of Double outside the golden = §169; **cross riscv/aarch HANGS on the 1st `parseDoubleOrDefault` after a throwing OrDefault = §192 (2-line repro + loop PC in known-bugs; DONE below = JVM/x86/JS/Script)**) | `42` / `-1` / `7` / `15` / `3` / `9007199254740993` / `-5` / `8` / `true` ×3 | DONE | DONE | DONE | DONE | `stdmathparseord` |
| stdlib kof.strings (S2a: isAlpha/isNumeric/isAlphaNumeric/isAscii/isUpper/isLower/count + `==true` §93) | `true` / `false` / `false` / `true` / `false` / `false` / `true` / `false` / `true` / `true` / `true` / `false` / `true` / `false` / `2` / `1` / `true` | DONE | DONE | DONE | DONE | `stdstrings` |
| stdlib kof.strings (S2b: capitalize/reverse/repeat/truncate/pad — ASCII) | `Hello world` / `1abc` / `321cba` / `kayak` / `ababab` / `hello` / `abc` / `007` / `ab---` | DONE | DONE | DONE | DONE | `stdstrings2b` |
| stdlib kof.strings reverse não-ASCII (S2b: inversão por code point — `café` 2-byte, par surrogate astral, `€` 3-byte; D-FULL-PARITY-050 linha 11) | `233/102/97/99` / `98/55357/56832/97` / vazio 0 | DONE | DONE | DONE | DONE | `stdstrings2b2` |
| stdlib kof.validation (S12/S12b: formatCpf/formatCep/formatCnpj — BR punctuation, lenient face; formatPis does NOT enter — ambiguous mask = decision) | `529.982.247-25` / `123` (no-op) / `01310-100` / `34.546.401/0001-63` | DONE | DONE | DONE | DONE | `formatBr*`/`formatCnpj*` (KofValidationTest; riscv/aarch under qemu, assert) |
| stdlib kof.strings (S11: uncapitalize — mirror of capitalize, ASCII) | `hello World` / `hELLO` / `1abc` / `hello` | DONE | DONE | DONE | DONE | `uncapitalizeAllTargets` (KofStringsTest; riscv B7 + aarch under qemu) |
| stdlib kof.strings (S2b.4: toCamelCase/toPascalCase/toSnakeCase/toKebabCase/slugify — word-split HTTPServer/XMLParser) | `http_server` / `xml_parser` / `helloWorld` / `HelloWorld` / `hello-world` / `hello-world-42` | DONE | DONE | DONE | DONE | `stdstrings2b4` |
| stdlib kof.validation BR (S5: isCpf/isCnpj/isCep/isPis + S12c isNis — arithmetic weights, mod-11 by subtraction; + `==true`/`==false` §93) | `true` / `false` / `true` / `false` / `true` / `false` / `true` / `false` / `true` / `true` / `false` / `false` / `false` / `true` / `true` | DONE | DONE | DONE | DONE | `stdvalidation` |
| stdlib kof.validation network (S6a: isIpv4/isMac/isPort — dotted-quad without leading zero; MAC 6 hex sep : or - consistent; port 1..65535) | `true` / `false` / `false` / `true` / `false` / `true` / `false` | DONE | DONE | DONE | DONE | `stdvalidationnet` |
| stdlib kof.validation Luhn (S6b: isCreditCard — extracted digits, 12..19, Luhn sum %10; 20+ digits => false) | `true` / `true` / `true` / `false` / `false` / `false` | DONE | DONE | DONE | DONE | `stdluhn` |
| stdlib kof.validation IPv6 (S6b.3: isIpv6 — RFC 5952 subset; '::' at most once; no mixed form/zone) | `true` / `true` / `true` / `false` / `false` / `false` | DONE | DONE | DONE | DONE | `stdipv6` |
| stdlib kof.net (S8: 6 campos de URI v1 + fachada query*; **perna JS = recusa D-NET-JS-V1 02/10**) | `https\|host.io\|8443\|/p\|q\|f` / `/only/path\|onlyquery` / `a%20b%26c%3D1` / `a b&c=1` | DONE | DONE | DONE | PARTIAL (**NETN001**: o front inteiro de kof.net — URI incluído — recusa no COMPILE no Target.JS; a célula do teste pula a perna js; prova NetJsV1RefusalE2ETest + KofNetTest#netOnJsRefused) | `stdnet` |
| stdlib kof.strings unescapeHtml (S3.1b: 5 named + &#DDD;/&#xHH;→UTF-8; other & LITERAL; 0/surrogate/overflow LITERAL) | `a&b` / `<x>` / `café` / `☃` / `&&` / `&notreal;` | DONE | DONE | DONE | DONE | `stdunescape` |
| stdlib kof.strings whitespace (S3.2: removeWhitespace/normalizeWhitespace — WS=9..13+32; >=128 non-WS; collapse to 1 space) | `abc\|Caféé` / `a b\|a b` / `\|[]` | DONE | DONE | DONE | DONE | `stdws` |
| stdlib kof.strings escapeHtml (S3.1: 5 entities; >=128 copy; null/"" => original) | `a&lt;b&gt;&amp;&quot;&#39;c` / `Café &amp; ç` / `&amp;amp;lt;` / `&lt;a href=&quot;u&quot;&gt;y&lt;/a&gt;` | DONE | DONE | DONE | DONE | `stdescape` |
| stdlib kof.strings escapeJson (S3.1c: JSON literal body RFC 8259 — backslash doubles, quotes escape, ctrl 2-char/backslash-u, rest copy; null/"" => original; golden 5 backends in KofStringsTest) | `plain` / `quote \" inside` / `back\\\\slash` / `a\\u0001b` | DONE | DONE | DONE | DONE | KofStringsTest |
| stdlib kof.validation domain (S6c: isDomain — RFC 1123 labels, TLD>=2 letters, >=2 labels; v1 without trailing dot/IDN) | `true` / `true` / `false` / `false` / `false` / `false` | DONE | DONE | DONE | DONE | `stddomain` |
| stdlib kof.time (S7: isLeapYear/daysInMonth/dayOfWeek/daysBetween — civil calendar; year<1 or >9999 or nonexistent date => false/0; day 1=Mon..7=Sun) | `true` / `false` / `true` / `false` / `29` / `28` / `30` / `0` / `4` / `3` / `0` / `60` / `-60` / `0` | DONE | DONE | DONE | DONE | `stdtime` |
| stdlib kof.* (S10–S12b, S3b-ext, S7-ext: kof-script × compiled JVM parity — random facade, BR format, uncapitalize, isUuid, isWeekend) | (contract asserts + golden; non-deterministic only via facade) | DONE | DONE | — | — | `KofScriptStdlibParityTest` (kof-script, 5) |
| stdlib kof.uuid (S3b-ext: isUuid — shape RFC 4122, 8-4-4-4-12 hex, hyphens 8/13/18/23; without checking version/variant) | `true` / `true`(upper) / `false`(no hyphen/size/g/empty) | DONE | DONE | DONE | DONE | `isUuid*` (KofUuidTest; riscv/aarch assert under qemu) |
| stdlib kof.time (S7-ext: isWeekend — dayOfWeek>=6, wrapper in the 5 targets; invalid date => false) | `true`(Sat) / `false`(Wed) / `false`(invalid) | DONE | DONE | DONE | DONE | `calendar*` (KofTimeE2ETest; riscv/aarch assert under qemu) |
| stdlib kof.time (S7-wedge-ext: age(by,bm,bd,ry,rm,rd) -> Int ANOS COMPLETOS entre duas datas — subtrai 1 quando a data de referência ainda não atingiu o aniversário (mês anterior, ou mesmo mês + dia anterior); 29/febr respeita o calendário real em bissexto/não-bissexto; com sinal (ref<nasc => negativo, mesma convenção do daysBetween); data inválida => 0 (política do wedge); aritmética INTEIRA pura (sem `java.time`) => byte-idêntico nos 5 alvos; x86 reusa `.Lkd_valid` + riscv **B14** (aarch64 via o tradutor linha-a-linha); paridade Script por reflexão no `KofRuntime` compartilhado) | `24` / `25` / `25` / `25` / `0` / `4` / `0` / `0` / `-5` / `0`×3 / `100` | DONE | DONE | DONE | DONE | `calendarAgeJvm/Js/Native` + `calendarCrossArchRuntimes` (KofTimeE2ETest; riscv/aarch assert sob qemu) |
| stdlib kof.time (S7a/b/c: addDays/diffDays on ISO String date — strict parse YYYY-MM-DD, invalid => ""/0; JVM/java.time + JS civil algorithm without Date + x86 asm `RuntimeTimeIso` + riscv/aarch **B33** (TIME002 closed 11/09)) ⁴ | `2024-02-29` / `2023-03-01` / `2025-01-01` / `2023-12-31` / `''` / `''` / `60` / `-60` / `0` | DONE | DONE ⁴ | DONE | DONE | `stdtime2` |
| stdlib kof.time (S7a-ext: addMonths(iso, n) -> String — data ISO deslocada por n meses, inteira pura (`t=ano*12+(mês-1)+n; ano1=t/12; mês1=t%12+1; dia1=min(dia, dim(ano1,mês1))`), clamp de fim de mês, rolo de ano, n=0 identidade, n<0 para trás; formato inválido/29-fev em ano não-bissexto/fora do intervalo => ""; x86 `RuntimeTimeMonthIso` (reusa `.Lka_parse2`/`.Lka_put4`/`.Lka_put2` + `.Lkd_valid` do wedge addDays); riscv **B82** separada da B33 (aarch64 via tradutor linha-a-linha); algoritmo validado contra `java.time` `LocalDate.plusMonths` com 3.000.170 casos de fuzz diferencial, 0 mismatch) | `2024-03-28` / `2024-02-29` / `2023-02-28` / `2025-02-28` / `2025-01-31` / `2024-02-29` / `2025-02-15` / `2024-06-30` / `2024-06-15` / `2024-02-29` / `2022-12-01` / `''`×4 / `2023-03-28` | DONE | DONE | DONE | DONE | `timeAddMonthsJvm/Js/Native/CrossArch` (KofTimeE2ETest; goldens riscv/aarch sob qemu) |
| stdlib kof.time (S7a-ext2: addYears(iso, n) -> String — data ISO deslocada por n anos, inteira pura (`ano1=ano+n; mês1=mês; dia1=min(dia, dim(ano1,mês1))`), clamp de fim de mês no ano destino (29/fev +1 = 28/fev quando o destino não é bissexto; 29/fev +4 = 29/fev quando é), n=0 identidade, n<0 para trás, formato inválido/fora do intervalo => ""; x86 `emitAddYears` em `RuntimeTimeMonthIso.java` (reusa `.Lka_parse2`/`.Lka_put4`/`.Lka_put2`); riscv `kof_time_addYears` em `NativeRiscvAsmRtB82.java` (aarch64 via tradutor linha-a-linha); mesma política de addMonths/addDays) | `2025-02-28` / `2028-02-29` / `2025-12-31` / `2022-06-15` / `2024-02-29` / `''` / `''` / `''` / `9999-01-01` / `2124-02-29` / `2020-02-29` / `''` / `''` / `2032-05-31` | DONE | DONE | DONE | DONE | `timeAddYearsJvm/Js/Native/CrossArch` (KofTimeE2ETest; goldens riscv/aarch sob qemu) |
| stdlib kof.time (S7a-ext3: startOf(iso, unidade)/endOf(iso, unidade) -> String — data ISO ajustada ao primeiro/ultimo dia de day|week|month|year (semana = segunda..domingo, `dayOfWeek` ISO 1=seg..7=dom); composta dos primitivos ja com paridade provada (`dayOfWeek` + deslocamento epoch-day pelas guardas do addDays + `daysInMonth`) => byte-identico nos 5 alvos por construcao; data invalida/unidade desconhecida/resultado fora de 1..9999 => ""; x86 `emitStartEndOf` em `RuntimeTimeMonthIso.java` (despacho len 3/4/5 + primeiro byte 'w'/'y'); riscv `kof_time_startOf/endOf` em `NativeRiscvAsmRtB83.java` (aarch64 pelo tradutor linha-a-linha); correcao de comprimento: `week`/`year` desambiguados pelo primeiro byte) | `2026-09-28` / `2026-10-04` / `2024-02-01` / `2024-02-29` / `2024-01-01` / `2024-12-31` / `0001-01-01` / `9999-12-27` / `''` / `''` | DONE | DONE | DONE | DONE | `timeStartEndOfJvm/Js/Native/CrossArch` (KofTimeE2ETest; goldens riscv/aarch sob qemu) |
| stdlib kof.validation (S12c: creditCardBrand(STR)->STR / last4(STR)->STR — extracao de digitos + Luhn pelas MESMAS regras do isCreditCard (S6b: >19 digitos invalido; soma%10); brand exige alem 13..19 digitos e prefixos conhecidos Visa 4 / Mastercard 51..55 / Amex 34,37 / Discover 6011,65, senao ""; last4 = ultimos 4 digitos sem exigir Luhn (>=4; >19 => ""); x86 `RuntimeValidationCard.java` (classe emit nova, qwords montados por pares LE depois da armadilha cabeca-cauda 0x657261637473614D), riscv `NativeRiscvAsmRtB84.java` (aarch64 pelo tradutor linha-a-linha; objeto guardado em callee-saved s4 — t-registers morrem no `kof_alloc`; set8 caia no render — o `j` ausente embarcava Discover vazio) | `Visa` / `Mastercard` / `Amex` / `Discover` / `''` / `''` / `''` / `1111` / `0005` / `0004` / `''` / `''` / `6789` | DONE | DONE | DONE | DONE | `validationBrandLast4Jvm/Js/Native/CrossArch` (KofValidationCardTest; goldens riscv/aarch sob qemu) |
| stdlib kof.time (S7e: todayIso/formatDateIso/isToday — UTC-only (D1); zero-DSL format, invalidity => "" (D4); isToday = equality w/ UTC date of now() (D5); JVM/java.time + JS civil + x86 `RuntimeTimeIso` + riscv/aarch **B33-ext**; todayIso by format — day rolls over) | `10` / `2026-09-13` / `2024-02-29` / `''`×5 / `false`×2 / `3`/`4`/`2`/`2` | DONE | DONE | DONE | DONE | `stdtime3` |
| stdlib kof.time (S7f: hoursBetween(y,m,d,H,y,m,d,H) — symmetric floor (D3: truncated to zero, consistent daysBetween); invalid date/hour outside 0..23 => 0; no float (FLT001); JVM + JS civil + x86 generic emit 7+ args FIXED + riscv **B33-ext**; aarch translator) | `26` / `-26` / `23` / `1` / `0`×3 / `24` / `0` / `8760` | DONE | DONE | DONE | DONE | `stdtime4` |
| stdlib kof.time (S7g: parseDateIso(STR) -> Int serial daysFromEpoch — strict parse YYYY-MM-DD, invalid ⇒ 0 (D4); SAME serial as hoursBetween/daysBetween (recomposition closes); JVM + JS civil + x86 `.Lka_parse2`/`.Lkd_epoch` + riscv **B33-ext**; aarch translator) | `0` / `20709` / `19782` / `-719162` / `2932896` / `0`×4 / `20709` | DONE | DONE | DONE | DONE | `stdtime5` |
| STRICT ISO parse rejects field with sign (`+999`/`+1`) — §182 ✅ FIXED 13/09 ("strict" contract declared in S7a/S7g; JVM/Script digit by digit, JS single strict helper; Native was the reference) | `0` / `0` / `0` / `20454` / `` / `0` | DONE | DONE (reference) | DONE | DONE | `parseisostrict` |
| stdlib kof.time (S7h: tzOffsetSeconds() — HOST timezone as explicit getter (D1); JVM `ZoneId`/JS `getTimezoneOffset` inverted (parity by JVM oracle on host); **Native = honest gap TIME003** — refuses with diagnostic (R6); non-deterministic across hosts, fixed cell JVM oracle) ⁵ | `0` (mod 60) / `true` / `<oracle>` | DONE | PARTIAL ⁵ | DONE | DONE | `stdtime6` |
| cast Double/Float as Int/Long OUT of range/NaN/Inf — §181 ✅ FIXED 13/09 (JLS 5.1.3 saturation: NaN ⇒ 0, >MAX ⇒ MAX, <MIN ⇒ MIN; x86 guard ucomisd NaN-1st + clamp; JS helpers `kofD2I/kofD2L` (registerRuntime); riscv feq NaN-check + clamp; aarch translator) | `2147483647` / `0`×2 / `2147483647` / `-2147483648` / `9223372036854775807` / `true` / `100` / `-100` / `2147483647` / `-1` | DONE | DONE | DONE | DONE | `castrange` |
| stdlib kof.encoding (S4: hex + base64 + url + base64url — UTF-8 by bytes) | `4869` / `Hi` / `636166c3a9` / `café` / `TWFu` / `café` / `a%20b` / `café` / `ZmImTy0-Zg` / `fb&O->f` / `E` | DONE | DONE² | DONE | DONE | `stdenc` |

> ¹ **STRN001 CLOSED 09/09:** joinWords ported to riscv64 (slice B15) + aarch64
> (same translated asm) — byte-by-byte parity with x86_64 proven by diff of the
> oracle golden on qemu (16 vectors, incl. UTF-8 delimiters `>=128`).
> `KofStringsTest.wordConvertersClosedOnCrossArch`.

> ⁵ **TIME003 (13/09, D-STDLIB D1):** `tzOffsetSeconds` = HOST timezone —
> JVM/Script/KofJS DONE (parity by JVM oracle on host); **Native (x86/
> riscv/aarch) PARTIAL by design**: without `TZ`//etc/localtime in asm,
> implementing it would be accidental parity (D1 forbids it). The NATIVE
> backend REFUSES with diagnostic `TIME003` (R6 — honest gap, never a "faked
> 0"). Closure = TZ//etc/localtime parser in asm (own scope, general
> queue).
CLOSED 11/09 (riscv64/aarch64)**: `addDays`/`diffDays` run on the 5 targets —
> JVM/Script/JS + native **x86** (`RuntimeTimeIso`) + riscv64/aarch64 (slice
> **B33**: `.Lu8_parse2`/`.Lu8_civil`/`.Lu8_put*` 1:1 port of the x86 spec reusing
> `kdv_valid`/`kdv_epoch` from B14; aarch via translator). Proof:
> `KofTimeE2ETest.timeAddDaysDiffDaysJvmShapeAndCrossArch` (execution golden) +
> `timeAddDaysDiffDaysCompilesOnAllTargets` (always-green compile gate, without qemu) — byte-identical
> golden (9 lines) under qemu-riscv64 + qemu-aarch64, inverting the
> old TIME002 gate (NET001 precedent: x86 closes first, cross later).
> riscv LESSONS from the port: `call` overwrites `ra` (jalr, not stack) — helper
> that ends in `call h; ret` must do a **tail-jmp** `j h`; and `kdv_valid`
> clobbers `s0` (daysInMonth) — no live value in `s0` between calls.
> ³ **NET001 CLOSED 09/09:** `net.*` runs on the 3 natives — x86 (RuntimeUri) +
> riscv64 (slice B24) + aarch64 (same translated asm); byte-by-byte parity
> in the 17 oracle vectors (`KofNetTest.netOnCrossArch`, qemu).

> ² `encoding.hex*`/`encoding.url*` (B10/B11) and `encoding.base64*`/`base64Url*`
> (B23, **ENC002 closed 09/09** — riscv port with arithmetic alphabet + tolerant
> decode, single spec from x86/JVM/JS; `KofEncodingTest.base64RunsOnCrossArch`
> proves riscv+aarch under qemu) run on the 3 natives + JVM + JS + Script.
| stdlib kof.uuid (S3b: v4 — non-deterministic, NO matrix case) | shape `xxxxxxxx-xxxx-4xxx-[89ab]xxx-xxxxxxxxxxxx` | ✅ assert | ✅ assert¹ | ✅ | ✅ assert (+riscv/aarch qemu) | `KofUuidTest` 14/14 |
| stdlib kof.uuid (S3b.1: isUuid — shape predicate 8-4-4-4-12, lower/upper hex, version/variant not checked; riscv/aarch = slice B25, UUID001 closed in the beta→main merge 10/09) | `true` / `true` / `false` / `false` / `false` / `false` / `true` | DONE | DONE | DONE | DONE | `stduuidform` |
| stdlib kof.uuid (S3b.2: v7 — RFC 9562 time-ordered, NO matrix case; riscv/aarch fatia B25b) | shape `xxxxxxxx-xxxx-7xxx-[89ab]xxx-xxxxxxxxxxxx` | ✅ assert | ✅ assert | ✅ | ✅ assert | `KofUuidTest` (v7) |
| stdlib kof.random (S10/S10a/S10b — non-deterministic, NO matrix case) | contract `0<=randomInt(b)<b` / `randomBoolean∈{0,1}` / `randomString: len==n, chars∈alphabet` + main face `double∈[0,1)` / `hex: 2n chars, n<=0→null (JVM/JS; x86 →""` pre-existing from the crypto lane) + lenient edges (`b<=0→0`) | ✅ assert | ✅ assert | ✅ | ✅ assert (+riscv/aarch qemu) | `KofRandomTest` 15/15 |

> `random.*` does not enter the equality matrix (entropy — same reason as uuid):
> parity proven by CONTRACT ASSERTS on the 5 targets (JVM SecureRandom, JS
> kof_platform/crypto, x86/riscv/aarch getrandom(2)). **S10a 09/09** (beta):
> `randomInt`/`randomBoolean`. **S10b 09/09** (beta): `randomString(n,
> alphabet)` (lenient edge `""`). **S10 10/09** (main, fix §92): `double/
> boolean/int/hex` — `double` reached riscv/aarch in slice B27
> (fcvt.d.l/fdiv + ucvtf/fld translator), closing FLT001 for the random
> family. The two faces coexist in the dispatch (additive retrocompat).
> `randomBytes`/`randomChoice` were S10c (Array/object return
> without precedent in the dispatch layer — DD-STDLIB-01): **DECIDED 13/09
> (option 6a) + IMPLEMENTED in this unit** — `random.randomBytesHex(n)->String`
> (additive alias of `random.hex`, same runtime fn `kof_random_hex`, 5 targets,
> `KofRandomTest.randomBytesHex{Jvm,Js,Native}`); binary `randomBytes`
> remains RESERVED (does not enter); choice = idiom
> `l[random.randomInt(l.size)]` (learn/39 + training/idioms).

> `uuid.v4()` does not enter the equality matrix (entropy): parity proven by
> SHAPE ASSERTS on the 3 testable targets (JVM/Native-x86/JS: length=36,
> hyphens at 8/13/18/23, digit 14='4', digit 19∈{8,9,a,b}, uniqueness of 2
> draws; **riscv64/aarch64 SECN000 CLOSED 09/09** — getrandom(2) via ecall
> (syscall 278, probe on both qemu) in riscv slice B25 + aarch translator;
> KofUuidTest.uuidV4CrossArch runs the shape+uniqueness under qemu on both).
> ¹ variant by MASK on the 5 backends (b[8]=(b[8]&0x3f)|0x80 ⇒ char ∈
> {8,9,a,b}) — x86 parity fixed 09/09 with the closing of SECN000 (before
> it fixed '8', an RFC subset with divergent distribution — rule 5).
>
> `uuid.v7()` (RFC 9562 time-ordered, S3b.2): parity proven by shape
> assertions (length=36, hyphens at 8/13/18/23, digit 14='7', variant 10xx
> digit 19∈{8,9,a,b}, timestamp monotonicity and uniqueness) on JVM,
> Native x86, JS, **e riscv64/aarch64** (fatia B25b + tradutor, 10/09 — `KofUuidTest.uuidV7CrossArch` sob qemu). Nenhum código `UUID002` existe no compilador (o único código de v7 é `UUID001`, hoje inalcançável pois o gate foi removido).

> **S2b ASCII:** `capitalize` usa a MESMA regra nos 4 targets (byte 0 `a-z`→`A-Z`).
> `reverse` inverte por CODE POINT nos quatro targets — a face nativa agora percorre
> a sequência de code points UTF-8 (`RuntimeStringsConv`/`NativeRiscvAsmRtB7`,
> D-FULL-PARITY-050 linha 11, 27/09), igual ao JVM `StringBuilder.reverse` e ao JS
> `[...v].reverse()`; ASCII na célula `stdstrings2b`, não-ASCII em `stdstrings2b2`
> (`café`, astral) + `NativeStringsReverseCrossTest` sob qemu. Faces não-ASCII
> restante: `capitalize` = **NAT-STR01** (`toUpperCase`/`toLowerCase` agora Unicode por code unit, 27/09 `D-STR-UNICODE`)
> (`docs/stdlib/PLAN-STDLIB-EXPANSION.pt_BR.md` §5; **seção de registro:** `known-bugs.md` §161)
> — não entram na matriz até serem corrigidas (R5/R6).
> **NAT-STR01 extension (10/09, String sweep part 2):** the INSTANCE methods
> `"café".toUpperCase()`/`"CAFÉ".toLowerCase()` are **ASCII-only on
> x86_64** (`RuntimeStringOps` only does ±0x20 on `a-z`/`A-Z`; é→`É` is not touched)
> while JVM/interpreter do full Unicode case-fold ("café"→"CAFÉ").
> Measured 13/09 (4-target parity): JVM/Script/JS `CAFÉ`/`café` × Native x86
> `CAFé`/`cafÉ`. R5 parity broken in a reference method
> (`type-system.md:290`). Latin-1 is
> feasible (é/É have 2 bytes in UTF-8 → length preserved); scripts beyond
> Latin-1 need a Unicode table (multi-session). NOT locked in the matrix until the
> port; smallest repro `sw2b.kf`.
| deep recursion (fact 10) | `3628800` | DONE | DONE | DONE | DONE | `recursion` |
| list add/set/remove | `99` / `4` / `2` / `3` | DONE | DONE | DONE | DONE | `listops` |
| map keys() + iteration | `6` | DONE | DONE | DONE | DONE | `mapiter` |

## Matrix (batch 2 — errors/null/JSON)

| Feature | Expected output | JVM | Native | Script | KofJS | Case |
|---|---|---|---|---|---|---|
| try/catch throw-as-String | `caught:not found: x` / `after` | DONE | DONE | DONE | DONE | `trycatch` |
| try/catch/finally (without throw) | `in` / `fin` / `after` | DONE | DONE | DONE | DONE | `trycatchfin` |
| throw propagating to outer catch | `got:kaboom` | DONE | DONE | DONE | DONE | `throwprop` |
| nested try | `caught-inner:inner` / `end` | DONE | DONE | DONE | DONE (fix 07/09) | `nestedtry` |
| re-throw inside catch | `outer:re:x` / `end` | DONE | DONE | DONE | DONE (bug 52 — collateral fix of bug 45, `c727fee`) | `catchrethrow` |
| `if` NESTADO cujo then termina em `throw`/`return` (epílogo externo deve sobreviver) | `p:y` / `c:yb` / `c:bx` / `out:y` / `mid` / `c:in` | DONE | DONE | DONE | DONE (§380 ✅ 20/09 — pilha de parsing dos falseLabels ATIVOS: o parse do else interno devolve o label do envolvente, nunca o consome; guardas §147/§149/§174 intactas) | `nestedifthrow` |
| null-safety narrowing (`!= null`) | `val=1` / `null-ok` | DONE | DONE | DONE | DONE | `nullnarrow` |
| json.encode int/string/bool | `42` / `"oi"` / `true` | DONE | DONE | DONE | DONE | `jsonenc-int` |
| json.encode list | `[1,2,3]` | DONE | DONE | DONE | DONE | `jsonenc-list` |
| json.encode record | `{"x":1,"y":2}` | DONE | DONE | DONE | DONE | `jsonenc-record` |
| json.encode Map (keys SORTED — §106, decision 2b) | `{"a":1,"b":2}` | DONE | DONE | DONE | DONE | `jsonenc-map` |
| json.decode int/string/bool | `7` / `oi` / `true` | DONE | DONE | DONE | DONE | `jsondec-int` |
| json.decode list of primitive | `3` / `2` | DONE | DONE | DONE | DONE | `jsondec-list` |
| json.decode record | `1` / `2` | DONE | DONE | DONE (fix 07/09) | DONE | `jsondec-record` |
| json.decode list of record | `2` / `2` | DONE | PARTIAL (bug 48 ✅ 09/09 → honest gap **JSN004**: `ExpressionJsonCallLowerer` refuses `List<Record>` on Native at compile time, never a garbage-stub; R6) | DONE (fix 07/09) | DONE | `jsondec-recordlist` |
| json.decode map of record | `2` / `Magician` | DONE (fix #103.1) | PARTIAL (**JSN004**: `ExpressionJsonCallLowerer` refuses `Map<String,T>` on Native at compile time — before it was link-fail `kof_json_decode_Map` nonexistent; R6) | DONE (fix #103.1) | DONE (fix #103.1) | `jsondec-map` |
| json.decode map of string | `2` / `y` | DONE (fix #103.1) | PARTIAL (**JSN004**: same as above) | DONE (fix #103.1) | DONE (fix #103.1) | `jsondec-mapscalar` |

> **Fix 07/09 (interpreter lane):** `json.decode<Record>` in the interpreter
> gave exit 1 + stderr only `Point` (R6) — the generated method `kof_json_decode_Point`
> does `Class.forName`, but in the interpreter the Kof class is `KofObj`. Fixed
> in `KofInterpreterRuntime.decodeKofValue` (mirrors `encodeKof`). The case
> `jsondec-record` went from PARTIAL(Script) → DONE.

## Matrix (batch 3 — DETERMINISTIC concurrency)

> Cases of `spawn`/`await`/`channel` where the order is guaranteed (await
> blocks; FIFO on the same thread). **Fire-and-forget** without `await` is
> NON-deterministic by design (scheduling order) and stays in
> `KofConcurrency2Test` with loose assertions — it does not enter the matrix.

| Feature | Expected output | JVM | Native | Script | KofJS | Case |
|---|---|---|---|---|---|---|
| `spawn fn` + `await` (result) | `42` | DONE | DONE | DONE | DONE | `spawnawait-fn` |
| `spawn { return ... }` (lambda-literal with return, bug 46) + `await` | `42` | DONE | DONE | DONE | DONE | `spawnexpr-return` |
| 2 handles: each `await` returns ITS OWN | `2` / `11` | DONE | DONE | DONE (race fix 07/09) | DONE | `spawnawait-two` |
| same-thread channel (FIFO Int+String) | `s=11` / `ab` | DONE | DONE | DONE | DONE | `channel-samethread` |
| channel send-in-spawn + receive | `42` | DONE | DONE (bug 50 fix 09/09) | DONE | DONE | `channel-spawn` |
| channel 2 sends in spawn + 2 receives | `1` / `2` | DONE | DONE (bug 50 fix 09/09) | DONE | DONE | `channel-spawn-two` |

> **Race fix 07/09 (interpreter lane):** `KofInterpreter.lastReturned` was a
> SINGLE instance field overwritten by each `KofReturn`; with 2 concurrent
> `spawn` (virtual threads) the `await` of handle 2 could read the return of
> handle 1 (reproduced 3/120: `11|11`/`2|2`). Fix: the return lives in
> `KofInterpreterFrame.Frame.returnValue` (per-invocation/per-thread). Proof
> `KofScriptTest.concurrentAwaitReturnsOwnTaskResult` (25 tasks × 8 runs).
> **Bug 51** (state leak of a reused `CompilerDriver` → broken Native
> link) discovered during batch 3: the test uses a fresh driver per
> case (like the CLI — 1 process/compilation).

## Matrix (batch 4 — type system X5, `D-X5-SURFACE`)

| Feature | Expected output | JVM | Native | Script | KofJS | Case (ConformanceMatrixTest) |
|---|---|---|---|---|---|---|
| `sealed` + `switch` exaustivo sobre sujeito sealed (X5.1/X5.2, `SEM080`/`SEM081`) | `circle` / `square` | DONE | DONE | DONE | DONE | `sealedswitch` |
| variância declaration-site `out T` (X5.3, apagada) | `rex` | DONE | DONE | DONE | DONE | `variance` |
| projeção no sítio de uso `List<out T>` / `List<in T>` (X5.4, apagada) | `1` / `1` | DONE | DONE | DONE | DONE | `useproj` |
| reflexão de compile-time `interop.schema(R)` (X6.1/X6.2, apagada) | `2` / `name:String` / `age:Int` | DONE | DONE | DONE | DONE | `interopschema` |

> **X5 (`D-X5-SURFACE`, 21/09):** os três casos são features só de compile-time
> (`sealed`, variância, projeção) — a emissão as apaga, então a célula trava que
> os QUATRO alvos aceitam a mesma fonte e imprimem a mesma saída (paridade de
> erosão). Os diagnósticos negativos são certificados por
> `SealedTypeE2ETest`/`TypeVarianceE2ETest`/`UseSiteVarianceE2ETest`
> (`SEM080`/`SEM081`/`SEM082`), não pela matriz (que é saída de runtime).

## Matrix (batch 5 — superfície da stdlib, A12/A13, 01/01/2027)

| Feature | Expected output | JVM | Native | Script | KofJS | Case (ConformanceMatrixTest) |
|---|---|---|---|---|---|---|
| `math.sin/cos/tan/asin/acos/atan/atan2` + `toRadians`/`toDegrees` (A12 MATH-TRIG, shims libm nos 3 nativos + constantes do JDK) | 21× `true` (identidades, checagens de intervalo, exatidão das constantes do JDK, NaN) | DONE | DONE | DONE | DONE | `mathtrig` |
| `String.matches/replaceAll/replaceFirst` + `validation.matches` dinâmico/malformado (A13, motor em Kof puro injetado por uso para JS/Native) | `true`/`true`/`false`/`a#b#`/`a#b2`/…/`|hello| |world|`/30 linhas (esperado de `StringRegexE2ETest`) | DONE | DONE | DONE | DONE | `stringregex` |

## Targets outside the matrix (Android / WebAssembly)

The matrix covers the 4 program execution targets (JVM/Native/Script/KofJS).
Two targets named in the platform do **not** enter the cells — each for a
different reason, both honest (R6):

- **`android`** — it is not an execution backend: it is **packaging of the
  entire app**. It compiles in the JVM pipeline and produces an APK via the official
  SDK (d8 → aapt2 → zip → zipalign → apksigner; see `CmdBuild.runApkPipeline`).
  The **language×target** conformance matrix already applies to the JVM bytecode
  that the APK packages; what Android adds is packaging toolchain, not
  semantics. Environment requirement: `ANDROID_HOME` + build-tools (>= 35 p/ ler bytecode Java 21; a CLI escolhe a maior instalada) — without the
  SDK the CLI reports the error (never simulates the APK). Compilation on the target is
  covered by `AndroidInteropE2ETest` (JVM semantics in `Target.ANDROID`);
  the APK pipeline itself requires the SDK and has no E2E in the suite.

- **`wasm`** — **subset escalar EMITE (unidade 15.2 do TIER 15, 07/10, #776).**
  `Target.WASM` é backend emissor real para funções estáticas top-level
  escalares (`Int/Long/Double/Bool/Char`, `Int=i64` por D-WASM-02), gravadas
  como módulo WebAssembly binário direto, executado e validado sob `wasmtime`
  v49.0.2 / `wasm-tools` 1.261.0 (`WasmScalarE2ETest` 3/3, paridade com o
  oráculo JVM). Tudo fora do subset — IO/`println`, coleções, records/strings,
  `void`, chamadas que os alcancem — recusa com **WASM002** nomeando plano +
  unidade + #776, sem GRAVAR artefatos (Q7; provado por
  `WasmTargetGateE2ETest`). `main`+`println` chegam com o host WASI da 15.3
  (fatia 1 POUSADA 07/10 — `Target.WASI` os emite; `Target.WASM` ainda não
  tem `main`/IO) — `wasm` segue fora das matrizes por-alvo run-the-surface
  (as exclusões carregam o motivo).
 - **`wasi`** — **backend WASI-preview1 EMITE stdout + strings + args + records (alloc/campos/toString/equals/aninhados)** (fatia 1 da
   15.3 POUSADA 07/10 + 15.3b `println(String)` de literal + 15.3c-fatiaA variáveis/concat
   + 15.3c-fatiaB `args` + 15.3d-incremento1 alloc de record/leitura de campo Int (08/10) + 15.3d-incremento2 fatias A/B/C1/C2/D/E (`String.valueOf` de record, `toString`/println/valueOf/concat, igualdade de conteúdo `==`/`!=`, campos record-aninhados, `.equals()` explícito) (09/10) pela lane `192.168.15.101:9092`: `main` -> `_start`
   exportado, `println` escalar E `println(String)` de literal (data segments + `kof.writeString`) +
   handles de `String` num bump heap `global 0`@16384 (`[len][bytes]\n`, `kof.strLit`/
   `kof.strConcat`/`kof.writeStr`) -> `wasi_snapshot_preview1.fd_write`
   importado; o módulo valida com `wasm-tools` e executa sob `wasmtime` com
   stdout == oracle JVM — `WasmWasiE2ETest` 8/8 + `WasmWasiRecordE2ETest` 5/5 incl. 15.3c-fatiaB `args`: `kof.readArgs` sobre
   `args_sizes_get`/`args_get` monta handles no heap, `args.length`/`args[i]` com trap explicito
   de limites, run WASI com `alpha beta` byte-identico ao oracle JVM, e
   15.3d-incremento1 ALOCACAO de RECORD + acesso a campo Int/Long: `KofNewObject` bump por
   `ClassLayout.totalSize`, `<init>` com `i64.store` em ordem reversa nos `fieldOffset`,
   `KofLoadField` `i64.load` (opcodes reais `Mem.LOAD64`/`STORE64`), `println(p.x)`/`println(p.y)`
   byte-identicos ao oracle JVM; e 15.3d-incremento2: `toString`/`println`/`String.valueOf`/concat de record
   (`Point[x=1, y=2]`), igualdade de conteúdo `==`/`!=`/`== null`, campos record-aninhados e `.equals()` explícito
   todos byte-identicos ao oracle JVM). Fora da fatia
   (campos `Double` de record no `toString`/`Double.toString` — fatia F, pendente;
   coleções, `println(array)`, for-in, runtime GC — fatia G) recusa **WASM002** nomeando
  plano + #776 sem artefatos; o FRONTEND padrão e o `kof deploy` mantêm o
  **WASM001** honesto até a unidade 15.4 (flip) / o host de deploy. Os
  aliases/solecismos longos (`kofwasm`, `kofwebasm`, `kofwebassembly`,
  `webassembly`, `wasm32`, `wasm32-wasi`, `wasi-preview1`, `wasip1`,
  `kofwasi`) mantêm o gap de string via `TargetMatrix.frontendGapFor`.
  Prova: `WasmWasiE2ETest` + `WasmTargetGateE2ETest` + `WasmScalarE2ETest` +
  `TargetMatrixTest` + `SelectTargetsTest`.

## Method notes

- **Oracle:** the expected output is that of the **documented behavior**
  (corpus `training/`/`learn/` + `docs/backend-parity.md`), not "what the
  JVM prints" — where the JVM diverges from the document, it is a JVM bug, not
  a target bug.
- **Native x86_64** is the "reference runtime" of Native; riscv64/aarch64
  inherit via `translateRiscvToAarch64` and are covered by
  `NativeRiscv64E2ETest`/`NativeAarch64E2ETest` (42/42 each on 13/09, under qemu) — the follow-up
  of this matrix is to extend the cases here to qemu.
- **Script = JVM in the interpreter** (`runFile(f, Target.JVM)`/`SCRIPT`):
  by construction it runs the SAME optimized frontend IR — Script×compiled-JVM
  divergence is a bug in the interpreter OR in the lowering (both
  have their own parity gate: `KofInterpreterParityTest` 22/22).
- **Crossing out a cell** = edit the matrix + commit; the test is the proof, the
  matrix is the index (R6: the test fails before the doc diverges).
