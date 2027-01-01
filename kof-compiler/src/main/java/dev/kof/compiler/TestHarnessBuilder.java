package dev.kof.compiler;

import java.util.ArrayList;
import java.util.List;

/**
 * Síntese do {@code main} runner do {@code kof test} (X8) — a fonte única do
 * catálogo de testes. Extraído do {@code CompilerDesugar} (regra 7: o nome é
 * a responsabilidade).
 *
 * <p>Fatia 3 ({@code D-COMPLETE-FIRST}, 26/09): tags opcionais no primitivo
 * ({@code test "nome", "smoke" { }}), filtro por tag decidido em COMPILE-TIME
 * (propriedade de sistema {@code kof.test.tag} — o harness é gerado no processo
 * que compila, então JVM/Script/Native/JS executam TODOS o mesmo catálogo
 * filtrado, paridade rule-5 por construção) e fixtures {@code setup()} /
 * {@code teardown()} como funções top-level comuns (zero sintaxe nova —
 * SG-023 iii mantido na superfície; a fatia acrescenta a SEMÂNTICA do runner:
 * setup que falha = SKIP nomeado do teste (não-falha, não-conta como
 * executado); teardown roda por {@code finally} em todo teste que o setup
 * deixou rodar — inclusive os que falham).</p>
 *
 * <p>#1276 (01/01/2027): uma suíte grande num único {@code main} estourava o
 * limite de 64 KB de bytecode da JVM ({@code COMP002: Method too large}). Acima
 * de {@link #CHUNK_LIMIT} testes o corpo é dividido em funções
 * {@code __kof_chunk_N() -> Int} (cada uma devolve quantas falhas contou) e o
 * {@code main} só soma os retornos — saída idêntica, mesmo catálogo, todos os
 * targets; suítes pequenas mantêm o {@code main} único byte-a-byte.</p>
 */
final class TestHarnessBuilder {

    private TestHarnessBuilder() {}

    /** Testes por função-chunk: mantém cada método gerado bem abaixo de 64 KB
     *  mesmo no pior caso (setup + teardown por teste). */
    static final int CHUNK_LIMIT = 50;

    /** Uma entrada do catálogo: nome, função gerada e tags (fatia 3). */
    record Entry(String name, String functionName, List<String> tags) {}

    /**
     * §4.2 lifecycle names. {@code setup}/{@code teardown} are the original
     * fatia-3 fixture names; {@code beforeEach}/{@code afterEach} are their
     * §4.2 aliases and behave identically (zero new syntax — all four are
     * plain top-level zero-parameter {@code Void} functions). {@code beforeAll}/
     * {@code afterAll} are the once-per-run pair. The harness receives the
     * DECLARED name (not a canonical one) so a program that only declares
     * {@code beforeEach} still binds — no SEM015 on the absent alias.
     */
    static final String SETUP = "setup";
    static final String BEFORE_EACH = "beforeEach";
    static final String TEARDOWN = "teardown";
    static final String AFTER_EACH = "afterEach";
    static final String BEFORE_ALL = "beforeAll";
    static final String AFTER_ALL = "afterAll";

    static List<FunctionDeclarationNode> build(List<Entry> tests, String currentSourceName,
                                               String setupName, String teardownName, String tagFilter,
                                               String beforeAllName, String afterAllName) {
        SourcePosition p = new SourcePosition(
                currentSourceName != null ? currentSourceName : "", 0, 0, 0, 0);
        boolean filtering = tagFilter != null && !tagFilter.isEmpty();
        List<Entry> kept = tests;
        if (filtering) {
            kept = new ArrayList<>();
            for (Entry t : tests) {
                if (matchesAnyTag(t.tags(), tagFilter)) kept.add(t);
            }
        }
        if (kept.size() <= CHUNK_LIMIT) {
            return List.of(buildSingle(tests, kept, p, filtering, tagFilter,
                    setupName, teardownName, beforeAllName, afterAllName));
        }
        return buildChunked(tests.size(), kept, p, filtering, tagFilter,
                setupName, teardownName, beforeAllName, afterAllName);
    }

    private static FunctionDeclarationNode buildSingle(List<Entry> tests, List<Entry> kept,
                                                       SourcePosition p, boolean filtering, String tagFilter,
                                                       String setupName, String teardownName,
                                                       String beforeAllName, String afterAllName) {
        boolean hasSetup = setupName != null;
        boolean hasTeardown = teardownName != null;
        List<StatementNode> body = new ArrayList<>();
        if (filtering) {
            body.add(new ExpressionStmt(p, callPrintln(p, concat(p,
                    new LiteralExpr(p, ConcreteLiteralKind.STRING,
                            "kof test: tag '" + tagFilter + "' ("),
                    new LiteralExpr(p, ConcreteLiteralKind.INT, String.valueOf(kept.size())),
                    new LiteralExpr(p, ConcreteLiteralKind.STRING,
                            " of " + tests.size() + ")")))));
            if (kept.isEmpty()) {
                body.add(new ExpressionStmt(p, callPrintln(p, new LiteralExpr(p,
                        ConcreteLiteralKind.STRING,
                        "no tests with tag '" + tagFilter + "' (of " + tests.size() + ")"))));
                return new FunctionDeclarationNode(p, List.of(), "void", "main",
                        List.of(), List.of(), List.of(), List.copyOf(body));
            }
        }
        ExpressionNode failedVar = new IdentifierExpr(p, "__kof_failed");
        body.add(new VarDeclStmt(p, "Int", "__kof_failed",
                new LiteralExpr(p, ConcreteLiteralKind.INT, "0")));
        if (beforeAllName != null) {
            body.addAll(beforeAllStmts(p, beforeAllName, failedVar));
        }
        int i = 0;
        for (Entry test : kept) {
            body.addAll(testBlock(p, test, i++, hasSetup, setupName, hasTeardown,
                    teardownName, beforeAllName, failedVar));
        }
        if (afterAllName != null) {
            body.addAll(afterAllStmts(p, afterAllName, failedVar));
        }
        body.addAll(summaryStmts(p, failedVar, kept.size()));
        return new FunctionDeclarationNode(p, List.of(), "void", "main",
                List.of(), List.of(), List.of(), List.copyOf(body));
    }

    private static List<FunctionDeclarationNode> buildChunked(
            int totalTests, List<Entry> kept, SourcePosition p, boolean filtering, String tagFilter,
            String setupName, String teardownName, String beforeAllName, String afterAllName) {
        boolean hasSetup = setupName != null;
        boolean hasTeardown = teardownName != null;
        boolean hasBeforeAll = beforeAllName != null;
        ExpressionNode mainFailed = new IdentifierExpr(p, "__kof_failed");
        List<StatementNode> mainBody = new ArrayList<>();
        if (filtering) {
            mainBody.add(new ExpressionStmt(p, callPrintln(p, concat(p,
                    new LiteralExpr(p, ConcreteLiteralKind.STRING,
                            "kof test: tag '" + tagFilter + "' ("),
                    new LiteralExpr(p, ConcreteLiteralKind.INT, String.valueOf(kept.size())),
                    new LiteralExpr(p, ConcreteLiteralKind.STRING,
                            " of " + totalTests + ")")))));
        }
        mainBody.add(new VarDeclStmt(p, "Int", "__kof_failed",
                new LiteralExpr(p, ConcreteLiteralKind.INT, "0")));
        if (hasBeforeAll) {
            mainBody.addAll(beforeAllStmts(p, beforeAllName, mainFailed));
        }
        List<FunctionDeclarationNode> fns = new ArrayList<>();
        int chunkNo = 0;
        for (int start = 0; start < kept.size(); start += CHUNK_LIMIT) {
            int end = Math.min(kept.size(), start + CHUNK_LIMIT);
            String chunkName = "__kof_chunk_" + chunkNo++;
            ExpressionNode chunkFailed = new IdentifierExpr(p, "__kof_failed");
            List<StatementNode> chunkBody = new ArrayList<>();
            chunkBody.add(new VarDeclStmt(p, "Int", "__kof_failed",
                    new LiteralExpr(p, ConcreteLiteralKind.INT, "0")));
            for (int i = start; i < end; i++) {
                chunkBody.addAll(testBlock(p, kept.get(i), i, hasSetup, setupName, hasTeardown,
                        teardownName, beforeAllName, chunkFailed));
            }
            chunkBody.add(new ReturnStmt(p, new IdentifierExpr(p, "__kof_failed")));
            List<FormalParameterNode> params = hasBeforeAll
                    ? List.of(new FormalParameterNode(p, List.of(), "Bool", "__kof_before_all_ok"))
                    : List.of();
            fns.add(new FunctionDeclarationNode(p, List.of(), "Int", chunkName,
                    params, List.of(), List.of(), List.copyOf(chunkBody)));
            List<ExpressionNode> args = hasBeforeAll
                    ? List.of(new IdentifierExpr(p, "__kof_before_all_ok"))
                    : List.of();
            mainBody.add(new ExpressionStmt(p, new AssignmentExpr(p, mainFailed, "=",
                    new BinaryExpr(p, "+", mainFailed,
                            new MethodCallExpr(p, null, chunkName, List.of(), args)))));
        }
        if (afterAllName != null) {
            mainBody.addAll(afterAllStmts(p, afterAllName, mainFailed));
        }
        mainBody.addAll(summaryStmts(p, mainFailed, kept.size()));
        fns.add(new FunctionDeclarationNode(p, List.of(), "void", "main",
                List.of(), List.of(), List.of(), List.copyOf(mainBody)));
        return fns;
    }

    private static List<StatementNode> beforeAllStmts(SourcePosition p, String beforeAllName,
                                                      ExpressionNode failedVar) {
        List<StatementNode> out = new ArrayList<>();
        out.add(new VarDeclStmt(p, "Bool", "__kof_before_all_ok",
                new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "true")));
        List<StatementNode> beforeAllCatch = List.of(
                new ExpressionStmt(p, callPrintln(p, concat(p,
                        new LiteralExpr(p, ConcreteLiteralKind.STRING,
                                "beforeAll failed: "),
                        new IdentifierExpr(p, "e")))),
                new ExpressionStmt(p, new AssignmentExpr(p,
                        new IdentifierExpr(p, "__kof_before_all_ok"), "=",
                        new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "false"))),
                new ExpressionStmt(p, new AssignmentExpr(p, failedVar, "=",
                        new BinaryExpr(p, "+", failedVar,
                                new LiteralExpr(p, ConcreteLiteralKind.INT, "1")))));
        out.add(new TryStmt(p,
                List.of(new ExpressionStmt(p,
                        new MethodCallExpr(p, null, beforeAllName, List.of(), List.of()))),
                List.of(new CatchClause(p, "String", "e", beforeAllCatch)),
                List.of()));
        return out;
    }

    private static List<StatementNode> afterAllStmts(SourcePosition p, String afterAllName,
                                                     ExpressionNode failedVar) {
        List<StatementNode> afterAllCatch = List.of(
                new ExpressionStmt(p, callPrintln(p, concat(p,
                        new LiteralExpr(p, ConcreteLiteralKind.STRING,
                                "afterAll failed: "),
                        new IdentifierExpr(p, "e")))),
                new ExpressionStmt(p, new AssignmentExpr(p, failedVar, "=",
                        new BinaryExpr(p, "+", failedVar,
                                new LiteralExpr(p, ConcreteLiteralKind.INT, "1")))));
        return List.of(new TryStmt(p,
                List.of(new ExpressionStmt(p,
                        new MethodCallExpr(p, null, afterAllName, List.of(), List.of()))),
                List.of(new CatchClause(p, "String", "e", afterAllCatch)),
                List.of()));
    }

    private static List<StatementNode> summaryStmts(SourcePosition p, ExpressionNode failedVar,
                                                    int total) {
        List<StatementNode> out = new ArrayList<>();
        out.add(new ExpressionStmt(p, callPrintln(p,
                new LiteralExpr(p, ConcreteLiteralKind.STRING, "────────"))));
        ExpressionNode summary = concat(p,
                failedVar,
                new LiteralExpr(p, ConcreteLiteralKind.STRING,
                        " failed of " + total + " tests"));
        out.add(new ExpressionStmt(p, callPrintln(p, summary)));
        out.add(new IfStmt(p,
                new BinaryExpr(p, ">", failedVar, new LiteralExpr(p, ConcreteLiteralKind.INT, "0")),
                new BlockStmt(p, List.of(new ExpressionStmt(p, new MethodCallExpr(p,
                        new IdentifierExpr(p, "process"), "exit", List.of(),
                        List.of(new LiteralExpr(p, ConcreteLiteralKind.INT, "1")))))),
                null));
        return out;
    }

    private static List<StatementNode> testBlock(SourcePosition p, Entry test, int index,
                                                 boolean hasSetup, String setupName,
                                                 boolean hasTeardown, String teardownName,
                                                 String beforeAllName, ExpressionNode failedVar) {
        String name = test.name();
        ExpressionNode nameLit = new LiteralExpr(p, ConcreteLiteralKind.STRING, name);
        List<StatementNode> runBody = new ArrayList<>();
        runBody.add(testCall(p, test));
        runBody.add(new ExpressionStmt(p, callPrintln(p, concat(p,
                new LiteralExpr(p, ConcreteLiteralKind.STRING, "PASS "), nameLit))));
        List<StatementNode> catchBody = new ArrayList<>();
        catchBody.add(new ExpressionStmt(p, callPrintln(p, concat(p,
                new LiteralExpr(p, ConcreteLiteralKind.STRING, "FAIL "), nameLit,
                new LiteralExpr(p, ConcreteLiteralKind.STRING, ": "),
                new IdentifierExpr(p, "e")))));
        catchBody.add(new ExpressionStmt(p, new AssignmentExpr(p, failedVar, "=",
                new BinaryExpr(p, "+", failedVar,
                        new LiteralExpr(p, ConcreteLiteralKind.INT, "1")))));
        List<StatementNode> finalizers = new ArrayList<>();
        if (hasTeardown) {
            List<StatementNode> teardownCatch = List.of(
                    new ExpressionStmt(p, callPrintln(p, concat(p,
                            new LiteralExpr(p, ConcreteLiteralKind.STRING,
                                    "teardown failed: "),
                            new IdentifierExpr(p, "e")))),
                    new ExpressionStmt(p, new AssignmentExpr(p, failedVar, "=",
                            new BinaryExpr(p, "+", failedVar,
                                    new LiteralExpr(p, ConcreteLiteralKind.INT, "1")))));
            finalizers.add(new TryStmt(p,
                    List.of(new ExpressionStmt(p,
                            new MethodCallExpr(p, null, teardownName, List.of(), List.of()))),
                    List.of(new CatchClause(p, "String", "e", teardownCatch)),
                    List.of()));
        }
        List<StatementNode> runInner = List.of(
                new TryStmt(p, runBody, List.of(new CatchClause(p, "String", "e", catchBody)),
                        finalizers));
        List<StatementNode> testExecution = new ArrayList<>();
        if (!hasSetup) {
            testExecution.addAll(runInner);
        } else {
            String skipName = "__kof_skip_" + index;
            testExecution.add(new VarDeclStmt(p, "Bool", skipName,
                    new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "false")));
            List<StatementNode> setupCatch = new ArrayList<>();
            setupCatch.add(new ExpressionStmt(p, new AssignmentExpr(p,
                    new IdentifierExpr(p, skipName), "=",
                    new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "true"))));
            setupCatch.add(new ExpressionStmt(p, callPrintln(p, concat(p,
                    new LiteralExpr(p, ConcreteLiteralKind.STRING, "SKIP "), nameLit,
                    new LiteralExpr(p, ConcreteLiteralKind.STRING, ": setup failed: "),
                    new IdentifierExpr(p, "e")))));
            testExecution.add(new TryStmt(p,
                    List.of(new ExpressionStmt(p,
                            new MethodCallExpr(p, null, setupName, List.of(), List.of()))),
                    List.of(new CatchClause(p, "String", "e", setupCatch)), List.of()));
            testExecution.add(new IfStmt(p,
                    new BinaryExpr(p, "==", new IdentifierExpr(p, skipName),
                            new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "false")),
                    new BlockStmt(p, runInner), null));
        }
        if (beforeAllName != null) {
            List<StatementNode> out = new ArrayList<>();
            out.add(new IfStmt(p,
                    new BinaryExpr(p, "==", new IdentifierExpr(p, "__kof_before_all_ok"),
                            new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "true")),
                    new BlockStmt(p, testExecution),
                    new BlockStmt(p, List.of(new ExpressionStmt(p, callPrintln(p, concat(p,
                            new LiteralExpr(p, ConcreteLiteralKind.STRING, "SKIP "), nameLit,
                            new LiteralExpr(p, ConcreteLiteralKind.STRING,
                                    ": beforeAll failed"))))))));
            return out;
        }
        return testExecution;
    }

    /**
     * §7.1 multi-tag: o valor de {@code --tag} é uma lista separada por vírgula e
     * casa por DISJUNÇÃO (OR) — {@code --tag smoke,ui} mantém todo teste que
     * carregue QUALQUER uma das tags. Um valor simples (sem vírgula) é o caso de
     * uma tag só e mantém o contrato histórico byte a byte (rule 2). Espaços em
     * volta de cada tag são ignorados; um item vazio é descartado (não casa).
     */
    static boolean matchesAnyTag(List<String> tags, String filter) {
        for (String part : filter.split(",", -1)) {
            String want = part.trim();
            if (!want.isEmpty() && tags.contains(want)) return true;
        }
        return false;
    }

    private static StatementNode testCall(SourcePosition p, Entry test) {
        return new ExpressionStmt(p,
                new MethodCallExpr(p, null, test.functionName(), List.of(), List.of()));
    }

    static ExpressionNode concat(SourcePosition p, ExpressionNode... parts) {
        ExpressionNode acc = parts[0];
        for (int j = 1; j < parts.length; j++) {
            acc = new BinaryExpr(p, "+", acc, parts[j]);
        }
        return acc;
    }

    static ExpressionNode callPrintln(SourcePosition p, ExpressionNode arg) {
        return new MethodCallExpr(p, null, "println", List.of(), List.of(arg));
    }
}
