/**
 * Unit 7, Lab 11: Array Practice (L11.java)
 * Thirteen lines of output plus the arrayAverage method. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("Steps 6-8: the three array lengths", 0.75, () -> {
            String out = g.runMain("L11", "");
            g.assertLine(1, "5", out);
            g.assertLine(2, "7", out);
            g.assertLine(3, "9", out);
        });

        g.test("Steps 9-11: first and third grades, last number", 0.75, () -> {
            String out = g.runMain("L11", "");
            g.assertLine(4, "81.2", out);
            g.assertLine(5, "48.9", out);
            g.assertLine(6, "33", out);
        });

        g.test("Steps 12-15: grades printed with commas after the change", 0.75, () -> {
            g.assertLine(7, "81.2,92.5,48.9,90.5,45.5,", g.runMain("L11", ""));
        });

        g.test("Step 16: numbers printed with spaces after the change", 0.5, () -> {
            g.assertLine(8, "12 42 99 67 92 58 33", g.runMain("L11", ""));
        });

        g.test("Steps 14 and 17: arguments printed with underscores", 0.5, () -> {
            g.assertLine(9, "Java_Java_Java_Java_Java_Java_C++_C++_C++_", g.runMain("L11", ""));
        });

        g.test("Steps 18-20: Arrays.toString of all three arrays", 0.75, () -> {
            String out = g.runMain("L11", "");
            g.assertLine(10, "[81.2, 92.5, 48.9, 90.5, 45.5]", out);
            g.assertLine(11, "[12, 42, 99, 67, 92, 58, 33]", out);
            g.assertLine(12, "[Java, Java, Java, Java, Java, Java, C++, C++, C++]", out);
        });

        g.test("Step 21: the average printed with 3 decimals", 0.5, () -> {
            g.assertLine(13, "71.720", g.runMain("L11", ""));
        });

        g.test("arrayAverage works on any array of doubles", 0.5, () -> {
            g.requireReturnType("L11", "arrayAverage", double.class, double[].class);
            g.assertClose(2.5, g.callStatic("L11", "arrayAverage", (Object) new double[] {1, 2, 3, 4}), 1e-9,
                    "arrayAverage({1, 2, 3, 4})");
            g.assertClose(-3.0, g.callStatic("L11", "arrayAverage", (Object) new double[] {-3}), 1e-9,
                    "arrayAverage({-3})");
        });
    }
}
