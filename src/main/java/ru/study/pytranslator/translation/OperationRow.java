package ru.study.pytranslator.translation;

public class OperationRow {
    private final String operator;
    private final String firstOperand;
    private final String secondOperand;
    private final String result;

    public OperationRow(String operator, String firstOperand, String secondOperand, String result) {
        this.operator = operator;
        this.firstOperand = firstOperand;
        this.secondOperand = secondOperand;
        this.result = result;
    }

    public String getOperator() {
        return operator;
    }

    public String getFirstOperand() {
        return firstOperand;
    }

    public String getSecondOperand() {
        return secondOperand;
    }

    public String getResult() {
        return result;
    }

    @Override
    public String toString() {
        if (secondOperand == null) {
            return result + " = " + operator + " " + firstOperand;
        }

        return result + " = " + firstOperand + " " + operator + " " + secondOperand;
    }
}
