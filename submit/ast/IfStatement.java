package submit.ast;

import java.util.List;

public class IfStatement implements Statement, Expression, Node {
    private final SimpleExpression predicate;
    private final List<Statement> antecedents;
    private final boolean hasElse;


    public IfStatement(SimpleExpression predicate, List<Statement> antecedents, boolean hasElse) {
        this.predicate = predicate;
        this.antecedents = antecedents;
        this.hasElse = hasElse;
    }


    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        builder.append(prefix);
        builder.append("if (");
        this.predicate.toCminus(builder, "");
        builder.append(")\n");
        Statement antecedent = this.antecedents.getFirst();
        if (antecedent instanceof CompoundStatement) {
            antecedent.toCminus(builder, prefix);
        } else {
            antecedent.toCminus(builder, prefix + " ");
        }
        if (hasElse) {
            builder.append(prefix).append("else \n");
            antecedent = antecedents.get(1);
            if (antecedent instanceof CompoundStatement) {
                antecedent.toCminus(builder, prefix);
            } else {
                antecedent.toCminus(builder, prefix + " ");
            }
        }
    }
}
