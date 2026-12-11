package ru.study.pytranslator.codegen;

import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.translation.OperationRow;
import ru.study.pytranslator.translation.TranslationResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class CodeGenerator {
    private static final int MAX_STACK = 2;
    private final JasminGenerator jasminGenerator;
    private final VariableTable variableTable;
    private int nextLabelNumber = 1;

    public CodeGenerator(String className, List<Token> tokens) {
        this.jasminGenerator = new JasminGenerator(className);
        this.variableTable = new VariableTable(tokens);
    }

    public void generateAssignment(String target, TranslationResult result) {
        if (target == null || target.isBlank()) {
            throw new IllegalArgumentException("Не указана целевая переменная.");
        }

        if (result == null) {
            throw new IllegalArgumentException("Результат трансляции не может быть null.");
        }

        generateOperations(result);
        loadOperand(result.getResultOperand());
        int targetSlot = variableTable.getOrCreateSlot(target);
        jasminGenerator.emitInstruction("istore " + targetSlot);
    }

    public void generateCondition(TranslationResult result, String falseLabel) {
        if (result == null) {
            throw new IllegalArgumentException("Результат условия не может быть null.");
        }

        if (falseLabel == null || falseLabel.isBlank()) {
            throw new IllegalArgumentException("Не указана метка перехода.");
        }

        generateOperations(result);
        loadOperand(result.getResultOperand());
        jasminGenerator.emitInstruction("ifeq " + falseLabel);
    }

    private void generateOperations(TranslationResult result) {
        for (OperationRow row : result.getOperationMatrix()) {
            generateOperation(row);
        }
    }

    private void generateOperation(OperationRow row) {
        if (row == null) {
            throw new IllegalArgumentException("Строка матрицы операций не может быть null.");
        }

        String operation = row.getOperator();
        switch (operation) {
            case "+":
            case "-":
            case "*":
            case "/":
                generateArithmeticOperation(row);
                break;
            case "<":
            case ">":
            case "<=":
            case ">=":
            case "==":
            case "!=":
                generateComparisonOperation(row);
                break;
            default:
                throw new IllegalArgumentException("Неизвестная операция: " + operation);
        }
    }

    private void generateComparisonOperation(OperationRow row) {
        if (row == null) {
            throw new IllegalArgumentException("Строка матрицы операций не может быть null.");
        }

        loadOperand(row.getFirstOperand());
        loadOperand(row.getSecondOperand());

        String trueLabel = "COMPARISON_TRUE_" + nextLabelNumber;
        String endLabel = "COMPARISON_END_" + nextLabelNumber;
        nextLabelNumber++;

        String instruction = getComparisonInstruction(row.getOperator());

        //Переход на метку, если сравнение истинно.
        jasminGenerator.emitInstruction(instruction + " " + trueLabel);

        //сравнение ложно
        jasminGenerator.emitInstruction("iconst_0");
        jasminGenerator.emitInstruction("goto " + endLabel);

        //сравнение истинно
        jasminGenerator.emitLabel(trueLabel);
        jasminGenerator.emitInstruction("iconst_1");

        //результат
        jasminGenerator.emitLabel(endLabel);

        int resultSlot = variableTable.getOrCreateSlot(row.getResult());
        jasminGenerator.emitInstruction("istore " + resultSlot);
    }

    private void generateArithmeticOperation(OperationRow row) {
        if (row == null) {
            throw new IllegalArgumentException("Строка матрицы операций не может быть null.");
        }

        loadOperand(row.getFirstOperand());
        loadOperand(row.getSecondOperand());
        String instruction = getArithmeticInstruction(row.getOperator());
        jasminGenerator.emitInstruction(instruction);

        int resultSlot = variableTable.getOrCreateSlot(row.getResult());
        jasminGenerator.emitInstruction("istore " + resultSlot);
    }

    private String getArithmeticInstruction(String operation) {
        switch (operation) {
            case "+":
                return "iadd";
            case "-":
                return "isub";
            case "*":
                return "imul";
            case "/":
                return "idiv";
            default:
                throw new IllegalArgumentException("Неизвестная арифметическая операция: " + operation);
        }
    }

    private String getComparisonInstruction(String operation) {
        switch (operation) {
            case "<":
                return "if_icmplt";
            case ">":
                return "if_icmpgt";
            case "<=":
                return "if_icmple";
            case ">=":
                return "if_icmpge";
            case "==":
                return "if_icmpeq";
            case "!=":
                return "if_icmpne";
            default:
                throw new IllegalArgumentException("Неизвестная операция сравнения: " + operation);
        }
    }

    private void loadOperand(String operand) {
        if (operand == null || operand.isBlank()) {
            throw new IllegalArgumentException("Операнд не может быть пустым.");
        }

        try {
            int value = Integer.parseInt(operand);
            loadIntegerConstant(value);
        } catch (NumberFormatException exception) {
            int slot = variableTable.getSlot(operand);
            jasminGenerator.emitInstruction("iload " + slot);
        }
    }

    private void loadIntegerConstant(int value) {
        if (value >= 0 && value <= 5) {
            jasminGenerator.emitInstruction("iconst_" + value);
        } else if (value == -1) {
            jasminGenerator.emitInstruction("iconst_m1");
        } else if (value >= -128 && value <= 127) {
            jasminGenerator.emitInstruction("bipush " + value);
        } else if (value >= -32768 && value <= 32767) {
            jasminGenerator.emitInstruction("sipush " + value);
        } else {
            jasminGenerator.emitInstruction("ldc " + value);
        }
    }

    public String generateCode() {
        return jasminGenerator.generateCode(MAX_STACK, variableTable.getMaxLocals());
    }

    public Path writeToFile(Path outputDirectory) throws IOException {
        return jasminGenerator.writeToFile(outputDirectory, MAX_STACK, variableTable.getMaxLocals());
    }
}