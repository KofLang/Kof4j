[English](native-multiarch.md) | [Português](native-multiarch.pt_BR.md)

# Kof Native — Multi-Arch (RISC-V 64 and ARM64/AArch64)

> **✅ PROMOTED to `docs/` 19/09 (§5 step-8; maintainer order "assume
> native-multiarch e termina") — NATIVE002 CLOSED.** The five implementation
> faces are all closed: (1) cross GC mark-sweep G-0..G-6(a) DONE 15/09
> (x86 auto-collect G-6(a) 19/09; the worker-stack-scan face is catalogued,
> main-only contract); (2) DB001 + CONC001 cross CLOSED 15/09; (3) FP
> cross (FLT001, slice `RtB45`) + §107 record/nested CLOSED 19/09 ON ALL 3
> ARCHES (x86 `.rodata` recursive descriptor face (3) + cross port face (4):
> slice `B39` interprets the SAME descriptor grammar — 8=vtable toString via
> `jalr`, 9/10=nested containers, null→"null"; `NativeRiscv64E2ETest`/
> `NativeAarch64E2ETest` 46/46 each under qemu, golden = the measured JVM
> oracle; aarch64 inherits via the translator with the new `lhu`→`ldrh`);
> (4) per-arch columns CLOSED 19/09 — section "Native per-arch" in
> `docs/backend-parity.md`(+PT), 16 domains × 3 arches; (5) cross CI CLOSED
> 12/09 — job `cross-native` runs both E2E suites under qemu. **The remaining
> per-domain refusals are HONEST gap codes, not pending work of this doc:**
> SECN000 (crypto asm — R11 non-goal), JSN004 (`json.decode<Record>` in pure asm),
> RNG001 (cross rng),
> `kof.ui` (no cross port) — each diagnosed at compile time, never silent
> (R6), tracked in `docs/bugs-and-gaps/known-bugs.md` + the per-arch section
> of `docs/backend-parity.md`. The build-out history below is kept verbatim
> as the implementation record.

> **🔄 RE-AUDIT 12/09 (measured under REAL qemu on this host — NOT memory):**
> the 03/09 headers below are OUTDATED and this block is the source of the
> REAL state (AGENTS rule "audit doc against the code/tests, not against
> memory"; state-4 "doc contradicts the code" corrected). The 13 "core"
> faces of 03/09 are today ~30 cross tests (`NativeRiscv64E2ETest` 39/39 +
> `NativeAarch64E2ETest` 39/39, **executed**, 0 skip on this host). **CLOSED
> and RUNNING under qemu (byte-identical to the measured JVM), beyond the "core":**
> Map/Set, `println(<collection>)` (§107 — x86 `f3b3821c` + cross B39 12/09),
> higher-order `map/filter/reduce` (probe 12/09: `[2,4,6]`/`[2,3]` identical
> JVM), HTTP client (`riscv64HttpGetPostStatus`), `kof.net`, JSON
> encode/decode int/list/string, spawn/await (`clone`+`futex`), `time` ISO
> (add/diff), `math` Double (MATH001) + **`math.pow` S1b.2 (decision 7a 13/09:
> x86 via libm `pow@PLT` + `-lm`; riscv/aarch refuse with MATH001 — static
> cross link without libc, architecture decision rule 6; `KofMath.supportedOn`),
> `random`, `uuid`, multi-dim array
> (§113), UTF-16 String search (§43/§102/§111). **OPEN — HONEST refusal at
> compile-time (NEVER silent binary; rule R6 — the "exit 0 with no effect" stub
> of 03/09 no longer describes the state, unknown ops give a gap code):**
> `kof.db` → **DB001 CLOSED 15/09 on riscv64/aarch64** (link-by-use `libsqlite3` +
> runtime `kof_db_*` in slices `RtB46/RtB47`; `KofDbE2ETest.crossNativeSqliteRoundtrip`
> proves the full path under qemu on both arches; JS keeps `DB001`), `kof.security` crypto-heavy → **SECN000**, the
> higher-order concurrency `supervisor` → **CLOSED 19/09** (§129 cross port:
> EH chain is per-TID via `kof_exc_slots`, `OTP001` removed; `selectAny`/`done`/
> `poll`/`cancel`/`cancelled`/`awaitTimeout` themselves **CLOSED 15/09**: slice
> `RtB48` + spawn trampoline registering the cancel slot, TID real via
> gettid(178) recorded by the kernel on the clone ctid,
> `KofConcurrency2Test.crossNative*` under qemu both arches), UI (`kof.ui`) **without any
> cross port** (no riscv/aarch test), `json.decode<List<Record>>` → **JSN004**
> (pure asm has no reflection to materialize a record). **Honest consequence
> TODAY:** a program with collection/HTTP/net/scalar-JSON/spawn/time/math **truly
> runs** on riscv/aarch (the 03/09 phrase "does not execute the logic — exits 0 with no
> effect" is SUPERSEDED); what still does not run (DB/security/UI/record-decode)
> is diagnosed with a gap code at compile time, not silently.
> **Real remaining gap `NATIVE002`:** (1) cross GC mark-sweep (riscv is
> bump-pointer without collector — leak on long heap, non-crash) —
> **G-0 header-block + G-1 free-list/memstats + G-2 gc-list/dump + G-3
> conservative mark + G-4 sweep/collect DONE 15/09** (see the decomposition
> below); G-5 aarch64 satisfied by G-4 (both arches run the sweep proof);
> the collector (G-4) is what actually reclaims; (2) the
> DB001 cross face CLOSED 15/09 (SQLite; JS keeps DB001) and the CONC001
> helpers (selectAny/done/poll/cancel/cancelled/awaitTimeout) CLOSED 15/09
> and `channel<T>` send/receive CLOSED 23/09 (slice `RtB61`, §423) — remaining refusals: SECN000/JSN004,
> `kof.io` File/Path/Directory → **NAT006** and web-T1 `listen`/`route` →
> **NAT007** (§427, 21/09; honest compile-time refusal — the x86_64 runtimes
> were never ported to the cross) (OTP001 removed 19/09); (3) FP-collection on cross
> (FLT001 CLOSED 15/09 — slice `RtB45`; §107 record/nested **CLOSED 19/09 ON
> ALL 3 ARCHES** — x86 `.rodata` recursive descriptor (face (3) x86) + cross
> port (face (4)): slice `B39` now interprets the SAME descriptor grammar
> (0..7 legacy + 8=vtable toString via `jalr`, 9/10=nested containers, null→
> "null"), call-site emits the `.rodata` node (`NativePrintDescriptors`,
> shared with x86), aarch64 inherits via the translator (new `lhu`→`ldrh`);
> `NativeRiscv64E2ETest`/`NativeAarch64E2ETest` 46/46 each under qemu with
> the SAME JVM-oracle golden as x86 (incl. `[Point[x=1, y=2]]`, `{k=Point[x=7,
> y=8]}`, `[[[4]]]`, `"rec:" + Point(5,6)` — the concat face needed a
> `valueOf(record)` vtable branch in `NativeRiscvCrossOps`); (4) `backend-parity.md` per-arch columns
> **CLOSED 19/09** — section "Native per-arch (x86_64 · riscv64 · aarch64)"
> in `docs/backend-parity.md`(+PT); (5) cross CI does not exist (host-dependent toolchain) —
> **face (5) CLOSED 12/09**: job `cross-native` in `.github/workflows/ci.yml`
> installs `binutils-riscv64/aarch64-linux-gnu` + `qemu-user-static` and runs
> `NativeRiscv64E2ETest,NativeAarch64E2ETest` (they execute under qemu, do not skip —
> the job EXISTS to prove; binary names match `NativeArchEmitter:151
> -282`; local: riscv 39/39 + aarch 39/39 green on this host with qemu).
> **➕ Dynamic link ON DEMAND DONE 15/09** (directive "liga dinamicamente"):
> `NativeCrossLink` links libc (`-dynamic-linker … -lc`) only when the pruned
> runtime calls libc; the current 84 cross binaries stay static/portable.
> **➕ First production consumer DONE 15/09**: `RuntimeDtoa` ported to the cross
> runtime as slice `RtB45` (`snprintf`/`strtod`), closing **FLT001**. See §2.3.
> ~~This doc remains in `development/` (NATIVE002 does not close while (1)–(5)
> remain); when (1)–(5) reach zero → move to `docs/`.~~ **SUPERSEDED 19/09:
> (1)–(5) all closed (see the promotion block above) — doc moved to `docs/`.**
>
> **🪜 FACE (1) DECOMPOSITION — cross GC mark-sweep (12/09, queue for
> step-by-step execution — each step fits in a session and has its own proof):**
> riscv is pure bump (`amoadd.d` in `kof_alloc_ptr`, no flags/mark/free-list);
> the port is NOT copying the x86 RuntimeGc — the conservative scan requires a
> riscv stack-walk + roots in the section range. **⚠️ CORRECTED 12/09 (read the code,
> not memory) — the original decomposition was WRONG at G-1:** riscv has NO
> block header: riscv `kof_alloc` (`NativeRiscvAsmRt0.java:17-22`)
> returns the raw bump aligned to 16 and users write the OBJECT header
> (typeId @0, vtable @8, …) at OFFSET 0 of the returned pointer (e.g.:
> `string_from_literal`: `sw t0, 0(s3)`), whereas on x86 the GC lives in a block
> of 32B BEFORE the returned pointer (`RuntimeMemory.java:145-150` — size@0,
> free-next@8, gc-next@16, flags@24; `kof_free:205` reads `-32(%rdi)`). Porting the
> free-list without the header-block = the collector reads the typeId as size →
> corruption. That is why **G-0** comes first. Steps in order:
> **G-0 riscv header-block (DONE 12/09, dev session):** riscv `kof_alloc` reserves
> 32B BEFORE the pointer (total = 32+align16, return base+32; filling
> size/free_next/gc_next/flags) + honest OOM guard (`_kof_heap_end`, panic
> `out of memory` exit 1 — R6: the bump did NOT have a bounds-check and the header
> triples the consumption/block, so overflow became more likely). Proof:
> riscv suite 40/40 + aarch 40/40 under qemu (includes the pressure test
> `riscvHeapExhaustionPanicsHonest`/`aarch64HeapExhaustionPanicsHonest`,
> sabotage-without-guard = zero output FAIL) + x86 GC 3/3 + Artifact 6/6 +
> ratchet ≤500 OK (Rt0 with exactly 500; design prose lives here).
> **G-1 riscv free-list (DONE 15/09, dev session):** port of the x86
> free-block list ON TOP of the G-0 layout (header 32B:
> size/flags/gc-list/free-next). New slice `NativeRiscvAsmRtB42` holds
> `kof_alloc` (MOVED out of `Rt0`, which dropped 500→478 — the ratchet room),
> `kof_free` and `kof_memstats`; the alloc now first-fits the free list (LIFO,
> re-enqueue on alloc, `flags=0`) and only bumps on a miss; an `amoswap.w`
> spin-lock guards the shared free list + counters (main × spawn workers).
> `kof_free` is a 1:1 port of `RuntimeMemory.emitFree` (flags bit1 = in free
> list). `kof_memstats` prints `allocs`/`frees`/`live bytes` — the observation
> lever for the following steps. Proof (qemu riscv64 **and** aarch64, toolchain
> present, tests never skip): `NativeRiscvGcFreeListTest` assembles the
> PRODUCTION runtime (`RiscvSlices.renderRuntime()`) with a raw `_start` that
> alloc(64)→free→alloc(64) and asserts p2==p1 (reuse) + `allocs: 2`/`frees: 1`
> — 2/2 green; `NativeRiscvRuntimeSliceRegistryTest` 8/8 (concat still
> byte-identical); cross suites riscv 44 + aarch 44, only the pre-existing
> `CastSaturation` red; `ArtifactSizeTest` 6/6 (the internal lock/head are
> `.L`-local so the hello `.symtab` does NOT grow — was the one real
> regression found and fixed here); `KofGcE2ETest` 3/3 x86 untouched;
> `check_500` OK.
> ⚠️ **G-1 proof correction (15/09, doc-vs-reality — the plan's proof had no
> reachable path):** the 12/09 proposal said "wire free into the log nodes
> (RtB0, mirroring `RuntimeLog2:98`)" and "alloc/free/alloc reuses the slot".
> Counting in the source refutes BOTH halves: (a) the riscv log node
> (`NativeRiscvAsmRtB0:242`) writes label+msg **directly via `write()` and never
> allocates**, and observability uses fixed `.bss` slots — so there is NO node
> to free; (b) across the compiler **no riscv slice calls `kof_free`** (x86 has
> 4 real callers: `RuntimeChannel:132`, `RuntimeLog2:98`,
> `RuntimeObservability1:426`/`2:247`) and there is **no Kof-level free/GC API**,
> so a Kof E2E cannot exercise it. Conclusion: the riscv free-list is the
> correct x86-parity infrastructure, but on riscv it stayed **latent until G-4**
> (sweep feeds it) — the G-1 proof is therefore the raw asm harness, not a Kof
> program. Wiring free into the 57 existing alloc sites is a **G-4 concern**
> (they must free dead objects, which only the collector can identify), NOT
> G-1. **G-4 (15/09) closed this**: the collector now feeds the free-list and
> the ~260KB `.bss` leak is bounded by recycling (proof in the G-4 block below).
> **G-2 header flags/mark bits + GC list (DONE 15/09, dev session):** every
> block RESERVED from the bump now enters the global gc-list
> (`.Lkof_gc_head`, LIFO, `gc_next`@16, flags=0) inside the same slice
> `NativeRiscvAsmRtB42`; a free+realloc does NOT re-enter (the block never left
> the list). New `kof_gc_dump` prints one `gc <size> <flags>` line per block —
> the plan's "`KOF_GC_DEBUG` dump" (pure asm has no env trigger, so the lever is
> an explicit call; honest and testable). Proof (qemu riscv64 **and** aarch64,
> never skip): `NativeRiscvGcListTest` 4/4 — alloc(16/32/64) ⇒ dump
> `gc 96 0`/`gc 64 0`/`gc 48 0` (total = align16+32, LIFO); free+realloc ⇒ a
> single `gc 96 0`; sabotage (drop the link) = 4/4 red with empty output.
> Slice-registry 8/8 (concat still byte-identical), cross riscv 44 + aarch 44
> (only the pre-existing `CastSaturation` red), `ArtifactSizeTest` 6/6,
> `KofGcE2ETest` 3/3 x86 untouched, `check_500` OK.
> **G-3 conservative mark riscv (DONE 15/09, dev session):** port of
> `kof_gc_mark`/`kof_gc_try_mark`/`kof_gc_mark_transitive` in the new slice
> `NativeRiscvAsmRtB43` over the G-0 32B header and the G-2 gc-list. Stack
> roots = `sp..s11` (riscv fp; 4KB fallback like x86) with `s0-s11` spilled so
> register-held pointers are visible; static roots = the interval between the
> NEW riscv-only local labels `.Lkof_heap_root_start`/`.Lkof_heap_root_end`
> emitted by `NativeArchEmitter` around the program `.data` (sentinel `.quad 0`
> at the opening). **Correction to the plan:** the x86 `kof_heap_root_end`
> (S-5 bugfix queue) was NOT needed — riscv now emits its own `.L`-local
> markers (outside `.symtab`, the G-1 ArtifactSizeTest lesson) and the interval
> DELIBERATELY excludes the bump arena (`_kof_heap`, in `.bss`), unlike x86
> which scans to `_end` because there the heap is mmap'd. So G-3 advanced
> WITHOUT the shared prerequisite; the labels are declared program-side in
> `RiscvSlices.programSideLocals()`. Proof (qemu riscv64 **and** aarch64, never
> skip): `NativeRiscvGcMarkTest` 2/2 — `_start` allocs A(static root)→B(stack)
> →C(unreachable)→D(via field0 of A), calls `kof_gc_mark`, dumps: `gc 96 1`/
> `gc 96 0`/`gc 96 1`/`gc 96 1` (D/A reachable, C not); sabotage (drop the
> transitive field walk) = 2/2 red with D=0. G-1/G-2 harnesses and the
> slice-registry 8/8 still green; `ArtifactSizeTest` 6/6 (labels `.L`-local, no
> symtab bloat); `KofGcE2ETest` 3/3 x86 untouched; `check_500` OK.
> **G-4 sweep + collect DONE 15/09** — the free-list now receives the dead:
> `kof_gc_sweep` (mark==1 → clear bit0; mark==0 & !free → free-list + bit1 +
> counters) + `kof_gc_collect_now` (mark+sweep unconditional) +
> `kof_gc_collect` (tick-guarded, `tick & 4095`, called at `kof_alloc` ENTRY) +
> `kof_gc_tick` (new slice `NativeRiscvAsmRtB44`). The OOM path of `kof_alloc`
> (B42) also runs ONE `kof_gc_collect_now` and re-searches the free-list before
> panicking. **The x86 disables collect-inside-alloc on purpose**
> (`RuntimeMemory:122-131`: the free-block pointer lives in a register and the
> conservative mark misses it → double-use); **riscv is safe** because the
> value-stack IS the machine stack (`pushRiscv`: `addi sp,-8; sd`) and
> `kof_gc_mark` spills `s0-s11` — every live temporary is on the scanned stack.
> **Proof (qemu riscv64 AND aarch64, no skip):** `NativeRiscvGcSweepTest` 5/5 —
> (1) mark+sweep+dump requires `gc 96 0 / gc 96 2 / gc 96 0 / gc 96 0` +
> `frees: 1` (C recovered, D/A/B survive); (2) a 10000-alloc loop (arena
> 256KB ≈ 2730 blocks of 96B) COMPLETES because the collector recycles the dead
> (frees > 0); (3) **sabotage** (strip the collector hooks) = the same loop
> panics `out of memory` (non-vacuity). `ArtifactSizeTest` baseline updated
> 18→24 hello syms (the collector chain is now reachable from `kof_alloc` —
> the price of closing the leak); cross 44+44, G-1/G-2/G-3, registry 8/8,
> `KofGcE2ETest` 3/3 x86 untouched; `check_500` OK.
> **G-5 aarch64** — inherits everything via translator (the riscv directives/labels pass
> unscathed — same path as the S-4 prune; `amoadd.d`→`ldadd`, `amoswap.w`→`swpal` already
> translated, `NativeAarch64Translator.java:299`); gate: aarch suite under qemu +
> the G-4 leak test also on aarch. **G-4 ALREADY proved the inheritance for the
> sweep+collect** (`NativeRiscvGcSweepTest` runs both arches), so G-5 is
> effectively satisfied for the collector too; a dedicated G-5 aarch step is no
> longer a separate face.
> 
> **G-6 x86 (CLOSED 19/09 — frente 2 D-DEV-PRIORITY, §260; gatilho LIGADO — option (A) do §260, mantenedora autorizou e ordenou "assume native-multiarch e termina"; causas (1)+(2) CLOSED 16/09 por G-6b/parser):** the x86 collector
> exists and is correct (`kof_gc_mark`+`kof_gc_sweep`+`kof_gc_collect_now`), but
> the auto-collect **trigger** inside `kof_alloc` was measured UNSOUND for the
> x86 calling convention: the backend keeps temporaries in **caller-saved
> registers** at call sites (proved: `KofStringParseTest` red /
> `KofSupervisorE2ETest` exit 139 SIGSEGV with the trigger, green without; full
> measurements in `known-bugs.md §260`). riscv needed no stack map because its
> value-stack IS the machine stack (RtB44:15-20); x86 was BELIEVED to require
> the real "root map per frame" of the D-DEV-PRIORITY text. Two honest options
> (scope: the compiler lane):
> **19/09 correction — the root-map premise did NOT survive the §260 audit:**
> the reds were the ad-hoc trigger block (it clobbered r10-r15 across the
> collect+restart and the spawn-path register leak) plus a latent parser bug
> (r8/r9 leak, `e667791f`), not the calling convention per se. The shipped
> landing preserves every caller register at the collect depth, so no
> per-site spill and no stack-map table were needed. See the LANDED note
> below (acceptance matrix 1-5 all measured green).
> **G-6b (the root-cause-(1) half) DONE 16/09, trigger still OFF:** gdb-proved
> that with only the frame-current scan, live Strings in EXTERNAL frames (main's
> stack while a helper allocates) were invisible → sweep freed live memory
> (keep corruption, supervisor SIGSEGV 139). Fixed without the trigger: `_start`
> records `kof_main_stack_bottom` (entry rsp) and `kof_gc_mark` scans the whole
> thread stack to it (64MB cap + sp..sp+4096 fallback preserved for asm harness
> without `_start`); guard `NativeX86GcMarkScopeTest` 3/3 (Q0 red on the old
> mark). keep/supervisor went green even WITH the trigger; the remaining red is
> exactly cause (2) (`toFloat` path holds the live arg String in a caller-saved
> register at the `kof_alloc` call-site) → the trigger stays OFF (FP parity is
> freeze rule 5) until (a) lands.
>
> **LANDED 19/09 — shipped design (NOT (a) spill-per-live-ref, and (b) never
> needed):** the §260 audit proved cause-(2) was an ARTIFACT of the 16/09
> ad-hoc trigger block (incomplete register preservation around
> `collect_now`+search restart) plus a latent parser bug (r8/r9 leak, fixed
> `e667791f`). The landing therefore does the sound minimal thing at the
> COLLECTOR side, no per-site backend changes: `.Lkof_alloc_maybe_gc`
> (RuntimeMemory) fires `call kof_gc_collect_now` exactly ONCE per program
> (flag slot `8(%rsp)`), gated on `kof_spawn_count==0`, and restarts the
> free-list search from a NULL cursor (the "temporario solto" hazard that
> killed the 16/09 attempt is structurally gone); `kof_gc_collect_now`
> (RuntimeGc) blanket-spills ALL 15 GPRs around mark+sweep, so every
> call-site live reference IS on the stack the conservative mark scans
> (false-positive ints only over-retain — try_mark validates alignment +
> heap range + gc-list). `incq kof_spawn_count` moved to the ENTRY of
> `kof_spawn_handle_new` (it sat after `pthread_create`, leaving a window
> where a worker's first alloc could fire the trigger while only the
> un-scanned worker stack held its live result-box — measured:
> `spawnWorkerThrowIsolated*` lost `s1=42`→`0` before the hoist). Counter is
> CUMULATIVE (no decq): after any spawn begins, auto-collect stays off
> forever and the program behaves EXACTLY as before (mmap growth) — the
> worker-stack scan is the catalogued NEXT face, never silent.
> Acceptance matrix — all 5 measured green: (1) `KofGcE2ETest.gcAutoCollect
> FitsUnderMemoryCap` green (200k×`"s"+i` under `ulimit -v 256M`: exit 0 —
> §260(1) as an IN-REPO guard, was a one-off script); (2) the two §260 repros
> green (`KofStringParseTest` 6/8+2skip clean, `KofSupervisorE2ETest` 16/16 —
> no 139); (3) full suite **2348/0F/0E + 183 skips** — CORRECTED 19/09: the recorded
> "incl. cross under qemu" was WRONG (this host has no cross binutils; the
> ~183 cross tests SKIP here; CI `cross-native` is the referee) — trigger is
> x86-only, cross untouched anyway; (4) `ArtifactSizeTest.helloX86`
> re-baselined 44→**84 syms WITH CAUSE documented in the constant's comment**
> (collector link is the point of the feature; precedent riscv G-4 18→24) —
> BYTES stayed inside the +5% gate (37.320B baseline held, the feared +19.7%
> did not reproduce with the shipped form); (5) MT = old behavior + this
> face catalogued.
> - **(b) full stack-map / spill-per-live-ref:** NOT executed — measured
>   unnecessary for the main-only contract; they return as the required
>   machinery ONLY if the worker-stack-scan face (auto-collect with live
>   threads) is ever scheduled.
Each step: commit with the complete cross suite green + DOING.md on the line.
> Do NOT mix with S-5-x86/root_end (bugfix queue). G-0/G-1/G-2 move ahead
> without root_end; **G-3 also advanced** (emits its own riscv `.L`-local
> markers — did NOT need the x86 `kof_heap_root_end` of S-5); G-4 (sweep+
> collect) is next and does not depend on it either.
>
> **Beyond the GC (promoted to development 22/09):** the maintainer directive of
> 15/09 ("all native code must also talk directly to barebones — bootable code
> for microcontrollers, legacy and UEFI with Kof") is decomposed in
> `docs/PLAN-BAREMETAL-BOOT.md` (faces
> B-0…B-6: `kof_plat_*` HAL seam + freestanding profile + UEFI/BIOS/MCU + x86_64
> ring0/ring1) — **IN DEVELOPMENT** since 22/09 (`D-BAREMETAL-BOOT`, maintainer
> order). The MCU face depends on the collector (G-4/G-5) above.
>
> **Status:** `IN DEVELOPMENT (partial)` — **riscv64 + aarch64 with complete core (03/09)**: classes/arrays/List/strings/instanceof/switch/try-catch/FP/recursion in pure asm on both; advanced parity pending *(see re-audit 12/09 above — much of what was "pending" already runs under qemu; what remains has an honest gap code)*.
> **Version:** 0.2.6-beta · **Date:** 2026-09-03
> **Gap:** `NATIVE002` (riscv64 core ✅ 02/09; aarch64 core ✅ 03/09 via riscv→aarch64 translation; total x86 parity — JSON/DB/HTTP/concurrency/UI/net — pending on both).
> **Progress 03/09:** cross toolchain + qemu + **riscv64 + aarch64 codegen** (stack machine,
> `sp`=operands/`s11`/`x29`=frame pointer, model identical to x86_64) + **pure asm runtime** —
> `NativeRiscv64E2ETest 13/13` (`qemu-riscv64`) + `NativeAarch64E2ETest 13/13` (`qemu-aarch64`): println(String/Int), `var`, `if/else`,
> arithmetic/comparisons, **classes (virtual dispatch/fields/methods), arrays, List,
> switch, try/catch/throw, pattern matching (`switch String s`/`instanceof`/`as`),
> String methods, recursion**. See §2.3.
> **Decision (02/09):** runtime per arch **in pure assembly**, in the same style as x86_64
> (`NativeRuntime.generateRuntimeAssembly`) — **without C** ("Kof is Kof"; `kof-c-compiler`
> is another tool, not a runtime). The C compiled with cross gcc that was used on
> 02/09 as ABI validation was discarded: riscv64/aarch64 now emit pure asm
> runtime (bump allocator + raw syscalls `write`/`exit`, no PLT/libc) and link statically via `ld`, identical to the x86_64 model (no libc dependency).
> **Scope:** expand the `NativeBackend` (today `x86_64` in pure asm) to
> `riscv64` and `aarch64` Linux, preserving `frontend → Kof IR → backend` and
> `JVM/Native/JS` parity. This doc lives in `docs/` (not in `docs/future/`)
> because **there is already code in development** — it documents the real state and
> how to finish it.

## 1. Objective

Take the `NativeBackend` from single `x86_64` to multi-arch Linux without breaking
`KofPatternMatchingTest` 10/10 (`switch String s` / `instanceof` / `as` /
`checkcast`) and the `NativeE2ETest` suite.

It does not include macOS/Windows, advanced GC or complete native `kof.web` (see
"out of scope").

## 2. Real State (audit 01/09)

> **Rule of this folder:** `docs/` documents what **is in development**;
> `docs/future/` only what **is a future plan** (zero code). This item already has
> code, which is why it is here.

### 2.1 What IS ALREADY DONE (plumbing)

| Piece | State | Where |
|------|--------|------|
| Enum `Target.NATIVE_RISCV64` / `NATIVE_AARCH64` | ✅ | `Target.java` (values distinct from `NATIVE`; `NATIVE` remains = `x86_64`) |
| `Target.isNative()` covers the 3 natives | ✅ | `Target.java` |
| `Target.nativeArch()` → `x86_64`/`riscv64`/`aarch64` | ✅ | `Target.java` |
| CLI `native.risc`/`native.riscv64`/`native.riscv` → `NATIVE_RISCV64` | ✅ | `KofCliSupport.java:91` |
| CLI `native.arm`/`native.aarch64`/`native.aarch` → `NATIVE_AARCH64` | ✅ | `KofCliSupport.java:92` |
| `kof build`/`run` accept `native.risc`/`native.arm` | ✅ | `status.md:13-14` |
| Dispatch `emit()` → `emitRiscv`/`emitAarch64` | ✅ | `NativeBackend.java:210-215` |
| Cross toolchain invoked (as/ld + dynamic-linker + `-lc`) | ✅ | `NativeBackend.emitRiscv`/`emitAarch64` |
| Graceful fallback without toolchain (`keeping asm`) | ✅ | idem (try/catch `IOException`) |

**Practical consequence:** `kof build --target native.risc` **compiles and generates a
binary** (a stub that exits with `0`) — the toolchain/cross-as/ld pipeline already
works end to end.

### 2.2 What is NOT DONE YET (codegen — the real gap `NATIVE002`)

| Piece | State | Detail |
|------|--------|---------|
| **Real riscv64 lowering (core)** | ✅ complete 02/09 | `emitRiscv` emits the IR in asm: stack machine (`sp`=operand stack, `s11`=frame pointer, `ra`/`s11` saved in the frame — model identical to x86_64) + `.macro pop`; all core ops: literal/local/field/binary (int+FP+bitwise)/unary/condjump/jump/label/call (println/print/valueOf/String methods/collections/constructor/vtable virtual/FUNCTION/STATIC)/new_object/dup/pop/checkcast/instanceof/arrays/throw/try/catch/return. `NativeRiscv64E2ETest 13/13` |
| **Real aarch64 lowering (core)** | ✅ complete 03/09 | `emitAarch64` = **line-by-line translation of riscv64** (same model/lowering, ARMv8-A ISA: `sp`=stack/`x29`=frame pointer, `x30`/`x29` saved, `.macro pop` → `ldr`/`add`, `sp` already 16-aligned in `_start`, `str sp` via temp `x17`). `translateRiscvToAarch64` covers int+FP (`slt`/`sle`/`seqz`/`snez`/`sext.w`/`fcvt`/`fmv`/`fadd`/`feq`…), `andi`/`ori` via `movk x17`, `sd sp` via `mov x17,sp`. `NativeAarch64E2ETest 13/13` (`qemu-aarch64`) |
| Ops outside the riscv64/aarch64 core (JSON/DB/HTTP/concurrency/UI/net) | ❌ diagnostic `NATIVE002` | unknown ops emit the comment `# NATIVE002: op outside the happy path` (never a silent binary) |
| The 18 real `emit*` methods (x86_64) | ✅ | `emitBinary`/`emitOperation`/`emitMethod`/`emitConditionalJump`/vcall… — the complete path remains only on x86_64 |
| Extraction of `NativeBase` (common layout/`kof_alloc`/mangle) | ❌ does not exist | `NativeBackend` is still monolithic x86_64 (riscv/aarch64 reuse the same lowering via translation) |
| Runtime per arch (asm) | ✅ riscv64 + aarch64 core | `kof_alloc`(bump)/`kof_memcpy`/strings (literal/concat/equals/charAt/substring/contains/startsWith/endsWith/indexOf/toInt/length)/int-long-bool→string/print/objects (`init_object`/`instanceof`/super_table/vtables)/arrays (alloc/get/set/length+bounds)/List (new/add/get/set/size/contains/grow)/exceptions (`throw`/exc_chain/`null_error`/`bounds_error`) in **pure asm** riscv64 **and** aarch64 (raw syscalls, no libc; aarch64 via `translateRiscvToAarch64` — `adrp`+`add :lo12:`, `svc #0`, `and sp` skip, `str sp` via `x17`); `qemu-riscv64`/`qemu-aarch64` (see §2.3). |
| E2E `qemu` tests (aarch64/riscv64) | ✅ | `NativeRiscv64E2ETest` 42/42 + `NativeAarch64E2ETest` 42/42 (84 cross tests, measured by @Test + surefire 13/09) |
| CI with cross toolchains | ✅ exists (13/09) | job `cross-native` in `.github/workflows/ci.yml` (installs binutils-riscv64/aarch64 + qemu-user-static and runs the 2 suites; proved `success` in run 34732932745) |
| `backend-parity.md` columns per arch | ⚠️ partial | delta cited, separate `NATIVE_X86_64/AARCH64/RISCV64` columns pending |

**Practical consequence (SUPERSEDED — snapshot of 01/09):** it was valid for the original
plumbing stub; today (re-audit 12/09 at the top) riscv/aarch **execute
the logic** under qemu — 42+42 cross E2E tests, including real programs with
`println`/`instanceof`/`switch`/Map/Set/higher-order byte-identical to the JVM.
What remains honest in this table: `NativeBase` not extracted, per-arch columns
in `backend-parity.md` not separated, and the faces of ops outside the core
(JSON/DB/UI per specific arch).

### 2.3 Runtime in pure assembly per arch (decision 02/09)

**There is no C runtime in Kof.** The x86_64 native is pure asm end to end: the
runtime (`kof_alloc`, `kof_string_*`, `kof_instanceof`, …) is emitted in
assembly by `NativeRuntime.generateRuntimeAssembly()` and linked with
`ld -dynamic-linker /lib64/ld-linux-x86-64.so.2 -lc` — libc enters via PLT
(`printf`/`snprintf`), without compiled C. (The `kof-c-compiler` module is another
tool — reimplementation of sectorC — and is **not** a runtime.)

Decision for riscv64/aarch64: **same path** — runtime emitted in pure
asm per arch + `ld -dynamic-linker /lib/ld-linux-<arch>.so.1 -lc`. A C
compiled with cross gcc was used briefly (02/09) only to validate the
ABI/static linking on qemu; it was discarded from the architecture.

Installed toolchain (02/09, via `sudo apt`):
`binutils-riscv64-linux-gnu`, `binutils-aarch64-linux-gnu`, `qemu-user`,
`gcc-riscv64-linux-gnu`/`gcc-aarch64-linux-gnu` (debug),
`libc6-riscv64-cross`, `libc6-arm64-cross`.

Target pipeline (`emitRiscv`/`emitAarch64`):
```
Main.s  (program: kof_main + .data/.rodata sections)
      + riscv64/aarch64 asm runtime (emitted by NativeBackend)
   └─ <arch>-as → <arch>-ld -dynamic-linker /lib/ld-linux-<arch>.so.1 -lc
   └─ qemu-<arch> → expected output (exit 0)
```

**🔗 Dynamic link ON DEMAND (link-by-use) — DONE 15/09 (maintainer directive
"liga dinamicamente"):** the cross link *was* static (pure asm, no libc) even
though the 02/09 decision above always said dynamic. `NativeCrossLink` implements
the realignment: the binary stays **static** while the *pruned* runtime calls no
libc symbol; the moment a libc-dependent capability enters (double→string/FLT001
via `snprintf`/`strtod`, `kof.db` via `.so`, …) `NativeArchEmitter` switches to
`<arch>-ld --allow-shlib-undefined [--no-relax riscv] --sysroot=<s> -dynamic-linker
/lib/ld-linux-<arch>.so.1 -o <bin> <obj> -lc`. This preserves the portability of
the current 84 cross binaries (nothing changes without a libc consumer) and
unblocks the libc gaps on demand. `--allow-shlib-undefined` is required (the
sysroot `libc.so.6` references `GLIBC_PRIVATE` loader symbols; the runtime
resolves them). Sysroot resolution: `KOF_CROSS_SYSROOT` env → system install
(`/usr/<arch>-linux-gnu`, no `--sysroot`) → `/tmp/opencode/x` (this host) →
none (stays static + stderr, R6). Proven by `NativeCrossDynamicLinkTest` (5/5,
riscv64 **and** aarch64 under qemu: `snprintf`+`write` resolved at runtime; the
static-link sabotage of the same harness fails with undefined `snprintf`). The
first production consumer landed 15/09: `RuntimeDtoa` ported to the cross
runtime as slice `RtB45` (`kof_dtoa_format`/`kof_double_to_string`/
`kof_float_to_string`), closing **FLT001** — proven by `NativeRiscvDtoaTest`
(JVM oracle table on riscv64 **and** aarch64) plus the `nativeValueOfDoubleFloat`
E2E on both arches. aarch64 inherits automatically once the translator maps the
ABI aliases `fa0..fa7` → `d0..d7`.

Runtime details for riscv64/aarch64 (inc-0 02/09 + 03/09):
- allocation: **bump allocator + free-list** in `.bss` (no `mmap` — avoids
  problems with static qemu; x86_64 uses `mmap`+free-list, and riscv64/aarch64
  follow the model). G-1 (15/09) added the x86-style free-list + `kof_free` +
  `kof_memstats`; G-4 (15/09) closed the loop: `kof_gc_collect` runs at
  `kof_alloc` entry (tick 4096) and `kof_gc_sweep` feeds the free-list with the
  dead, so a long alloc loop recycles instead of exhausting the `.bss`.
- strings: layout **identical to x86_64** — `[typeId@0 i32][super@4 i32]
  [vtable@8 ptr][len@16 i32][data@24 …]` (`KOF_STRING_TYPE_ID=1`).
- output: raw syscall `write(1, …)` (`a7=64` riscv / `x8=64` arm) + `exit` (`a7/x8=93`) — **static** binary, no libc/PLT.
- aarch64: **mechanical translation** of the riscv64 runtime (`riscv2arm.py` validated + `translateRiscvToAarch64` in `NativeAarch64Translator.java:16`): `la`→`adrp`+`add :lo12:`, `ecall`→`svc #0`, `and sp` skip (sp already 16-aligned), `str sp` via `mov x17,sp`, `andi -16` via `movk x17`+`and`, `rem`→`sdiv`+`msub`, `slt/sle`→`cmp`+`cset`, FP `fcvt`→`scvtf`/`fmv`→`fmov`/`fadd`→`fadd`/`feq`→`fcmp`+`cset`.
- validation: `NativeRiscv64E2ETest 13/13` via `qemu-riscv64` + `NativeAarch64E2ETest 13/13` via `qemu-aarch64` (complete core).

What **remained** for the next increments:
- riscv64 + aarch64: Map/Set, higher-order (map/filter/reduce), JSON/DB/HTTP/concurrency/
  UI/net — total parity with x86_64 (same gap on both; today diagnostic `NATIVE002`).

## 3. Architecture (target)

> **Note:** the real implementation diverged from the original sketch (which proposed
> renaming to `NATIVE_X86_64` + `--arch` flag). The decision adopted was **distinct
> enum values** (`NATIVE` = x86_64, `NATIVE_RISCV64`, `NATIVE_AARCH64`) +
> **target name in the CLI** (`native.risc`/`native.arm`) — without the `--arch` flag and
> without renaming `NATIVE` (keeps compat). It follows the real decision.

```
Target enum:
  JVM, NATIVE (=x86_64), NATIVE_RISCV64, NATIVE_AARCH64, JS, ANDROID

IRModule → NativeBackend.emit (select by target):
  NATIVE          → x86_64 lowering (complete, 18 emit*)   [DONE]
  NATIVE_RISCV64  → emitRiscv   (complete core 02/09, 13/13) [DONE]
  NATIVE_AARCH64  → emitAarch64 (complete core 03/09, 13/13 via translation) [DONE]
  → (goal) extract NativeBase: ClassLayout, kof_alloc, mangle, resolveFieldOffset
```

`kof build --target native.risc|native.arm` (already works in dispatch).

## 4. Per-Arch Mapping (reference for the lowering)

| Aspect | x86_64 (current) | AArch64 | RISC-V 64 |
|---------|----------------|---------|-----------|
| **Assembler** | `as` GNU | `aarch64-linux-gnu-as` | `riscv64-linux-gnu-as` |
| **Linker** | `ld -dynamic-linker /lib64/ld-linux-x86-64.so.2 -lc` (x86_64 uses PLT/libc) | `aarch64-linux-gnu-ld` **static** (raw syscalls, no `-lc`) | `riscv64-linux-gnu-ld` **static** (raw syscalls, no `-lc`) |
| **Regs args** | `rdi rsi rdx rcx r8 r9` | `x0 x1 x2 x3 x4 x5` | `a0 a1 a2 a3 a4 a5` |
| **Regs temp** | `rax rcx rbx r10` | `x9 x10 x11 x12` | `t0 t1 t2 t3` |
| **Ret** | `rax` | `x0` | `a0` |
| **Stack** | `pushq %rax` | `str x0,[sp,#-16]!` | `addi sp,-16; sd a0,0(sp)` |
| **Call** | `call sym` | `bl sym` | `call sym`/`jal` |
| **Vcall** | `mov 8(%rax),%rbx; add $idx*8,%rbx; mov (%rbx),%rbx; call *%rbx` | `ldr x9,[x0,#8]; add x9,x9,#idx*8; ldr x9,[x9]; blr x9` | `ld t0,8(a0); addi t0,idx*8; ld t0,0(t0); jalr t0` |
| **Cmp/Jmp** | `cmpq %rax,%rcx; je L; jmp M` | `cmp x1,x0; b.eq L; b M` | `sub t0,a0,a1; beqz t0,L; j M` |
| **String header** | `24B [typeId@0][vtable@8][len@16]` | same | same |
| **Syscall exit** | `mov $60,%rax; xor %rdi,%rdi; syscall` | `mov x8,#93; mov x0,#0; svc #0` | `li a7,93; li a0,0; ecall` |

`kof_alloc`/`kof_instanceof`/`kof_string_*` per arch with `KOF_STRING_TYPE_ID=1`
constant.

## 5. How to Finish (step by step — reflects the plumbing that already exists)

> The plumbing (enum + CLI + dispatch + toolchain) **is already ready**. What is
> missing is the codegen. Incremental order, without breaking `x86_64`:

1. **Extract `NativeBase`** — move to a common class/interface:
   `getLayoutForType`/`sanitize`/`mangle`/`resolveFieldOffset`/`collectStrings`
   (today in `NativeBackend`). `NativeBackend` (x86_64) inherits and stays the same.
   → validate `mvn test -Dtest=CompilerDriverTest` (no `emit` changes).
   *Depends on: nothing. Does not change the x86_64 binary.*

2. **Runtime per arch** — move `kof_alloc`/`kof_instanceof`/`kof_string_*`
   to asm per arch (today inline in x86_64 `NativeRuntime`); the `emit` of each
   target includes the correct `.s` section. *Depends on 1.*

3. **Minimal `Riscv64Backend`** — replace the `emitRiscv` stub with real lowering
   of the happy path: `String`/`println`/`instanceof String` + `switch String s`
   + `checkcast` no-op, using the mappings of table §4.
   → `qemu-riscv64` running `hello` (test `assume` if `qemu`/`riscv64-as`
   are absent, like `NativeE2ETest`). *Depends on 1,2.*

4. **Minimal `Aarch64Backend`** — idem for aarch64 (`qemu-aarch64`). *Depends on 1,2.*

5. **Collections + classes** — `kof_list_*`/`kof_map_*`/`kof_set_*` and
   `kof_instanceof` for user classes (the `Dummy` used in
   `KofPatternMatchingTest`). *Depends on 3,4.*

6. **Multi-arch E2E tests** — `NativeRiscv64E2ETest` + `NativeAarch64E2ETest`
   (`@Tag("slow")`, `assume` for absent `qemu`+cross-as) running the same source
   that `KofPatternMatchingTest` runs on x86_64/JS. *Depends on 5.*

7. **CI** — `x86_64` toolchains always; `aarch64`/`riscv64` with
   `if: cross-available` (do not break the pipeline when the toolchain is missing).
   *Depends on 6.*

8. **Docs** — `backend-parity.md`: separate columns
   `NATIVE_X86_64`/`AARCH64`/`RISCV64`; remove `NATIVE002` when 6 is green.
   *Depends on 6.*

**Definition of done:** `var x:Object="hello"; switch(x){case String s: println(s)}`
compiles and runs **identical** on `x86_64`, `aarch64 (qemu)`, `riscv64 (qemu)` and
`JS` (`typeof==="string"`); `KofPatternMatchingTest` 10/10 per arch.

## 6. Risks and Mitigation

- **16-byte Stack ABI** (ARM/RISC-V require aligned `sp`) → use 16-byte
  `str/ld` pairs.
- **RIP vs PC-relative reloc**: x64 `leaq sym(%rip)` → ARM `adrp`+`add` /
  RISC-V `auipc`+`ld`.
- **Cross toolchain absent** → `assume` skip, do not fail `mvn test`.
- **QEMU slow** → `NativeE2ETest` only fast x86_64; aarch64/riscv64 in
  `@Tag("slow")`.
- **Silent divergence**: the current stub "passes" by generating a binary → ensure
  the `NATIVE002` gap is a **clear diagnostic** (not a binary that silences the
  logic) until the lowering exists.

## 7. Out of Scope (stay in `docs/future/` / other docs)

- Advanced `GC` mark-sweep, `float/double` on Native (`F2D`), native `kof.web`
  `listen`, `macOS` Mach-O / `Windows` PE.

  **`macOS` Mach-O is IN PROGRESS (issue #1135, `D-NATIVE-MACOS` — arm64 + x86-64).**
  The `kof_plat_*` seam (the 21 named platform functions) is the migration
  surface, and it is now RATCHETED: `scripts/check_macos_seam.sh` measures the
  system calls that still bypass the seam (x86-64 `syscall` 180 out-of-seam of
  203; riscv64 `ecall` 168 out-of-seam of 184), the ELF TLS sites
  (`%fs:/@tpoff`, 24) and the `futex` sites (15 — macOS uses
  `__ulock`/`os_unfair_lock`), and **fails the build if any of those numbers
  grows** (the baseline is `scripts/macos-seam-baseline.txt`; diminishing is
  always green; `--update-baseline` regenerates it; `--selftest` proves the
  gate still distinguishes equal/growth/improvement). The stages M-1..M-8
  (Mach-O emitter → libSystem seam → allocator/GC → exceptions → concurrency →
  …) consume these numbers as the BEFORE; M-7 needs a macOS runner.
  **M-1 LANDED 21/11 (#1135, D-NATIVE-MACOS):** the macOS target opens as a
  PROFILE (`NativeProfile.MACOS_ARM64`, `--profile macos`), not a new backend
  — the IR, the lowering and the `kof_plat_*` seam are untouched. The stage
  delivers the three faces of the M-1 row: (1) the **Mach-O directive
  emitter** (`nat/NativeMachO.java` — a textual pass over the whole assembly:
  the ELF-only `.type`/`.size` are dropped, the sections become
  `__TEXT,__text`/`__DATA,__data`/`__DATA,__bss`/`__TEXT,__const`, and the
  globals AND their references take the Mach-O `_` prefix — the mnemonic and
  the registers are never touched); (2) the **link line**
  (`NativeAssembler.macosLinkArgs` — `ld -lSystem -arch arm64` plus
  `-syslibroot <sdk>` when `KOF_MACOS_SDK_PATH` is set; no ELF
  `-dynamic-linker`, no GNU `-lc`); (3) the **honest refusal** on a host
  without the macOS toolchain (`NATIVE004` — this Linux fleet has the GNU
  `as`/`ld`, which do not speak Mach-O; the runner that proves the link is
  the M-7 stage). The proof of the stage is STRUCTURAL on this fleet (the
  translated text + the link line), exactly as the plan states; the `_main`
  entry and the libSystem seam bodies are the M-2 row.
  **M-1 CORRECTED 22/11 (#1135 — the M-1 emitter was BROKEN against the real
  assembly; measured, not assumed):** the M-1 proof was six small text tests
  (~10 lines each). The **real** assembly the backend emits is the whole
  runtime — **132 KB** — and against THAT text the M-1 emitter had five real
  defects, all found by running the **real Mach-O assembler** (the clang 18,
  provisioned by `scripts/provision-macho-toolchain.sh` →
  `~/.local/share/kof-macho`): (1) it **hung** — the operand scan restarted at
  the `%` of a REGISTER without consuming it, so every line with a register
  (`pushq %rbx`) looped forever: a real macOS compile would never have
  finished; (2) the **immediates were corrupted** (`movq $1` → `movq _$1`;
  the clang: "invalid operand for instruction"); (3) the **hex literals were
  corrupted** (`0x4f0c…` → `0_x4f0c…`; "unexpected token"); (4) the
  **mnemonic after a prefix** was prefixed (`lock cmpxchg` → `lock _cmpxchg`;
  "invalid instruction mnemonic"); (5) the **data reference** (`.quad
  Pair_toString`, the method table) took no prefix — the symbol would have
  been undefined. The emitter now scans TOKEN by token (the mnemonic and its
  prefixes, the registers, the immediates, the numbers, the strings and the
  comments are all copied verbatim; only the global symbol references take the
  `_` prefix), and the proof is **the real assembler accepting the real
  132 KB** — the whole runtime, minus the two ELF-only faces the macOS still
  lacks. The stage also gained the **named refusal `NATIVE005`** for those
  faces: the raw Linux syscalls (the M-2 row — the `kof_plat_*` seam over
  libSystem) and the ELF local-exec TLS (`%fs:…@tpoff` — the M-4 row) are
  counted in the emitted text and the profile refuses with the diagnostic
  naming both, instead of emitting a binary that fails at run time (R6).
  **M-2 SLICE 1 LANDED 22/11 (#1135 — the `kof_plat_*` seam over libSystem:
  the write/exit family; and the link line names the architecture of the
  EMITTER):** the macOS profile emitted the **host** text, and the host text
  speaks the raw Linux syscall ABI — the Darwin has no such thing, so a macOS
  binary could never have run. MEASURED on the real hello (the same 132 KB the
  M-1 correction proved against the real assembler): the **9** raw syscall
  sites are owned by `kof_plat_write`, `kof_plat_writev`, `kof_plat_exit`,
  `kof_plat_exit_group`, `kof_plat_thread_id`, `kof_plat_sync` and three
  `mmap` grows in the allocator (`.Lgrow_try`). THE FIRST FAMILY MIGRATED is
  write/exit: on the macOS profile the seam calls the **libSystem**
  (`call write`, `call writev`, `call exit` — the same SysV argument
  registers as the Linux syscall, `%rdi/%rsi/%rdx`), with the proven
  stack-alignment shape (`pushq %r15; movq %rsp, %r15; andq $-16, %rsp;
  call …; subq %rsp, %r15; addq %r15, %rsp; popq %r15`) because the libc
  uses SSE and the ABI wants `%rsp ≡ 0` at the call site. The Darwin has no
  `exit_group`, so both exits call `exit` (the process ends either way; the
  difference from the Linux `exit`=thread-only is recorded in the seam). THE
  RATCHET FELL from **9 to 5** raw syscalls: the migrated family is gone and
  what is left is the allocator (M-3) and the concurrency (M-5) — and the
  refusal `NATIVE005` now **names the owners** instead of counting blindly.
  **THE ARCHITECTURE OF THE LINK LINE (a measured contradiction, fixed):**
  the M-1 line said `-arch arm64` while the object the backend emits is
  **x86-64** (the M-1 proof assembled the real 132 KB as
  `x86_64-macos-none`) — a link that fails on the M-7 runner. The
  architecture now follows the **emitter** (`-arch x86_64`), and the profile
  constant lost its architecture claim (`NativeProfile.MACOS`, was
  `MACOS_ARM64`): a profile that names an architecture it does not emit is a
  lie. The **Apple silicon face (arm64) is the next row of #1135** — it
  needs the cross aarch64 emitter and its own Mach-O proof; on Apple silicon
  the x86-64 face runs under Rosetta 2. **THE DETECTOR WAS BLIND ON TWO
  FACES:** `NATIVE005` counted only the x86-64 `syscall` — on the aarch64
  (`svc #0`) and riscv64 (`ecall`) faces the refusal was silent; it now sees
  the three. **PROOF (executed):** `NativeMacOSSeamE2ETest` **8/8** —
  RED-first **6/6 failures** on the old code (the raw syscall inside the
  seam, the ratchet still at 9, the missing `_write`/`_exit` symbols, the
  `-arch arm64` link line, the architecture claim in the profile name, the
  blind detector on `ecall`) and GREEN after; the **real Mach-O assembler
  accepts the profile text** with the libSystem bodies (the object carries
  `_write`/`_exit` as undefined externals — what the libSystem link
  resolves); `NativeMacOSProfileE2ETest` 11/11; the native battery **810 run /
  0F / 0E / 81 skipped** (named environment skips); the gates rc=0.
  **M-2 SLICE 2 LANDED 22/11 (#1135 — the time/random/io families of the seam
  over libSystem, and the Darwin clock ids are the DARWIN ones):** the second
  batch of the seam now speaks the libSystem too, and one of its bodies would
  have been silently WRONG if the Linux constant had been copied. MEASURED on
  a real program (`time.sleep` + `time.now` + `random.hex(8)` — the fatias
  those faces pull): the raw Linux syscalls fell **20 → 16**, and the four
  families that left the Linux ABI are `kof_plat_time`, `kof_plat_time_mono`,
  `kof_plat_sleep` and `kof_plat_random` (plus `kof_plat_read`/`kof_plat_close`
  in the io family). **THE CLOCK IDS ARE THE DARWIN ONES (measured in the
  macOS SDK headers that the provisioned toolchain ships):**
  `CLOCK_REALTIME = 0` and **`CLOCK_MONOTONIC = 6`** — the Linux value is 1,
  which on Darwin is not the monotonic clock at all. The `struct timespec` of
  the Darwin has the SAME layout as the Linux (`tv_sec` at 0, `tv_nsec` at 8),
  so the runtime that reads `0(%rsp)`/`8(%rsp)` stays right. **THE RANDOM
  FAMILY USES THE DARWIN CSPRNG:** `getentropy` does **not exist** on Darwin
  (measured — it is absent from the SDK headers) and it caps at 256 bytes per
  call, which `random.hex(n)` would break; the body uses
  `arc4random_buf(buf, len)` (10.7+, the Darwin's own CSPRNG, no size cap)
  and returns the requested length, because the seam contract is
  `kof_plat_random(buf, len) -> n` with `n >= 0` = bytes written. The io
  family (`read`/`close`) migrated mechanically — the same SysV registers.
  **THE BODIES MOVED TO THEIR OWN CLASS** (`runtime/RuntimePlatMacos.java` —
  the same pattern as `RuntimeBios`/`RuntimeUefi`/`RuntimeBareRandom`), and
  `RuntimePlat` delegates per family. **WHAT IS STILL LINUX (measured on that
  program):** the 16 remaining raw syscalls are `kof_plat_thread_id` and
  `kof_plat_sync` (the concurrency face — M-5), the allocator's `.Lgrow_try`
  (M-3), and the runtime's OWN io (`.Lkof_read_line_loop`, `kof_read_file`,
  `kof_write_file`) plus `kof_sec_secret_get` — those BYPASS the seam, and
  routing them through it is the M-6 row. **PROOF (executed):**
  `NativeMacOSSeamE2ETest` **12/12** — RED-first **4 failures** on the old
  code (the raw syscall in the time family, the Linux clock id, the io family
  still on `syscall`, the missing `_clock_gettime`/`_arc4random_buf` symbols)
  and GREEN after; the **real Mach-O assembler accepts the time/random
  bodies** (the object carries `_clock_gettime` and `_arc4random_buf` as
  undefined externals); `NativeMacOSProfileE2ETest` 11/11; the native battery
  **814 run / 0F / 0E / 81 skipped**; the gates rc=0.
  **M-3 SLICE LANDED 22/11 (the allocator over the libSystem) — the
  `kof_plat_heap_grow` (the arena's 4 GiB → 64 MiB descent) now calls
  `mmap`/`munmap` from the libSystem, and the Darwin's mmap is NOT the Linux
  mmap in THREE points, all MEASURED in the SDK headers: (1) the 4th flag
  goes in `%rcx` (the SysV ABI — the Linux syscall put it in `%r10`); (2) the
  flags are DIFFERENT — `MAP_PRIVATE|MAP_ANON|MAP_NORESERVE` = `0x1042` on the
  Darwin vs the Linux `0x4022` (the Linux `MAP_ANONYMOUS` is 0x20 and its
  `MAP_NORESERVE` is 0x4000); (3) the error is `MAP_FAILED` = `-1` exactly
  (the Linux syscall returned a `-errno` in `[-4095,-1]`). The arena logic
  (the descent, the bitmap, the release of the failed bitmap) is the host's
  byte for byte — only the syscall became the libc call, with the proven
  stack-alignment shape. **THE RATCHET:** the raw Linux syscalls of the real
  hello fell **5 → 2** — what is left of the seam's x86-64 face is the
  concurrency (`kof_plat_thread_id`, `kof_plat_sync` — the M-5 row). **PROOF
  (executed):** `NativeMacOSAllocatorE2ETest` **5/5** — RED-first **5
  failures** on the old code (the body still on `syscall`, the Linux flags in
  `%r10`, the Linux `-errno` check, the ratchet still at 5, the missing
  `_mmap`/`_munmap` symbols) and GREEN after; the **real Mach-O assembler
  accepts the allocator body** (the object carries `_mmap`/`_munmap` as
  undefined externals); `NativeMacOSSeamE2ETest` 12/12;
  `NativeMacOSProfileE2ETest` 11/11; the native battery **819 run / 0F / 0E /
  81 skipped**; the gates rc=0. **THE BOUNDARY (honest):** the profile still
  REFUSES to emit a binary (`NATIVE005`) — the concurrency (M-5), the TLS
  (M-4) and the runtime's own io (M-6) still speak Linux, and the proof that
  a macOS binary RUNS is the M-7 runner.
  **M-6 SLICE 1 LANDED 22/11 (the runtime's own io through the seam) — the
  Native runtime's `read`/`write`/`close` now speak the seam instead of the
  raw Linux syscall, so the macOS profile can read and write through the
  libSystem.** The seam is the ONLY place where the runtime talks to the
  OS, and the io was speaking the Linux syscall ABI directly (the gate 2
  counted it as out-of-seam debt). 16 call sites moved
  (`RuntimeIo2`, `RuntimeIo3`, `RuntimeTime`: the stdin read, the file
  read/write, the append, the byte ranges). The host behaviour is
  byte-identical — the seam's host bodies ARE the same syscalls with the
  same registers — and the macOS profile now reaches the libc `read`/
  `write`/`close`. **THE `fstat` STAYS RAW ON PURPOSE (measured):** the
  syscall numbers are `0=read`, `1=write`, `3=close`, **`5=fstat`** — and
  the `struct stat` of the Darwin has a DIFFERENT layout than the Linux
  one, so the stat family is the NEXT M-6 row (its own seam body), not a
  read in disguise. (The first pass of this slice mapped the `5` to the
  read and the io suite caught it — 4 RED — before anything shipped.)
  **THE RATCHET:** the out-of-seam x86-64 count fell **180 → 164** and the
  baseline was regenerated deliberately after the improvement (the gate's
  documented flow; the selftest is 3/3). **PROOF (executed):**
  `NativeIoSeamE2ETest` **2/2** — RED-first **2 failures** on the old code
  (the io does not go through the seam) and GREEN after; the io family
  **92 run / 0F / 0E / 9 skipped** (`IoE2ETest` 26/0); the native battery
  **829 run / 0F / 0E / 82 skipped**; the gates rc=0.
  **THE MEASUREMENT FOR THE NEXT ROW (M-4, the TLS):** the Mach-O thread
  local access was read off the REAL compiler (the provisioned clang 18):
  `movq _x@TLVP(%rip), %rdi; callq *(%rdi); movq (%rax), %reg` plus the
  `__DATA,__thread_vars` descriptor (`__tlv_bootstrap`, 0, the init
  slot) — and the runtime's exception chain is ONE variable
  (`kof_exc_chain`) read/written at 22 sites (9 loads, 13 stores). The
  register audit already paid one dividend: at the store sites the
  `%rdi`/`%rax` hold LIVE values (the `String` argument, the result), so
  a naive seam call would clobber them — the M-4 bodies must preserve the
  caller-saved registers (the seam get/set shape) or the sites must be
  rewritten with the value in a register they can spare.
  **M-4 SLICE 1 LANDED 22/11 (the TLS through the seam — the chain's LOADS;
  and the macOS face is a pthread key, a PUBLIC API):** the runtime's
  exception chain (`kof_exc_chain`) got a get/set seam pair with a
  TRANSPARENT contract — the get returns the value in `%rax` and preserves
  every other register; the set takes `%rdi` and preserves everything
  (including `%rax`, because `pthread_setspecific` returns an int the caller
  does not expect). The **9 LOAD sites** moved (the parse-or-default family,
  the GC, the DB, the concurrency); the **13 STORE sites** are the next
  slice — the register audit measured that `%rdi`/`%rax` hold LIVE values
  there (the `String` argument, the result), so a naive seam call would
  clobber them. The **macOS face** uses `pthread_key_create`/
  `pthread_getspecific`/`pthread_setspecific` (measured in the SDK's
  pthread.h), with the key created at the **STARTUP** (`kof_plat_tls_init`,
  single-thread — no creation race). The alternative measured (the Mach-O
  TLV: `movq _x@TLVP(%rip), %rdi; callq *(%rdi)` + the
  `__DATA,__thread_vars` descriptor) was REJECTED: it would force the
  translator to rewrite every access and emit the descriptor (the `$` in
  the symbol names). **A LATENT BUG FIXED ON THE WAY:** the entry left the
  `main(String[] args)` array in `%rdi` and then called the thread-id seam —
  on macOS (a libc call) that clobbers `%rdi`, so the args would arrive
  garbage; the entry now re-materializes `%rdi` from the callee-saved `%rbx`
  right before the main call. **THE RATCHET:** the TLS sites fell **24 →
  17** (the baseline regenerated after the improvement). **PROOF
  (executed):** `NativeMacOSTlsE2ETest` **3/3** — RED-first **3 failures**
  (the seam pair missing; the macOS bodies missing; the `_pthread_*` symbols
  missing) and GREEN after; the native + exception battery **946 run / 0F /
  0E / 80 skipped**; the gates rc=0. **THE NEXT SLICE (M-4):** the 13
  stores (the value must reach a register the site can spare) + the
  emitter's try/catch machinery (2 sites inside the compiled method) — then
  the hello's last TLS face is gone and the `NATIVE005` refusal goes silent.
  **M-4 SLICE 2 LANDED 22/11 — THE TLS MIGRATION IS COMPLETE: the macOS
  profile has NO ELF-only face left, and the NATIVE005 refusal goes SILENT
  (the only refusal that remains is NATIVE004 = the missing macOS toolchain,
  the M-7 runner).** The remaining **18 sites** (14 in the runtime + 4 in the
  emitter's try/catch machinery) now go through the seam: the value reaches
  `%rdi` (with `%rdi`/`%rcx` pushed/popped at the site, and the `%rsp` stores
  using `leaq 16(%rsp)` — the original stack pointer after the two pushes), and
  the set body preserves EVERYTHING, so the `movq %rax, %rsp` that follows the
  unlink keeps working (the `%rax` base survives the call). **THE RATCHET:**
  the TLS sites fell **17 → 3** (the 3 are the seam's own Linux body), and the
  baseline was regenerated. **THE MILESTONE TEST:** `theMacosProfileHasNoElfTlsLeft`
  — the macOS profile's emitted text has **no `%fs:` and no `@tpoff`** at all
  (RED on the old code). The two refusal tests now assert the milestone: the
  NATIVE005 is GONE and only the NATIVE004 names the toolchain. **PROOF
  (executed):** the macOS family **40/0F**; the UEFI/Ring families **8/0F** and
  **5/0F** (the suite's mid-run failures were contamination — see the verdict
  record); the Troolean family is **3/0F** (the sibling lane's #1178 ROOT fix
  landed: the type was `Nullable(Nullable(Bool))`, not a design fork); the
  exception + native battery **946/0F**; the gates rc=0. **THE BOUNDARY
  (honest):** the macOS profile now compiles the hello cleanly up to the LINK
  — the link and the RUN need the M-7 runner (a real macos-14 host), and that
  is what NATIVE004 refuses without. **THE NEXT ROWS:** the "stat" family of
  the seam (the Darwin `struct stat`), the M-7 runner, the arm64 face (the
  cross aarch64 emitter + its Mach-O proof); then #1159 keep-alive HTTP/1.1.
  **ARM64 TRANSLATION FACE LANDED 04/12 — the aarch64 text translates and
  ASSEMBLES as Mach-O arm64.** The cross target's REAL 196 KB text (runtime +
  hello) is accepted whole by the real Mach-O arm64 assembler
  (`zig cc -target aarch64-macos-none -c`), object MH_MAGIC_64 with cputype
  ARM64. Four measured gaps closed in the translator: (1) the aarch64
  REGISTERS (x0..x30/w0..w30, the vector/FP v/d/s/q/h/b 0..31, sp/xzr/wzr/fp/lr/pc)
  and the CONDITION CODES (eq..nv) are never prefixed (they were: "sub _sp,
  _sp, #16"); (2) `adrp Xd, sym` → `sym@PAGE`; (3) `add Xd, Xn, :lo12:sym` →
  `sym@PAGEOFF`; (4) `.arch`/debug `.loc` are dropped. PROOF: 
  `NativeMachOAarch64E2ETest` 1/1 + the x86 translator battery green (14/14
  with the macOS assembly/link/target tests). **NOT PROVEN (honest):** the
  LINK/RUN of the arm64 binary — the runtime still speaks `svc` (the arm64
  seam bodies are the next row) and the run needs the macos-14 runner (M-7).

  **M-8 TARGET ENTRY LANDED 03/12 — `native.mac` (MACOS_X64) is a TARGET of the
  matrix.** `D-NATIVE-MACOS` names the x86-64 stage as in scope, not optional;
  until now only the `--profile macos` flag reached the Mach-O path. The target
  maps to the SAME x86-64 emitter + `kof_plat_*` seam with the macOS profile
  IMPLICIT (the target carries the format: Mach-O + libSystem). The CLI parses
  `native.mac` (aliases `native.macos`/`macos`), lists it in the `build`/`run`
  usage, refuses `--profile host|freestanding` on it by NAME (never a silent
  no-op), and `kof run --target native.mac` on a non-Apple host refuses naming
  the reason (it runs on macOS, the M-7 runner) instead of an "exec format
  error"; `bench`/`profile` list it as a REAL target (never "unknown target").
  **PROOF (executed):** `NativeMacOSTargetE2ETest` 2/2 — the matrix
  (parse/name/backend/arch/combinations) plus the same hello compiled by the
  TARGET into MH_MAGIC_64 `0xFEEDFACF`, linked against
  `/usr/lib/libSystem.B.dylib` and carrying `_kof_plat_exit_group`;
  `CmdBuildProfileTest` 6/6 (the target implies `macos`; contradictions are
  named) and the CLI artifact test through `kof build --target native.mac`;
  `CliUsageTargetsTest` 8/8; the target battery **91 tests 0F**. **WHAT IT
  DOES NOT PROVE (honest):** the RUN — the macOS host (M-7) still owns it;
  the arm64 face remains the next row.

  **M-7 FACE 2 LANDED 03/12 — a WHOLE Kof program compiles into a real Mach-O
  executable on THIS host.** The two link gaps the first cross-link measured
  are closed. `_end` (the GC's static-root top) is a real symbol at the end of
  `__DATA,__bss` followed by 8 zeroed sentinel bytes — the Mach-O assembler
  refuses a label at the exact end of a section ("symbol _end not attached to
  any (sub)section", measured), so `_end` marks the end of the REAL bss and
  the sentinel is never scanned. The entry is `main` (LC_MAIN: the dyld calls
  it with the C ABI — `%edi=argc`, `%rsi=argv`), never the raw ELF `_start`
  ("undefined symbol: _main", measured); the Kof method keeps its own
  `<Class>_main` symbol, so there is no collision, and `andq $-16` restores
  the Linux entry's alignment invariant (dyld enters with rsp ≡ 8 mod 16) so
  every entry `call` keeps the same contract. `NativeMachoToolchain` picks the
  route: `zig cc -target x86_64-macos-none` assembles AND links in one step
  on a non-Apple host (the artifact imports `_write`/`_mmap` from
  `/usr/lib/libSystem.B.dylib`); the Apple `as`/`ld` remains the Apple route;
  no toolchain keeps the honest NATIVE004. The translated text goes to its own
  `.macho.s`, so the `KOF_KEEP_ASM` `.s` stays the GNU text the seam tests
  measure. **PROOF (executed):** `NativeMacOSProgramLinkE2ETest` 1/1 —
  RED-first (the old tree dies in NATIVE004 with no artifact); the artifact is
  MH_MAGIC_64 `0xFEEDFACF`, linked against libSystem and carrying
  `_kof_plat_exit_group`; the macOS battery **80 tests 0F**. **WHAT IT DOES
  NOT PROVE (honest):** the RUN — the macos-14 runner (M-7) still owns it;
  this host proves translate → assemble → link → format. **THE NEXT ROWS:**
  the M-7 RUN, the arm64 face (the cross aarch64 emitter + its Mach-O proof),
  then #1159 keep-alive HTTP/1.1.

  **M-6 SLICE 24 LANDED 28/11 — the Mach-O translation dropped the ELF
  DWARF block (known-bugs §1259).** The Mach-O debug sections carry NO
  symbols, so the assembler refused the translated text with "symbol
  .Lkof_info_end not attached to any (sub)section" — and the sub-section
  name the translator emitted (`__DWARF,_info`) does not exist (it is
  `__DWARF,__debug_info`). The translator now DROPS the DWARF block (the
  marker is stable in the emitter) and names the debug sub-section the
  Mach-O way; the debug info is a nicety, not part of the program's
  contract. **PROOF (executed):** the macOS battery **118 tests 0F** — the
  whole translated runtime still ASSEMBLES and LINKS in the real Mach-O
  toolchain. **WHAT THE NEXT MEASUREMENT SAID (named):** with the runtime
  at ZERO raw syscalls the profile's NATIVE005 refusal no longer fires —
  the macOS profile now emits a program whose text is clean, and the only
  blocker left for a binary on a non-Apple host is the LINK: the zig
  toolchain has a Mach-O linker (a C hello links into a Mach-O executable
  here), and the first cross-link attempt measured the two remaining gaps —
  the ELF linker-script marker `_end` and the entry symbol (`_main`).

  **M-6 SLICE 23 LANDED 28/11 — THE SEAM RATCHET REACHES ZERO (known-bugs
  §1257).** The last 12 raw syscalls of the x86-64 face were the `nat/`
  package — the web listen/responses (`NativeWebListen`,
  `NativeWebResponses`) and the net front/UDP (`NativeNetFront`,
  `NativeNetFrontUdp`): `socket` (41), `bind` (49), `listen` (50),
  `accept` (43), `sendto` (44), `recvfrom` (45), `setsockopt` (54),
  `write`/`read`/`close`. All 12 sites call the seam; two faces are NEW
  (`kof_plat_net_recv`, `kof_plat_setsockopt` — the 4th argument goes in
  `%rcx` on the Darwin, as measured for the other socket faces). The Linux
  NET family moved out of `RuntimePlat` (which was at the `check_500`
  limit, 596 lines) into `RuntimePlatNet`, mirroring
  `RuntimePlatEnv`/`Proc`/`IoAt`. **PROOF (executed):** `NetNativeE2ETest`
  9/9 + `KofWebNativeE2ETest` 11/11 + the whole runtime still ASSEMBLING
  and LINKING in the real Mach-O toolchain; the gate prints
  **`x86-64: total=52 seam=52 fora-da-costura=0`**. **WHAT ZERO MEANS
  (honest):** every system access of the x86-64 runtime now goes through
  the seam — the per-platform bodies are the only place a syscall or a
  libSystem call exists. What remains for the macOS target is the program's
  own text (the M-4 TLS face), the M-7 runner (the RUN) and the arm64 face.
  **THE SEQUENCE:** 148 → 127 → 103 → 78 → 49 → 39 → 27 → 23 → 20 → 16 →
  12 → 0.

  **M-6 SLICE 22 LANDED 24/11 — the LAST raw syscalls of the `runtime/`
  package left the seam (known-bugs §1255).** The timezone/file faces
  (`RuntimeTime`: the `read` of a line, the `openat` and the `fstat`), the
  `getcwd` (79) of the absolute-path face (`RuntimeIo1`), the `rename` (82)
  of the move face (`RuntimeIoMove`), the `write` (1) of the number printer
  (`RuntimePrintNum`) and of the log writer (`RuntimeLog2`) — the 8 sites now
  call the seam; the two new faces (`kof_plat_getcwd`, `kof_plat_rename`) are
  1:1 in the libSystem (`getcwd`, `rename`). **THE MILESTONE (measured by
  the seam gate):** the `runtime/` package has **no raw syscall left** — the
  whole inventory outside the seam is now **12 sites, all in the `nat/`
  package** (`NativeWebListen` 7, `NativeNetFrontUdp` 2,
  `NativeWebResponses` 2, `NativeNetFront` 1). The sequence is 148 → 127 →
  103 → 78 → 49 → 39 → 27 → 23 → 20 → 16 → 12. **PROOF (executed):** the
  io + log batteries and the whole runtime still ASSEMBLES and LINKS in the
  real Mach-O toolchain; the RED measured (with the old bodies the gate
  printed `fora-da-costura=23`/`20`, now `12`).

  **M-6 SLICE 21 LANDED 24/11 — the HOST body of the allocator's seam finally
  speaks the seam too (known-bugs §1254).** `kof_plat_heap_grow` lives in
  `RuntimeMemory`, and its host body still did the `mmap` (9) and the
  `munmap` (11) as raw syscalls — while its macOS twin (the M-3 slice)
  already spoke the libSystem. The 3 sites now call the seam's
  `kof_plat_mmap`/`kof_plat_munmap`, so the host and the Darwin bodies are
  the SAME contract. **THE THREE MEASURED DIFFERENCES** (the ones the M-3
  slice already measured): the 4th flag goes in `%rcx` on the Darwin
  (SysV) instead of `%r10`; the flags are OTHER — `MAP_PRIVATE|MAP_ANON|
  MAP_NORESERVE` is `0x1042` on the Darwin (the site sends the Linux
  `0x4022` and the body translates it); and the failure is `MAP_FAILED`
  (`(void*)-1` exact). **PROOF (executed):** the memory battery 55 tests 0F
  (`MemorySafetyE2ETest` 48, `MemorySafetyMatrixE2ETest` 5,
  `MemoryClearE2ETest` 2); the whole runtime still ASSEMBLES and LINKS in
  the real Mach-O toolchain; the seam ratchet **FALLS 23 → 20** (the RED
  measured: with the old body the gate prints `fora-da-costura=23`).

  **M-6 SLICE 20 LANDED 24/11 — the READ faces joined the seam (known-bugs
  §1252).** `kof_io_read_bytes` and `kof_io_read_range` used raw syscalls
  (`openat` 257, `fstat` 5, `pread64` 17). The 4 sites now call the seam,
  and the seam gained `kof_plat_pread` and `kof_plat_fstat_fd`. **THE
  MEASURED DIFFERENCES:** the Darwin's `pread` takes the offset in `%rcx`
  (the syscall puts it in `%r10`); and the Darwin's `fstat` writes the
  `struct stat` with ANOTHER layout — the body reads it into a scratch and
  NORMALIZES it to the HOST layout (the same offsets measured for
  `kof_plat_stat`: mode@4, nlink@6, mtimespec@48, size@96), so NO caller
  changes. **PROOF (executed):** `NativeIoCopySeamE2ETest` 3/3 — RED-first
  (the raw syscall is back on the old tree); `IoE2ETest` 26/26 with the
  whole runtime still ASSEMBLING and LINKING in the real Mach-O toolchain;
  the seam ratchet **FALLS 27 → 23**. **THE RATCHET NUMBER (a correction,
  measured):** the triage measured `x86_out_seam=39` and flagged the
  `39 → 27` as not reproducible; re-measured on this tree the gate prints
  `fora-da-costura=23` and the baseline file says `23`, and at the commit
  the triage measured (`6d5d7a3fb`) the baseline ALREADY said `27` — so
  the `39` came from a state with the io3 slice still in flight. The
  sequence is 148 → 127 → 103 → 78 → 49 → 39 → 27 → 23.

  **M-6 SLICE 19 LANDED 24/11 — the io3 family joined the seam (known-bugs
  §1250).** The byte writers, the directory create/createDirectories/delete and
  the directory listing used raw syscalls (`openat` 257, `getdents64` 217,
  `mkdir` 83, `rmdir` 84, `unlink` 87). The 12 sites now call the seam, and
  the seam gained the two missing faces (`kof_plat_mkdir`,
  `kof_plat_getdents`). **THE MEASURED DIFFERENCE:** the Darwin has no
  `getdents64` — the body calls `getdirentries` (whose `dirent` layout
  DIFFERS from the Linux one; the Kof runtime parses its own block, so the
  body only delivers the raw block); the `mkdir`/`rmdir`/`unlink` are 1:1
  in the libSystem. **PROOF (executed):** `NativeIoCopySeamE2ETest` 2/2 —
  RED-first (the raw syscall is back on the old tree); `IoE2ETest` 26/26
  with the whole runtime still ASSEMBLING and LINKING in the real Mach-O
  toolchain; the seam ratchet **FALLS 39 → 27**. **WHAT REMAINS OUT OF THE
  SEAM (named):** `RuntimeIo2` (4 sites), `RuntimeIo1`/`RuntimeIoMove`/
  `RuntimeLog2`/`RuntimePrintNum` (1 each), `RuntimeTime`/`RuntimeMemory`
  (4/3) — and the `stat` family, whose Darwin layout needs its own body.

  **M-6 SLICE 18 LANDED 24/11 — the FILE COPY joined the seam, and the seam's io
  family gained the `*at` faces (known-bugs §1248).** The copy used raw
  syscalls — `openat` (257), `read`, `write`, `fchmod` (91), `unlinkat` (280)
  and `close`. The 10 sites now call the seam, and the seam gained
  `kof_plat_openat`, `kof_plat_mkdirat`, `kof_plat_unlinkat`,
  `kof_plat_symlinkat`, `kof_plat_readlinkat`, `kof_plat_renameat` and
  `kof_plat_fchmod`. **THE MEASURED DIFFERENCES:** the Darwin has no
  `openat` nor `unlinkat` — the body uses `open` (with the `AT_FDCWD`) and
  chooses between `unlink` and `rmdir` by the `AT_REMOVEDIR` flag; the
  `mkdirat`/`symlinkat`/`readlinkat`/`renameat` are `mkdir`/`symlink`/
  `readlink`/`rename` there. **PROOF (executed):**
  `NativeIoCopySeamE2ETest` 1/1 — RED-first (the raw syscall is back on
  the old tree); `IoE2ETest` 26/26 with the whole runtime still ASSEMBLING
  and LINKING in the real Mach-O toolchain; the seam ratchet **FALLS
  49 → 39**. **WHAT REMAINS OUT OF THE SEAM (named):** `RuntimeIo3` (12
  sites), `RuntimeIo2` (4), `RuntimeIo1`/`RuntimeIoMove`/`RuntimeLog2`/
  `RuntimePrintNum` (1 each), `RuntimeTime`/`RuntimeMemory` (4/3) — and the
  `stat` family, whose Darwin layout needs its own body.

  **M-6 SLICE 17 LANDED 24/11 — the SHELL pipeline left the raw syscall ABI:
  the M-2 PROCESS ROW IS DONE AS A FAMILY (known-bugs §1245).** The third and
  last raw file of the family (`RuntimeShellPipeline`, 30 sites: pipe2, fork,
  dup2, execveat, wait4, poll, FD_CLOEXEC, open/read/write/close, exit) now
  calls the seam family landed with the spawn — the Linux bodies keep the
  syscalls of always (the semantics do not change), the Darwin bodies are the
  libSystem. **PROOF (executed):** `NativeMacOSProcessSeamE2ETest` 3/3 —
  RED-first (the raw syscall INSTRUCTION is back on the old tree) and now
  covering ALL THREE faces (`kof_process_spawn`, `kof_process_run`,
  `kof_shell_pipeline`); `PipelineE2ETest` 2/2; the process battery 17/17
  with the whole runtime still ASSEMBLING and LINKING in the real Mach-O
  toolchain; the seam ratchet **FALLS 78 → 49**. **WHAT REMAINS OUT OF THE
  SEAM (named):** the io2/io3/io-copy set, the web listen/responses and the
  net front — plus, for the macOS target, the program's own text (the M-4
  TLS), the M-7 runner and the arm64 face.

  **M-6 SLICE 16 LANDED 24/11 — the OTHER half of the process family
  (`kof_process_run`) left the raw Linux syscall ABI (known-bugs §1237).** The
  `process.run(...)` API opened its pipes, forked, dup2'd, executed
  (`execveat`), waited (`wait4`), killed, polled, marked `FD_CLOEXEC` and
  opened/read/wrote/closed/exited with raw syscalls. The 30 sites now call
  the seam family landed with the spawn — the Linux bodies keep the syscalls
  of always (the semantics do not change), the Darwin bodies are the
  libSystem. **PROOF (executed):** `NativeMacOSProcessSeamE2ETest` 3/3 —
  RED-first (the raw syscall INSTRUCTION is back on the old tree; the
  assertion looks at the instruction, not the word — the label
  `.Lkof_proc_run_fail_syscall` carries it) and now covering BOTH faces; the
  process battery 20/20 with the whole runtime still ASSEMBLING and LINKING
  in the real Mach-O toolchain; the seam ratchet **FALLS 103 → 78**. **THE
  LAST RAW FILE OF THE FAMILY:** the SHELL pipeline
  (`RuntimeShellPipeline`, 29 sites) — then the M-2 row is done and what
  remains for the macOS target is the program's own text (the ELF-only faces
  the program carries: M-4's TLS), the M-7 runner and the arm64 face.

  **M-6 SLICE 15 LANDED 24/11 — the SPAWN of the runtime left the raw Linux
  syscall ABI (known-bugs §1235).** `kof_process_spawn` opened the pipes,
  forked, wired the child's stdin/stdout, marked `FD_CLOEXEC`, executed
  (`execveat`) and waited (`wait4`) with raw syscalls — a face that does not
  exist on the Darwin, where there is no syscall at all. The 25 sites now
  call the seam family (`kof_plat_pipe2`, `kof_plat_fork`, `kof_plat_dup2`,
  `kof_plat_exec`, `kof_plat_wait`, `kof_plat_kill`, `kof_plat_cloexec`):
  the Linux bodies are the syscalls of always (the semantics do not change),
  the Darwin bodies are the libSystem with the failure normalized to
  `-errno`. **THE TWO MEASURED DIFFERENCES:** the Linux `pipe2` does not
  exist on the Darwin — the body does `pipe` and then `fcntl(F_SETFD,
  FD_CLOEXEC)` on both descriptors when the site asked for `O_CLOEXEC`; and
  the Linux `execveat` does not either — with the `AT_FDCWD` it is the same
  `execve`. **PROOF (executed):** `NativeMacOSProcessSeamE2ETest` 3/3
  (RED-first — the raw syscall is back on the old tree); the process battery
  15/15 (`ProcessResultContentE2ETest`, `ProcessResultNameE2ETest`,
  `ProcessResultWholePrintE2ETest`, `ProcessRunCrossE2ETest`); the whole
  runtime still ASSEMBLES and LINKS in the real Mach-O toolchain
  (`NativeMacOSRuntimeAssemblyE2ETest` + `NativeMacOSLinkE2ETest`); the
  seam ratchet **FALLS 127 → 103**. **THE NEXT ROWS:** the `kof_process_run`
  face (the other half of the family, still raw), the SHELL pipeline, the
  TLS ELF-only that the program carries (M-4), the M-7 runner and the
  arm64 face.

  **M-6 SLICE 14 / M-7 FACE 1 LANDED 24/11 — the macOS runtime LINKS into a
  real Mach-O executable, proven on THIS host.** The zig toolchain ships a
  Mach-O linker, so the toolchain chain no longer needs the Apple host —
  only the RUN does. Three translator gaps the real LINK measured (known-bugs
  §1231): the GNU `.lcomm` had no Mach-O form (the `vk64_scratch` table was
  referenced but never DEFINED) — it becomes `.zerofill __DATA,__bss,_SYM,
  SIZE,ALIGN`; `__error` (the Darwin errno accessor, a C name already
  starting with `_`) got no prefix ("undefined symbol: __error") — it
  becomes `___error`; and a displacement with a symbol
  (`128+vk64_scratch(%rip)`) was eaten as ONE NUMBER by the operand scanner,
  so the symbol inside was never prefixed. **PROOF (executed):**
  `NativeMacOSLinkE2ETest` 1/1 — the whole runtime (with the
  ELF-only faces removed and the PROGRAM-side data stubbed and NAMED — the
  profile does not emit the program yet: NATIVE005) is assembled and linked
  by the real Mach-O toolchain into an executable, and the test asserts the
  MH_MAGIC_64 `0xFEEDFACF`; RED-first measured (on the old translator the
  link fails with exactly `__error` and `vk64_scratch`); the macOS battery
  70 tests 0F. **WHAT IT PROVES AND WHAT IT DOES NOT (honest):** the
  assemble + link + artifact-format chain is proven on THIS host; the RUN
  still needs the M-7 macos-14 host, and the arm64 face is the next row.

  **M-6 SLICE 13 LANDED 24/11 — THE TRANSLATOR'S LAST BLOCKER FALLS: the WHOLE
  runtime assembles end-to-end in the real Mach-O assembler.** The Vulkan face
  (the `vk64_*` tables, 7 files) reached them with the ELF
  ABSOLUTE-with-base form (`leaq 4608+vk64_scratch(%rcx), %rdx`, `cmpq
  vk64_wcaps(%rcx), %rax`), which the Mach-O (x86-64) refuses with "32-bit
  absolute addressing is not supported in 64-bit mode" (measured). The 85
  sites now use the form valid on BOTH targets: a RIP-relative base plus the
  register (`leaq vk64_scratch(%rip), %r11` + `leaq 132(%r11,%rcx), %rdx`);
  the scratch is `%r11`, free in all the seven files (measured: zero
  occurrences). **PROOF (executed):** `NativeMacOSRuntimeAssemblyE2ETest`
  1/1 — the test now REQUIRES `rc=0` and the whole translated runtime is
  assembled by the REAL Mach-O assembler (RED-first measured: on the old tree
  it fails on the Vk sites); `VkRuntimeAsmLanguageTest` 1/1; the macOS
  battery 66 tests 0F. **WHAT THIS MEANS (honest):** the translator is no
  longer the blocker — what remains for the macOS target is the M-7 runner
  (a real macos-14 host: the link and the RUN) and the arm64 face; the
  ELF-only faces (the raw syscall, the TLS local-exec) stay named by the
  NATIVE005 refusal until the M-2/M-4 migration reaches them.

  **M-6 SLICE 12 LANDED 24/11 (the runtime families lost the ELF
  absolute-indexed addressing — and the WHOLE runtime now assembles in the
  real Mach-O assembler).** The DB slot tables (`RuntimeDb2`/`RuntimeDb3`),
  the MySQL column names (`RuntimeDb5`/`NativeDbPrepared`), the
  decimal-power table (`RuntimeStringParseFp`) and the WAV frame size
  (`RuntimeMediaWav`) reached their globals with `sym(,%reg,8)` /
  `leal 0(,%rcx,2)` — the ELF absolute-indexed form, which the Mach-O
  (x86-64) refuses with "32-bit absolute addressing is not supported in
  64-bit mode" (measured). The 12 sites now use the form valid on BOTH
  targets: a RIP-relative base plus the index (`leaq sym(%rip), %r11` +
  `movq (%r11,%rcx,8), %rax`); the WAV frame size became `leal (%rcx,%rcx),
  %edx` (2*channels, no absolute base at all). **PROOF (executed):**
  `NativeMacOSRuntimeAssemblyE2ETest` 1/1 — the whole translated runtime is
  assembled by the REAL Mach-O assembler, and the only remaining failure is
  the NAMED Vulkan face (the `vk64_*` family, still on the
  absolute-with-base form `sym+off(%reg)`); on the old tree the same test
  fails naming the dtoa table. The DB/media/macOS battery: 171 run / 3F (the
  three are the riscv64 cross tests — this sandbox has no riscv64 sysroot:
  `/lib/ld-linux-riscv64-lp64d.so.1` is absent, an environmental condition)
  / 11 skipped. **THE LAST NAMED FAMILY:** the Vulkan chain64 (12 files) —
  its `sym+off(%reg)` form needs the same RIP-relative base plus the
  register; after it, the whole runtime assembles end-to-end and the macOS
  profile's remaining blocker is the M-7 runner (the real macos-14 host).

  **M-6 SLICE 11 LANDED 24/11 (the runtime CACHE lost the ELF absolute-indexed
  addressing — the last blocker measured in the cache family).** The cache
  accessed its global tables with `kof_cache_keys(,%r12,8)`: the ELF
  absolute-indexed form. The Mach-O (x86-64) does not have it — the real
  assembler refuses it with "32-bit absolute addressing is not supported in
  64-bit mode" (measured). The 26 cache sites now use the form valid on BOTH
  targets: a RIP-relative base plus the index (`leaq kof_cache_keys(%rip),
  %r11` + `movq (%r11,%r12,8), %rax`). **THE REWRITE IS IN THE EMITTER, not
  in the translator:** the translator works line by line and cannot know
  which registers are live, while the cache does not use `%r11` at all
  (measured: zero occurrences) — so `%r11` is the scratch register.
  **PROOF (executed):** `NativeCacheRipRelativeE2ETest` 3/3 — RED-first 2
  failures on the old tree, one of them the REAL Mach-O assembler rejecting
  the old text with the measured error — and the native behaviour
  (round-trip, overwrite, missing key, TTL, delete) is unchanged.

  **M-6 SLICE 10 LANDED 24/11 (the `io` write/delete faces joined the seam — and
  the append descriptor was living in a register the libSystem destroys).**
  `kof_io_append_text` kept the descriptor in `%rdi` and reused it AFTER the
  write (`movq %rdi, %rdi; call kof_plat_close`): the Linux syscall happens
  to preserve `%rdi`, but the Darwin libSystem call DESTROYS it — the close
  would close an arbitrary descriptor (known-bugs §1214). The descriptor now
  lives in a callee-saved register, and the `io` write/delete faces moved to
  the seam (`kof_plat_open`, `kof_plat_unlink`, `kof_plat_rmdir` — the Darwin
  `unlink`/`rmdir` with the failure normalized to `-errno`).
  **THE TRANSLATOR LEARNED SIX FACES (known-bugs §1215):** assembling the
  real runtime in Mach-O showed that a comment whose first word is a
  directive keyword (`# if V & 1: …`) is a PREPROCESSOR directive for the
  Mach-O assembler ("unterminated conditional directive") — the marker
  becomes `//` (an ordinary comment stays verbatim, the M-1 contract);
  `.hword`/`.4byte`/`.8byte`/`.balign` are GNU ("unknown directive");
  `.pushsection`/`.popsection` are ELF ("unexpected token"); the Mach-O
  `.align` accepts at most 16; and a GNU numeric label (`1:`) is LOCAL —
  prefixing it collided with the other label numbered 1. **PROOF
  (executed):** `NativeMacOSIoWriteSeamE2ETest` 5/5 (the real Mach-O
  assembler accepts the changed fragment) and `NativeMachOTranslatorE2ETest`
  7/7 — RED-first 6 failures on the old translator; `NativeMacOSProfileE2ETest`
  12/12 (the whole hello program still assembles); the io battery 26 tests
  0F. **STILL OPEN (named):** the ELF absolute-indexed addressing
  (`movq _sym(,%r12,8), %rax`) has no Mach-O equivalent — it needs the
  instruction rewritten — so the WHOLE runtime does not assemble end-to-end
  yet; the io faces are proved by their fragment.

  **M-6 SLICE 9 LANDED 24/11 (the two sibling environ sites joined the seam —
  the log level and the secret lookup).** `.Llog_parse_level` (the
  `KOF_LOG_LEVEL` threshold) and `kof_sec_secret_get` (the
  `secrets.get(...)` lookup) opened `/proc/self/environ` themselves — the
  same face that cannot exist on the Darwin. Both now delegate to
  `kof_plat_env_get`: the log site takes the value as a `KofString`
  (len@16, data@24) and keeps its length-based dispatch untouched; the
  secret site copies the name into a C string (the seam's contract) and
  returns the seam's `KofString*` — the same value the old scan produced.
  The Linux procfs path no longer survives anywhere in the macOS profile.
  **PROOF (executed):** `NativeMacOSEnvSeamE2ETest` 7/7 (RED-first 2
  failures on the old tree) with the log/security/config battery 151 tests
  0F (`NativeLogE2ETest` 7, `KofLogE2ETest` 12, `NativeLogCrossTest` 7,
  `KofSecurityTest` 42); the seam ratchet **FALLS 136 → 130**; the zig
  `x86_64-macos-none` assembler accepts the whole translated runtime. **A
  NOTE ON THE MEASUREMENT (honest):** the first landing attempt crashed the
  native binary (exit 139) because the migrated site's exit still restored
  the old 16 KB buffer — the frame was unbalanced; the log battery caught it
  and the fix is in the same commit.

  **M-6 SLICE 8 LANDED 24/11 (the ENV/CONFIG family of the seam — and the
  Darwin has no `/proc`).** The environment lookup read
  `/proc/self/environ` itself, with raw `open`/`read`/`close` — a face that
  cannot exist on the Darwin, where the procfs does not. The lookup site is
  now a delegation to `kof_plat_env_get`, whose bodies carry the SAME
  contract (`rdi` = the name as a C string, `rax` = `KofString* | 0`): on
  Linux the procfs scan, now INSIDE the seam (`kof_plat_open`/`kof_plat_read`/
  `kof_plat_close`); on Darwin the libSystem `getenv` plus the `KofString`
  construction. The seam also gained `kof_plat_open` — the Linux syscall 2,
  and on the Darwin the variadic `open` (so `%al=0`) with the failure
  normalized to `-errno` through `int *__error(void)`. **A SECOND DESCRIPTOR
  LEAK, FIXED AT THE ROOT IN THE SAME SLICE:** the config-file descriptor
  lived in `%rcx`, and the syscall DESTROYS `%rcx` (x86-64 Linux syscall
  ABI) — the `close` that followed the read received garbage, failed with
  EBADF, and the descriptor leaked on every config-file read (known-bugs
  §1211). The fd now lives in a frame slot (`16384(%rsp)`), never in a
  register the syscall destroys. **PROOF (executed):**
  `NativeMacOSEnvSeamE2ETest` 5/5 (RED-first 4 failures on the old tree) and
  `NativeConfigEnvFdLeakE2ETest` 3/3 (RED measured on the old tree: the
  native binary under `ulimit -n 64` dies at read **139** with `leak at
  139`); the native/config battery 84 tests 0F; the seam ratchet **FALLS
  141 → 136**; the zig `x86_64-macos-none` assembler accepts the whole
  translated runtime. **WHAT IS STILL MISSING (honest):** the two sibling
  environ sites (`kof_sec_secret_get` in `RuntimeSecurity11` and
  `.Llog_parse_level` in `RuntimeLog1`) still read the procfs themselves —
  they are the next row of this family; the RUN still needs the M-7 macos-14
  runner.

  **M-6 SLICE 6 LANDED 23/11 (the HTTP/socket family of the seam — and the
  Darwin `setsockopt`/`getsockopt` are NOT the syscall with other numbers).**
  The `kof.http` core opened, configured and waited on its socket with FIVE
  raw syscalls (`fcntl=72` with `O_NONBLOCK=2048`, `connect=42`, `poll=7`,
  `setsockopt=54`/`getsockopt=55` with `SOL_SOCKET=1` and
  `SO_RCVTIMEO=20`/`SO_SNDTIMEO=21`/`SO_ERROR=4`). It now goes through the
  seam family `kof_plat_connect`/`kof_plat_nonblock`/`kof_plat_poll`/
  `kof_plat_sock_timeout`/`kof_plat_sock_error` — the sites only swapped
  "movq $N, %rax; syscall" for "call". **THE MEASURED DARWIN CONTRACT (SDK
  headers, not guessed):** `O_NONBLOCK` **4** (2048 on Linux), `SOL_SOCKET`
  **0xffff** (1), `SO_RCVTIMEO` **0x1006** (20), `SO_SNDTIMEO` **0x1005**
  (21), `SO_ERROR` **0x1007** (4); the 4th argument travels in `%rcx` (SysV)
  instead of `%r10` (the syscall register); the errno comes from
  `int *__error(void)` with `-1` as the failure — the body returns `-errno`,
  like the kernel, and translates the Darwin `EINPROGRESS=36` into the
  contract value **115** so the port-neutral site keeps ONE comparison.
  **THE DEFECTS FOUND AND FIXED BEFORE THE LANDING (each one is a test now):**
  the 0/1 selector was tested AFTER `%esi` had already been overwritten with
  `F_SETFL`/`SOL_SOCKET` (the branch went the wrong way, unreachable); the
  `struct timeval` was filled BEFORE `%rsp` was aligned, so the address
  handed to `setsockopt` no longer pointed at it (and a stray `addq $16`
  after the frame restore would have corrupted it); the Darwin `getsockopt`
  wants a POINTER to the `socklen_t`, not the value; the variadic `fcntl`
  needs `%al=0`; and the LINUX body tested the seconds instead of the
  selector (the `SO_SNDTIMEO` path was dead). **PROOF (executed):**
  `NativeMacOSHttpSocketE2ETest` 6/6 — RED on the old tree (5 of 6 fail: the
  seam symbols do not exist), green on the new one, and the zig
  `x86_64-macos-none` assembler accepts the whole translated runtime; the
  HTTP/native battery 103 tests 0F (the Linux bodies keep the syscall
  contract — `KofHttpNativeTimeoutE2ETest` really connects); the seam ratchet
  **FALLS 148 → 141** (the seven sites are inside the seam now). **WHAT IS
  STILL MISSING (honest):** the RUN needs a real macos-14 host (M-7), and the
  arm64 face needs the cross aarch64 emitter.

  **M-6 SLICE 5 LANDED 22/11 — THE GATE'S OWN BLIND SPOT CLOSED: the x86
  ratchet was watching half the surface.** The seam gate counts the system
  access that still bypasses the seam — the promise is "the seam cannot
  grow". But its x86 side scanned only the `runtime/` package: the
  `nat/` package's x86 syscall sites (the HTTP core's `socket`/`connect`/
  `fcntl`/`poll`/`setsockopt`, the web listen, the net front) were **not in
  the ratchet at all** — 19 real `syscall` instructions measured outside the
  counted surface. A new raw syscall there would have passed the gate
  silently. **THE FIX (two precision changes):** the inventory now scans
  **both** packages (the riscv/aarch64/mcu faces stay counted separately, and
  the translator is excluded — its `syscall` is the DETECTOR, not an emitted
  site); and the metric counts the **instruction** (the line that IS the
  `syscall`), not the word in prose — the `nat/` package has comments and the
  NATIVE005 diagnostic text that say "syscall" without emitting one (the old
  count included 45 such lines in the runtime package alone). The TLS metric
  got the same treatment (a mnemonic with the operand, not a mention): 3 → 2.
  **PROOF (executed):** with a raw `syscall` planted in a `nat/` file, the
  OLD gate returns **rc=0** (blind) and the NEW gate returns **rc=1** — the
  blind spot is closed, measured on the same sandbox and the same baseline;
  the gate's selftest grew to **4/4** (the new case is exactly this: growth
  in the `nat/` package must fail). The new baseline: `x86_out_seam` 148,
  `riscv_out_seam` 168, `tls_sites` 2, `futex_sites` 13 (the x86 number fell
  because the metric stopped counting prose — the surface covered GREW by 19
  real sites). **WHAT THIS MAKES MEASURABLE (the next slice):** the HTTP
  socket family — its libSystem equivalents (`socket`, `connect`, `fcntl`,
  `poll`, `setsockopt`) keep the SAME SysV registers, and the option
  constants are the thing to measure next (`SO_RCVTIMEO` is 20 on Linux and
  0x1006 on Darwin — measured in slice 6).

  **M-6 SLICE 4 LANDED 22/11 (the `kof.http` clock through the seam) — the
  circuit-breaker's clock asked the Darwin for the LINUX clock id.** The
  `kof_http_now_ms` did the `clock_gettime=228` syscall RAW with
  `CLOCK_MONOTONIC=1` — the Linux id. On the Darwin the id is **6** (measured
  in the SDK), so the raw body would have asked for another clock (or failed).
  It now goes through `kof_plat_time_mono`, the seam that already carries
  the per-platform id (1 on Linux, 6 on Darwin) — and the millisecond
  arithmetic stays in one place. **PROOF (executed):**
  `NativeMacOSHttpClockE2ETest` **3/3** — RED-first **2 failures** on the old
  code (the raw clock_gettime and the missing seam) and GREEN after; the
  native + http/web battery **927 run / 1F** (the failure is the sibling
  lane's in-flight `NativeCrossMultidistroE2ETest` — a missing
  `image.Raster` import at the front end, untouched here); the gates rc=0.
  **THE MEASUREMENT THIS CYCLE FOUND (the gate's own blind spot):** the
  seam gate's x86 side watches only the `runtime/` package — the `nat/`
  package's x86 syscall sites (the HTTP core's `socket`/`connect`/`fcntl`/
  `poll`/`setsockopt`, the web listen, the net front) were **not in the
  ratchet at all**: 19 real `syscall` instructions and 34 mentions sit
  outside the counted surface. A new raw syscall there would not have
  tripped the gate. The next slice closes that hole (and the HTTP socket
  family — whose libSystem equivalents have the SAME SysV registers — is the
  migration it makes measurable).

  **M-6 SLICE 3 LANDED 22/11 (the STAT family of the seam — and the Darwin's
  `struct stat` is NOT the Linux one).** The seven runtime sites that called
  `newfstatat` (syscall 262) directly now go through `kof_plat_stat`. The
  Darwin's layout was **MEASURED** by compiling the `offsetof`s with the real
  clang (the provisioned toolchain), not guessed:
  `mode@4` (u16), `nlink@6` (u16), `mtimespec@48`, `size@96` — against the
  Linux `mode@24` (u32), `nlink@16` (u32), `mtim@88`, `size@48`; and the FLAGS
  differ too (`AT_SYMLINK_NOFOLLOW` = **0x20** on Darwin, 0x100 on Linux;
  `AT_FDCWD` = **-2**, -100 on Linux). Copying the Linux body would have made
  the runtime read garbage — `st_size@96` of the Darwin would be read as the
  mode. **THE NORMALIZATION (one place, not scattered reads):** the macOS body
  calls `fstatat` into a 144-byte scratch on the stack and copies the FOUR
  fields the runtime uses into the caller's buffer at the HOST offsets — so
  **no caller changes**: they keep reading `24/48/88/96(%rsp)`. The host body
  is the same `newfstatat` syscall, so the host behaviour is unchanged (the
  test asserts it). **THE RATCHET:** the out-of-seam x86-64 count fell
  **164 → 157** (the baseline regenerated; the gate's selftest is 3/3).
  **PROOF (executed):** `NativeMacOSStatE2ETest` **4/4** — RED-first **4
  failures** on the old code (no seam at all, no `fstatat`, no normalization,
  no `_fstatat` symbol) and GREEN after; the macOS + io families **87/0F**;
  `check_500` rc=0 (`RuntimePlatMacosStat` is a new class of its own); the
  gates rc=0. **THE NEXT ROW:** the runner **M-7** (the link + the run on a
  real macos-14 host — the first proof that a macOS binary actually RUNS),
  then the arm64 face; the `kof.http` clock (the `kof_http_now_ms` raw
  `clock_gettime`) is the next syscall family measured in this cycle.

  **M-6 SLICE 2 LANDED 22/11 (the NET family over the libSystem — and a REAL
  TRANSLATOR BUG the slice exposed: the character-literal immediates).** The
  six socket seam functions (`kof_plat_net_socket`/`connect`/`bind`/`listen`/
  `accept`/`send`) now call the libSystem on the macOS profile; the BSD socket
  ABI is the SAME as the Linux libc one, and the ONE difference is the 4th
  flag of the `sendto` (the Linux syscall puts it in `%r10`, the SysV ABI in
  `%rcx` — the body moves it). The bodies are TRANSPARENT (they preserve the
  caller-saved registers, so the runtime callers — written against the
  syscall — stay correct) and they live in their own class
  (`RuntimePlatMacosNet`) because the seam file crossed the 500-line gate;
  the TLS family moved to `RuntimePlatMacosTls` for the same reason (the
  gate is now rc=0 with all three under the critical band).
  **THE TRANSLATOR BUG (found by the real assembler, not by inspection):**
  a character-literal immediate (`$'h'`) was scanned as an operand — the `h`
  took the Mach-O `_` prefix (`$'_h'`) and the clang answered "single quote
  way too long". The kof.http runtime compares characters
  (`cmpb $'h', 0(%rbx)`), so the face appeared the moment the net slice
  entered the text; the fix copies `$'X'` (and the escaped `$'\n'`)
  verbatim. **PROOF (executed):** `NativeMacOSNetE2ETest` **3/3** — RED-first
  **3 failures** on the old code (the socket bodies were the raw syscalls;
  the sendto had no flag move; the char literal was corrupted) and GREEN
  after; `NativeMacOSProfileE2ETest` **12/12** (the new char-literal test RED
  on the old translator); the macOS family **36/0F**; the native + http/web
  battery **877 run / 1F** (the failure is the sibling lane's in-flight
  `NativeCrossMultidistroE2ETest` — a missing `image.Raster` import at the
  front end, untouched by this slice); the seam gate rc=0 (futex 13, TLS 3);
  `check_500` rc=0 after the splits; the changelog-ledger gate is red on the
  tip for the SIBLING lane's §1193/§1194/§1195 rows (no CHANGELOG entry yet
  — their bookkeeping, reported not touched).




  **M-5 SLICE 1 LANDED 22/11 (the concurrency face) — the port exposed a REAL
  DEFECT in the x86-64 runtime: the futex arguments were passed in the WRONG
  registers, so the "futex wait" was an EINVAL no-op (a wait that never
  sleeps) and the scheduler's wake woke the WRONG address.** THE CONTRACT of
  the seam is the futex ABI — `kof_plat_sync(uaddr=%rdi, op=%rsi, val=%rdx,
  timeout=%r10)` — declared the same way on the riscv face
  (`kof_plat_sync(uaddr=a0, op=a1, val=a2, timeout=a3)`). The repo already
  knew this class of bug: the "bug 50" note in `RuntimeChannel` says the old
  code called syscall 202 with `rdi=chan` (the wrong uaddr) and `rsi=&lock`
  (used as the op) — "undefined behaviour under contention (spawn)". That fix
  landed in `RuntimeChannel` and `RuntimeLock` but NOT in `kof_alloc` nor in
  the scheduler: their wait sites left the ADDRESS in `%rsi` (the op
  register) and a stale value in `%rdi`, and the scheduler's wake sites woke
  the JOB pointer instead of the lock. THE FIX uses the established pattern
  (`leaq <lock>(%rip), %rdi; xorl %esi, %esi` for the wait — plus restoring
  the address for the `cmpxchg` — and `leaq <lock>(%rip), %rdi` for the wake).
  **MEASURED on the real binary (strace):** the futex calls were
  `futex(0x40a780, FUTEX_WAKE, 0)` — and the kernel honours that val by
  waking ONE waiter (the wake returned 1 — the undocumented-but-measured
  behaviour, so the existing wake sites were right in effect); the wait sites
  never appeared with a valid op, because the (tiny) critical section is
  usually won by the spin. **THE MACOS THREAD ID:** the Darwin has no
  `gettid`; the public API is `pthread_threadid_np(NULL, &tid)` (measured in
  the SDK header, and `_pthread_threadid_np` is in the libSystem export
  list) — the body keeps the id slot in the stack and aligns the stack for
  the libc call. **THE RATCHET:** the raw Linux syscalls of the real hello
  fell **2 → 1** — only the futex (`kof_plat_sync`) is left in the seam's
  x86-64 face. **PROOF (executed):** `NativeConcurrencySeamE2ETest` **4/4** —
  RED-first **4 failures** on the old code (the broken contract at the
  `kof_alloc` wait; the macOS thread id still `gettid`; the missing
  `_pthread_threadid_np` symbol; the ratchet) and GREEN after; the contract
  proof is **structural and deterministic** (the test walks the emitted
  assembly and, at EVERY `kof_plat_sync` call site, requires the op to be a
  constant, the uaddr an address and the val a constant — no race involved);
  the concurrency family stays green (`KofConcurrency2Test` 50/0,
  `KofAwaitTest` 8/0, `SpawnAwaitBlockE2ETest` 5/0, `MakealiveReconcileE2ETest`
  1/0, `WorkflowPrimitivesE2ETest` 6/0); the native battery **823 run / 0F /
  0E / 81 skipped**; the gates rc=0. **THE NEXT SLICE:** the macOS sync body
  (the futex → `__ulock`/`os_unfair_lock`) — the ulock API is PRIVATE (it is
  NOT in the SDK headers, but libSystem exports `___ulock_wait`/`___ulock_wake`
  — measured in the libSystem export list), so its semantics need the XNU
  contract and a real runner (M-7) to be proven.
  **M-5 SLICE 2 LANDED 22/11 (the macOS sync over the Darwin ulock — and the
  seam's x86-64 face is now ALL libSystem):** the futex became the **ulock**
  API, and the mapping was MEASURED in the XNU source, not guessed —
  `bsd/sys/ulock.h` (`__ulock_wait(uint32_t op, void *addr, uint64_t value,
  uint32_t timeout_us)`, `__ulock_wake(uint32_t op, void *addr, uint64_t
  wake_value)`, `UL_COMPARE_AND_WAIT = 1`, `ULF_WAKE_ALL = 0x100`) and
  `bsd/kern/sys_ulock.c` (the wait does `copyin_atomic32` and only sleeps
  when `*addr == value` — the futex WAIT; the wake without `ULF_WAKE_ALL`
  calls `waitq_wakeup64_one`, with it `waitq_wakeup64_all`; `wake_value` is
  ignored for `COMPARE_AND_WAIT`). THE BODY: the futex command is the low 7
  bits of the op (`andl $0x7f` — the `FUTEX_PRIVATE` flag rides above and is
  irrelevant on Darwin), the WAIT maps to `__ulock_wait(1, uaddr, val, 0)`
  (timeout 0 = none, like the futex's NULL) and the Kof `futex WAKE(INT_MAX)`
  maps to `__ulock_wake(1 | ULF_WAKE_ALL, uaddr, 0)` while a smaller count
  wakes one. THE BOUNDARY (honest): the ulock API is **PRIVATE** — it is NOT
  in the SDK headers (measured), but libSystem EXPORTS
  `___ulock_wait`/`___ulock_wake` (the SDK export list, with the three
  underscores — the names the assembly carries) — so the wiring is proven by
  the text + the real assembler, and the running semantics by the M-7
  runner. **THE RATCHET:** the raw Linux syscalls of the real hello fell
  **1 → 0** — the seam's x86-64 face is ALL libSystem now, and the
  `NATIVE005` refusal names ONLY the TLS face (the M-4 row). **THE GATE:** the
  futex count in `check_macos_seam.sh` now EXCLUDES the seam (the seam is the
  migration surface, not the out-of-seam debt) — the number fell 15 → 13 and
  the baseline was regenerated deliberately after the improvement (the
  selftest is 3/3). **PROOF (executed):** `NativeConcurrencySeamE2ETest`
  **7/7** — RED-first **4 failures** (the macOS sync still `syscall 202`; the
  ratchet at 1; the missing `___ulock_*` symbols; the refusal still naming
  the syscall face) and GREEN after; the **real Mach-O assembler accepts the
  sync body** (the object carries `___ulock_wait`/`___ulock_wake` as
  undefined externals); the native battery **826 run / 0F / 0E / 81
  skipped**; the concurrency family unchanged (the host path is untouched);
  the gates rc=0 for this lane's surfaces (`check_release_blockers` is red on
  the tip because the new issues #1187–#1189 have no ledger rows yet — the
  triage lane's file, reported not touched).
- **Bare-metal / bootable** (microcontroller, legacy BIOS, UEFI) — maintainer
  directive 15/09 ("all native code must also talk directly to barebones"). The
  pure-asm riscv64/aarch64 runtime (no libc) is the natural base, but the emitters
  are hardwired to Linux `ecall`/`syscall` and a `_start` ABI, and there is no
  freestanding link profile. IN DEVELOPMENT since 22/09:
  `docs/PLAN-BAREMETAL-BOOT.md` (faces B-0…B-6).
