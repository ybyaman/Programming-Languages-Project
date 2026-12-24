package edu.ceng.smplminidil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

// Tier 3 (20 points): the dön loop (TODO F1 to F5).
public class ForLoopTest {

    @Test
    void forTokens() {
        assertEquals("FOR LEFT_PAREN IDENT EQUAL NUMBER COMMA IDENT LESS NUMBER COMMA STEP EQUAL NUMBER RIGHT_PAREN "
                + "LEFT_BRACE PRINT IDENT SEMICOLON RIGHT_BRACE",
                TestUtil.types("dön (i = 1, i < 10, adım = 2) { yaz i; }"));
    }

    @Test
    void forStructure() {
        List<Stmt> p = TestUtil.parse("dön (i = 1, i <= 10, adım = 2) { yaz i; }");
        assertEquals(1, p.size());
        assertTrue(p.get(0) instanceof For);
        For f = (For) p.get(0);
        assertEquals("i", f.varName);
        assertNotNull(f.initValue);
        assertTrue(f.condition instanceof Binary);
        assertNotNull(f.stepValue);
        assertEquals(1, f.body.statements.size());
    }

    @Test
    void forSumWithStep() {
        String src = """
            tanım toplam = 0;
            dön (i = 1, i <= 5, adım = 2) {
                toplam = toplam + i;
            }
            yaz toplam;
            """;
        assertEquals("9", TestUtil.run(src));
    }

    @Test
    void sampleProgramFromDescription() {
        String src = """
            // 1..5 toplamı, döngüler ve koşullu çıktı
            tanım toplam = 0;
            tanım i = 1;

            (i <= 5) doğruyken {
                toplam = toplam + i;
                i = i + 1;
            }
            yaz toplam;    // 15

            dön (j = 1, j < 6, adım = 2) {
                toplam = toplam + j;
            }
            yaz toplam;    // 24

            eğer (toplam == 24 && !(toplam < 10)) ise {
                yaz doğru;
            } değilse {
                yaz yanlış;
            }
            """;
        assertEquals("15\n24\ndoğru", TestUtil.run(src));
    }
}
