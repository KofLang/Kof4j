package dev.kof.compiler;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * §1288 / issue #1221 option 1 (transitive CONC0xx): on the cross native
 * targets (riscv64/aarch64) an {@code extern} call reachable from a
 * {@code spawn} worker is refused at compile time — not only the call written
 * directly in the block (which the lowerer refuses), also one reached through
 * a helper (measured: the raw-clone worker TCBs corrupt the glibc heap when
 * the extern path touches stdio/IO concurrently; 11/15 hangs through a helper,
 * issue #1172/#1221).
 *
 * <p>The check runs over the LOWERED IR: the call graph is the set of
 * {@code KofCall}s of each IR method (owner class + method name); an extern
 * call is a {@code KofCall} whose owner is {@code kof.ffi} (its methodName is
 * {@code lib::symbol}). Starting from every {@code LambdaTask*} method, the
 * reachable extern calls are found by BFS over the in-module callees. A call
 * made from {@code main} to the same helper stays allowed.
 */
final class TransitiveConc0xxCheck {

    private TransitiveConc0xxCheck() {}

    static void run(IRModule module, DiagnosticCollector diagnostics, Target target) {
        if (target != Target.NATIVE_RISCV64 && target != Target.NATIVE_AARCH64) return;
        if (diagnostics == null) return;

        // index: (normalized class name, method name) -> IRMethod
        Map<String, Map<String, IRMethod>> byClass = new HashMap<>();
        for (IRClass c : module.classes()) {
            Map<String, IRMethod> ms = new HashMap<>();
            for (IRMethod m : c.methods()) ms.put(m.name(), m);
            byClass.put(c.name(), ms);
        }

        // edges: IRMethod -> callees (IRMethod) + extern calls
        Map<IRMethod, Set<IRMethod>> callees = new IdentityHashMap<>();
        Map<IRMethod, Boolean> externCall = new IdentityHashMap<>();
        Map<IRMethod, Map<KofOperation, SourcePosition>> positions = new IdentityHashMap<>();
        for (IRClass c : module.classes()) {
            for (IRMethod m : c.methods()) {
                Set<IRMethod> cs = new HashSet<>();
                boolean ext = false;
                Map<KofOperation, SourcePosition> pos = new HashMap<>();
                if (m.debugInfo() != null && m.debugInfo().positions() != null) {
                    pos.putAll(m.debugInfo().positions());
                }
                for (IRBasicBlock bb : m.basicBlocks()) {
                    for (KofOperation op : bb.operations()) {
                        if (!(op instanceof KofCall kc)) continue;
                        if (isExternCall(kc)) { ext = true; continue; }
                        IRMethod callee = resolve(byClass, kc);
                        if (callee != null) cs.add(callee);
                    }
                }
                callees.put(m, cs);
                externCall.put(m, ext);
                positions.put(m, pos);
            }
        }

        for (IRClass c : module.classes()) {
            if (!c.name().startsWith("LambdaTask")) continue;
            for (IRMethod m : c.methods()) runFrom(m, callees, externCall, positions, diagnostics);
        }
    }

    private static void runFrom(IRMethod start, Map<IRMethod, Set<IRMethod>> callees,
                                Map<IRMethod, Boolean> externCall,
                                Map<IRMethod, Map<KofOperation, SourcePosition>> positions,
                                DiagnosticCollector diagnostics) {
        Set<IRMethod> seen = new HashSet<>();
        Deque<IRMethod> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty()) {
            IRMethod cur = queue.poll();
            if (Boolean.TRUE.equals(externCall.get(cur))) {
                // A callee (or the worker itself) reaches an extern. Skip the
                // start itself: a direct extern in the block is refused by the
                // lowerer earlier (this pass only sees the transitive case).
                if (cur != start) {
                    SourcePosition p = positionOfCall(start, cur, positions);
                    report(diagnostics, p, cur.name());
                }
                continue;
            }
            for (IRMethod nxt : callees.getOrDefault(cur, Set.of())) {
                if (seen.add(nxt)) queue.add(nxt);
            }
        }
    }

    private static SourcePosition positionOfCall(IRMethod from, IRMethod target,
                                                 Map<IRMethod, Map<KofOperation, SourcePosition>> positions) {
        Map<KofOperation, SourcePosition> pos = positions.get(from);
        if (pos != null) {
            for (IRBasicBlock bb : from.basicBlocks()) {
                for (KofOperation op : bb.operations()) {
                    if (op instanceof KofCall kc && target.name().equals(kc.methodName())) {
                        SourcePosition sp = pos.get(op);
                        if (sp != null) return sp;
                    }
                }
            }
            for (SourcePosition sp : pos.values()) {
                if (sp != null) return sp;
            }
        }
        return null;
    }

    private static void report(DiagnosticCollector diagnostics, SourcePosition p, String callee) {
        diagnostics.error(p != null ? p.file() : "",
                p != null ? p.line() : 0,
                p != null ? p.column() : 0, 0,
                "extern call reached from a spawn worker through '" + callee
                        + "' is not supported on this cross target: the raw-clone worker TCBs"
                        + " corrupt the glibc heap when the extern path touches stdio/IO"
                        + " concurrently (measured, known-bugs §1286, issue #1172/#1221) —"
                        + " call the extern from main, or make the worker IO-free until the"
                        + " pthread-shape spawn lands",
                "CONC0xx");
    }

    /** An extern call the lowerer emits as {@code KofCall(kof.ffi, "lib::sym", ...)}. */
    private static boolean isExternCall(KofCall kc) {
        Type o = kc.ownerType();
        return o instanceof Type.ClassType ct && "kof".equals(ct.packageName())
                && "ffi".equals(ct.name()) && kc.methodName() != null
                && kc.methodName().contains("::");
    }

    private static IRMethod resolve(Map<String, Map<String, IRMethod>> byClass, KofCall kc) {
        if (!(kc.ownerType() instanceof Type.ClassType ct)) return null;
        String pkg = ct.packageName() == null ? "" : ct.packageName();
        String name = ct.name() == null ? "" : ct.name();
        String full = pkg.isEmpty() ? name : pkg + "/" + name;
        Map<String, IRMethod> ms = byClass.get(full);
        if (ms == null) {
            // the owner may be a nested/local class named differently; try simple name
            for (Map.Entry<String, Map<String, IRMethod>> e : byClass.entrySet()) {
                if (e.getKey().endsWith("/" + name) || e.getKey().equals(name)) {
                    ms = e.getValue();
                    break;
                }
            }
        }
        if (ms == null) return null;
        return ms.get(kc.methodName());
    }
}
