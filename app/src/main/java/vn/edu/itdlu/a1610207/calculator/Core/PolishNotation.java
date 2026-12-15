package vn.edu.itdlu.a1610207.calculator.Core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

/**
 * Evaluates infix mathematical, scientific, and bitwise expressions using the Shunting-yard
 * (Polish Notation) algorithm.
 */
public class PolishNotation {
    private static final Set<String> FUNCTIONS = new HashSet<>(Arrays.asList(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "log", "ln", "sqrt", "cbrt", "abs", "dms", "deg", "fact"
    ));

    private String expression = "";
    private List<String> infix = new ArrayList<>();
    private final Stack<String> stack = new Stack<>();
    private final List<String> postfix = new ArrayList<>();

    /**
     * Checks whether a token is a supported binary or unary operator.
     */
    public static boolean isOperator(String token) {
        return "+".equals(token) || "-".equals(token) || "*".equals(token)
                || "/".equals(token) || "%".equals(token) || "^".equals(token)
                || "&".equals(token) || "|".equals(token) || ">>".equals(token)
                || "<<".equals(token) || "^^".equals(token) || "nroot".equals(token)
                || "u-".equals(token) || "!".equals(token);
    }

    public static boolean isFunction(String token) {
        return FUNCTIONS.contains(token);
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression == null ? "" : expression.trim();
    }

    public List<String> getInfix() {
        return this.infix;
    }

    public void setInfix(List<String> infix) {
        this.infix = infix == null ? new ArrayList<>() : infix;
    }

    /**
     * Extracts a numeric literal starting at index {@code start} for the given {@code radix}.
     */
    public String extractNumber(String str, int start, int radix) {
        StringBuilder sb = new StringBuilder();
        int len = str.length();
        int i = start;
        while (i < len) {
            char ch = str.charAt(i);
            if (isDigitInRadix(ch, radix) || (radix == 10 && ch == '.')) {
                sb.append(ch);
                i++;
            } else if (radix == 10 && (ch == 'E' || ch == 'e')) {
                // Scientific notation only when followed by digit or +/- and digit
                if (i + 1 < len) {
                    char next = str.charAt(i + 1);
                    if (Character.isDigit(next)) {
                        sb.append(ch);
                        i++;
                        continue;
                    }
                    if ((next == '+' || next == '-') && i + 2 < len && Character.isDigit(str.charAt(i + 2))) {
                        sb.append(ch).append(next);
                        i += 2;
                        continue;
                    }
                }
                break;
            } else {
                break;
            }
        }
        return sb.toString();
    }

    public String extractNumber(String str, int i) {
        return extractNumber(str, i, 16);
    }

    private boolean isDigitInRadix(char ch, int radix) {
        if (ch >= '0' && ch <= '9') {
            return (ch - '0') < radix;
        }
        if (radix == 16) {
            char upper = Character.toUpperCase(ch);
            return upper >= 'A' && upper <= 'F';
        }
        return false;
    }

    /**
     * Tokenizes {@link #expression} using base 10 rules by default.
     */
    public void convertToList() {
        convertToList(10);
    }

    /**
     * Tokenizes {@link #expression} into {@link #infix} according to the active radix.
     */
    public void convertToList(int radix) {
        infix.clear();
        int length = expression.length();
        for (int i = 0; i < length; i++) {
            char ch = expression.charAt(i);
            if (Character.isWhitespace(ch)) {
                continue;
            }

            if (isDigitInRadix(ch, radix) || (radix == 10 && ch == '.')) {
                String num = extractNumber(expression, i, radix);
                infix.add(num);
                i += num.length() - 1;
            } else if (ch == 'π' && radix == 10) {
                addImplicitMultiplicationIfNeeded();
                infix.add(Double.toString(Math.PI));
            } else if (Character.isLetter(ch) && radix == 10) {
                int j = i;
                while (j < length && Character.isLetter(expression.charAt(j))) {
                    j++;
                }
                String ident = expression.substring(i, j).toLowerCase();
                if ("pi".equals(ident)) {
                    addImplicitMultiplicationIfNeeded();
                    infix.add(Double.toString(Math.PI));
                } else if ("e".equals(ident)) {
                    addImplicitMultiplicationIfNeeded();
                    infix.add(Double.toString(Math.E));
                } else if ("mod".equals(ident)) {
                    infix.add("%");
                } else if ("nroot".equals(ident) || "yroot".equals(ident)) {
                    infix.add("nroot");
                } else if (isFunction(ident)) {
                    addImplicitMultiplicationIfNeeded();
                    infix.add(ident);
                } else {
                    throw new IllegalArgumentException("Unknown token: " + ident);
                }
                i = j - 1;
            } else if (ch == '>' && i + 1 < length && expression.charAt(i + 1) == '>') {
                infix.add(">>");
                i++;
            } else if (ch == '<' && i + 1 < length && expression.charAt(i + 1) == '<') {
                infix.add("<<");
                i++;
            } else if (ch == '^' && i + 1 < length && expression.charAt(i + 1) == '^') {
                infix.add("^^");
                i++;
            } else if (ch == '-') {
                if (isUnaryPosition()) {
                    infix.add("u-");
                } else {
                    infix.add("-");
                }
            } else if (ch == '+') {
                if (!isUnaryPosition()) {
                    infix.add("+");
                }
            } else if (ch == '(') {
                addImplicitMultiplicationIfNeeded();
                infix.add("(");
            } else {
                infix.add(Character.toString(ch));
            }
        }
    }

    private void addImplicitMultiplicationIfNeeded() {
        if (infix.isEmpty()) {
            return;
        }
        String prev = infix.get(infix.size() - 1);
        if (")".equals(prev) || "!".equals(prev) || isNumericToken(prev)) {
            infix.add("*");
        }
    }

    private boolean isUnaryPosition() {
        if (infix.isEmpty()) {
            return true;
        }
        String prev = infix.get(infix.size() - 1);
        return "(".equals(prev) || (isOperator(prev) && !"!".equals(prev)) || isFunction(prev);
    }

    /**
     * Validates balanced parentheses.
     *
     * @return {@code 1} if valid, {@code -1} if missing ')', {@code -2} if unexpected ')'
     */
    public int checkExpression() {
        if (expression == null || expression.isEmpty()) {
            return -2;
        }
        int counter = 0;
        int length = expression.length();
        for (int i = 0; i < length; i++) {
            char ch = expression.charAt(i);
            if (ch == '(') {
                counter++;
            } else if (ch == ')') {
                counter--;
                if (counter < 0) {
                    return -2;
                }
            }
        }
        return counter == 0 ? 1 : -1;
    }

    /**
     * Returns operator precedence. Higher values bind tighter.
     */
    public int getPriority(String str) {
        switch (str) {
            case "!":
                return 8;
            case "u-":
                return 7;
            case "^^":
            case "nroot":
                return 6;
            case "*":
            case "/":
            case "%":
                return 5;
            case "+":
            case "-":
                return 4;
            case "<<":
            case ">>":
                return 3;
            case "&":
                return 2;
            case "^":
                return 1;
            case "|":
                return 0;
            default:
                return -1;
        }
    }

    private boolean isRightAssociative(String op) {
        return "^^".equals(op) || "u-".equals(op);
    }

    private boolean isNumericToken(String str) {
        return isOperand(str, 16);
    }

    /**
     * Checks if {@code str} is a valid number in hexadecimal or decimal representation.
     */
    public boolean isOperand(String str) {
        return isOperand(str, 16);
    }

    public boolean isOperand(String str, int radix) {
        if (str == null || str.isEmpty() || isFunction(str) || isOperator(str)
                || "(".equals(str) || ")".equals(str)) {
            return false;
        }
        if (radix != 10) {
            try {
                Long.parseUnsignedLong(str, radix);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Converts the infix expression into postfix (RPN) using radix 10.
     */
    public void infixToPostfix() {
        infixToPostfix(10);
    }

    /**
     * Converts {@link #expression} to postfix tokens for the specified {@code radix}.
     */
    public void infixToPostfix(int radix) {
        stack.clear();
        postfix.clear();
        convertToList(radix);

        for (String item : this.infix) {
            if (isOperand(item, radix)) {
                postfix.add(item);
            } else if (isFunction(item)) {
                stack.push(item);
            } else if ("(".equals(item)) {
                stack.push(item);
            } else if (")".equals(item)) {
                while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                    postfix.add(stack.pop());
                }
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException("Mismatched parentheses");
                }
                stack.pop(); // Pop '('
                if (!stack.isEmpty() && isFunction(stack.peek())) {
                    postfix.add(stack.pop());
                }
            } else if ("!".equals(item)) {
                while (!stack.isEmpty() && (isFunction(stack.peek())
                        || (isOperator(stack.peek()) && getPriority(stack.peek()) > getPriority("!")))) {
                    postfix.add(stack.pop());
                }
                postfix.add("!");
            } else if (isOperator(item)) {
                while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                    String top = stack.peek();
                    if (isFunction(top)) {
                        postfix.add(stack.pop());
                    } else if (isOperator(top)) {
                        int topPri = getPriority(top);
                        int curPri = getPriority(item);
                        boolean shouldPop = isRightAssociative(item) ? (topPri > curPri) : (topPri >= curPri);
                        if (shouldPop) {
                            postfix.add(stack.pop());
                        } else {
                            break;
                        }
                    } else {
                        break;
                    }
                }
                stack.push(item);
            } else {
                throw new IllegalArgumentException("Unsupported token: " + item);
            }
        }

        while (!stack.isEmpty()) {
            String top = stack.pop();
            if ("(".equals(top) || ")".equals(top)) {
                throw new IllegalArgumentException("Mismatched parentheses");
            }
            postfix.add(top);
        }
    }

    /**
     * Evaluates the expression in floating-point (radix 10) or integer (programmer) mode.
     */
    public Object compute_postFix(int radix) {
        return compute_postFix(radix, true);
    }

    public Object compute_postFix(int radix, boolean degreeMode) {
        if (radix != 10) {
            return computeIntegerPostFix(radix);
        }
        return computeDoublePostFix(degreeMode);
    }

    /**
     * Evaluates an integer-only expression (used by Programmer mode for all bases including DEC).
     */
    public long computeInteger(String expr, int radix) {
        setExpression(expr);
        if (checkExpression() != 1) {
            throw new IllegalArgumentException("Mismatched parentheses");
        }
        infixToPostfix(radix);
        return computeIntegerPostFix(radix);
    }

    /**
     * Evaluates a floating-point scientific/standard expression.
     */
    public double computeDouble(String expr, boolean degreeMode) {
        setExpression(expr);
        if (checkExpression() != 1) {
            throw new IllegalArgumentException("Mismatched parentheses");
        }
        infixToPostfix(10);
        return computeDoublePostFix(degreeMode);
    }

    private long computeIntegerPostFix(int radix) {
        if (postfix.isEmpty()) {
            throw new IllegalArgumentException("Empty expression");
        }
        Stack<Long> s = new Stack<>();
        for (String item : this.postfix) {
            if (isOperand(item, radix)) {
                long val = (radix == 10) ? Long.parseLong(item) : Long.parseUnsignedLong(item, radix);
                s.push(val);
            } else if ("u-".equals(item)) {
                if (s.isEmpty()) {
                    throw new IllegalArgumentException("Invalid unary expression");
                }
                s.push(-s.pop());
            } else {
                if (s.size() < 2) {
                    throw new IllegalArgumentException("Invalid expression");
                }
                long x = s.pop();
                long y = s.pop();
                switch (item) {
                    case "+":
                        s.push(y + x);
                        break;
                    case "-":
                        s.push(y - x);
                        break;
                    case "*":
                        s.push(y * x);
                        break;
                    case "/":
                        if (x == 0L) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        s.push(y / x);
                        break;
                    case "%":
                        if (x == 0L) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        s.push(y % x);
                        break;
                    case "&":
                        s.push(y & x);
                        break;
                    case "^":
                        s.push(y ^ x);
                        break;
                    case "|":
                        s.push(y | x);
                        break;
                    case ">>":
                        s.push(y >> x);
                        break;
                    case "<<":
                        s.push(y << x);
                        break;
                    case "^^":
                        if (y == 0L && x < 0L) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        s.push((long) Math.pow(y, x));
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported integer operator: " + item);
                }
            }
        }
        if (s.size() != 1) {
            throw new IllegalArgumentException("Invalid expression");
        }
        return s.pop();
    }

    private double computeDoublePostFix(boolean degreeMode) {
        if (postfix.isEmpty()) {
            throw new IllegalArgumentException("Empty expression");
        }
        Stack<Double> s = new Stack<>();
        for (String item : this.postfix) {
            if (isOperand(item, 10)) {
                s.push(Double.parseDouble(item));
            } else if ("u-".equals(item)) {
                if (s.isEmpty()) {
                    throw new IllegalArgumentException("Invalid unary expression");
                }
                s.push(-s.pop());
            } else if ("!".equals(item)) {
                if (s.isEmpty()) {
                    throw new IllegalArgumentException("Invalid factorial expression");
                }
                s.push(CoreFunctions.factorial(s.pop()));
            } else if (isFunction(item)) {
                if (s.isEmpty()) {
                    throw new IllegalArgumentException("Missing argument for function: " + item);
                }
                s.push(evaluateFunction(item, s.pop(), degreeMode));
            } else {
                if (s.size() < 2) {
                    throw new IllegalArgumentException("Invalid expression");
                }
                double x = s.pop();
                double y = s.pop();
                switch (item) {
                    case "+":
                        s.push(y + x);
                        break;
                    case "-":
                        s.push(y - x);
                        break;
                    case "*":
                        s.push(y * x);
                        break;
                    case "/":
                        if (x == 0.0) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        s.push(y / x);
                        break;
                    case "%":
                        if (x == 0.0) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        s.push(y % x);
                        break;
                    case "&":
                        s.push((double) ((long) y & (long) x));
                        break;
                    case "^":
                        s.push((double) ((long) y ^ (long) x));
                        break;
                    case "|":
                        s.push((double) ((long) y | (long) x));
                        break;
                    case ">>":
                        s.push((double) ((long) y >> (long) x));
                        break;
                    case "<<":
                        s.push((double) ((long) y << (long) x));
                        break;
                    case "^^":
                        if (y == 0.0 && x < 0.0) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        double powRes = Math.pow(y, x);
                        if (Double.isNaN(powRes)) {
                            throw new ArithmeticException("Invalid power operation");
                        }
                        s.push(powRes);
                        break;
                    case "nroot":
                        if (y == 0.0) {
                            throw new ArithmeticException("Zeroth root is undefined");
                        }
                        double rootRes = Math.pow(x, 1.0 / y);
                        if (Double.isNaN(rootRes)) {
                            throw new ArithmeticException("Invalid root operation");
                        }
                        s.push(rootRes);
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported operator: " + item);
                }
            }
        }
        if (s.size() != 1) {
            throw new IllegalArgumentException("Invalid expression");
        }
        double result = s.pop();
        if (Double.isNaN(result)) {
            throw new ArithmeticException("Result is undefined");
        }
        return result;
    }

    private double evaluateFunction(String fn, double arg, boolean degreeMode) {
        switch (fn) {
            case "sin":
                double sinRad = degreeMode ? Math.toRadians(arg) : arg;
                return cleanTrigZero(Math.sin(sinRad));
            case "cos":
                double cosRad = degreeMode ? Math.toRadians(arg) : arg;
                return cleanTrigZero(Math.cos(cosRad));
            case "tan":
                double tanRad = degreeMode ? Math.toRadians(arg) : arg;
                if (Math.abs(cleanTrigZero(Math.cos(tanRad))) == 0.0) {
                    throw new ArithmeticException("Undefined tangent");
                }
                return cleanTrigZero(Math.tan(tanRad));
            case "asin":
                if (arg < -1.0 || arg > 1.0) {
                    throw new ArithmeticException("Domain error for asin");
                }
                double asinVal = Math.asin(arg);
                return degreeMode ? Math.toDegrees(asinVal) : asinVal;
            case "acos":
                if (arg < -1.0 || arg > 1.0) {
                    throw new ArithmeticException("Domain error for acos");
                }
                double acosVal = Math.acos(arg);
                return degreeMode ? Math.toDegrees(acosVal) : acosVal;
            case "atan":
                double atanVal = Math.atan(arg);
                return degreeMode ? Math.toDegrees(atanVal) : atanVal;
            case "log":
                if (arg <= 0.0) {
                    throw new ArithmeticException("Domain error for log");
                }
                return Math.log10(arg);
            case "ln":
                if (arg <= 0.0) {
                    throw new ArithmeticException("Domain error for ln");
                }
                return Math.log(arg);
            case "sqrt":
                if (arg < 0.0) {
                    throw new ArithmeticException("Domain error for sqrt");
                }
                return Math.sqrt(arg);
            case "cbrt":
                return Math.cbrt(arg);
            case "abs":
                return Math.abs(arg);
            case "dms":
                return CoreFunctions.toDms(arg);
            case "deg":
                return CoreFunctions.fromDms(arg);
            case "fact":
                return CoreFunctions.factorial(arg);
            default:
                throw new IllegalArgumentException("Unknown function: " + fn);
        }
    }

    private double cleanTrigZero(double val) {
        return Math.abs(val) < 1e-15 ? 0.0 : val;
    }

    /**
     * Releases internal expression/token state.
     */
    public void release() {
        this.expression = "";
        this.infix.clear();
        this.postfix.clear();
        this.stack.clear();
    }
}
