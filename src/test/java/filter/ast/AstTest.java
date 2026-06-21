package filter.ast;

import static org.junit.jupiter.api.Assertions.assertEquals;

import filter.ast.builder.AstBuilderPattern;
import filter.ast.builder.AstBuilderVisitor;
import filter.ast.builder.AstBuilders;
import filter.ast.nodes.CompOp;
import filter.ast.nodes.Expr;
import filter.ast.nodes.Value;
import org.junit.jupiter.api.Test;

public class AstTest {

    @Test
    void simpleArtistComparison() {
        Expr actual =
            AstBuilders.fromQuery(
                "artist == \"Beatles\"",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.Comparison(
                "artist",
                CompOp.EQ,
                new Value.Str("Beatles"));

        assertEquals(expected, actual);
    }

    @Test
    void andExpression() {
        Expr actual =
            AstBuilders.fromQuery(
                "artist == \"Beatles\" and year == 1965",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.And(
                new Expr.Comparison("artist", CompOp.EQ, new Value.Str("Beatles")),
                new Expr.Comparison("year", CompOp.EQ, new Value.Num(1965)));

        assertEquals(expected, actual);
    }

    @Test
    void orExpression() {
        Expr actual =
            AstBuilders.fromQuery(
                "artist == \"Beatles\" or year == 1965",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.Or(
                new Expr.Comparison("artist", CompOp.EQ, new Value.Str("Beatles")),
                new Expr.Comparison("year", CompOp.EQ, new Value.Num(1965)));

        assertEquals(expected, actual);
    }

    @Test
    void notExpression() {
        Expr actual =
            AstBuilders.fromQuery(
                "not artist == \"Beatles\"",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.Not(
                new Expr.Comparison("artist", CompOp.EQ, new Value.Str("Beatles")));

        assertEquals(expected, actual);
    }

    @Test
    void parenthesisExpression() {
        Expr actual =
            AstBuilders.fromQuery(
                "(year == 1965 or artist == \"Beatles\") and year > 1960",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.And(
                new Expr.Or(
                    new Expr.Comparison("year", CompOp.EQ, new Value.Num(1965)),
                    new Expr.Comparison("artist", CompOp.EQ, new Value.Str("Beatles"))),
                new Expr.Comparison("year", CompOp.GT, new Value.Num(1960)));

        assertEquals(expected, actual);
    }

    @Test
    void inListExpression() {
        Expr actual =
            AstBuilders.fromQuery(
                "genre in (\"rock\", \"jazz\")",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.InList(
                "genre",
                java.util.List.of(
                    new Value.Str("rock"),
                    new Value.Str("jazz")));

        assertEquals(expected, actual);
    }
    @Test
    void complexExpression() {
        Expr actual =
            AstBuilders.fromQuery(
                "genre in (\"rock\", \"jazz\") or year <= 1990 and not artist == \"Beatles\"",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.Or(
                new Expr.InList(
                    "genre",
                    java.util.List.of(
                        new Value.Str("rock"),
                        new Value.Str("jazz"))),
                new Expr.And(
                    new Expr.Comparison("year", CompOp.LE, new Value.Num(1990)),
                    new Expr.Not(
                        new Expr.Comparison("artist", CompOp.EQ, new Value.Str("Beatles")))));

        assertEquals(expected, actual);
    }
    @Test
    void doubleNotIsSimplified() {
        Expr actual =
            AstBuilders.fromQuery(
                "not not artist == \"Beatles\"",
                new AstBuilderPattern()::translate);

        Expr expected =
            new Expr.Comparison(
                "artist",
                CompOp.EQ,
                new Value.Str("Beatles"));

        assertEquals(expected, actual);
    }
    @Test
    void patternAndVisitorBuildSameAst() {
        String query =
            "genre in (\"rock\", \"jazz\") or year <= 1990 and not artist == \"Beatles\"";

        Expr patternExpr =
            AstBuilders.fromQuery(
                query,
                new AstBuilderPattern()::translate);

        Expr visitorExpr =
            AstBuilders.fromQuery(
                query,
                new AstBuilderVisitor()::translate);

        assertEquals(patternExpr, visitorExpr);
    }

}
