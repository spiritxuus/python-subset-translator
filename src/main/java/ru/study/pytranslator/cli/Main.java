package ru.study.pytranslator.cli;

import ru.study.pytranslator.codegen.CodeGenerator;
import ru.study.pytranslator.codegen.VariableTable;
import ru.study.pytranslator.lexer.Lexer;
import ru.study.pytranslator.lexer.LexerException;
import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.lexer.TokenType;
import ru.study.pytranslator.parser.ParseException;
import ru.study.pytranslator.parser.ascending.AscendingParser;
import ru.study.pytranslator.parser.descending.DescendingParser;
import ru.study.pytranslator.translation.DijkstraTranslator;
import ru.study.pytranslator.translation.TranslationException;
import ru.study.pytranslator.translation.TranslationResult;
import ru.study.pytranslator.codegen.JasminGenerator;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;


public class Main {
    public static void main(String[] args) {
        Path examplesDir = Path.of("D:\\projects\\Java\\ТАИФЯ\\python-subset-translator-coursework\\src\\main\\resources\\examples");

        try (Scanner scanner = new Scanner(System.in)) {
            List<Path> files;
            try (Stream<Path> stream = Files.list(examplesDir)) {
                files = stream.filter(Files::isRegularFile).toList();
            }

            if (files.isEmpty()) {
                System.out.println("В папке нет файлов.");
                return;
            }

            System.out.println("Выберите файл для анализа:");
            for (int i = 0; i < files.size(); i++) {
                System.out.println((i + 1) + " - " + files.get(i).getFileName());
            }
            System.out.print("Номер файла: ");

            Path selectedFile;
            try {
                int fileChoice = Integer.parseInt(scanner.nextLine().trim());
                if (fileChoice < 1 || fileChoice > files.size()) {
                    System.out.println("Неверный номер файла.");
                    return;
                }
                selectedFile = files.get(fileChoice - 1);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести число.");
                return;
            }

            System.out.println("\nВыбран файл: " + selectedFile.getFileName());

            Lexer lexer = new Lexer();
            List<Token> tokens = lexer.tokenize(selectedFile);

            System.out.println("_____________Lexer____________");
            for (Token token : tokens) {
                System.out.println(token);
            }

            System.out.println("\nВыберите вариант синтаксического анализа:");
            System.out.println("1 - Нисходящий анализатор (LL)");
            System.out.println("2 - Восходящий анализатор (LR) + транслятор");
            System.out.println("3 - Оба варианта");
            System.out.println("4 - Тест транслятора");
            System.out.println("5 - Полная генерация Jasmin-кода через LR-анализатор");
            System.out.println("6 - Тест таблицы переменных");
            System.out.println("7 - Тест генерации логических условий");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    new DescendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (нисходящий анализатор).");
                    break;
                case "2":
                    AscendingParser parser = new AscendingParser(tokens);
                    parser.parse();
                    System.out.println("Синтаксических ошибок не найдено (восходящий анализатор).");

                    System.out.println("\n_____________РЕЗУЛЬТАТЫ ТРАНСЛЯЦИИ_____________");
                    List<TranslationResult> results = parser.getTranslationResults();
                    for (int i = 0; i < results.size(); i++) {
                        System.out.println("\nВыражение №" + (i + 1));
                        System.out.println(results.get(i));
                    }
                    break;
                case "3":
                    new DescendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (нисходящий анализатор).");
                    new AscendingParser(tokens).parse();
                    System.out.println("Синтаксических ошибок не найдено (восходящий анализатор).");
                    break;
                case "4":
                    DijkstraTranslator translator = new DijkstraTranslator(tokens, 0);
                    TranslationResult result = translator.translate();
                    System.out.println(result.toString());
                    break;
                case "5":
                    AscendingParser codeParser = new AscendingParser(tokens);
                    codeParser.parse();

                    Path outputDirectory = Path.of("target", "generated-jasmin");
                    Path outputFile = codeParser.writeGeneratedCode(outputDirectory);

                    System.out.println("\nJasmin-код успешно создан.");
                    System.out.println("Файл: " + outputFile.toAbsolutePath());

                    System.out.println("\n_____________СГЕНЕРИРОВАННЫЙ КОД_____________");
                    System.out.println(Files.readString(outputFile));
                    break;
                case "6":
                    variableTableTest(tokens);
                    break;
                case "7":
                    runConditionGenerationTest(tokens);
                    break;
            }
        } catch (IOException e) {
            System.err.println("Reading error: " + e.getMessage());
        } catch (LexerException | ParseException | TranslationException e) {
            System.err.println(e.getMessage());
        }
    }

    private static void runCommand(String... command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.inheritIO();
            Process process = pb.start();
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Ошибка при выполнении команды: " + e.getMessage());
        }
    }

    private static void codeGenerationTest(String className, List<Token> tokens) throws IOException {
        CodeGenerator codeGenerator = new CodeGenerator(className, tokens);
        codeGenerator.generateCode();

        Path outputDirectory = Path.of("target", "generated-jasmin");
        Path outputFile = codeGenerator.writeToFile(outputDirectory);

        System.out.println("Jasmin-код успешно создан.");
        System.out.println("Файл: " + outputFile.toAbsolutePath());
        System.out.println("\nСодержимое файла:");
        System.out.println(Files.readString(outputFile));
    }

    private static void variableTableTest(List<Token> tokens) {
        VariableTable variableTable = new VariableTable(tokens);

        System.out.println("\nТаблица переменных:");
        for (Map.Entry<String, Integer> entry : variableTable.getVariables().entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println("Количество локальных слотов: " + variableTable.getMaxLocals());
        int temporarySlot = variableTable.getOrCreateSlot("t1");
        System.out.println("Временная переменная t1 -> " + temporarySlot);
        System.out.println("Новое количество локальных слотов: " + variableTable.getMaxLocals());
    }

    private static void runConditionGenerationTest(List<Token> tokens) throws IOException, TranslationException {
        CodeGenerator codeGenerator = new CodeGenerator("GeneratedConditionTest", tokens);

        int conditionNumber = 0;

        for (int i = 0; i < tokens.size(); i++) {
            TokenType type = tokens.get(i).getType();

            if (type != TokenType.IF && type != TokenType.ELIF) {
                continue;
            }

            DijkstraTranslator translator = new DijkstraTranslator(tokens, i + 1);
            TranslationResult result = translator.translate();

            int colonIndex = result.getNextTokenIndex();
            if (colonIndex >= tokens.size() || tokens.get(colonIndex).getType() != TokenType.COLON) {
                throw new IllegalStateException("После логического выражения ожидалось двоеточие.");
            }

            conditionNumber++;

            String falseLabel = "TEST_FALSE_" + conditionNumber;
            String endLabel = "TEST_END_" + conditionNumber;

            System.out.println("\n========== УСЛОВИЕ №" + conditionNumber + " ==========");
            System.out.println(result);

            codeGenerator.generateCondition(result, falseLabel);
            codeGenerator.emitInstruction("goto " + endLabel);
            codeGenerator.emitLabel(falseLabel);
            codeGenerator.emitInstruction("nop");
            codeGenerator.emitLabel(endLabel);
            i = colonIndex;
        }

        if (conditionNumber == 0) {
            System.out.println("В выбранном файле не найдено условий IF или ELIF.");
            return;
        }

        Path outputDirectory = Path.of("target", "generated-jasmin");
        Path outputFile = codeGenerator.writeToFile(outputDirectory);

        System.out.println("\nКоличество обработанных условий: " + conditionNumber);
        System.out.println("Jasmin-код успешно создан.");
        System.out.println("Файл: " + outputFile.toAbsolutePath());

        System.out.println("\n_____________СГЕНЕРИРОВАННЫЙ КОД_____________");
        System.out.println(Files.readString(outputFile));
    }
}

