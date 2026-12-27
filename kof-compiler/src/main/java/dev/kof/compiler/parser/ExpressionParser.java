package dev.kof.compiler.parser;
import dev.kof.compiler.ArrayAccessExpr;
import dev.kof.compiler.AssignmentExpr;
import dev.kof.compiler.BinaryExpr;
import dev.kof.compiler.CompilerDriver;
import dev.kof.compiler.ConcreteLiteralKind;
import dev.kof.compiler.ExpressionNode;
import dev.kof.compiler.FieldAccessExpr;
import dev.kof.compiler.FormalParameterNode;
import dev.kof.compiler.IdentifierExpr;
import dev.kof.compiler.IfExpr;
import dev.kof.compiler.LambdaExpr;
import dev.kof.compiler.LiteralExpr;
import dev.kof.compiler.LiteralKind;
import dev.kof.compiler.MethodCallExpr;
import dev.kof.compiler.NewArrayExpr;
import dev.kof.compiler.NewExpr;
import dev.kof.compiler.QueryDslExpr;
import dev.kof.compiler.SourcePosition;
import dev.kof.compiler.StatementNode;
import dev.kof.compiler.SwitchExpr;
import dev.kof.compiler.SwitchExprCase;
import dev.kof.compiler.Token;
import dev.kof.compiler.TokenType;
import dev.kof.compiler.UnaryExpr;

import java.util.ArrayList;
import java.util.List;

/**
 * Expressões (REFACTOR-500, FASE 7): assignment, binary, unary, postfix,
 * primary, lambdas, new/call, switch-expressão e Query DSL. Move o cursor
 * do {@link ParseContext} — nunca duplica estado.
 */
public class ExpressionParser {

    static ExpressionNode parseExpression(ParseContext ctx) {
        if (ctx.check(TokenType.SWITCH)) {
            return ExpressionParser.parseSwitchExpression(ctx);
        }
        return ExpressionParser.parseAssignment(ctx);
    }

    static ExpressionNode parseAssignment(ParseContext ctx) {
        ExpressionNode left = ExpressionParser.parseBinary(ctx, 0);
        if (ctx.check(TokenType.EQUAL, TokenType.PLUS_EQUAL, TokenType.MINUS_EQUAL,
                TokenType.STAR_EQUAL, TokenType.SLASH_EQUAL, TokenType.PERCENT_EQUAL,
                TokenType.AMP_EQUAL, TokenType.PIPE_EQUAL, TokenType.CARET_EQUAL,
                TokenType.LESS_LESS_EQUAL, TokenType.GREATER_GREATER_EQUAL,
                TokenType.GREATER_GREATER_GREATER_EQUAL)) {
            String op = ctx.advance().value();
            ExpressionNode right = ExpressionParser.parseAssignment(ctx);
            return new AssignmentExpr(ctx.pos(), left, op, right);
        }
        return left;
    }

    static ExpressionNode parseBinary(ParseContext ctx, int minPrec) {
        ExpressionNode left = ExpressionParser.parseUnary(ctx);
        while (isBinaryOp(ctx) && precedence(ctx, ctx.peek().value()) >= minPrec) {
            Token opTok = ctx.advance();
            String op = opTok.value();
            int prec = precedence(ctx, op);
            if ("as".equals(op)) CastPrecedenceLint.lint(ctx, left, opTok);
            // `as`/`instanceof` recebem um TIPO à direita, e o type-ref PARA
            // no fim do tipo (#459): antes, o RHS caía em parseBinary e o
            // climbing do tipo engolia o operador+RHS seguintes
            // (`a as Double / 2.0` virava type-ref "?" e sumia com o ddiv —
            // NoClassDefFoundError em runtime). Agora o loop de precedência
            // recebe o operador de volta. O tipo-função (`() -> Int`) já é
            // coberto por parseTypeRef→parseFunctionTypeRef (bug 127).
            // `?:` (elvis) é direito-associativo: `a ?: b ?: c` = `a ?: (b ?: c)`,
            // então o lado direito usa a mesma precedência (não prec + 1). Desguga
            // para `if (a != null) a else b` — reusa o lowering de if-expression
            // que ja lida com null-check corretamente nos 4 alvos.
            ExpressionNode right = ("as".equals(op) || "instanceof".equals(op) || "?:".equals(op))
                    ? ("as".equals(op) || "instanceof".equals(op))
                            ? new IdentifierExpr(ctx.pos(), TypeParser.parseTypeRef(ctx))
                            : ExpressionParser.parseBinary(ctx, prec)
                    : ExpressionParser.parseBinary(ctx, prec + 1);
            if ("?:".equals(op)) {
                BinaryExpr cond = new BinaryExpr(ctx.pos(), "!=", left,
                        new LiteralExpr(ctx.pos(), ConcreteLiteralKind.NULL, "null"));
                left = new IfExpr(ctx.pos(), cond, left, right);
            } else {
                left = new BinaryExpr(ctx.pos(), op, left, right);
            }
        }
        return left;
    }

    static int precedence(ParseContext ctx, String op) {
        return switch (op) {
            case "?:" -> 0;
            case "||" -> 1;
            case "&&" -> 2;
            case "|", "^" -> 3;
            case "&" -> 4;
            case "==", "!=", "<", "<=", ">", ">=", "instanceof", "as" -> 5;
            case "<<", ">>", ">>>" -> 6;
            case "+", "-" -> 7;
            case "*", "/", "%" -> 8;
            default -> -1;
        };
    }

    static boolean isBinaryOp(ParseContext ctx) {
        return switch (ctx.peek().type()) {
            case PLUS, MINUS, STAR, SLASH, PERCENT,
                 EQUAL_EQUAL, BANG_EQUAL, LESS, LESS_EQUAL, GREATER, GREATER_EQUAL,
                 AMP_AMP, PIPE_PIPE, AMP, PIPE, CARET,
                 LESS_LESS, GREATER_GREATER, GREATER_GREATER_GREATER,
                 INSTANCEOF, AS, ELVIS -> true;
            default -> false;
        };
    }

    static ExpressionNode parseUnary(ParseContext ctx) {
        // spawn <expr> / await <expr> em posição de expressão — baixados como
        // chamadas sintéticas __kof_spawn_expr / __kof_await (sem AST novo)
        // #1002: o operando TEM de começar na MESMA linha do keyword — o
        // statement é baseado em linha, e um operando na linha seguinte é
        // sempre o statement SEGUINTE sendo roubado (o oráculo JVM morria
        // com VerifyError silencioso; o JS estourava o COMP002 interno)
        if (ctx.check(TokenType.SPAWN)) {
            SourcePosition p = ctx.pos();
            int kwLine = ctx.peek().line();
            String kw = ctx.peek().value();
            ctx.advance();
            if (ctx.check(TokenType.EOF) || ctx.peek().line() != kwLine) {
                ctx.error("\"" + kw + "\" requires an operand on the same line"
                        + " (spawn/await take an expression: spawn fn() / await handle)",
                        "PARSE041", kw);
                return new MethodCallExpr(p, null, "__kof_spawn_expr", List.of(),
                        List.of(new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "false")));
            }
            ExpressionNode e = ExpressionParser.parseUnary(ctx);
            return new MethodCallExpr(p, null, "__kof_spawn_expr", List.of(), List.of(e));
        }
        if (ctx.check(TokenType.AWAIT)) {
            SourcePosition p = ctx.pos();
            int kwLine = ctx.peek().line();
            String kw = ctx.peek().value();
            ctx.advance();
            if (ctx.check(TokenType.EOF) || ctx.peek().line() != kwLine) {
                ctx.error("\"" + kw + "\" requires an operand on the same line"
                        + " (spawn/await take an expression: spawn fn() / await handle)",
                        "PARSE041", kw);
                return new MethodCallExpr(p, null, "__kof_await", List.of(),
                        List.of(new LiteralExpr(p, ConcreteLiteralKind.BOOLEAN, "false")));
            }
            ExpressionNode e = ExpressionParser.parseUnary(ctx);
            return new MethodCallExpr(p, null, "__kof_await", List.of(), List.of(e));
        }
        if (ctx.check(TokenType.BANG)) {
            SourcePosition p = ctx.pos();
            ctx.advance();
            ExpressionNode operand = ExpressionParser.parseUnary(ctx);
            return new UnaryExpr(p, "!", operand, true);
        }
        if (ctx.check(TokenType.MINUS)) {
            SourcePosition p = ctx.pos();
            ctx.advance();
            ExpressionNode operand = ExpressionParser.parseUnary(ctx);
            return new UnaryExpr(p, "-", operand, true);
        }
        if (ctx.check(TokenType.PLUS_PLUS)) {
            SourcePosition p = ctx.pos();
            ctx.advance();
            ExpressionNode operand = ExpressionParser.parseUnary(ctx);
            return new UnaryExpr(p, "++", operand, true);
        }
        if (ctx.check(TokenType.MINUS_MINUS)) {
            SourcePosition p = ctx.pos();
            ctx.advance();
            ExpressionNode operand = ExpressionParser.parseUnary(ctx);
            return new UnaryExpr(p, "--", operand, true);
        }
        return ExpressionParser.parsePostfix(ctx);
    }

    /**
     * #692 — a trailing lambda's `{` must start on the SAME line as the token
     * that closes the call (`closures.md` §6 EBNF: `"(" [args] ")" block`).
     * Without this guard a bare `{ … }` block statement on the next line is
     * silently swallowed as a fabricated extra lambda argument (the `(` sibling
     * case at the LPAREN branch already had the equivalent guard).
     */
    private static boolean trailingLambdaSameLine(ParseContext ctx) {
        if (!ctx.check(TokenType.LBRACE)) return false;
        Token prev = ctx.pos > 0 ? ctx.tokens.get(ctx.pos - 1) : null;
        return prev != null && prev.line() == ctx.peek().line();
    }

    /**
     * Parses the {@code { ... }} of a trailing lambda — with explicit parameters
     * ({@code { s: Int -> ... }}, {@code { a, b -> ... }}) when the block opens
     * with a parameter list, else a 0-parameter block. The {@code LBRACE} is
     * current. All trailing-lambda call shapes (bare identifier, parenthesized
     * arguments, generic call, {@code receiver.method}) must use this so typed
     * parameters work everywhere, not only on {@code receiver.method} — the
     * graphics/gaming window form {@code Window("Pong") { frame { dt: Int -> ... } }}
     * relies on the parenthesized and nested-bare shapes.
     */
    private static LambdaExpr parseTrailingLambdaBlock(ParseContext ctx) {
        if (!LambdaParser.looksLikeLambdaBlockParams(ctx)) {
            return new LambdaExpr(ctx.pos(), List.of(), StatementParser.parseBlock(ctx));
        }
        List<FormalParameterNode> params = LambdaParser.parseLambdaBlockParams(ctx);
        ctx.expect(TokenType.ARROW, "Expected '->'", "PARSE042");
        List<StatementNode> body = new ArrayList<>();
        while (!ctx.check(TokenType.RBRACE) && !ctx.atEnd()) {
            body.add(StatementParser.parseStatement(ctx));
        }
        ctx.expect(TokenType.RBRACE, "Expected '}'", "PARSE025");
        return new LambdaExpr(ctx.pos(), params, body);
    }

    static ExpressionNode parsePostfix(ParseContext ctx) {
        ExpressionNode expr = ExpressionParser.parsePrimary(ctx);
        while (true) {
            if (trailingLambdaSameLine(ctx) && expr instanceof IdentifierExpr ie) {
                // trailing lambda call: identifier { ... } (transaction { ... })
                expr = new MethodCallExpr(ctx.pos(), null, ie.name(), List.of(),
                        List.of(ExpressionParser.parseTrailingLambdaBlock(ctx)));
            } else if (ctx.check(TokenType.DOT)) {
                ctx.advance();
                String field;
                if (ctx.check(TokenType.IDENTIFIER) || ctx.check(TokenType.AWAIT) || ctx.check(TokenType.SPAWN)) {
                    field = ctx.advance().value();
                } else if (ctx.isTypeKeywordField()) {
                    // type keywords are valid method names after a dot
                    // (config.int, user.toString, ...)
                    field = ctx.advance().value();
                } else {
                    field = ctx.expectId("Expected field name", "PARSE039");
                }
                if (trailingLambdaSameLine(ctx)) {
                    // trailing lambda call: receiver.method { ... } — the
                    // block is the final argument of the method call.
                    // With explicit parameters (receiver.method { s -> ... }
                    // or { s: Int -> ... }) the block is a typed lambda: the
                    // remaining statements up to '}' form the lambda body.
                    expr = new MethodCallExpr(ctx.pos(), expr, field, List.of(),
                            List.of(ExpressionParser.parseTrailingLambdaBlock(ctx)));
                } else {
                    expr = new FieldAccessExpr(ctx.pos(), expr, field);
                }
            } else if (ctx.check(TokenType.LBRACKET)) {
                SourcePosition p = ctx.pos();
                ctx.advance();
                ExpressionNode index = ExpressionParser.parseExpression(ctx);
                ctx.expect(TokenType.RBRACKET, "Expected ']'", "PARSE045");
                expr = new ArrayAccessExpr(p, expr, index);
            } else if (ctx.check(TokenType.LPAREN)) {
                // Previne chamada acidental se '(' está em outra linha e expr é literal ou terminador
                Token prevToken = ctx.pos > 0 ? ctx.tokens.get(ctx.pos - 1) : null;
                if (prevToken != null && prevToken.line() != ctx.peek().line()
                        && (expr instanceof LiteralExpr || expr instanceof LambdaExpr)) {
                    break;
                }
                List<ExpressionNode> args = ExpressionParser.parseArguments(ctx);
                if (trailingLambdaSameLine(ctx)) {
                    // Query DSL tipada: `Entity.query(db) { where ...; }` — o `{`
                    // é o token atual; parseQueryDsl consome o bloco.
                    if (expr instanceof FieldAccessExpr fa && "query".equals(fa.fieldName())
                            && fa.receiver() instanceof IdentifierExpr qr
                            && ctx.entityNames.contains(qr.name()) && args.size() == 1) {
                        return ExpressionParser.parseQueryDsl(ctx, fa.position(), qr.name(), args.get(0));
                    }
                    args.add(ExpressionParser.parseTrailingLambdaBlock(ctx));
                }
                if (expr instanceof IdentifierExpr ie) {
                    expr = new MethodCallExpr(ctx.pos(), null, ie.name(), List.of(), args);
                } else if (expr instanceof FieldAccessExpr fa) {
                    expr = new MethodCallExpr(ctx.pos(), fa.receiver(), fa.fieldName(), List.of(), args);
                } else {
                    expr = new MethodCallExpr(ctx.pos(), expr, "", List.of(), args);
                }
            } else if (ctx.check(TokenType.LESS) && (expr instanceof IdentifierExpr || expr instanceof FieldAccessExpr)
                    && ExpressionParser.looksLikeGenericCall(ctx)) {
                List<String> typeArgs = ExpressionParser.parseCallTypeArguments(ctx);
                List<ExpressionNode> args = ExpressionParser.parseArguments(ctx);
                if (trailingLambdaSameLine(ctx)) {
                    args.add(ExpressionParser.parseTrailingLambdaBlock(ctx));
                }
                if (expr instanceof IdentifierExpr ie3) {
                    expr = new MethodCallExpr(ctx.pos(), null, ie3.name(), typeArgs, args);
                } else if (expr instanceof FieldAccessExpr fa2) {
                    expr = new MethodCallExpr(ctx.pos(), fa2.receiver(), fa2.fieldName(), typeArgs, args);
                }
            } else if (ctx.check(TokenType.PLUS_PLUS)
                    && (expr instanceof IdentifierExpr || expr instanceof FieldAccessExpr
                    || expr instanceof ArrayAccessExpr)) {
                ctx.advance();
                expr = new UnaryExpr(ctx.pos(), "++", expr, false);
            } else if (ctx.check(TokenType.MINUS_MINUS)
                    && (expr instanceof IdentifierExpr || expr instanceof FieldAccessExpr
                    || expr instanceof ArrayAccessExpr)) {
                ctx.advance();
                expr = new UnaryExpr(ctx.pos(), "--", expr, false);
            } else {
                break;
            }
        }
        return expr;
    }

    static ExpressionNode parsePrimary(ParseContext ctx) {
        if (ctx.check(TokenType.INT_LITERAL, TokenType.LONG_LITERAL, TokenType.FLOAT_LITERAL,
                TokenType.DOUBLE_LITERAL, TokenType.STRING_LITERAL, TokenType.CHAR_LITERAL,
                TokenType.BOOLEAN_LITERAL, TokenType.NULL_LITERAL)) {
            Token t = ctx.advance();
            LiteralKind kind = switch (t.type()) {
                case INT_LITERAL -> ConcreteLiteralKind.INT;
                case LONG_LITERAL -> ConcreteLiteralKind.LONG;
                case FLOAT_LITERAL -> ConcreteLiteralKind.FLOAT;
                case DOUBLE_LITERAL -> ConcreteLiteralKind.DOUBLE;
                case STRING_LITERAL -> ConcreteLiteralKind.STRING;
                case CHAR_LITERAL -> ConcreteLiteralKind.CHAR;
                case BOOLEAN_LITERAL -> ConcreteLiteralKind.BOOLEAN;
                case NULL_LITERAL -> ConcreteLiteralKind.NULL;
                default -> ConcreteLiteralKind.NULL;
            };
            // faixa de literais numéricos: Long fora do range crashava o
            // emit (NumberFormatException crua em CompilerDriver.emitExpression);
            // aqui vira diagnóstico limpo (bug 25).
            if (t.type() == TokenType.LONG_LITERAL) {
                try {
                    String raw = t.value().replaceAll("[lL]$", "");
                    if (raw.startsWith("0x") || raw.startsWith("0X")) {
                        Long.parseUnsignedLong(raw.substring(2), 16);
                    } else {
                        Long.parseLong(raw);
                    }
                } catch (NumberFormatException e) {
                    ctx.error("numeric literal out of range: " + t.value(), "PARSE084", t.value());
                    return new LiteralExpr(ctx.pos(), ConcreteLiteralKind.NULL, "0");
                }
            }
            // A mesma familia de crash existia em dois lados NAO cobertos
            // acima (CodeQL uncaught-number-format-exception #572/#573,
            // #238-#242): hex sem sufixo vira INT_LITERAL no lexer sem
            // checagem (>16 digitos estoura o parseUnsignedLong do lowering),
            // e FLOAT/DOUBLE chegavam crus ao lowering. Regra: somente o que
            // CRASHA vira PARSE084; o que hoje compila (ex.: 0x1FFFFFFFF
            // trunca para -1, 1e400 = Infinity — comportamento Java) nao muda
            // (freeze regra 3).
            if (t.type() == TokenType.INT_LITERAL
                    && (t.value().startsWith("0x") || t.value().startsWith("0X"))
                    && t.value().length() - 2 > 16) {
                ctx.error("numeric literal out of range: " + t.value(), "PARSE084", t.value());
                return new LiteralExpr(ctx.pos(), ConcreteLiteralKind.NULL, "0");
            }
            if (t.type() == TokenType.FLOAT_LITERAL || t.type() == TokenType.DOUBLE_LITERAL) {
                try {
                    String raw = t.value().replaceAll("[fFdD]$", "");
                    if (t.type() == TokenType.FLOAT_LITERAL) {
                        Float.parseFloat(raw);
                    } else {
                        Double.parseDouble(raw);
                    }
                } catch (NumberFormatException e) {
                    ctx.error("invalid float literal: " + t.value(), "PARSE084", t.value());
                    return new LiteralExpr(ctx.pos(), ConcreteLiteralKind.NULL, "0");
                }
            }
            return new LiteralExpr(ctx.pos(), kind, t.value());
        }
        if (ctx.check(TokenType.THIS)) {
            Token t = ctx.advance();
            return new IdentifierExpr(ctx.pos(), t.value());
        }
        if (ctx.check(TokenType.SUPER)) {
            Token t = ctx.advance();
            return new IdentifierExpr(ctx.pos(), t.value());
        }
        if (ctx.check(TokenType.IDENTIFIER)) {
            return new IdentifierExpr(ctx.pos(), ctx.advance().value());
        }
        if (ctx.check(TokenType.NEW)) {
            return ExpressionParser.parseNewExpression(ctx);
        }
        if (ctx.check(TokenType.LPAREN)) {
            if (LambdaParser.looksLikeLambdaParams(ctx)) {
                List<FormalParameterNode> params = LambdaParser.parseLambdaParams(ctx);
                ctx.expect(TokenType.ARROW, "Expected '->'", "PARSE042");
                return new LambdaExpr(ctx.pos(), params, LambdaParser.parseLambdaBody(ctx));
            }
            ctx.advance();
            ExpressionNode expr = ExpressionParser.parseExpression(ctx);
            ctx.expect(TokenType.RPAREN, "Expected ')'", "PARSE040");
            ctx.parenthesized.add(expr); // #1095: grupo explícito, o lint do `as` cala
            return expr;
        }
        if (ctx.check(TokenType.IF)) {
            SourcePosition p = ctx.pos();
            ctx.advance();
            ctx.expect(TokenType.LPAREN, "Expected '(' after if", "PARSE043");
            ExpressionNode condition = ExpressionParser.parseExpression(ctx);
            ctx.expect(TokenType.RPAREN, "Expected ')'", "PARSE040");
            ExpressionNode thenExpr = parseIfExprBranch(ctx);
            ctx.expect(TokenType.ELSE, "Expected 'else'", "PARSE044");
            ExpressionNode elseExpr = parseIfExprBranch(ctx);
            return new IfExpr(p, condition, thenExpr, elseExpr);
        }
        if (ctx.check(TokenType.SWITCH)) {
            return ExpressionParser.parseSwitchExpression(ctx);
        }
        if (ctx.check(TokenType.LBRACE)) {
            List<FormalParameterNode> params = new ArrayList<>();
            List<StatementNode> body = StatementParser.parseBlock(ctx);
            return new LambdaExpr(ctx.pos(), params, body);
        }
        ctx.error("Unexpected token in expression: " + ctx.peek().value(), "PARSE041",
                ctx.peek().value());
        ctx.advance();
        return new IdentifierExpr(ctx.pos(), "error");
    }

    static boolean looksLikeGenericCall(ParseContext ctx) {
        if (!ctx.check(TokenType.LESS)) return false;
        int i = ctx.pos + 1;
        int depth = 1;
        while (i < ctx.tokens.size()) {
            Token t = ctx.tokens.get(i);
            switch (t.type()) {
                case LESS -> depth++;
                case GREATER -> {
                    depth--;
                    if (depth == 0) return i + 1 < ctx.tokens.size() && ctx.tokens.get(i + 1).type() == TokenType.LPAREN;
                }
                case GREATER_GREATER -> {
                    depth -= 2;
                    if (depth == 0) return i + 1 < ctx.tokens.size() && ctx.tokens.get(i + 1).type() == TokenType.LPAREN;
                }
                case GREATER_GREATER_GREATER -> {
                    depth -= 3;
                    if (depth == 0) return i + 1 < ctx.tokens.size() && ctx.tokens.get(i + 1).type() == TokenType.LPAREN;
                }
                case IDENTIFIER, INT_TYPE, LONG_TYPE, FLOAT_TYPE, DOUBLE_TYPE, BOOL_TYPE,
                        BYTE_TYPE, SHORT_TYPE, CHAR_TYPE, STRING_TYPE, DOT, COMMA,
                        LBRACKET, RBRACKET, QUESTION, LPAREN, RPAREN, ARROW -> { }
                default -> {
                    return false;
                }
            }
            i++;
        }
        return false;
    }

    static List<String> parseCallTypeArguments(ParseContext ctx) {
        List<String> typeArgs = new ArrayList<>();
        Parser.splitShiftRight(ctx);
        ctx.expect(TokenType.LESS, "Expected '<'", "PARSE078");
        while (!ctx.check(TokenType.GREATER) && !ctx.atEnd()) {
            Parser.splitShiftRight(ctx);
            if (ctx.check(TokenType.IDENTIFIER) || TypeParser.isPrimitiveType(ctx)
                    || ctx.check(TokenType.LPAREN)) {
                String typeRef = TypeParser.parseTypeRef(ctx);
                while (ctx.check(TokenType.LBRACKET) && ctx.checkNext(TokenType.RBRACKET)) {
                    ctx.advance();
                    ctx.advance();
                    typeRef += "[]";
                }
                typeArgs.add(typeRef);
            } else {
                ctx.advance();
            }
            if (ctx.check(TokenType.COMMA)) ctx.advance();
        }
        Parser.splitShiftRight(ctx);
        ctx.expect(TokenType.GREATER, "Expected '>'", "PARSE079");
        return typeArgs;
    }

    /**
     * Switch como expressão (SYN001): {@code switch (e) { case A -> b; case T v -> c;
     * default -> d }}. Forma aditiva — os cases usam {@code ->} e o corpo de cada
     * caso é UMA expressão (o valor do caso). O {@code default} é obrigatório
     * (validado no analyzer, SEM032) — uma expressão não pode "cair" sem valor.
     */
    static ExpressionNode parseSwitchExpression(ParseContext ctx) {
        SourcePosition p = ctx.pos();
        ctx.advance(); // switch
        ctx.expect(TokenType.LPAREN, "Expected '(' after 'switch'", "PARSE070");
        ExpressionNode expr = ExpressionParser.parseExpression(ctx);
        ctx.expect(TokenType.RPAREN, "Expected ')'", "PARSE071");
        ctx.expect(TokenType.LBRACE, "Expected '{'", "PARSE072");
        List<SwitchExprCase> cases = new ArrayList<>();
        ExpressionNode defaultValue = null;
        while (!ctx.check(TokenType.RBRACE) && !ctx.atEnd()) {
            if (ctx.check(TokenType.CASE)) {
                SourcePosition cp = ctx.pos();
                ctx.advance();
                ExpressionNode value = StatementParser.parseSwitchCasePatternOrValue(ctx, cp);
                ctx.expect(TokenType.ARROW,
                        "switch expression requires '->' (the statement form uses ':')", "PARSE076");
                rejectBlockCaseBody(ctx);
                ExpressionNode body = ExpressionParser.parseExpression(ctx);
                cases.add(new SwitchExprCase(cp, value, body));
            } else if (ctx.check(TokenType.DEFAULT)) {
                ctx.advance();
                ctx.expect(TokenType.ARROW, "Expected '->' after 'default'", "PARSE077");
                rejectBlockCaseBody(ctx);
                defaultValue = ExpressionParser.parseExpression(ctx);
            } else {
                ctx.error("expected 'case' or 'default' in switch expression", "PARSE078");
                ctx.advance();
            }
        }
        ctx.expect(TokenType.RBRACE, "Expected '}'", "PARSE075");
        return new SwitchExpr(p, expr, cases, defaultValue);
    }

    /**
     * Switch-expressão (SYN001): cada case é UMA expressão — o corpus diz
     * "não há escopo de bloco" (`training/idioms/control-flow.md`). Um `{`
     * aqui é lido pelo parser como literal de lambda (block body) e o valor
     * do case vira um `Lambda0@...`/`[object Object]` silencioso (R6). Emite
     * diagnóstico em vez de aceitar lixo.
     */
    static void rejectBlockCaseBody(ParseContext ctx) {
        if (ctx.check(TokenType.LBRACE)) {
            ctx.error("switch expression: each case body is a SINGLE expression "
                    + "(no block scope); use the switch-statement (`case ...:`) for "
                    + "multiple statements", "PARSE094");
        }
    }

    private static ExpressionNode parseIfExprBranch(ParseContext ctx) {
        if (ctx.check(TokenType.LBRACE)) {
            ctx.advance();
            ExpressionNode expr = ExpressionParser.parseExpression(ctx);
            if (ctx.check(TokenType.SEMICOLON)) ctx.advance();
            ctx.expect(TokenType.RBRACE, "Expected '}' after if-expression branch", "PARSE045");
            return expr;
        }
        return ExpressionParser.parseExpression(ctx);
    }

    static List<ExpressionNode> parseArguments(ParseContext ctx) {
        ctx.expect(TokenType.LPAREN, "Expected '('", "PARSE042");
        List<ExpressionNode> args = new ArrayList<>();
        if (!ctx.check(TokenType.RPAREN)) {
            args.add(ExpressionParser.parseExpression(ctx));
            while (ctx.check(TokenType.COMMA)) {
                ctx.advance();
                args.add(ExpressionParser.parseExpression(ctx));
            }
        }
        ctx.expect(TokenType.RPAREN, "Expected ')'", "PARSE043");
        return args;
    }

    /**
     * Query DSL tipada (ORM001): {@code Entity.query(db) { where age > 18;
     * orderBy name desc; limit 10 }}. Consome o bloco {@code { ... }} e
     * devolve um {@link QueryDslExpr}; o lowering (CompilerDriver) gera
     * {@code db.query<Entity>(db, "SELECT ...", binds...)}.
     */
    static ExpressionNode parseQueryDsl(ParseContext ctx, SourcePosition pos, String entity, ExpressionNode dbArg) {
        ctx.expect(TokenType.LBRACE, "Expected '{'", "PARSE024");
        List<ExpressionNode> wheres = new ArrayList<>();
        List<ExpressionNode> orderFields = new ArrayList<>();
        List<String> orderDirs = new ArrayList<>();
        ExpressionNode limit = null;
        while (!ctx.check(TokenType.RBRACE) && !ctx.atEnd()) {
            if (ctx.wordIs("where")) {
                ctx.advance();
                wheres.add(ExpressionParser.parseExpression(ctx));
                ctx.expectSemicolon();
            } else if (ctx.wordIs("orderBy")) {
                ctx.advance();
                orderFields.add(ExpressionParser.parseIdentifierOrLiteral(ctx));
                String dir = "asc";
                if (ctx.wordIs("desc") || ctx.wordIs("asc")) {
                    dir = ctx.canonicalValue(ctx.advance().value());
                }
                orderDirs.add(dir);
                ctx.expectSemicolon();
            } else if (ctx.wordIs("limit")) {
                ctx.advance();
                limit = ExpressionParser.parseExpression(ctx);
                ctx.expectSemicolon();
            } else {
                ctx.error("Expected 'where', 'orderBy' or 'limit' in query block", "PARSE090");
                ctx.advance();
            }
        }
        ctx.expect(TokenType.RBRACE, "Expected '}' after query block", "PARSE025");
        return new QueryDslExpr(pos, entity, dbArg, wheres, orderFields, orderDirs, limit);
    }

    /** Identificador ou literal (para o campo do `orderBy`). */
    static ExpressionNode parseIdentifierOrLiteral(ParseContext ctx) {
        if (ctx.check(TokenType.IDENTIFIER)) {
            return new IdentifierExpr(ctx.pos(), ctx.advance().value());
        }
        return ExpressionParser.parsePrimary(ctx);
    }
    static ExpressionNode parseNewExpression(ParseContext ctx) {
        return ExpressionNewParser.parseNewExpression(ctx);
    }

    static String parseNewTypeRef(ParseContext ctx) {
        return ExpressionNewParser.parseNewTypeRef(ctx);
    }

}
