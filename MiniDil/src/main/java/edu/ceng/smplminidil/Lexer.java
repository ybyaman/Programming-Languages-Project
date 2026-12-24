package edu.ceng.smplminidil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Lexical analyser: turns MiniDil source text into a list of tokens.
public class Lexer {
    private final String src;
    private final int n;
    private int i = 0, line = 1, col = 1;
    private final List<Token> tokens = new ArrayList<>();

    // Turkish keywords of MiniDil. Every other word is an identifier (IDENT).
    private static final Map<String, TokenType> keywords = Map.ofEntries(
        // TODO L1 [Tier 1]: Add the keywords tanım, yaz, eğer, ise, değilse and doğruyken (see TokenType for the matching types).
        Map.entry("tanım",      TokenType.LET),
        Map.entry("yaz",        TokenType.PRINT),
        Map.entry("eğer",       TokenType.IF),
        Map.entry("ise",        TokenType.THEN),
        Map.entry("değilse",    TokenType.ELSE),
        Map.entry("doğruyken",  TokenType.WHILE),
        // TODO F1 [Tier 3]: Add the keywords of the loop statement: dön and adım.
        Map.entry("dön",        TokenType.FOR),
        Map.entry("adım",       TokenType.STEP),
        Map.entry("doğru",      TokenType.TRUE),
        Map.entry("yanlış",     TokenType.FALSE)
    );

    public Lexer(String src) {
        this.src = src;
        this.n = src.length();
    }

    public List<Token> scan() {
        while (!isAtEnd()) {
            int startCol = col;
            char c = advance();

            // Whitespace
            if (isWhitespace(c)) continue;

            // Line comments: // ...
            if (c == '/' && match('/')) {
                while (!isAtEnd() && peek() != '\n') advance();
                continue;
            }

            switch (c) {
                case '(' -> add(TokenType.LEFT_PAREN, "(", null, startCol);
                // TODO L2 [Tier 1]: Add the other single-character symbols: ) { } ; + - * / %
                case ')' -> add(TokenType.RIGHT_PAREN, ")", null, startCol);
                case '{' -> add(TokenType.LEFT_BRACE, "{", null, startCol);
                case '}' -> add(TokenType.RIGHT_BRACE, "}", null, startCol);
                case ';' -> add(TokenType.SEMICOLON, ";", null, startCol);
                case '+' -> add(TokenType.PLUS, "+", null, startCol);
                case '-' -> add(TokenType.MINUS, "-", null, startCol);
                case '*' -> add(TokenType.STAR, "*", null, startCol);
                case '/' -> add(TokenType.SLASH, "/", null, startCol);
                case '%' -> add(TokenType.PERCENT, "%", null, startCol);
                // TODO F2 [Tier 3]: Add the comma symbol, which separates the three parts of a dön header.
                case ',' -> add(TokenType.COMMA, ",", null, startCol);
                case '!' -> addOneOrTwo('!', '=', TokenType.BANG_EQUAL, TokenType.BANG, startCol);
                // TODO L3 [Tier 1]: Add = == < <= > >= (use addOneOrTwo, as for '!') and && || (a single & or | is an error).
                case '=' -> addOneOrTwo('=', '=', TokenType.EQUAL_EQUAL, TokenType.EQUAL, startCol);
                case '<' -> addOneOrTwo('<', '=', TokenType.LESS_EQUAL, TokenType.LESS, startCol);
                case '>' -> addOneOrTwo('>', '=', TokenType.GREATER_EQUAL, TokenType.GREATER, startCol);
                case '&' -> {
                    if (match('&')) add(TokenType.AND_AND, "&&", null, startCol);
                    else error("Beklenmeyen karakter: '&' ('&&' bekleniyordu)", startCol);
                }
                case '|' -> {
                    if (match('|')) add(TokenType.OR_OR, "||", null, startCol);
                    else error("Beklenmeyen karakter: '|' ('||' bekleniyordu)", startCol);
                }
                default -> {
                    if (isDigit(c)) number(c, startCol);
                    else if (isAlpha(c)) ident(c, startCol);
                    else error("Beklenmeyen karakter: '" + c + "'", startCol);
                }
            }
        }
        tokens.add(new Token(TokenType.EOF, "", null, line, col));
        return tokens;
    }

    // Identifier or keyword. The first letter has already been read.
    // An identifier continues with letters (Turkish letters included), digits or '_'.
    private void ident(char first, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        // TODO L4 [Tier 1]: Read the rest of the word, then add a keyword token if the word is in the keywords map, otherwise an IDENT token.
        while (!isAtEnd() && (isAlphaNum(peek()) || peek() == '_')) sb.append(advance());
        String word = sb.toString();
        TokenType type = keywords.getOrDefault(word, TokenType.IDENT);
        add(type, word, null, startCol);
    }

    // Integer literal. The first digit has already been read.
    private void number(char first, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        // TODO L5 [Tier 1]: Read the remaining digits, then add a NUMBER token whose literal is the Integer value.
        while (!isAtEnd() && isDigit(peek())) sb.append(advance());
        String text = sb.toString();
        try {
            add(TokenType.NUMBER, text, Integer.valueOf(text), startCol);
        } catch (NumberFormatException e) {
            error("Sayı çok büyük: " + text, startCol);
        }
    }

    // -----------------------------------------------------------------
    // Helper functions. DO NOT MODIFY.
    // -----------------------------------------------------------------
    private boolean isWhitespace(char c) {
        if (c == ' ' || c == '\r' || c == '\t') return true;   // advance() already moved col
        if (c == '\n') { line++; col = 1; return true; }
        return false;
    }

    private boolean isAlpha(char c) { return Character.isLetter(c); }
    private boolean isDigit(char c) { return c >= '0' && c <= '9'; }
    private boolean isAlphaNum(char c) { return isAlpha(c) || isDigit(c); }

    private char advance() {
        char c = src.charAt(i++);
        if (c != '\n') col++;
        return c;
    }

    private boolean match(char expected) {
        if (isAtEnd()) return false;
        if (src.charAt(i) != expected) return false;
        i++; col++;
        return true;
    }

    // Adds the two-character token if the next character is 'second',
    // otherwise the one-character token. Example: '<' then '=' gives LESS_EQUAL.
    private void addOneOrTwo(char first, char second, TokenType two, TokenType one, int startCol) {
        if (match(second)) add(two, "" + first + second, null, startCol);
        else add(one, "" + first, null, startCol);
    }

    private char peek() { return isAtEnd() ? '\0' : src.charAt(i); }
    private boolean isAtEnd() { return i >= n; }

    private void add(TokenType type, String lex, Object lit, int startCol) {
        tokens.add(new Token(type, lex, lit, line, startCol));
    }

    private void error(String msg, int startCol) {
        throw new RuntimeException("Lexer hatası " + line + ":" + startCol + " - " + msg);
    }

    private static UnsupportedOperationException todo(String id) {
        return new UnsupportedOperationException("TODO " + id + " is not implemented yet");
    }
}
