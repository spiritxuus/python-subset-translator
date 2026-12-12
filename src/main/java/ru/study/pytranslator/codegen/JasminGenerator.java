package ru.study.pytranslator.codegen;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class JasminGenerator {
    private final String className;
    private final StringBuilder methodCode = new StringBuilder();

    public JasminGenerator(String className){
        if (className == null || !className.matches("[A-Za-z_$][A-Za-z0-9_$]*")) {
            throw new IllegalArgumentException("Некорректное имя генерируемого класса.");
        }

        this.className = className;
    }

    public void emitInstruction(String instruction){
        if (instruction.isBlank()) {
            throw new IllegalArgumentException("Инструкция не может быть пустой.");
        }

        //TODO fix
        /*
        if (!instruction.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\\\s+\\\\S.*)?")) {
            throw new IllegalArgumentException("Некорректное имя инструкции.");
        }
         */

        if (instruction.contains("\n") || instruction.contains("\r")) {
            throw new IllegalArgumentException("Можно добавлять только одну инструкцию за вызов.");
        }

        methodCode.append("    ").append(instruction).append("\n");
    }

    public void emitLabel(String label){
        if (label == null || !label.matches("[A-Za-z_$][A-Za-z0-9_$]*")) {
            throw new IllegalArgumentException("Некорректное имя метки.");
        }

        methodCode.append(label).append("\n");
    }

    public String generateCode(int maxStack, int maxLocals) {
        if (maxStack < 0) {
            throw new IllegalArgumentException("Размер стека не может быть отрицательным.");
        }

        if (maxLocals < 1) {
            throw new IllegalArgumentException("Для метода main необходим как минимум один локальный слот.");
        }

        StringBuilder code = new StringBuilder();
        code.append(".class public ").append(className).append("\n");
        code.append(".super java/lang/Object\n\n");

        code.append(".method public static main([Ljava/lang/String;)V\n");
        code.append("    .limit stack ").append(maxStack).append("\n");
        code.append("    .limit locals ").append(maxLocals).append("\n\n");
        code.append(methodCode);
        code.append("    return\n");
        code.append(".end method\n");

        return code.toString();
    }

    public Path writeToFile(Path outputDirectory, int maxStack, int maxLocals) throws IOException {
        if (outputDirectory == null) {
            throw new IllegalArgumentException("Путь к выходной директории не может быть null.");
        }

        Files.createDirectories(outputDirectory);
        Path outputFile = outputDirectory.resolve(className + ".j");
        Files.writeString(outputFile, generateCode(maxStack, maxLocals), StandardCharsets.UTF_8);

        return outputFile;
    }
}
