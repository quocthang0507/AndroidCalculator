package vn.edu.itdlu.a1610207.calculator;

import org.junit.Test;

import vn.edu.itdlu.a1610207.calculator.Core.PolishNotation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class PolishNotationTest {

    @Test
    public void standardArithmeticAndPrecedence() {
        PolishNotation pn = new PolishNotation();
        assertEquals(14.0, pn.computeDouble("2+3*4", true), 1e-9);
        assertEquals(20.0, pn.computeDouble("(2+3)*4", true), 1e-9);
        assertEquals(1.0, pn.computeDouble("10%3", true), 1e-9);
        assertEquals(512.0, pn.computeDouble("2^^3^^2", true), 1e-9); // right-associative: 2^(3^2) = 2^9 = 512
    }

    @Test
    public void unaryMinusAndParenthesesValidation() {
        PolishNotation pn = new PolishNotation();
        assertEquals(-5.0, pn.computeDouble("-5", true), 1e-9);
        assertEquals(25.0, pn.computeDouble("(-5)^^2", true), 1e-9);
        assertEquals(-2.0, pn.computeDouble("3+-5", true), 1e-9);

        pn.setExpression(")(");
        assertEquals(-2, pn.checkExpression());
        pn.setExpression("(1+2");
        assertEquals(-1, pn.checkExpression());
        pn.setExpression("((1+2)*3)");
        assertEquals(1, pn.checkExpression());
    }

    @Test
    public void scientificFunctionsDegreeAndRadian() {
        PolishNotation pn = new PolishNotation();
        assertEquals(0.5, pn.computeDouble("sin(30)", true), 1e-9);
        assertEquals(0.5, pn.computeDouble("cos(60)", true), 1e-9);
        assertEquals(1.0, pn.computeDouble("tan(45)", true), 1e-9);
        assertEquals(30.0, pn.computeDouble("asin(0.5)", true), 1e-9);
        assertEquals(60.0, pn.computeDouble("acos(0.5)", true), 1e-9);
        assertEquals(45.0, pn.computeDouble("atan(1)", true), 1e-9);

        // Radian mode
        assertEquals(1.0, pn.computeDouble("sin(pi/2)", false), 1e-9);
        assertEquals(-1.0, pn.computeDouble("cos(pi)", false), 1e-9);

        // Logarithms, roots, factorial, DMS, scientific notation
        assertEquals(2.0, pn.computeDouble("log(100)", true), 1e-9);
        assertEquals(1.0, pn.computeDouble("ln(e)", true), 1e-9);
        assertEquals(3.0, pn.computeDouble("sqrt(9)", true), 1e-9);
        assertEquals(3.0, pn.computeDouble("cbrt(27)", true), 1e-9);
        assertEquals(2.0, pn.computeDouble("4nroot16", true), 1e-9);
        assertEquals(120.0, pn.computeDouble("5!", true), 1e-9);
        assertEquals(12.3, pn.computeDouble("dms(12.5)", true), 1e-9);
        assertEquals(12.5, pn.computeDouble("deg(12.3)", true), 1e-9);
        assertEquals(1500.0, pn.computeDouble("1.5E3", true), 1e-9);
    }

    @Test
    public void programmerModeBitwiseAndArithmetic() {
        PolishNotation pn = new PolishNotation();
        assertEquals(255L, pn.computeInteger("FF", 16));
        assertEquals(10L, pn.computeInteger("A+0", 16));
        assertEquals(16L, pn.computeInteger("F+1", 16));
        assertEquals(4L, pn.computeInteger("6&5", 10));
        assertEquals(7L, pn.computeInteger("6|1", 10));
        assertEquals(3L, pn.computeInteger("6^5", 10));
        assertEquals(8L, pn.computeInteger("1<<3", 10));
        assertEquals(2L, pn.computeInteger("8>>2", 10));
        assertEquals(12L, pn.computeInteger("(1010+10)", 2));
        assertEquals(15L, pn.computeInteger("17", 8));
    }

    @Test
    public void divisionByZeroAndDomainErrors() {
        PolishNotation pn = new PolishNotation();
        assertThrows(ArithmeticException.class, () -> pn.computeDouble("10/0", true));
        assertThrows(ArithmeticException.class, () -> pn.computeDouble("10%0", true));
        assertThrows(ArithmeticException.class, () -> pn.computeInteger("10/0", 10));
        assertThrows(ArithmeticException.class, () -> pn.computeDouble("sqrt(-1)", true));
        assertThrows(ArithmeticException.class, () -> pn.computeDouble("log(0)", true));
    }
}
