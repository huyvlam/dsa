package myexpression;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @ParameterizedTest
    @CsvSource({
            "'a+b', 'ab+'",
            "'a+b*c', 'abc*+'",
            "'(a+b)*c', 'ab+c*'",
            "'a-b-c', 'ab-c-'",
            "'a^b^c', 'abc^^'",
            "'((a+b)*(c-d))/e', 'ab+cd-*e/'",
            "' ( 2 + 3 ) * 4 ', '23+4*'"
    })
    @DisplayName("Postfix Output should handle precedence, associativity and parentheses correctly")
    void testToPostfix(String infix, String expectedPostfix) {
        assertEquals(expectedPostfix, Parser.toPostfix(infix));
    }

    @ParameterizedTest
    @CsvSource({
            "'a+b', '+ab'",
            "'a+b*c', '+a*bc'",
            "'(a+b)*c', '*+abc'",
            "'a-b-c', '--abc'",
            "'a^b^c', '^a^bc'",
            "'((a+b)*(c-d))/e', '/*+ab-cde'",
            "' ( 2 + 3 ) * 4 ', '*+234'"
    })
    @DisplayName("Prefix Output should handle precedence, associativity and parentheses correctly")
    void testToPrefix(String infix, String expectedPrefix) {
        assertEquals(expectedPrefix, Parser.toPrefix(infix));
    }

    @ParameterizedTest
    @CsvSource({
            "'2+3*4', 14",
            "'(2+3)*4', 20",
            "'9-4-2', 3",
            "'2^3^2', 512",
            "'8/4/2', 1",
            "'(1+2)^(3-1)', 9"
    })
    @DisplayName("Postfix & Prefix Evaluation should match Infix")
    void testEvalPostfixAndPrefix(String infix, int expectedValue) {
        String postfix = Parser.toPostfix(infix);
        String prefix = Parser.toPrefix(infix);

        assertEquals(expectedValue, Parser.evalPostfix(postfix));
        assertEquals(expectedValue, Parser.evalPrefix(prefix));
    }

    @Test
    @DisplayName("Should throw exception for malformed inputs")
    void testInvalidAndEdgeCaseInputs() {
        assertThrows(NullPointerException.class, () -> Parser.toPostfix(null));
        assertThrows(IllegalArgumentException.class, () -> Parser.toPostfix("   "));
        assertThrows(IllegalArgumentException.class, () -> Parser.toPostfix("(a+b"));
        assertThrows(IllegalArgumentException.class, () -> Parser.toPrefix("a+b)"));
        assertThrows(IllegalArgumentException.class, () -> Parser.toPostfix("a$b"));

        String divByZeroPostfix = Parser.toPostfix("4/(2-2)");
        assertThrows(ArithmeticException.class, () -> Parser.evalPostfix(divByZeroPostfix));

        assertThrows(IllegalArgumentException.class, () -> Parser.evalPostfix("2+"));
        assertThrows(IllegalArgumentException.class, () -> Parser.evalPrefix("+2"));
        assertThrows(IllegalArgumentException.class, () -> Parser.evalPostfix("23"));
    }
}