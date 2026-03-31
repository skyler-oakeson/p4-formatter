package submit.ast;

public class UnaryOperator implements Expression {
    private final Expression rhs;
    private final UnaryOperatorType type;

    public UnaryOperator(String type, Expression rhs) {
        this.type = UnaryOperatorType.fromString(type);
        this.rhs = rhs;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        builder.append(type);
        rhs.toCminus(builder, prefix);
    }

}
