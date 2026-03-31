package submit.ast;

public class SumExpression implements Expression, Node {
    private final BinaryOperator biop;

    public SumExpression(BinaryOperator biop) {
        this.biop = biop;
    }


    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        biop.toCminus(builder, prefix);
    }
}
