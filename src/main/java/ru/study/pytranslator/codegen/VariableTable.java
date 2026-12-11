package ru.study.pytranslator.codegen;

import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.lexer.TokenType;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VariableTable {
    private static final int FIRST_VARIABLE_SLOT = 1;
    private int nextSlot = FIRST_VARIABLE_SLOT;
    private final Map<String, Integer> variables = new LinkedHashMap<>();

    public VariableTable(List<Token> tokens){
        if (tokens == null) {
            throw new IllegalArgumentException("Список токенов не может быть null.");
        }

        for (Token token : tokens) {
            if (token == null) {
                throw new IllegalArgumentException("Список токенов содержит null.");
            }

            if (token.getType() == TokenType.IDENTIFIER) {
                getOrCreateSlot(token.getValue());
            }
        }
    }

    public int getOrCreateSlot(String variableName){
        if (variableName == null || variableName.isBlank()) {
            throw new IllegalArgumentException("Имя переменной не может быть пустым.");
        }

        Integer slot = variables.get(variableName);
        if (slot != null){
            return slot;
        }

        int newSlot = nextSlot;
        variables.put(variableName, newSlot);
        nextSlot++;
        return newSlot;
    }

    public int getSlot(String variableName){
        Integer slot = variables.get(variableName);
        if (slot == null) {
            throw new IllegalArgumentException("Переменная '" + variableName + "' не найдена.");
        }

        return slot;
    }

    public boolean contains(String variableName) {
        return variables.containsKey(variableName);
    }

    public int getMaxLocals() {
        return nextSlot;
    }

    public Map<String, Integer> getVariables() {
        return Collections.unmodifiableMap(variables);
    }

    @Override
    public String toString() {
        return variables.toString();
    }
}
