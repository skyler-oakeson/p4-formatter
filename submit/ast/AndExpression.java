package submit.ast;

import java.util.List;

public class AndExpression implements Expression {
    private final BinaryOperator biop;

    public AndExpression(BinaryOperator biop) {
        this.biop = biop;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        // stops before the last one so that there is no extra && appended
        biop.toCminus(builder, prefix);
    }
}
