/*
 * Code formatter project
 * CS 4481
 */
package submit.ast;

public enum PostfixUnaryOperatorType {

    INC("++"), DEC("--");

    private final String value;

    private PostfixUnaryOperatorType(String value) {
        this.value = value;
    }

    public static PostfixUnaryOperatorType fromString(String s) {
        for (PostfixUnaryOperatorType at : PostfixUnaryOperatorType.values()) {
            if (at.value.equals(s)) {
                return at;
            }
        }
        throw new RuntimeException("Illegal string in OperatorType.fromString(): " + s);
    }

    @Override
    public String toString() {
        return value;
    }

}
