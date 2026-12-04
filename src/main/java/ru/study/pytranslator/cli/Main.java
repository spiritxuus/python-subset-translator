package ru.study.pytranslator.cli;

import ru.study.pytranslator.lexer.Lexer;
import ru.study.pytranslator.lexer.LexerException;
import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.parser.ParseException;
import ru.study.pytranslator.parser.ascending.AscendingParser;
import ru.study.pytranslator.parser.descending.DescendingParser;

import java.io.*;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Path path = Path.of("D:\\projects\\Java\\ТАИФЯ\\python-subset-translator-coursework\\src\\main\\resources\\examples\\basic_example");

        try (Scanner scanner = new Scanner(System.in)) {
            Lexer lexer = new Lexer();
            List<Token> tokens = lexer.tokenize(path);

            System.out.println("_____________Lexer____________");
            for (Token token : tokens) {
                System.out.println(token);
            }

            System.out.println("\nВыберите вариант синтаксического анализа:");
            System.out.println("1 - Нисходящий анализатор (LL)");
            System.out.println("2 - Восходящий анализатор (LR)");
            System.out.println("3 - Оба варианта");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    new DescendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (нисходящий анализатор).");
                }
                case "2" -> {
                    new AscendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (восходящий анализатор).");
                }
                case "3" -> {
                    new DescendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (нисходящий анализатор).");
                    new AscendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (восходящий анализатор).");
                }
                default -> System.out.println("Неверный ввод. Введите 1, 2 или 3.");
            }
        } catch (IOException e) {
            System.err.println("Reading error: " + e.getMessage());
        } catch (LexerException | ParseException e) {
            System.err.println(e.getMessage());
        }
    }
}
