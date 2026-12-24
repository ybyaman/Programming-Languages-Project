package edu.ceng.smplminidil;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Shared helpers for the MiniDil tests. Do not modify.
final class TestUtil {
    private TestUtil() { }

    static List<Token> tokens(String src) {
        return new Lexer(src).scan();
    }

    static List<Stmt> parse(String src) {
        return new Parser(new Lexer(src).scan()).parseProgram();
    }

    // Runs a program and returns what it printed. Lines are joined with "\n".
    static String run(String src) {
        List<Stmt> program = parse(src);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream old = System.out;
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            new Interpreter().execute(program);
        } finally {
            System.setOut(old);
        }
        return out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
    }

    // The token types of a source text, without the final EOF.
    static String types(String src) {
        List<Token> t = tokens(src);
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < t.size() - 1; k++) {
            if (k > 0) sb.append(' ');
            sb.append(t.get(k).type);
        }
        return sb.toString();
    }
}
