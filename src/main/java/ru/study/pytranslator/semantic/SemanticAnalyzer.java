package ru.study.pytranslator.semantic;

import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.lexer.TokenType;
import ru.study.pytranslator.parser.ParseException;

import java.util.ArrayList;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SemanticAnalyzer {
    private final Set<String> assignedVariables = new HashSet<>();
    private final Deque<IfContext> ifStack = new ArrayDeque<>();

    public void checkExpression(List<Token> tokens, int startIndex, int endIndex) throws ParseException {
        if (tokens == null || startIndex < 0 ||
                endIndex > tokens.size() || startIndex > endIndex) {
            throw new IllegalArgumentException("Некорректные границы выражения.");
        }

        for (int i = startIndex; i < endIndex; i++) {
            Token token = tokens.get(i);

            if (token.getType() == TokenType.IDENTIFIER) {
                String variableName = token.getValue();

                if (!assignedVariables.contains(variableName)) {
                    throw new ParseException(
                            "Семантическая ошибка",
                            "Переменная '" + variableName +
                                    "' используется до присваивания.",
                            token.getLine(),
                            token.getColumn()
                    );
                }
            }
        }
    }

    public void completeAssignment(List<String> targets) {
        if (targets == null) {
            throw new IllegalArgumentException("Список переменных не может быть null.");
        }

        assignedVariables.addAll(targets);
    }

    public void beginIf() {
        ifStack.push(new IfContext(assignedVariables));
    }

    public void beginElif() {
        IfContext context = getCurrentIf();

        if (context.hasElse) {
            throw new IllegalStateException("После else не может следовать elif.");
        }

        context.completedBranches.add(new HashSet<>(assignedVariables));
        restoreVariables(context.variablesBeforeIf);
    }

    public void beginElse() {
        IfContext context = getCurrentIf();

        if (context.hasElse) {
            throw new IllegalStateException("Повторная ветка else.");
        }

        context.completedBranches.add(new HashSet<>(assignedVariables));
        restoreVariables(context.variablesBeforeIf);
        context.hasElse = true;
    }

    public void endIf() {
        IfContext context = getCurrentIf();

        context.completedBranches.add(new HashSet<>(assignedVariables));

        Set<String> variablesAfterIf;

        if (!context.hasElse) {
            variablesAfterIf = new HashSet<>(context.variablesBeforeIf);
        } else {
            variablesAfterIf = new HashSet<>(context.completedBranches.get(0));

            for (int i = 1; i < context.completedBranches.size(); i++) {
                variablesAfterIf.retainAll(context.completedBranches.get(i));
            }
        }

        ifStack.pop();
        restoreVariables(variablesAfterIf);
    }

    private IfContext getCurrentIf() {
        if (ifStack.isEmpty()) {
            throw new IllegalStateException("Не найдена активная конструкция if.");
        }

        return ifStack.peek();
    }

    private void restoreVariables(Set<String> variables) {
        assignedVariables.clear();
        assignedVariables.addAll(variables);
    }

    private static class IfContext {
        private final Set<String> variablesBeforeIf;
        private final List<Set<String>> completedBranches = new ArrayList<>();
        private boolean hasElse;

        private IfContext(Set<String> variablesBeforeIf) {
            this.variablesBeforeIf = new HashSet<>(variablesBeforeIf);
            this.hasElse = false;
        }
    }
}
