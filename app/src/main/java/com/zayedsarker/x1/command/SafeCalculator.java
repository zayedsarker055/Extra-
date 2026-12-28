package com.zayedsarker.x1.command;

public final class SafeCalculator {
    private final String input;
    private int position;

    private SafeCalculator(String input) {
        this.input = input;
    }

    public static double evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a calculation.");
        }

        SafeCalculator parser = new SafeCalculator(expression);
        double result = parser.parseExpression();
        parser.skipWhitespace();
        if (parser.position != parser.input.length()) {
            throw new IllegalArgumentException("The calculation contains an unexpected character.");
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new IllegalArgumentException("The result is outside the supported range.");
        }
        return result;
    }

    private double parseExpression() {
        double value = parseTerm();
        while (true) {
            skipWhitespace();
            if (consume('+')) {
                value += parseTerm();
            } else if (consume('-')) {
                value -= parseTerm();
            } else {
                return value;
            }
        }
    }

    private double parseTerm() {
        double value = parseFactor();
        while (true) {
            skipWhitespace();
            if (consume('*')) {
                value *= parseFactor();
            } else if (consume('/')) {
                double divisor = parseFactor();
                if (divisor == 0) {
                    throw new IllegalArgumentException("Division by zero is undefined.");
                }
                value /= divisor;
            } else {
                return value;
            }
        }
    }

    private double parseFactor() {
        skipWhitespace();
        if (consume('+')) {
            return parseFactor();
        }
        if (consume('-')) {
            return -parseFactor();
        }
        if (consume('(')) {
            double value = parseExpression();
            skipWhitespace();
            if (!consume(')')) {
                throw new IllegalArgumentException("A closing parenthesis is missing.");
            }
            return value;
        }
        return parseNumber();
    }

    private double parseNumber() {
        skipWhitespace();
        int start = position;
        boolean decimalSeen = false;
        while (position < input.length()) {
            char current = input.charAt(position);
            if (Character.isDigit(current)) {
                position++;
            } else if (current == '.' && !decimalSeen) {
                decimalSeen = true;
                position++;
            } else {
                break;
            }
        }
        if (position == start || (position == start + 1 && input.charAt(start) == '.')) {
            throw new IllegalArgumentException("A number was expected.");
        }
        try {
            return Double.parseDouble(input.substring(start, position));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("The number is invalid.", exception);
        }
    }

    private boolean consume(char expected) {
        if (position < input.length() && input.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
            position++;
        }
    }
}
