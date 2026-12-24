package edu.ceng.smplminidil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

// Tier 2 (40 points, together with InterpreterTest): the parser (TODO P1 to P13).
public class ParserTest {

    @Test
    void variableDeclaration() {
        List<Stmt> p = TestUtil.parse("tanım x = 5;");
        assertEquals(1, p.size());
        assertTrue(p.get(0) instanceof Var);
        Var v = (Var) p.get(0);
        assertEquals("x", v.name);
        assertTrue(v.value instanceof Literal);
        assertEquals(5, ((Literal) v.value).value);
    }

    @Test
    void ifElseStructure() {
        List<Stmt> p = TestUtil.parse("eğer (doğru) ise { yaz 1; } değilse { yaz 0; }");
        assertEquals(1, p.size());
        assertTrue(p.get(0) instanceof If);
        If s = (If) p.get(0);
        assertNotNull(s.thenBlk);
        assertNotNull(s.elseBlk);
        assertEquals(1, s.thenBlk.statements.size());
    }

    @Test
    void whileStructure() {
        List<Stmt> p = TestUtil.parse("(x < 5) doğruyken { yaz x; x = x + 1; }");
        assertEquals(1, p.size());
        assertTrue(p.get(0) instanceof While);
        assertEquals(2, ((While) p.get(0)).body.statements.size());
    }

}
