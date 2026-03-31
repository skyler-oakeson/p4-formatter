package submit.ast;

import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;

public class UnaryRelationalExpression implements Expression {
    private final Expression relexp;
    private final List<TerminalNode> bangs;

    public UnaryRelationalExpression(Expression relexp, List<TerminalNode> bangs) {
        this.relexp = relexp;
        this.bangs = bangs;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        for (TerminalNode bang: bangs) {
            builder.append(bang.getText());
        }
        relexp.toCminus(builder, prefix);
    }
}
