package edu.ceng.smplminidil;

import java.util.ArrayList;
import java.util.List;

// Recursive-descent parser: turns the token list into a list of statements (AST).
// Each grammar rule is one method. See the grammar in the project description.
public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) { this.tokens = tokens; }

    // program = { statement } ;
    public List<Stmt> parseProgram() {
        List<Stmt> stmts = new ArrayList<>();
        while (!isAtEnd()) {
            stmts.add(statement());
        }
        return stmts;
    }

    // ---------- STATEMENTS ----------

    // statement = varDecl | assign | printStmt | ifStmt | whileStmt | forStmt | block ;
    private Stmt statement() {
        if (match(TokenType.LET)) return varDecl();          // tanım
        // TODO P1 [Tier 2]: Choose the right method for yaz, eğer, a while loop (starts with '('), a block (starts with '{') and an assignment (IDENT followed by '='; use check and checkNext).
        // TODO F3 [Tier 3]: Choose forStmt() when the statement starts with dön.
        if (match(TokenType.PRINT)) return printStmt();      // yaz
        if (match(TokenType.IF)) return ifStmt();            // eğer
        if (match(TokenType.FOR)) return forStmt();          // dön
        if (match(TokenType.LEFT_BRACE)) return blockBody(); // { ... }
        if (check(TokenType.LEFT_PAREN)) return whileStmt(); // ( cond ) doğruyken
        if (check(TokenType.IDENT) && checkNext(TokenType.EQUAL)) return assign();
        throw error(peek(), "Deyim bekleniyor.");
    }

    // varDecl = "tanım" IDENT "=" expression ";" ;
    private Stmt varDecl() {
        Token name = consume(TokenType.IDENT, "'tanım' sonrası değişken adı bekleniyor.");
        consume(TokenType.EQUAL, "Değişken adından sonra '=' bekleniyor.");
        // TODO P2 [Tier 2]: Parse the expression and the closing ';', then return a Var node.
        Expr value = expression();
        consume(TokenType.SEMICOLON, "Değişken tanımından sonra ';' bekleniyor.");
        return new Var(name.lexeme, value);
    }

    // assign = IDENT "=" expression ";" ;
    private Stmt assign() {
        Token name = consume(TokenType.IDENT, "Atama için değişken adı bekleniyor.");
        // TODO P3 [Tier 2]: Parse '=', the expression and ';', then return an Assign node.
        consume(TokenType.EQUAL, "Değişken adından sonra '=' bekleniyor.");
        Expr value = expression();
        consume(TokenType.SEMICOLON, "Atamadan sonra ';' bekleniyor.");
        return new Assign(name.lexeme, value);
    }

    // printStmt = "yaz" expression ";" ;
    private Stmt printStmt() {
        Expr value = expression();
        consume(TokenType.SEMICOLON, "'yaz' sonrası ';' bekleniyor.");
        return new Print(value);
    }

    // ifStmt = "eğer" "(" expression ")" "ise" block [ "değilse" block ] ;
    private Stmt ifStmt() {
        consume(TokenType.LEFT_PAREN, "'eğer' sonrasında '(' bekleniyor.");
        Expr cond = expression();
        // TODO P4 [Tier 2]: Parse ')', 'ise', the then-block and the optional değilse block, then return an If node (elseBlk is null when there is no değilse).
        consume(TokenType.RIGHT_PAREN, "Koşuldan sonra ')' bekleniyor.");
        consume(TokenType.THEN, "')' sonrasında 'ise' bekleniyor.");
        Block thenBlk = block();
        Block elseBlk = null;
        if (match(TokenType.ELSE)) elseBlk = block();
        return new If(cond, thenBlk, elseBlk);
    }

    // whileStmt = "(" expression ")" "doğruyken" block ;
    private Stmt whileStmt() {
        consume(TokenType.LEFT_PAREN, "'(' bekleniyor.");
        // TODO P5 [Tier 2]: Parse the condition, ')', 'doğruyken' and the body block, then return a While node.
        Expr cond = expression();
        consume(TokenType.RIGHT_PAREN, "Koşuldan sonra ')' bekleniyor.");
        consume(TokenType.WHILE, "')' sonrasında 'doğruyken' bekleniyor.");
        Block body = block();
        return new While(cond, body);
    }

    // forStmt = "dön" "(" IDENT "=" expression "," expression "," "adım" "=" expression ")" block ;
    private Stmt forStmt() {
        // TODO F4 [Tier 3]: Parse the dön header and body exactly as the forStmt rule says, then return a For node.
        consume(TokenType.LEFT_PAREN, "'dön' sonrasında '(' bekleniyor.");
        Token name = consume(TokenType.IDENT, "Döngü değişkeni adı bekleniyor.");
        consume(TokenType.EQUAL, "Döngü değişkeninden sonra '=' bekleniyor.");
        Expr init = expression();
        consume(TokenType.COMMA, "Başlangıç değerinden sonra ',' bekleniyor.");
        Expr cond = expression();
        consume(TokenType.COMMA, "Koşuldan sonra ',' bekleniyor.");
        consume(TokenType.STEP, "'adım' bekleniyor.");
        consume(TokenType.EQUAL, "'adım' sonrasında '=' bekleniyor.");
        Expr step = expression();
        consume(TokenType.RIGHT_PAREN, "Adım ifadesinden sonra ')' bekleniyor.");
        Block body = block();
        return new For(name.lexeme, init, cond, step, body);
    }

    // block = "{" { statement } "}" ;
    private Block block() {
        consume(TokenType.LEFT_BRACE, "Blok başında '{' bekleniyor.");
        return blockBody();
    }

    // The rest of a block, after its '{' has been consumed.
    private Block blockBody() {
        List<Stmt> stmts = new ArrayList<>();
        while (!check(TokenType.RIGHT_BRACE) && !isAtEnd()) {
            stmts.add(statement());
        }
        consume(TokenType.RIGHT_BRACE, "Blok sonunda '}' bekleniyor.");
        return new Block(stmts);
    }

    // ---------- EXPRESSIONS ----------
    // One method per precedence level, from lowest (||) to highest (primary).

    // expression = logicOr ;
    private Expr expression() { return logicOr(); }

    // logicOr = logicAnd { "||" logicAnd } ;
    private Expr logicOr() {
        Expr expr = logicAnd();
        while (match(TokenType.OR_OR)) {
            // TODO P6 [Tier 2]: Build a Binary node, as in factor().
            Token op = previous();
            Expr right = logicAnd();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    // logicAnd = equality { "&&" equality } ;
    private Expr logicAnd() {
        Expr expr = equality();
        while (match(TokenType.AND_AND)) {
            // TODO P7 [Tier 2]: Build a Binary node, as in factor().
            Token op = previous();
            Expr right = equality();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    // equality = comparison { ( "==" | "!=" ) comparison } ;
    private Expr equality() {
        Expr expr = comparison();
        while (match(TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL)) {
            // TODO P8 [Tier 2]: Build a Binary node, as in factor().
            Token op = previous();
            Expr right = comparison();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    // comparison = term { ( "<" | "<=" | ">" | ">=" ) term } ;
    private Expr comparison() {
        Expr expr = term();
        while (match(TokenType.LESS, TokenType.LESS_EQUAL, TokenType.GREATER, TokenType.GREATER_EQUAL)) {
            // TODO P9 [Tier 2]: Build a Binary node, as in factor().
            Token op = previous();
            Expr right = term();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    // term = factor { ( "+" | "-" ) factor } ;
    private Expr term() {
        Expr expr = factor();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            // TODO P10 [Tier 2]: Build a Binary node, as in factor().
            Token op = previous();
            Expr right = factor();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    // factor = unary { ( "*" | "/" | "%" ) unary } ;
    // This method is complete: use it as the model for the levels above.
    private Expr factor() {
        Expr expr = unary();
        while (match(TokenType.STAR, TokenType.SLASH, TokenType.PERCENT)) {
            Token op = previous();
            Expr right = unary();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    // unary = ( "!" | "-" ) unary | primary ;
    private Expr unary() {
        if (match(TokenType.BANG, TokenType.MINUS)) {
            // TODO P11 [Tier 2]: Parse the operand (recursively) and return a Unary node.
            Token op = previous();
            Expr right = unary();
            return new Unary(op, right);
        }
        return primary();
    }

    // primary = NUMBER | "doğru" | "yanlış" | IDENT | "(" expression ")" ;
    private Expr primary() {
        if (match(TokenType.FALSE)) return new Literal(false);   // yanlış
        // TODO P12 [Tier 2]: Handle doğru, NUMBER (use the token's literal) and IDENT (a VarExpr).
        if (match(TokenType.TRUE)) return new Literal(true);
        if (match(TokenType.NUMBER)) return new Literal(previous().literal);
        if (match(TokenType.IDENT)) return new VarExpr(previous().lexeme);
        if (match(TokenType.LEFT_PAREN)) {
            // TODO P13 [Tier 2]: Parse the inner expression and ')', then return a Grouping node.
            Expr inner = expression();
            consume(TokenType.RIGHT_PAREN, "İfadeden sonra ')' bekleniyor.");
            return new Grouping(inner);
        }
        throw error(peek(), "İfade bekleniyor.");
    }

    // ------------------------------------------------------------
    // Helper functions. DO NOT MODIFY.
    // ------------------------------------------------------------
    private boolean match(TokenType... types) {
        for (TokenType t : types) {
            if (check(t)) { advance(); return true; }
        }
        return false;
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    }

    private boolean checkNext(TokenType type) {
        if (current + 1 >= tokens.size()) return false;
        return tokens.get(current + 1).type == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() { return peek().type == TokenType.EOF; }
    private Token peek() { return tokens.get(current); }
    private Token previous() { return tokens.get(current - 1); }

    private Token consume(TokenType type, String msg) {
        if (check(type)) return advance();
        throw error(peek(), msg);
    }

    private ParseError error(Token t, String msg) {
        return new ParseError("Ayrıştırma hatası " + t.line + ":" + t.col + " '" + t.lexeme + "' yakınında: " + msg);
    }

    private static UnsupportedOperationException todo(String id) {
        return new UnsupportedOperationException("TODO " + id + " is not implemented yet");
    }

    static class ParseError extends RuntimeException {
        ParseError(String m) { super(m); }
    }
}
