package edu.ceng.smplminidil;

// Expression nodes of the abstract syntax tree (AST).
// This file is complete. Do not modify it.
interface Expr { }

// Binary operations: a + b, a < b, a && b, ...
class Binary implements Expr {
    final Expr left;
    final Token op;
    final Expr right;

    Binary(Expr left, Token op, Expr right) {
        this.left = left;
        this.op = op;
        this.right = right;
    }
}

// Unary operations: -x, !x
class Unary implements Expr {
    final Token op;
    final Expr right;

    Unary(Token op, Expr right) {
        this.op = op;
        this.right = right;
    }
}

// Literals: numbers (Integer) and doğru / yanlış (Boolean)
class Literal implements Expr {
    final Object value;

    Literal(Object value) {
        this.value = value;
    }
}

// A variable name used inside an expression
class VarExpr implements Expr {
    final String name;

    VarExpr(String name) {
        this.name = name;
    }
}

// A parenthesised expression: ( expr )
class Grouping implements Expr {
    final Expr inner;

    Grouping(Expr inner) {
        this.inner = inner;
    }
}
