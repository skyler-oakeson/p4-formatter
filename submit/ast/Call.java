package submit.ast;

import java.util.List;

public class Call implements Expression, Node {
    private final String id;
    private final List<Expression> expressions;

    public Call(String id, List<Expression> expressions) {
        this.id = id;
        this.expressions = expressions;
    }

    public void toCminus(StringBuilder builder, final String prefix) {
        builder.append(prefix);
        builder.append(this.id).append("(");
        for (Expression ex: this.expressions) {
            if (ex != null) {
                ex.toCminus(builder, prefix);
            }
        }
        builder.append(")");
    }
}
