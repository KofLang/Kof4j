package dev.kof.compiler;

import dev.kof.compiler.parser.Lexer;
import dev.kof.compiler.parser.Parser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Injects the pure-Kof regex engine ({@code dev/kof/regex-engine.kf}) into the
 * merged compilation unit when the program uses the regex String members
 * ({@code matches}/{@code replaceAll}/{@code replaceFirst}) on JS/Native, or
 * {@code validation.matches} on JS/Native (MISSÃO 1.0 A13, 01/01/2027).
 *
 * <p>Same virtual-host mechanism as {@code kof.pagination}/{@code kof.orm.history},
 * except the trigger is a CALL SHAPE instead of an import: the members are
 * builtin String methods (no import). The detection scans the parsed AST for a
 * {@code MethodCallExpr} named matches/replaceAll/replaceFirst — so a program
 * that never touches regex pays nothing (artifact-size gates unchanged).
 * Collision with a user declaration of one of the engine's top-level names
 * skips the injection (same "collision is a signal" rule as the other hosts).
 */
final class CompilerRegex {

    private CompilerRegex() {}

    private static final String RESOURCE = "/dev/kof/regex-engine.kf";

    private static final java.util.Set<String> ENGINE_DECLS = java.util.Set.of(
            "KofRegexCompiler", "kofRegexMatches", "kofRegexFind", "kofRegexReplace",
            "kofRegexReplaceFirst", "kofRegexReplaceAll", "kofRegexValidationMatches",
            "kofRegexRun", "kofRegexExpand", "kofRegexPrepare", "kofRegexReset",
            "kofRegexClassMatch", "kofRegexIsWord", "kofRegexCharAt", "kofRegexAnchorOk",
            "kofRegexCopyCaps");

    static CompilationUnitNode injectHostIfNeeded(CompilerDriver driver,
                                                  CompilationUnitNode unit,
                                                  DiagnosticCollector diagnostics) {
        if (!StringRegexCalls.engineTarget(driver.target)) return unit;
        if (!usesRegexMember(unit)) return unit;
        for (AstNode d : unit.declarations()) {
            String name = null;
            if (d instanceof TypeDeclarationNode t) name = t.name();
            else if (d instanceof FunctionDeclarationNode f) name = f.name();
            if (name != null && ENGINE_DECLS.contains(name)) return unit;
        }
        CompilationUnitNode hostUnit = parseHostResource(diagnostics);
        if (hostUnit == null) return null;
        List<AstNode> decls = new ArrayList<>(unit.declarations());
        for (AstNode d : hostUnit.declarations()) {
            driver.declarationPackages.put(d, "");
            decls.add(d);
        }
        return new CompilationUnitNode(unit.position(), unit.packageName(),
                unit.imports(), decls);
    }

    /** Reflection walk over the AST records: any MethodCallExpr named
     *  matches/replaceAll/replaceFirst triggers the engine (the String member
     *  or validation.matches — both need it on JS/Native). */
    private static boolean usesRegexMember(Object root) {
        return scan(root, 0);
    }

    private static boolean scan(Object o, int depth) {
        if (o == null || depth > 100000) return false;
        if (o instanceof MethodCallExpr mc) {
            String m = mc.methodName();
            if ("matches".equals(m) || "replaceAll".equals(m) || "replaceFirst".equals(m)) {
                return true;
            }
        }
        if (o instanceof java.util.Collection<?> c) {
            for (Object e : c) if (scan(e, depth + 1)) return true;
            return false;
        }
        if (o instanceof java.util.Optional<?> op) {
            return op.isPresent() && scan(op.get(), depth + 1);
        }
        if (o.getClass().isArray()) {
            int n = java.lang.reflect.Array.getLength(o);
            for (int i = 0; i < n; i++) if (scan(java.lang.reflect.Array.get(o, i), depth + 1)) return true;
            return false;
        }
        if (o instanceof Iterable<?> it) {
            for (Object e : it) if (scan(e, depth + 1)) return true;
            return false;
        }
        if (o instanceof java.util.Map<?, ?> mp) {
            for (Object e : mp.values()) if (scan(e, depth + 1)) return true;
            return false;
        }
        if (!o.getClass().getName().startsWith("dev.kof.compiler.")) return false;
        if (o instanceof java.lang.Record rec) {
            for (var rc : rec.getClass().getRecordComponents()) {
                try {
                    Object v = rc.getAccessor().invoke(rec);
                    if (scan(v, depth + 1)) return true;
                } catch (ReflectiveOperationException ignored) { }
            }
        }
        return false;
    }

    private static CompilationUnitNode parseHostResource(DiagnosticCollector diagnostics) {
        try (var in = CompilerDriver.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                diagnostics.error("", 0, 0, 0,
                        "regex engine host resource " + RESOURCE + " missing", "PKG003");
                return null;
            }
            String hostSource = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            DiagnosticCollector silent = new DiagnosticCollector();
            Lexer lexer = new Lexer(hostSource, "regex-engine.kf", silent);
            Parser parser = new Parser(lexer.tokenize(), silent, "regex-engine.kf");
            CompilationUnitNode hostUnit = parser.parse();
            if (silent.hasErrors() || hostUnit == null) {
                for (Diagnostic d : silent.getDiagnostics()) diagnostics.report(d);
                diagnostics.error("", 0, 0, 0, "regex engine host did not parse", "PKG003");
                return null;
            }
            return hostUnit;
        } catch (IOException e) {
            diagnostics.error("", 0, 0, 0,
                    "regex engine host could not be loaded: " + e.getMessage(), "PKG003");
            return null;
        }
    }
}
