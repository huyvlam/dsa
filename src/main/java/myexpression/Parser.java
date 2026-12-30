package myexpression;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class Parser {

    // Prevent instantiation by callers and accidental subclassing
    private Parser() {
    }

    /**
     * Check the hierarchy of an operator
     * @param ch operator to check
     * @return 3, 2, 1, 0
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
     * Check whether an operator is associative of Right, Left, or None
     * @param ch operator to check
     * @return R, L, N
     */
    static char associativity(char ch) {
        return switch (ch) {
            case '^' -> 'R';
            case '+', '-', '*', '/' -> 'L';
            default -> 'N';
        };
    }

    /**
     * Check whether the character is an arithmetic operator
     * @param ch character to check
     * @return true/false
     */
    static boolean isOperator(char ch) {
        return switch (ch) {
            case '+', '-', '*', '/', '^' -> true;
            default -> false;
        };
    }

    /**
     * Check whether the character is an operand
     * @param ch Character to check
     * @return true/false
     */
    static boolean isOperand(char ch) {
        return Character.isLetterOrDigit(ch);
    }

    /**
     * Check whether the top character in the stack should pop in post-fix
     * @param incoming the infix character being processed currently
     * @param top      the character sitting on top of the stack
     * @return true/false
     */
    private static boolean shouldPopInPostfix(char incoming, char top) {
        // Top character is not operator, it remains in the stack
        if (!isOperator(top)) {
            return false;
        }

        // Get the hierarchical order of incoming and top
        int preIncoming = precedence(incoming);
        int preTop = precedence(top);

        // If incoming is Right-Associative:
        //   i. If top precedes incoming, top should pop from the stack
        //   ii. If top precedes or equates to incoming, top should pop from the stack
        // Otherwise, top should remain in the stack
        return associativity(incoming) == 'R' ? preTop > preIncoming : preTop >= preIncoming;
    }

    /**
     * Check whether the top character in the stack should pop in pre-fix
     * @param incoming the infix character being processed currently
     * @param top      the character sitting on top of the stack
     * @return true/false
     */
    private static boolean shouldPopInPrefix(char incoming, char top) {
        // Top character is not operator, it remains in the stack
        if (!isOperator(top)) {
            return false;
        }

        // Get the hierarchical order of incoming and top
        int preIncoming = precedence(incoming);
        int preTop = precedence(top);

        // If incoming is Right-Associative:
        //   i. If top precedes or equates to incoming, top should pop from the stack
        //   ii. If top precedes incoming, top should pop from the stack
        // Otherwise, top remains in the stack
        return associativity(incoming) == 'R' ? preTop >= preIncoming : preTop > preIncoming;
    }

    public static String toPostfix(String infix) {
        String cleaned = validateAndStripWhitespace(infix);
        StringBuilder output = new StringBuilder(cleaned.length());
        Deque<Character> stack = new ArrayDeque<>();

        // 1. Loop left to right thru each infix character
        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);

            // 2. Character is operand, add to output
            if (isOperand(ch)) {
                output.append(ch);
            // 3. Character is (, push to stack
            } else if (ch == '(') {
                stack.push(ch);
            // 4. Character is )
            } else if (ch == ')') {
                // i. Stack is not empty and top element is not (
                while (!stack.isEmpty() && stack.peek() != '(') {
                    // Pop top element from stack and add to output
                    output.append(stack.pop());
                }

                // ii. Stack is empty OR top element is not (
                if (stack.isEmpty() || stack.peek() != '(') {
                    // Mismatch found, throw error
                    throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
                }

                // iii. Pop ( from stack
                stack.pop();
            // 5. Character is operator
            } else if (isOperator(ch)) {
                // i. Stack is not empty and top element precedes character
                while (!stack.isEmpty() && shouldPopInPostfix(ch, stack.peek())) {
                    // Pop top element and add to output
                    output.append(stack.pop());
                }

                // ii. Push character to stack
                stack.push(ch);
            } else {
                throw new IllegalArgumentException("Unsupported character '" + ch + "' in expression: " + infix);
            }
        }

        // 6. Stack is not empty, pop remaining elements
        while (!stack.isEmpty()) {
            char top = stack.pop();

            // Top element is EITHER ( OR )
            if (top == '(' || top == ')') {
                // Mismatch found, throw error
                throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
            }

            // Add the popped element to output
            output.append(top);
        }

        return output.toString();
    }

    public static String toPrefix(String infix) {
        String cleaned = validateAndStripWhitespace(infix);
        StringBuilder output = new StringBuilder(cleaned.length());
        Deque<Character> stack = new ArrayDeque<>();

        // 1. Loop right to left thru each infix character
        for (int i = cleaned.length() - 1; i >= 0; i--) {
            char ch = cleaned.charAt(i);

            // 2. Character is operand, add to output
            if (isOperand(ch)) {
                output.append(ch);
            // 3. Character is ), push to stack
            } else if (ch == ')') {
                stack.push(ch);
            // 4. Character is (
            } else if (ch == '(') {
                // i. Stack not empty AND top element is not )
                while (!stack.isEmpty() && stack.peek() != ')') {
                    // Pop top element and add to output
                    output.append(stack.pop());
                }

                // ii. Stack is empty OR top element is not )
                if (stack.isEmpty() || stack.peek() != ')') {
                    // Mismatch found, throw error
                    throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
                }

                // iii. Pop ) from stack
                stack.pop();
            // 5. Character is operator
            } else if (isOperator(ch)) {
                // i. Stack not empty AND top element precedes character
                while (!stack.isEmpty() && shouldPopInPrefix(ch, stack.peek())) {
                    // Pop top element and add to output
                    output.append(stack.pop());
                }

                // ii. Push character to stack
                stack.push(ch);
            } else {
                throw new IllegalArgumentException("Unsupported character '" + ch + "' in expression: " + infix);
            }
        }

        // 6. Stack is not empty, pop remaining elements
        while (!stack.isEmpty()) {
            char top = stack.pop();

            // i. Top element is EITHER ( OR )
            if (top == '(' || top == ')') {
                // Mismatch found, throw error
                throw new IllegalArgumentException("Mismatched parentheses in expression: " + infix);
            }

            // ii. Add top element to output
            output.append(top);
        }

        // 7. Reverse the output to prefix
        return output.reverse().toString();
    }

    public static int evalPostfix(String postfix) {
        String cleaned = validateAndStripWhitespace(postfix);
        Deque<Integer> stack = new ArrayDeque<>();

        // 1. Loop left to right thru each postfix character
        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);

            // 2. Character is digit, push to stack
            if (Character.isDigit(ch)) {
                stack.push(ch - '0');
            // 3. Character is an operator
            } else if (isOperator(ch)) {
                // i. Stack contains only one digit, there's an error
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Insufficient operands for operator '" + ch + "'");
                }

                // ii. Retrieve two consecutive digits on top of the stack
                int right = stack.pop();
                int left = stack.pop();
                // iii. Apply math operator to the retrieved digits and push the result into the stack
                stack.push(applyOperator(ch, left, right));
            } else {
                throw new IllegalArgumentException("Invalid token '" + ch + "' in postfix expression");
            }
        }

        // 4. Stack must contain exactly one result, otherwise there's an error
        if (stack.size() != 1) {
            throw new IllegalArgumentException("Malformed postfix expression: " + postfix);
        }

        // 5. Pop the result from stack and return it
        return stack.pop();
    }

    public static int evalPrefix(String prefix) {
        String cleaned = validateAndStripWhitespace(prefix);
        Deque<Integer> stack = new ArrayDeque<>();

        // 1. Loop right to left thru each prefix character
        for (int i = cleaned.length() - 1; i >= 0; i--) {
            char ch = cleaned.charAt(i);

            // 2. Character is digit, push it to the stack
            if (Character.isDigit(ch)) {
                stack.push(ch - '0');
            // 3. Character is an operator
            } else if (isOperator(ch)) {
                // i. Stack contains only one digit, there's an error
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Insufficient operands for operator '" + ch + "'");
                }

                // ii. Retrieve two consecutive digits on top of the stack
                int left = stack.pop();
                int right = stack.pop();

                // iii. Apply math operator to the two retrieved digits and push the result to the stack
                stack.push(applyOperator(ch, left, right));
            } else {
                throw new IllegalArgumentException("Invalid token '" + ch + "' in prefix expression");
            }
        }

        // 4. The stack should contain exactly one result, otherwise it's an error
        if (stack.size() != 1) {
            throw new IllegalArgumentException("Malformed prefix expression: " + prefix);
        }

        // 5. Pop the result from the stack and return it
        return stack.pop();
    }

    /**
     * Apply math operator to the given left, right digits
     * @param op    math operator
     * @param left  operand
     * @param right operand
     * @return integer result
     */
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