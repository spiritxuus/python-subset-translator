package ru.study.pytranslator.translation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class TranslationResult {
    private final List<String> reversePolishNotation;
    private final List<OperationRow> operationMatrix;
    private final String resultOperand;
    private final int nextTokenIndex;

    public TranslationResult(List<String> reversePolishNotation, List<OperationRow> operationMatrix, String resultOperand, int nextTokenIndex) {
        this.reversePolishNotation = new ArrayList<>(reversePolishNotation);
        this.operationMatrix = new ArrayList<>(operationMatrix);
        this.resultOperand = resultOperand;
        this.nextTokenIndex = nextTokenIndex;
    }

    public List<String> getReversePolishNotation() {
        return Collections.unmodifiableList(reversePolishNotation);
    }

    public List<OperationRow> getOperationMatrix() {
        return Collections.unmodifiableList(operationMatrix);
    }

    public String getResultOperand() {
        return resultOperand;
    }

    public int getNextTokenIndex() {
        return nextTokenIndex;
    }


    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("Обратная польская запись:\n");
        builder.append(String.join(" ", reversePolishNotation));

        builder.append("\n\nМатрица операций:\n");
        builder.append(String.format(
                "%-5s %-12s %-15s %-15s %-10s%n",
                "№", "Операция", "Операнд 1", "Операнд 2", "Результат"
        ));

        if (operationMatrix.isEmpty()) {
            builder.append("Операций нет.\n");
        } else {
            for (int i = 0; i < operationMatrix.size(); i++) {
                OperationRow row = operationMatrix.get(i);

                builder.append(String.format(
                        "%-5d %-12s %-15s %-15s %-10s%n",
                        i + 1,
                        row.getOperator(),
                        row.getFirstOperand(),
                        row.getSecondOperand() == null ? "—" : row.getSecondOperand(),
                        row.getResult()
                ));
            }
        }

        builder.append("\nИтоговый операнд: ").append(resultOperand);
        builder.append("\nСледующий индекс токена: ").append(nextTokenIndex);
        return builder.toString();
    }

}
