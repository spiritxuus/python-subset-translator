package ru.study.pytranslator.translation;

import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.lexer.TokenType;

import java.util.*;

public class DijkstraTranslator {
    private final List<Token> tokens;
    private final int startIndex;
    private int currentIndex;
    private int temporaryCounter = 1;
    private final Deque<Token> operatorStack = new ArrayDeque<>();
    private final Deque<String> operandStack = new ArrayDeque<>();
    private final List<String> reversePolishNotation = new ArrayList<>();
    private final List<OperationRow> operationMatrix = new ArrayList<>();
    private final Set<String> usedIdentifiers = new HashSet<>();

    public DijkstraTranslator(List<Token> tokens, int startIndex) {
        if (tokens == null) {
            throw new IllegalStateException("Список токенов не может быть null.");
        }

        if (startIndex < 0 || startIndex > tokens.size()) {
            throw new IllegalArgumentException("Некорректная начальная позиция.");
        }

        this.tokens = new ArrayList<>(tokens);
        this.startIndex = startIndex;
        this.currentIndex = startIndex;

        for (Token token : tokens) {
            if (token.getType() == TokenType.IDENTIFIER) {
                usedIdentifiers.add(token.getValue());
            }
        }
    }

    public TranslationResult translate() throws TranslationException {
        boolean expectOperand = true;
        boolean expressionStarted = false;

        while (currentIndex < tokens.size()) {
            Token token = tokens.get(currentIndex);
            TokenType type = token.getType();

            if (isExpressionBoundary(type)) {
                if (!expressionStarted) {
                    throw error("Ожидалось арифметическое или логическое выражение.", token);
                }

                if (expectOperand) {
                    throw error("После операции ожидался операнд.", token);
                }

                break;
            }

            if (type == TokenType.IDENTIFIER || type == TokenType.LITERAL) {
                if (!expectOperand) {
                    throw error("Между операндами отсутствует операция.", token);
                }

                processOperand(token);
                expectOperand = false;
                expressionStarted = true;
                currentIndex++;
                continue;
            }

            if (type == TokenType.LPAR) {
                if (!expectOperand) {
                    throw error("Перед открывающей скобкой отсутствует операция.", token);
                }

                operatorStack.push(token);
                expressionStarted = true;
                currentIndex++;
                continue;
            }

            if (type == TokenType.RPAR) {
                if (expectOperand) {
                    throw error("Перед закрывающей скобкой ожидался операнд.", token);
                }

                processClosingBracket(token);
                currentIndex++;
                continue;
            }

            if (type == TokenType.NOT) {
                if (!expectOperand) {
                    throw error("Перед NOT отсутствует операция.", token);
                }

                operatorStack.push(token);
                expressionStarted = true;
                currentIndex++;
                continue;
            }

            if (isBinaryOperator(type)) {
                if (expectOperand) {
                    throw error("Перед операцией отсутствует операнд.", token);
                }

                processOperator(token);
                expectOperand = true;
                currentIndex++;
                continue;
            }

            // Любой другой токен внутри выражения является ошибкой.
            throw error("Недопустимый токен в выражении: " + token.getValue(), token);
        }

        if (!expressionStarted) {
            throw error("Пустое выражение.");
        }

        if (expectOperand) {
            throw error("После операции отсутствует операнд.");
        }

        while (!operatorStack.isEmpty()) {
            Token operator = operatorStack.pop();
            if (operator.getType() == TokenType.LPAR) {
                throw error("Не найдена закрывающая скобка.", operator);
            }

            generateOperation(operator);
        }

        if (operandStack.size() != 1) {
            throw error("Некорректная структура выражения.");
        }

        String resultOperand = operandStack.pop();

        return new TranslationResult(reversePolishNotation,
                operationMatrix,
                resultOperand,
                currentIndex
        );
    }

    private void processOperand(Token token) {
        String operand = token.getValue();
        reversePolishNotation.add(operand);
        operandStack.push(operand);
    }

    private void processOperator(Token incomingOperator) throws TranslationException {
        int incomingPriority = getPriority(incomingOperator.getType());

        while (!operatorStack.isEmpty()) {
            Token topOperator = operatorStack.peek();
            if (topOperator.getType() == TokenType.LPAR) {
                break;
            }

            int topPriority = getPriority(topOperator.getType());
            if (topPriority >= incomingPriority) {
                generateOperation(operatorStack.pop());
            } else {
                break;
            }
        }

        operatorStack.push(incomingOperator);
    }

    private void processClosingBracket(Token closingBracket) throws TranslationException {
        boolean openingBracketFound = false;

        while (!operatorStack.isEmpty()) {
            Token operator = operatorStack.pop();

            if (operator.getType() == TokenType.LPAR) {
                openingBracketFound = true;
                break;
            }

            generateOperation(operator);
        }

        if (!openingBracketFound) {
            throw error("Закрывающая скобка не имеет соответствующей открывающей.", closingBracket);
        }
    }

    private void generateOperation(Token operator) throws TranslationException {
        String firstOperand;
        String secondOperand = null;

        if (operator.getType() == TokenType.NOT) {
            if (operandStack.isEmpty()) {
                throw error( "Для операции NOT отсутствует операнд.", operator);
            }

            firstOperand = operandStack.pop();
        }
        else {
            if (operandStack.size() < 2) {
                throw error("Для бинарной операции недостаточно операндов.", operator);
            }

            secondOperand = operandStack.pop();
            firstOperand = operandStack.pop();
        }

        String result = generateTemporaryName();
        String operatorName = operator.getValue();
        operationMatrix.add(new OperationRow(operatorName,
                firstOperand,
                secondOperand,
                result));
        reversePolishNotation.add(operatorName);
        operandStack.push(result);
    }

    private String generateTemporaryName() {
        String temporaryName;

        do {
            temporaryName = "t" + temporaryCounter;
            temporaryCounter++;
        } while (usedIdentifiers.contains(temporaryName));

        usedIdentifiers.add(temporaryName);
        return temporaryName;
    }

    private int getPriority(TokenType type) {
        switch (type) {
            case OR:
                return 2;
            case AND:
                return 3;
            case NOT:
                return 4;
            case LESS:
            case GREATER:
            case LESSOREQUAL:
            case GREATEROREQUAL:
            case EQUAL:
            case NOTEQUAL:
                return 5;
            case PLUS:
            case MINUS:
                return 6;
            case MULTIPLICATION:
            case DIVISION:
                return 7;
            default:
                return -1;
        }
    }

    private boolean isBinaryOperator(TokenType type) {
        switch (type) {
            case PLUS:
            case MINUS:
            case MULTIPLICATION:
            case DIVISION:
            case LESS:
            case GREATER:
            case LESSOREQUAL:
            case GREATEROREQUAL:
            case EQUAL:
            case NOTEQUAL:
            case AND:
            case OR:
                return true;
            default:
                return false;
        }
    }

    private boolean isExpressionBoundary(TokenType type) {
        switch (type){
            case COLON:
            case COMMA:
            case NEWLINE:
            case INDENT:
            case DEDENT:
            case P:
            case ELIF:
            case ELSE:
                return true;
            default:
                return false;
        }
    }

    private TranslationException error(String message, Token token) {
        return new TranslationException(message, token.getLine(), token.getColumn());
    }

    private TranslationException error(String message) {
        if (currentIndex > startIndex) {
            Token previousToken = tokens.get(currentIndex - 1);
            return error(message, previousToken);
        }

        if (currentIndex < tokens.size()) {
            return error(message, tokens.get(currentIndex));
        }

        return new TranslationException(message, 1, 1);
    }
}
