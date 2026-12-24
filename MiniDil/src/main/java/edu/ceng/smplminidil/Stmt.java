package edu.ceng.smplminidil;

import java.util.List;

// Statement nodes of the abstract syntax tree (AST).
// This file is complete. Do not modify it.
interface Stmt { }

// tanım x = expr;
class Var implements Stmt {
    final String name;
    final Expr value;

    Var(String name, Expr value) {
        this.name = name;
        this.value = value;
    }
}

// x = expr;
class Assign implements Stmt {
    final String name;
    final Expr value;

    Assign(String name, Expr value) {
        this.name = name;
        this.value = value;
    }
}

// yaz expr;
class Print implements Stmt {
    final Expr value;

    Print(Expr value) {
        this.value = value;
    }
}

// { ... }
class Block implements Stmt {
    final List<Stmt> statements;

    Block(List<Stmt> statements) {
        this.statements = statements;
    }
}

// eğer (cond) ise { ... } değilse { ... }
class If implements Stmt {
    final Expr condition;
    final Block thenBlk;
    final Block elseBlk;   // null when there is no değilse part

    If(Expr condition, Block thenBlk, Block elseBlk) {
        this.condition = condition;
        this.thenBlk = thenBlk;
        this.elseBlk = elseBlk;
    }
}

// (cond) doğruyken { ... }
class While implements Stmt {
    final Expr condition;
    final Block body;

    While(Expr condition, Block body) {
        this.condition = condition;
        this.body = body;
    }
}

// dön (i = 1, i < 10, adım = 2) { ... }
class For implements Stmt {
    final String varName;
    final Expr initValue;
    final Expr condition;
    final Expr stepValue;
    final Block body;

    For(String varName, Expr initValue, Expr condition, Expr stepValue, Block body) {
        this.varName = varName;
        this.initValue = initValue;
        this.condition = condition;
        this.stepValue = stepValue;
        this.body = body;
    }
}
