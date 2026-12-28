package myexpression;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class Parser {

    // Prevent instantiation by callers and accidental subclassing
    private Parser() {
    }

    /**
     * Check the hierarchy of a character
     * @param   ch  character to check
     * @return  3, 2, 1, 0
     */
    static int precedence(char ch) {
        return switch (ch) {
            case '^' -> 3;
            case '*', '/' -> 2;
            case '+', '-' -> 1;
            default -> 0;
        };
    }

    /**
     * Check whether a character is associative of Right, Left, or None
     * @param   ch  character to check
     * @return  R, L, N
     */
    static char associativity(char ch) {
        return switch (ch) {
            case '^' -> 'R';
            case '+', '-', '*', '/' -> 'L';
            default -> 'N';
        };
    }

    /**
     * Check whether a character is an arithmetic operator
     * @param   ch  character to check
     * @return  true/false
     */
    static boolean isOperator(char ch) {
        return switch (ch) {
            case '+', '-', '*', '/', '^' -> true;
            default -> false;
        };
    }

    static boolean isOperand(char ch) {
        return Character.isLetterOrDigit(ch);
    }

    private static boolean shouldPopInPostfix(char incoming, char top) {
        if (!isOperator(top)) {
            return false;
        }

        int preIncoming = precedence(incoming);
        int preTop = precedence(top);

        return associativity(incoming) == 'R' ? preTop > preIncoming : preTop >= preIncoming;
    }

    private static boolean shouldPopInPrefix(char incoming, char top) {
        if (!isOperator(top)) {
            return false;
        }

        int preIncoming = precedence(incoming);
        int preTop = precedence(top);

        return associativity(incoming) == 'R' ? preTop >= preIncoming : preTop > preIncoming;
    }

//    1. move left to right
//    2. initiate empty stack
//    3. char = operand -> add char to postfix
//    4. char = ( -> push char to stack
//    5.a char = ), while peek != ( -> pop stack & add pop to postfix
//      5.b peek = ( -> pop stack
//    6. char = operator, stack empty -> push char to stack
//    7. char = operator, stack !empty -> compare with peek
//    8. char > peek -> push char to stack
//    9.a while char <= peek, stack !empty -> pop stack & add pop to postfix
//      9.b peek < char -> push char stack
//    10. repeat 3-9 till all infix chars are scanned
//    11. while stack !empty, pop stack & add pop to postfix
    public static String toPostfix(String infix) {
        String cleaned = validateAndStripWhitespace(infix);
        StringBuilder output = new StringBuilder(cleaned.length());
        Deque<Character> stack = new ArrayDeque<>();

        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);
            if (isOperand(ch)) {
                output.append(ch);
            } else if (ch == '(') {
                stack.push(ch);
            } else if (ch == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    output.append(stack.pop());
                }
                if (stack.isEmpty() || stack.peek() != '(') {
                    throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
                }
                stack.pop();
            } else if (isOperator(ch)) {
                while (!stack.isEmpty() && shouldPopInPostfix(ch, stack.peek())) {
                    output.append(stack.pop());
                }
                stack.push(ch);
            } else {
                throw new IllegalArgumentException("Unsupported character '" + ch + "' in expression: " + infix);
            }
        }

        while (!stack.isEmpty()) {
            char top = stack.pop();
            if (top == '(' || top == ')') {
                throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
            }
            output.append(top);
        }

        return output.toString();
    }

//    1. move right to left
//    2. initiate empty stack
//    3. char = operand -> add char to prefix
//    4. char = ) -> push char to stack
//    5.a char = (, while peek != ) -> pop stack & add pop to prefix
//      5.b peek = ) -> pop stack
//    6. char = operator, stack empty -> push char to stack
//    7. char = operator, stack !empty -> compare with peek
//    8. char > peek -> push char to stack
//    9.a while char <= peek, stack !empty -> pop stack & add pop to prefix
//      9.b peek < char -> push char to stack
//    10. repeat 3-9 till all infix chars are scanned
//    11. while stack !empty, pop stack & add pop to prefix
//    12. reverse prefix
    public static String toPrefix(String infix) {
        String cleaned = validateAndStripWhitespace(infix);
        StringBuilder output = new StringBuilder(cleaned.length());
        Deque<Character> stack = new ArrayDeque<>();

        for (int i = cleaned.length() - 1; i >= 0; i--) {
            char ch = cleaned.charAt(i);
            if (isOperand(ch)) {
                output.append(ch);
            } else if (ch == ')') {
                stack.push(ch);
            } else if (ch == '(') {
                while (!stack.isEmpty() && stack.peek() != ')') {
                    output.append(stack.pop());
                }
                if (stack.isEmpty() || stack.peek() != ')') {
                    throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
                }
                stack.pop();
            } else if (isOperator(ch)) {
                while (!stack.isEmpty() && shouldPopInPrefix(ch, stack.peek())) {
                    output.append(stack.pop());
                }
                stack.push(ch);
            } else {
                throw new IllegalArgumentException("Unsupported character '" + ch + "' in expression: " + infix);
            }
        }

        while (!stack.isEmpty()) {
            char top = stack.pop();
            if (top == '(' || top == ')') {
                throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
            }
            output.append(top);
        }

        return output.reverse().toString();
    }

//  1. move left to right
//  2. char = operand -> add char to stack
//  3.a char = operator -> pop 1st, 2nd from stack
//      3.b perform 2nd operator 1st, push result to stack
//  4. repeat 2-3 till all chars are scanned
//  5. pop final result remaining in stack
    public static int evalPostfix(String postfix) {
        String cleaned = validateAndStripWhitespace(postfix);
        Deque<Integer> stack = new ArrayDeque<>();

        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);
            if (Character.isDigit(ch)) {
                stack.push(ch - '0');
            } else if (isOperator(ch)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Insufficient operands for operator '" + ch + "'");
                }
                int right = stack.pop();
                int left = stack.pop();
                stack.push(applyOperator(ch, left, right));
            } else {
                throw new IllegalArgumentException("Invalid token '" + ch + "' in postfix expression");
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Malformed postfix expression: " + postfix);
        }
        return stack.pop();
    }

//  1. move right to left
//  2. char = operand -> add char to stack
//  3.a char = operator -> pop 1st, 2nd from stack
//      3.b perform 1st operator 2nd, push result to stack
//  4. repeat 2-3 till all chars are scanned
//  5. pop final result remaining in stack
    public static int evalPrefix(String prefix) {
        String cleaned = validateAndStripWhitespace(prefix);
        Deque<Integer> stack = new ArrayDeque<>();

        for (int i = cleaned.length() - 1; i >= 0; i--) {
            char ch = cleaned.charAt(i);
            if (Character.isDigit(ch)) {
                stack.push(ch - '0');
            } else if (isOperator(ch)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Insufficient operands for operator '" + ch + "'");
                }
                int left = stack.pop();
                int right = stack.pop();
                stack.push(applyOperator(ch, left, right));
            } else {
                throw new IllegalArgumentException("Invalid token '" + ch + "' in prefix expression");
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Malformed prefix expression: " + prefix);
        }
        return stack.pop();
    }

    private static int applyOperator(char op, int left, int right) {
        return switch (op) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            case '/' -> {
                if (right == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                yield left / right;
            }
            case '^' -> {
                if (right < 0) {
                    throw new IllegalArgumentException("Negative exponent not supported for int evaluation: " + right);
                }
                yield (int) Math.pow(left, right);
            }
            default -> throw new IllegalArgumentException("Unsupported operator: " + op);
        };
    }

    /**
     * Strip white spaces and check for: mismatched parentheses, empty expressions, division by zero, etc.
     * @param   expr    expression to check
     * @return  clean expression stripped-off white spaces OR throw exception on malformed input
     */
    static String validateAndStripWhitespace(String expr) {
        Objects.requireNonNull(expr, "Expression must not be null");

        String stripped = expr.replaceAll("\\s+", "");
        if (stripped.isEmpty()) {
            throw new IllegalArgumentException("Expression must not be empty");
        }

        return stripped;
    }
}