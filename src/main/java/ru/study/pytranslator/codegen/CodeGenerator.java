package ru.study.pytranslator.codegen;

import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.translation.OperationRow;
import ru.study.pytranslator.translation.TranslationResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        for (OperationRow row : result.getOperationMatrix()) {
            if (row == null || !isArithmeticOperation(row.getOperator())) {
                throw new IllegalArgumentException("В арифметическом присваивании обнаружена недопустимая операция.");
            }

            generateArithmeticOperation(row);
        }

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

        Map<String, OperationRow> operations = new HashMap<>();

        for (OperationRow row : result.getOperationMatrix()) {
            if (row == null) {
                throw new IllegalArgumentException("Матрица операций содержит пустую строку.");
            }

            operations.put(row.getResult(), row);
        }

        String trueLabel = createLabel("CONDITION_TRUE");
        generateBooleanBranch(result.getResultOperand(), trueLabel, falseLabel, operations);
        jasminGenerator.emitLabel(trueLabel);
    }

    private void generateBooleanBranch(String operand, String trueLabel, String falseLabel, Map<String, OperationRow> operations) {
        OperationRow row = operations.get(operand);
        if (row == null) {
            loadOperand(operand);
            jasminGenerator.emitInstruction("ifne " + trueLabel);
            jasminGenerator.emitInstruction("goto " + falseLabel);
            return;
        }

        String operator = row.getOperator();
        switch (operator) {
            case "not":
                //reverse false and true branch
                generateBooleanBranch(row.getFirstOperand(), falseLabel, trueLabel, operations);
                break;
            case "and":
                //if left true
                String andRightLabel = createLabel("AND_RIGHT");
                generateBooleanBranch(row.getFirstOperand(), andRightLabel, falseLabel, operations);
                jasminGenerator.emitLabel(andRightLabel);
                //check right
                generateBooleanBranch(row.getSecondOperand(), trueLabel, falseLabel, operations);
                break;
            case "or":
                //if left true = all true
                String orRightLabel = createLabel("OR_RIGHT");
                generateBooleanBranch(row.getFirstOperand(), trueLabel, orRightLabel, operations);
                jasminGenerator.emitLabel(orRightLabel);
                //if left false only
                generateBooleanBranch(row.getSecondOperand(), trueLabel, falseLabel, operations);
                break;
            case "<":
            case ">":
            case "<=":
            case ">=":
            case "==":
            case "!=":
                generateArithmeticValue(row.getFirstOperand(), operations);
                generateArithmeticValue(row.getSecondOperand(), operations);

                loadOperand(row.getFirstOperand());
                loadOperand(row.getSecondOperand());

                String instruction = getComparisonInstruction(operator);
                jasminGenerator.emitInstruction(instruction + " " + trueLabel);
                jasminGenerator.emitInstruction("goto " + falseLabel);
                break;
            default:
                throw new IllegalArgumentException("Неизвестная логическая операция: " + operator);
        }
    }

    private void generateArithmeticValue(String operand, Map<String, OperationRow> operations) {
        OperationRow row = operations.get(operand);
        if (row == null) {
            return;
        }

        if (!isArithmeticOperation(row.getOperator())) {
            throw new IllegalArgumentException("Ожидалась арифметическая операция, получена: " + row.getOperator());
        }

        generateArithmeticValue(row.getFirstOperand(), operations);
        generateArithmeticValue(row.getSecondOperand(), operations);

        loadOperand(row.getFirstOperand());
        loadOperand(row.getSecondOperand());
        jasminGenerator.emitInstruction(getArithmeticInstruction(row.getOperator()));

        int resultSlot = variableTable.getOrCreateSlot(row.getResult());
        jasminGenerator.emitInstruction("istore " + resultSlot);
    }

    /*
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

        //переход на метку, если сравнение истинно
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
     */

    private void generateArithmeticOperation(OperationRow row) {
        if (row == null) {
            throw new IllegalArgumentException("Строка матрицы операций не может быть null.");
        }

        loadOperand(row.getFirstOperand());
        loadOperand(row.getSecondOperand());
        jasminGenerator.emitInstruction(getArithmeticInstruction(row.getOperator()));

        int resultSlot = variableTable.getOrCreateSlot(row.getResult());
        jasminGenerator.emitInstruction("istore " + resultSlot);
    }

    private boolean isArithmeticOperation(String operation) {
        return operation.equals("+")
                || operation.equals("-")
                || operation.equals("*")
                || operation.equals("/");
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

    private String createLabel(String prefix) {
        return prefix + "_" + nextLabelNumber++;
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

    public void emitInstruction(String instruction) {
        jasminGenerator.emitInstruction(instruction);
    }

    public void emitLabel(String label) {
        jasminGenerator.emitLabel(label);
    }

    public String generateCode() {
        return jasminGenerator.generateCode(MAX_STACK, variableTable.getMaxLocals());
    }

    public Path writeToFile(Path outputDirectory) throws IOException {
        return jasminGenerator.writeToFile(outputDirectory, MAX_STACK, variableTable.getMaxLocals());
    }
}