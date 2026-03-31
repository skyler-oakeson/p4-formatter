package submit.ast;

import java.util.List;

public class OrExpression implements Expression {
    private final BinaryOperator biop;

    public OrExpression(BinaryOperator biop) {
        this.biop = biop;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        biop.toCminus(builder, prefix);
    }
}
