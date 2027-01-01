package dev.kof.compiler.wasm;

import dev.kof.compiler.ClassLayout;
import dev.kof.compiler.FieldLayout;
import dev.kof.compiler.Type;

import java.util.Map;

import static dev.kof.compiler.wasm.WasmScalarOps.typeName;

/** Despacho de largura de campo de record no bump heap WASI (15.3d inc2). */
final class WasmRecordOps {

    /** Shape-only: campo de classe = handle i32 (aninhamento; o guard do
     * KofNewObject valida que a classe e um record conhecido). */
    static boolean isRecordClassField(Type t) {
        return t instanceof Type.ClassType;
    }


    private WasmRecordOps() {
    }

    static boolean isStringField(Type t) {
        if (t instanceof Type.ClassType ct) {
            String n = ct.name().replace('/', '.').replace("$", ".");
            return "String".equals(n) || "java.lang.String".equals(n) || n.endsWith(".String");
        }
        return false;
    }

    static boolean isI32Field(Type t) {
        String n = typeName(t);
        return "bool".equalsIgnoreCase(n) || "boolean".equalsIgnoreCase(n) || isStringField(t);
    }

    /** Int/Long/Char empilham i64 (emitLiteral 15.2 medido); Bool/handle-String = i32. */
    static boolean isWideField(Type t) {
        return isI64Field(t) || "char".equalsIgnoreCase(typeName(t));
    }

    static boolean isF64Field(Type t) {
        return "double".equalsIgnoreCase(typeName(t));
    }

    static boolean isI64Field(Type t) {
        return t instanceof Type.PrimitiveType pt
                && ("int".equalsIgnoreCase(pt.name()) || "long".equalsIgnoreCase(pt.name()));
    }

    /** Profundidade maxima de aninhamento record-em-record (slice D): os slots de
     * scratch por nivel sao alocados em funcao disso; record e valor — ciclo e
     * impossivel, mas o stack de defesa devolve 0 em vez de recursar o programa. */
    static int maxRecordNesting(Map<String, ClassLayout> records) {
        int best = 0;
        for (String name : records.keySet()) {
            best = Math.max(best, recordNesting(name, records, new java.util.HashSet<>(), 0));
        }
        return best;
    }

    private static int recordNesting(String name, Map<String, ClassLayout> records,
            java.util.Set<String> stack, int depth) {
        if (!stack.add(name)) return 0;
        ClassLayout lay = records.get(name);
        int best = depth;
        if (lay != null) {
            for (FieldLayout f : lay.fields()) {
                if (f.type() instanceof Type.ClassType ct) {
                    String inner = typeName(ct);
                    if (records.containsKey(inner)) {
                        best = Math.max(best, 1 + recordNesting(inner, records, stack, depth + 1));
                    }
                }
            }
        }
        stack.remove(name);
        return best;
    }

}
