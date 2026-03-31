package submit.ast;

public class UnaryExpression implements Expression, Node {
    private final Expression uop;
    public UnaryExpression(Expression uop) {
        this.uop = uop;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        uop.toCminus(builder, prefix);
    }
}
