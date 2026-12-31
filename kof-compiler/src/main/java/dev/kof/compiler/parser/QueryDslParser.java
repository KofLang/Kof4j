package dev.kof.compiler.parser;

import dev.kof.compiler.ExpressionNode;
import dev.kof.compiler.IdentifierExpr;
import dev.kof.compiler.QueryDslExpr;
import dev.kof.compiler.SourcePosition;
import dev.kof.compiler.TokenType;

import java.util.ArrayList;
import java.util.List;

/**
 * Query DSL e o identificador/literal de campo do {@code orderBy} — extraído
 * de {@code ExpressionParser} para o gate check_500 (a classe cruzou 600
 * linhas com a fatia do operador elvis, #1108).
 */
final class QueryDslParser {

    private QueryDslParser() {}

    /**
     * Query DSL tipada (ORM001): {@code Entity.query(db) { where age > 18;
     * orderBy name desc; limit 10 }}. Consome o bloco {@code { ... }} e
     * devolve um {@link QueryDslExpr}; o lowering (CompilerDriver) gera
     * {@code db.query<Entity>(db, "SELECT ...", binds...)}.
     */
    static ExpressionNode parseQueryDsl(ParseContext ctx, SourcePosition pos,
                                        String entity, ExpressionNode dbArg) {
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
                orderFields.add(parseIdentifierOrLiteral(ctx));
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
}
