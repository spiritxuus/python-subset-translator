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
        return "Polish notation:\n" + getReversePolishNotation() +
                "\nMatrix:\n" + getOperationMatrix();
    }
}
