package submit.ast;

public class ParenExpression implements Expression {
    private final Expression inner;

    public ParenExpression(Expression inner) {
        this.inner = inner;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        builder.append("(");
        inner.toCminus(builder, prefix);
        builder.append(")");
    }
}