package ru.study.pytranslator.translation;

public class TranslationException extends Exception {
    private final int line;
    private final int column;

    public TranslationException(String message, int line, int column) {
        super(message);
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
