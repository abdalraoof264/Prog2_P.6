package filter.ast.builder;

import filter.FilterLexer;
import filter.FilterParser;
import filter.ast.nodes.Expr;
import java.util.function.Function;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class AstBuilders {

    public static Expr fromQuery(String query, Function<FilterParser.QueryContext, Expr> translator) {
        return simplify(translator.apply(parse(query)));
    }

    public static Expr simplify(Expr e) {
        return switch (e) {
            case Expr.Not n -> {
                Expr inner = simplify(n.inner());

                if (inner instanceof Expr.Not innerNot) {
                    yield simplify(innerNot.inner());
                }

                yield new Expr.Not(inner);
            }

            case Expr.And a -> {
                Expr left = simplify(a.left());
                Expr right = simplify(a.right());

                if (left.equals(right)) {
                    yield left;
                }

                yield new Expr.And(left, right);
            }

            case Expr.Or o -> {
                Expr left = simplify(o.left());
                Expr right = simplify(o.right());

                if (left.equals(right)) {
                    yield left;
                }

                yield new Expr.Or(left, right);
            }

            case Expr.Comparison c -> c;

            case Expr.InList i -> i;
        };
    }

    public static FilterParser.QueryContext parse(String query) {
        var cs = CharStreams.fromString(query);
        var lexer = new FilterLexer(cs);
        var tokens = new CommonTokenStream(lexer);
        var parser = new FilterParser(tokens);

        var ctx = parser.query();
        if (parser.getNumberOfSyntaxErrors() > 0)
            throw new IllegalStateException("Syntax errors in query: " + query);

        return ctx;
    }
}
