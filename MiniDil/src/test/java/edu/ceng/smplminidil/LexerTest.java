package edu.ceng.smplminidil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

// Tier 1 (40 points): the lexer (TODO L1 to L5).
public class LexerTest {

    @Test
    void keywordsTanimAndYaz() {
        assertEquals("LET IDENT EQUAL NUMBER SEMICOLON PRINT IDENT SEMICOLON",
                TestUtil.types("tanım x = 10; yaz x;"));
    }

    @Test
    void ifElseKeywords() {
        assertEquals("IF LEFT_PAREN TRUE RIGHT_PAREN THEN LEFT_BRACE PRINT NUMBER SEMICOLON RIGHT_BRACE "
                + "ELSE LEFT_BRACE PRINT NUMBER SEMICOLON RIGHT_BRACE",
                TestUtil.types("eğer (doğru) ise { yaz 1; } değilse { yaz 0; }"));
    }

    @Test
    void booleanLiterals() {
        assertEquals("TRUE FALSE", TestUtil.types("doğru yanlış"));
    }

    @Test
    void singleCharacterSymbols() {
        assertEquals("LEFT_PAREN RIGHT_PAREN LEFT_BRACE RIGHT_BRACE SEMICOLON PLUS MINUS STAR SLASH PERCENT",
                TestUtil.types("( ) { } ; + - * / %"));
    }

    @Test
    void commentIsIgnored() {
        assertEquals("LET IDENT EQUAL NUMBER SEMICOLON PRINT IDENT SEMICOLON",
                TestUtil.types("tanım a = 1; // bu bir yorumdur\nyaz a;"));
    }

}
