package submit.ast;

public class PostfixUnaryOperator implements Expression {
    private final Expression lhs;
    private final PostfixUnaryOperatorType type;

    public PostfixUnaryOperator(Expression lhs, String type) {
        this.lhs = lhs;
        this.type = PostfixUnaryOperatorType.fromString(type);
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        lhs.toCminus(builder, prefix);
        builder.append(type);
    }
}

