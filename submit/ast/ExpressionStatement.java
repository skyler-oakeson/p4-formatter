package submit.ast;

import java.util.List;

public class ExpressionStatement implements Statement, Expression, Node {
    private final Expression expression;


    public ExpressionStatement(Expression expression) {
        this.expression = expression;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        builder.append(prefix);
        if (expression != null) {
            this.expression.toCminus(builder, prefix);
        }
        builder.append(";\n");
    }
}
