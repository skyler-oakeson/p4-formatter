package submit.ast;

public class TermExpression implements Expression, Node {
    private final BinaryOperator biop;

    public TermExpression(BinaryOperator biop) {
        this.biop = biop;
    }


    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        biop.toCminus(builder, prefix);
    }
}
