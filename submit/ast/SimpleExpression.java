package submit.ast;

import java.util.List;

public class SimpleExpression implements Expression, Node {
    private final Expression expression;

    public SimpleExpression(Expression expression) {
        this.expression = expression;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        this.expression.toCminus(builder, "");
    }
}
