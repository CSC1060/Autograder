/**
 * Unit 3, Project P3: Desktop Calculator (P3.java, method evaluate)
 * Uses the examples from the instructions plus a few more. Calculator.java
 * (the window) isn't needed. 25 points.
 */
public class Tests {

    static String eval(Grader g, String expr) {
        Object r = g.callStatic("P3", "evaluate", expr);
        return r == null ? null : r.toString().trim();
    }

    static void checkMath(Grader g, String expr, double expected) {
        String got = eval(g, expr);
        g.assertEquals(Double.toString(expected), got, "evaluate(\"" + expr + "\")");
    }

    static void checkError(Grader g, String expr, String expected, String... mustContain) {
        String got = eval(g, expr);
        String lower = got == null ? "" : got.toLowerCase();
        boolean ok = lower.startsWith("invalid");
        for (String piece : mustContain) ok = ok && lower.contains(piece);
        g.assertTrue(ok, "evaluate(\"" + expr + "\") should return \"" + expected + "\" but returned \""
                + got + "\"");
    }

    public static void run(Grader g) {

        g.test("evaluate is a static method that returns a String", 1, () -> {
            g.method("P3", "evaluate", String.class);
            g.requireReturnType("P3", "evaluate", String.class, String.class);
        });

        g.test("Addition: 11.22 + 3.456", 2.5, () -> {
            checkMath(g, "11.22 + 3.456 = ", 11.22 + 3.456);
            checkMath(g, "2 + 2 = ", 4.0);
        });

        g.test("Subtraction: 5.555 - 32.14", 2.5, () -> {
            checkMath(g, "5.555 - 32.14 = ", 5.555 - 32.14);
        });

        g.test("Multiplication: 25634.8 * .32", 2.5, () -> {
            checkMath(g, "25634.8 * .32 = ", 25634.8 * .32);
        });

        g.test("Division: 2.1 / 55.3377", 2.5, () -> {
            checkMath(g, "2.1 / 55.3377 = ", 2.1 / 55.3377);
        });

        g.test("Modulus: 12345 % 23", 2.5, () -> {
            checkMath(g, "12345 % 23 = ", 17.0);
        });

        g.test("Exponent: 5 ^ 4", 2.5, () -> {
            checkMath(g, "5 ^ 4 = ", 625.0);
            checkMath(g, "2 ^ 0.5 = ", Math.pow(2, 0.5));
        });

        g.test("Invalid first operand: Whatever + 2", 3, () -> {
            checkError(g, "Whatever + 2 = ", "Invalid First Operand!", "operand");
        });

        g.test("Invalid second operand: 4.0 - 1.2.3", 3, () -> {
            checkError(g, "4.0 - 1.2.3 = ", "Invalid Second Operand!", "operand");
        });

        g.test("Invalid operator: 1.234 $ 0.5", 3, () -> {
            checkError(g, "1.234 $ 0.5 = ", "Invalid Operator!", "operator");
        });
    }
}
