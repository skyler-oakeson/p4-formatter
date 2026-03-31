package submit.ast;

import java.util.ArrayList;
import java.util.List;

public class CompoundStatement implements Statement {
    private final List<Statement> statements;


    public CompoundStatement(List<Statement> statements) {
        this.statements = statements;
    }


    @Override
    public void toCminus(StringBuilder builder, String prefix) {
        builder.append(prefix).append("{\n");
        for (Statement stmt: statements) {
            stmt.toCminus(builder, "  " + prefix);
        }
        builder.append(prefix).append("}\n");
    }
}
