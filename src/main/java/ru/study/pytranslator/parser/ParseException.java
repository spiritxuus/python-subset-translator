package ru.study.pytranslator.parser;

public class ParseException extends Exception {
    private final int line;
    private final int column;

    public ParseException(String message, int line, int column) {
        this("Синтаксическая ошибка", message, line, column);
    }

    public ParseException(String errorType, String message, int line, int column) {
        super(errorType + " (строка " + line +
                ", столбец " + column + "): " + message);

        this.line = line;
        this.column = column;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }
}
