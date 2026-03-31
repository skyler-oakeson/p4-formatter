package submit;

import org.antlr.v4.runtime.misc.Pair;
import parser.CminusBaseVisitor;
import parser.CminusParser;
import submit.ast.*;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class ASTVisitor extends CminusBaseVisitor<Node> {
    private final Logger LOGGER;
    private SymbolTable symbolTable;

    public ASTVisitor(Logger LOGGER) {
        this.LOGGER = LOGGER;
    }

    private VarType getVarType(CminusParser.TypeSpecifierContext ctx) {
        if (ctx == null) {
            return null;
        }
        final String t = ctx.getText();
        return (t.equals("int")) ? VarType.INT : (t.equals("bool")) ? VarType.BOOL : VarType.CHAR;
    }

    // TODO Uncomment and implement whatever methods make sense

    @Override
    public Node visitProgram(CminusParser.ProgramContext ctx) {
        symbolTable = new SymbolTable();
        List<Declaration> decls = new ArrayList<>();
        for (CminusParser.DeclarationContext d : ctx.declaration()) {
            decls.add((Declaration) visitDeclaration(d));
        }
        return new Program(decls);
    }


    @Override
    public Node visitDeclaration(CminusParser.DeclarationContext ctx) {
        final Node node;
        if (ctx.varDeclaration() != null) {
            return visitVarDeclaration(ctx.varDeclaration());
        } else {
            return visitFunDeclaration(ctx.funDeclaration());
        }
    }


    @Override
    public Node visitVarDeclaration(CminusParser.VarDeclarationContext ctx) {
        for (CminusParser.VarDeclIdContext v : ctx.varDeclId()) {
            String id = v.ID().getText();
            LOGGER.fine("Var ID: " + id);
        }

        VarType type = getVarType(ctx.typeSpecifier());
        List<String> ids = new ArrayList<>();
        List<Integer> arraySizes = new ArrayList<>();
        for (CminusParser.VarDeclIdContext v : ctx.varDeclId()) {
            String id = v.ID().getText();
            ids.add(id);
            symbolTable.addSymbol(id, new SymbolInfo(id, type, false));
            if (v.NUMCONST() != null) {
                arraySizes.add(Integer.parseInt(v.NUMCONST().getText()));
            } else {
                arraySizes.add(-1);
            }
        }
        final boolean isStatic = false;
        return new VarDeclaration(type, ids, arraySizes, isStatic);
    }

    @Override
    public Node visitVarDeclId(CminusParser.VarDeclIdContext ctx) {
        return visitChildren(ctx);
    }


    @Override
    public Node visitFunDeclaration(CminusParser.FunDeclarationContext ctx) {
        VarType type = getVarType(ctx.typeSpecifier());
        String id = ctx.ID().getText();
        symbolTable.addSymbol(id, new SymbolInfo(id, type, false));
        List<Pair<String, String>> params = new ArrayList<>();
        SymbolTable child = symbolTable.createChild();
        SymbolTable previous = symbolTable;
        symbolTable = child;

        for (CminusParser.ParamContext param : ctx.param()) {
            String pid = param.paramId().ID().getText();
            VarType paramType = getVarType(param.typeSpecifier());
            params.add(new Pair<>(pid, paramType.toString()));
            symbolTable.addSymbol(pid, new SymbolInfo(pid, paramType, true));
        }

        Statement body = (Statement) visitStatement(ctx.statement());

        symbolTable = previous;

        return new FunctionDeclaration(type, id, params, body);
    }


    @Override
    public Node visitStatement(CminusParser.StatementContext ctx) {
        if (ctx.expressionStmt() != null) {
            return visitExpressionStmt((ctx.expressionStmt()));
        } else if (ctx.compoundStmt() != null) {
            return visitCompoundStmt((ctx.compoundStmt()));
        } else if (ctx.ifStmt() != null) {
            return visitIfStmt((ctx.ifStmt()));
        } else if (ctx.whileStmt() != null) {
            return visitWhileStmt((ctx.whileStmt()));
        } else if (ctx.returnStmt() != null) {
            return visitReturnStmt((ctx.returnStmt()));
        } else if (ctx.breakStmt() != null) {
            return visitBreakStmt((ctx.breakStmt()));
        }

        return visitChildren(ctx);
    }


     @Override public Node visitCompoundStmt(CminusParser.CompoundStmtContext ctx) {
        List<CminusParser.VarDeclarationContext> vdctx = ctx.varDeclaration();
        List<Statement> stmts = new ArrayList<>();
        for (CminusParser.VarDeclarationContext var: vdctx) {
            stmts.add((VarDeclaration) visitVarDeclaration(var));
        }
        List<CminusParser.StatementContext> sctx = ctx.statement();
        for (CminusParser.StatementContext stmt: sctx) {
            stmts.add((Statement) visitStatement(stmt));
        }

        return new CompoundStatement(stmts);
    }


     @Override public Node visitExpressionStmt(CminusParser.ExpressionStmtContext
     ctx) {
        if (ctx.expression() != null) {
            return new ExpressionStatement((Expression) visitExpression(ctx.expression()));
        }

        return new ExpressionStatement(null);
     }


     @Override public Node visitIfStmt(CminusParser.IfStmtContext ctx) {
         List<Statement> statements = new ArrayList<>();
         SimpleExpression expression = (SimpleExpression) visitSimpleExpression(ctx.simpleExpression());
         for (CminusParser.StatementContext stmt: ctx.statement()) {
             statements.add((Statement) visitStatement(stmt));
         }

         if (statements.size() > 1) {
            return new IfStatement(expression, statements, true);
        } else {
             return new IfStatement(expression, statements, false);
         }
    }


     @Override public Node visitWhileStmt(CminusParser.WhileStmtContext ctx) {
        return new WhileStatement((Expression) visitSimpleExpression(ctx.simpleExpression()),
                (Statement) visitStatement(ctx.statement()));
    }


    @Override
    public Node visitReturnStmt(CminusParser.ReturnStmtContext ctx) {
        if (ctx.expression() != null) {
            return new ReturnStatement((Expression) visitExpression(ctx.expression()));
        }
        return new ReturnStatement(null);
    }


     @Override public Node visitBreakStmt(CminusParser.BreakStmtContext ctx) {
         return new BreakStatement();
    }

     @Override
     public Node visitExpression(CminusParser.ExpressionContext ctx) {
        if (ctx.simpleExpression() != null) {
            return visitSimpleExpression(ctx.simpleExpression());
        }
         Mutable mutable = (Mutable) visitMutable(ctx.mutable());

         // Check the actual operator token, not the full text
         String op = ctx.getChild(1).getText();

         switch (op) {
             case "++":
                 return new PostfixUnaryOperator(mutable, "++");
             case "--":
                 return new PostfixUnaryOperator(mutable, "--");
             default:
                 // =, +=, -=, *=, /=
                 Expression rhs = (Expression) visitExpression(ctx.expression());
                 return new BinaryOperator(mutable, op, rhs);
         }
    }

     @Override public Node visitSimpleExpression(CminusParser.SimpleExpressionContext
     ctx) {
        return new SimpleExpression((Expression) visitOrExpression(ctx.orExpression()));
     }


     @Override public Node visitOrExpression(CminusParser.OrExpressionContext ctx) {
         Expression lhs = (Expression) visitAndExpression(ctx.andExpression().getFirst());

         for (int i = 1; i < ctx.andExpression().size(); i++) {
             Expression rhs = (Expression) visitAndExpression(ctx.andExpression().get(i));
             lhs = new BinaryOperator(lhs, "||", rhs);
         }

         if (ctx.andExpression().size() == 1) {
             return lhs;
         }

         return new AndExpression((BinaryOperator) lhs);
    }


    public Node visitAndExpression(CminusParser.AndExpressionContext ctx) {
        Expression lhs = (Expression) visitUnaryRelExpression(ctx.unaryRelExpression().getFirst());

        for (int i = 1; i < ctx.unaryRelExpression().size(); i++) {
            Expression rhs = (Expression) visitUnaryRelExpression(ctx.unaryRelExpression().get(i));
            lhs = new BinaryOperator(lhs, "&&", rhs);
        }

        if (ctx.unaryRelExpression().size() == 1) {
            return lhs;
        }

        return new AndExpression((BinaryOperator) lhs);
    }


     @Override public Node visitUnaryRelExpression(CminusParser.UnaryRelExpressionContext ctx) {
        return new UnaryRelationalExpression((Expression) visitRelExpression(ctx.relExpression()), ctx.BANG());
    }

    @Override
    public Node visitRelExpression(CminusParser.RelExpressionContext ctx) {
        if (ctx.relop().isEmpty()) {
            if (!ctx.sumExpression().isEmpty()) {
                return visitSumExpression(ctx.sumExpression().getFirst());
            } else {
                return new RelationalExpression(null);
            }
        } else {
            Expression lhs = (Expression) visitSumExpression(ctx.sumExpression().getFirst());

            for (int i = 0; i < ctx.relop().size(); i++) {
                Expression rhs = (Expression) visitSumExpression(ctx.sumExpression().get(i + 1));
                String op = ctx.relop(i).getText();
                lhs = new BinaryOperator(lhs, op, rhs);
            }

            return new RelationalExpression((BinaryOperator) lhs);
        }
    }

    @Override public Node visitSumExpression(CminusParser.SumExpressionContext ctx) {
        if (ctx.sumop().isEmpty()) {
            if (!ctx.termExpression().isEmpty()) {
                return visitTermExpression(ctx.termExpression().getFirst());
            } else {
                return new SumExpression(null);
            }
        } else {
            Expression lhs = (Expression) visitTermExpression(ctx.termExpression().getFirst());

            for (int i = 0; i < ctx.sumop().size(); i++) {
                Expression rhs = (Expression) visitTermExpression(ctx.termExpression().get(i + 1));
                String op = ctx.sumop(i).getText();
                lhs = new BinaryOperator(lhs, op, rhs);
            }

            return new SumExpression((BinaryOperator) lhs);
        }
    }


     @Override public Node visitTermExpression(CminusParser.TermExpressionContext
     ctx) {
         if (ctx.mulop().isEmpty()) {
             if (!ctx.unaryExpression().isEmpty()) {
                 return visitUnaryExpression(ctx.unaryExpression().getFirst());
             } else {
                 return new UnaryExpression(null);
             }
         } else {
             Expression lhs = (Expression) visitUnaryExpression(ctx.unaryExpression().getFirst());

             for (int i = 0; i < ctx.mulop().size(); i++) {
                 Expression rhs = (Expression) visitUnaryExpression(ctx.unaryExpression().get(i + 1));
                 String op = ctx.mulop(i).getText();
                 lhs = new BinaryOperator(lhs, op, rhs);
             }

             return new TermExpression((BinaryOperator) lhs);
         }
    }

     @Override public Node visitUnaryExpression(CminusParser.UnaryExpressionContext
     ctx) {
         if (ctx.unaryop().isEmpty()) {
             return visitFactor(ctx.factor());
         } else {
             Expression rhs = (Expression) visitFactor(ctx.factor());
             for (int i = 0; i < ctx.unaryop().size() - 1; i++) {
                 rhs = new UnaryOperator(ctx.unaryop().get(i).getText(), rhs);
             }

             return new UnaryExpression(rhs);
         }
    }


     @Override public Node visitFactor(CminusParser.FactorContext ctx) {
        if (ctx.mutable() != null) {
            return visitMutable(ctx.mutable());
        } else {
            return visitImmutable(ctx.immutable());
        }
    }


     @Override public Node visitMutable(CminusParser.MutableContext ctx) {
         String id = ctx.ID().getText();

         if (symbolTable.find(id) == null) {
             LOGGER.warning("Undefined symbol on line " + ctx.getStart().getLine() + ": " + id);
         }

        if (ctx.expression() != null) {
            return new Mutable(ctx.ID().getText(), (Expression) visitExpression(ctx.expression()));
        } else {
            return new Mutable(ctx.ID().getText(), null);
        }
    }


     @Override public Node visitImmutable(CminusParser.ImmutableContext ctx) {
        if (ctx.expression() != null) {
            return new ParenExpression((Expression) visitExpression(ctx.expression()));
        } else if (ctx.call() != null) {
            return visitCall(ctx.call());
        } else {
            return visitConstant(ctx.constant());
        }
    }


    @Override
    public Node visitCall(CminusParser.CallContext ctx) {
        String id = ctx.ID().getText();

        if (this.symbolTable.find(id) == null) {
            LOGGER.warning("Undefined symbol on line " + ctx.getStart().getLine() + ": " + ctx.ID().getText());
        }

        List<Expression> expressions = new ArrayList<>();
        for (CminusParser.ExpressionContext ectx: ctx.expression()) {
            expressions.add((Expression) visitExpression(ectx));
        }

        return new Call(id, expressions);
    }

    @Override
    public Node visitConstant(CminusParser.ConstantContext ctx) {
        final Node node;
        if (ctx.NUMCONST() != null) {
            node = new NumConstant(Integer.parseInt(ctx.NUMCONST().getText()));
        } else if (ctx.CHARCONST() != null) {
            node = new CharConstant(ctx.CHARCONST().getText().charAt(0));
        } else if (ctx.STRINGCONST() != null) {
            node = new StringConstant(ctx.STRINGCONST().getText());
        } else {
            node = new BoolConstant(ctx.getText().equals("true"));
        }
        return node;
    }
}
