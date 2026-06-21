package filter.ast;

import filter.ast.builder.AstBuilderPattern;
import filter.ast.builder.AstBuilderVisitor;
import filter.ast.builder.AstBuilders;
import filter.ast.nodes.Expr;
import filter.ast.printer.AstPrinter;
import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

public class ApprovalTest {
    // TODO

    private final AstPrinter printer = new AstPrinter();

    @Test
    void approvePatternBuilderOutput() {
        String[] queries = {
            "artist == \"Beatles\"",
            "year == 1965",
            "artist == \"Beatles\" and year == 1965",
            "artist == \"Beatles\" or year <= 1990",
            "not artist == \"Beatles\"",
            "genre in (\"rock\", \"jazz\")",
            "genre in (\"rock\", \"jazz\") or year <= 1990 and not artist == \"Beatles\"",
            "(year <= 1990 or artist == \"Beatles\") and year > 1960"
        };

        StringBuilder result = new StringBuilder();

        for (String query : queries) {
            Expr expr =
                AstBuilders.fromQuery(
                    query,
                    new AstBuilderPattern()::translate);

            result.append("Query: ")
                .append(query)
                .append(System.lineSeparator());

            result.append("AST: ")
                .append(printer.toString(expr))
                .append(System.lineSeparator())
                .append(System.lineSeparator());
        }

        Approvals.verify(result.toString());
    }

    @Test
    void approvePatternAndVisitorComparison() {
        String[] queries = {
            "artist == \"Beatles\"",
            "artist == \"Beatles\" and year == 1965",
            "not artist == \"Beatles\"",
            "genre in (\"rock\", \"jazz\") or year <= 1990 and not artist == \"Beatles\""
        };

        StringBuilder result = new StringBuilder();

        for (String query : queries) {
            Expr patternExpr =
                AstBuilders.fromQuery(
                    query,
                    new AstBuilderPattern()::translate);

            Expr visitorExpr =
                AstBuilders.fromQuery(
                    query,
                    new AstBuilderVisitor()::translate);

            result.append("Query: ")
                .append(query)
                .append(System.lineSeparator());

            result.append("Pattern: ")
                .append(printer.toString(patternExpr))
                .append(System.lineSeparator());

            result.append("Visitor: ")
                .append(printer.toString(visitorExpr))
                .append(System.lineSeparator())
                .append(System.lineSeparator());
        }

        Approvals.verify(result.toString());
    }
}
