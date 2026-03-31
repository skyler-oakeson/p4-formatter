/*
 * Code formatter project
 * CS 4481
 */
package submit.ast;

import org.antlr.v4.runtime.misc.Pair;
import submit.SymbolInfo;
import submit.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author edwajohn
 */
public class FunctionDeclaration implements Declaration, Node {

    private final VarType type;
    private final String id;
    private final List<Pair<String, String>> params;
    private final Statement stmt;

    public FunctionDeclaration(VarType type, String id, List<Pair<String, String>> params, Statement stmt) {
        this.type = type;
        this.stmt = stmt;
        this.id = id;
        this.params = params;
    }

    public void toCminus(StringBuilder builder, final String prefix) {
        builder.append("\n");
        builder.append(prefix);
        if (type == null) {
            builder.append("void").append(" ");
        } else {
            builder.append(type).append(" ");
        }
        builder.append(id).append("(");
        for (int i = 0; i < this.params.size(); i++) {
            builder.append(this.params.get(i).a).append(" ").append(this.params.get(i).b);
            if (i != this.params.size() - 1) {
                builder.append(", ");
            }
        }
        builder.append(")").append("\n");
        if (this.stmt != null) {
            this.stmt.toCminus(builder, prefix);
        }
    }
}
