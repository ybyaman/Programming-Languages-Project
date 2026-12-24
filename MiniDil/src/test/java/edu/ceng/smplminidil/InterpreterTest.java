package edu.ceng.smplminidil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Tier 2 (40 points, together with ParserTest): whole programs without dön.
// The interpreter is given, so these tests check that your lexer and parser work together.
public class InterpreterTest {

    @Test
    void printNumber() {
        assertEquals("42", TestUtil.run("yaz 42;"));
    }

    @Test
    void arithmeticAndVariables() {
        assertEquals("11", TestUtil.run("tanım x = 5; tanım y = 3; yaz x + y * 2;"));
    }

    @Test
    void whileLoopSum() {
        String src = """
            tanım i = 1;
            tanım toplam = 0;
            (i <= 5) doğruyken {
                toplam = toplam + i;
                i = i + 1;
            }
            yaz toplam;
            """;
        assertEquals("15", TestUtil.run(src));
    }

    @Test
    void ifElseTrueBranch() {
        assertEquals("doğru", TestUtil.run("tanım a = 10; eğer (a > 5) ise { yaz doğru; } değilse { yaz yanlış; }"));
    }

}
