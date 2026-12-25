package dev.kof.compiler;

import java.util.List;

/** §1273: o braço de TEXTO do `File.writeBytes(text)`. Um argumento String/Char
 *  no x86-64 toma a face `kof_io_write_text_bytes` (byte por caractere, UTF-8
 *  como no JVM); o braço `Int[]` e os alvos cross/JS ficam como estavam. Mora
 *  aqui para o emissor de chamadas builtin não passar de 600 linhas. */
final class IoTextArm {

    private IoTextArm() {}

    /** A face efetiva do `writeBytes`: troca só para o braço de TEXTO no x86-64. */
    static KofIo.IoCall writeBytesFace(CompilerDriver driver, MethodCallExpr mc,
                                       KofIo.IoCall ioCall, List<IRLocalVariable> locals) {
        if (!"kof_io_write_bytes".equals(ioCall.function())) return ioCall;
        if (driver.target != Target.NATIVE) return ioCall;
        if (mc.arguments().size() != 1) return ioCall;
        if (!isText(ExpressionTyper.inferExprType(driver, mc.arguments().get(0), locals))) {
            return ioCall;
        }
        return new KofIo.IoCall("kof_io_write_text_bytes", ioCall.returnType(),
                List.of(BuiltinTypes.STRING));
    }

    static boolean isText(Type t) {
        if (t == BuiltinTypes.STRING) return true;
        return t instanceof Type.PrimitiveType pt && "char".equals(pt.name());
    }
}
