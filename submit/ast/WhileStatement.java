package submit.ast;

public class WhileStatement implements Statement {


    private final Expression expression;
    private final Statement statement;

    public WhileStatement(Expression expression, Statement statement) {
        this.expression = expression;
        this.statement = statement;
    }

    @Override
    public void toCminus(StringBuilder builder, String prefix) {

        builder.append(prefix).append("while ").append("(");
        this.expression.toCminus(builder, "");
        builder.append(")\n");
        this.statement.toCminus(builder, prefix);
    }
}
