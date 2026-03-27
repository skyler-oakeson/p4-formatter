/*
 * Code formatter project
 * CS 4481
 */
package submit.ast;

import submit.SymbolInfo;
import submit.SymbolTable;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author edwajohn
 */
public class FunctionDeclaration implements Declaration, Node {

    private final String id;

    public FunctionDeclaration(String id, List<SymbolInfo> params) {
        this.returnType = type;
        this.id = id;
        this.params = new ArrayList<>(params);
    }

    public void toCminus(StringBuilder builder, final String prefix) {
        builder.append(prefix);
        builder.append(this.returnType).append("(");
        builder.append(type).append(" ");
        for (int i = 0; i < ids.size(); ++i) {
            final String id = ids.get(i);
            final int arraySize = arraySizes.get(i);
            if (arraySize >= 0) {
                builder.append(id).append("[").append(arraySize).append("]").append(", ");
            } else {
                builder.append(id).append(", ");
            }
        }
        builder.delete(builder.length() - 2, builder.length());
        builder.append(";\n");
    }

}
