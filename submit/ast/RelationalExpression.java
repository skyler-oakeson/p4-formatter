package submit.ast;

import java.util.List;

public class RelationalExpression implements Expression, Node {

    private final BinaryOperator biop;

    public RelationalExpression(BinaryOperator biop) {
        this.biop = biop;
    }


    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        biop.toCminus(builder, "");
    }
}
