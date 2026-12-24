package edu.ceng.smplminidil;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Runs a MiniDil program.
// Usage: java edu.ceng.smplminidil.Main [file.min]
// Without an argument it runs input-tr.min from the project folder.
// This file is complete. Do not modify it.
public class Main {

    public static void main(String[] args) throws Exception {
        // Print Turkish letters (doğru, yanlış) correctly on every console
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        String file = (args.length > 0) ? args[0] : "input-tr.min";
        String source = Files.readString(Path.of(file));

        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.scan();

        Parser parser = new Parser(tokens);
        List<Stmt> program = parser.parseProgram();

        Interpreter interpreter = new Interpreter();
        interpreter.execute(program);
    }
}
