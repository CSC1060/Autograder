/**
 * Unit 4, Lab 7.5: Simple Loop Practice (SimpleLoops.java)
 * Method names come from the key: printNumbers, sumOfNumbers, multTable. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("printNumbers prints 1 through 10", 1.5, () -> {
            String out = g.captureOutput(() -> g.callAny("SimpleLoops", "printNumbers"));
            g.assertOutputEquals("1\n2\n3\n4\n5\n6\n7\n8\n9\n10", out, "printNumbers() should print each number on its own line.");
        });

        g.test("sumOfNumbers returns 55", 1.5, () -> {
            g.assertEquals(55, g.callAny("SimpleLoops", "sumOfNumbers"), "sumOfNumbers()");
        });

        g.test("multTable(5) prints 5, 10, ... 50, on one line", 1.5, () -> {
            String out = g.captureOutput(() -> g.callAny("SimpleLoops", "multTable", 5));
            g.assertOutputEquals("5, 10, 15, 20, 25, 30, 35, 40, 45, 50,", out, "multTable(5)");
        });

        g.test("multTable works for another number (7)", 0.5, () -> {
            String out = g.captureOutput(() -> g.callAny("SimpleLoops", "multTable", 7));
            g.assertOutputEquals("7, 14, 21, 28, 35, 42, 49, 56, 63, 70,", out, "multTable(7)");
        });
    }
}
