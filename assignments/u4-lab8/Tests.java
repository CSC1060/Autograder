/**
 * Unit 4, Lab 8: Loops (L8.java)
 * reverseString, printAscii, raiseToPower. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("reverseString prints the string backwards", 1.5, () -> {
            String out = g.captureOutput(() -> g.callAny("L8", "reverseString", "Java Programming rules!"));
            g.assertOutputEquals("!selur gnimmargorP avaJ", out, "reverseString(\"Java Programming rules!\")");
            out = g.captureOutput(() -> g.callAny("L8", "reverseString", "abc"));
            g.assertOutputEquals("cba", out, "reverseString(\"abc\")");
            g.assertTrue(out.endsWith("\n"), "reverseString should end by printing a newline.");
        });

        g.test("printAscii('!', '9') prints codes 33 through 57", 1.5, () -> {
            String out = g.captureOutput(() -> g.callAny("L8", "printAscii", '!', '9'));
            StringBuilder want = new StringBuilder();
            for (char c = '!'; c <= '9'; c++) want.append((int) c).append(": ").append(c).append('\n');
            g.assertOutputEquals(want.toString(), out, "printAscii('!', '9')");
        });

        g.test("printAscii includes both ends ('A' to 'C')", 0.5, () -> {
            String out = g.captureOutput(() -> g.callAny("L8", "printAscii", 'A', 'C'));
            g.assertOutputEquals("65: A\n66: B\n67: C", out, "printAscii('A', 'C')");
        });

        g.test("raiseToPower computes powers with a loop", 1.5, () -> {
            g.assertClose(243.0, g.callAny("L8", "raiseToPower", 3.0, 5), 1e-9, "raiseToPower(3.0, 5)");
            g.assertClose(6.25, g.callAny("L8", "raiseToPower", 2.5, 2), 1e-9, "raiseToPower(2.5, 2)");
            g.assertClose(1.0, g.callAny("L8", "raiseToPower", 9.0, 0), 1e-9, "raiseToPower(9.0, 0)");
            g.assertFalse(g.codeOnly("L8.java").contains("Math.pow"), "Don't use Math.pow(). Use a loop.");
        });
    }
}
