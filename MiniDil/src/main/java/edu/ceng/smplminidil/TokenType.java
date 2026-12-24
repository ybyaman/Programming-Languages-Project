package edu.ceng.smplminidil;

// Every kind of token that the MiniDil lexer can produce.
// This file is complete. Do not modify it.
public enum TokenType {
    // Single-character and two-character symbols
    LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE,
    SEMICOLON, COMMA,
    EQUAL, EQUAL_EQUAL, BANG, BANG_EQUAL,
    GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,
    PLUS, MINUS, STAR, SLASH, PERCENT,
    AND_AND, OR_OR,

    // Identifiers and literals
    IDENT, NUMBER,

    // Keywords
    TRUE, FALSE,        // "doğru", "yanlış"
    LET,                // "tanım"
    PRINT,              // "yaz"
    IF, THEN, ELSE,     // "eğer", "ise", "değilse"
    WHILE,              // "doğruyken"
    FOR, STEP,          // "dön", "adım"

    EOF
}
