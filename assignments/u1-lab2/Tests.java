/**
 * Unit 1, Lab 2: Scanners and Expressions (L2.java)
 * Runs the quadratic formula program with three sets of coefficients. 5 points.
 */
public class Tests {

    static String formula(int a, int b, int c) {
        return "Formula: " + a + "x^2 + " + b + "x + " + c;
    }

    static String root(String label, double r) {
        return label + " root: " + String.format("%.1f", r);
    }

    static void checkRun(Grader g, int a, int b, int c) {
        String out = g.runMain("L2", a + "\n" + b + "\n" + c + "\n");
        double disc = Math.sqrt((double) b * b - 4.0 * a * c);
        double pos = (-b + disc) / (2.0 * a);
        double neg = (-b - disc) / (2.0 * a);
        g.assertOutputContains(formula(a, b, c), out, "The formula line isn't right for A=" + a + ", B=" + b + ", C=" + c + ".");
        g.assertOutputContains(root("Positive", pos), out, "The positive root isn't right for A=" + a + ", B=" + b + ", C=" + c + ".");
        g.assertOutputContains(root("Negative", neg), out, "The negative root isn't right for A=" + a + ", B=" + b + ", C=" + c + ".");
    }

    public static void run(Grader g) {

        g.test("Prompts for A, B, and C", 1, () -> {
            String out = g.runMain("L2", "1\n-11\n24\n");
            g.assertOutputContains("Enter coefficient A: ", out);
            g.assertOutputContains("Enter coefficient B: ", out);
            g.assertOutputContains("Enter coefficient C: ", out);
        });

        g.test("Sample run: 1, -11, 24 gives roots 8.0 and 3.0", 2, () -> {
            checkRun(g, 1, -11, 24);
        });

        g.test("Works for 2, -4, -6 (roots 3.0 and -1.0)", 1, () -> {
            checkRun(g, 2, -4, -6);
        });

        g.test("Works for 1, 0, -16 (roots 4.0 and -4.0)", 1, () -> {
            checkRun(g, 1, 0, -16);
        });
    }
}
