import java.util.List;

/**
 * Unit 1, Lab 1: Primitive Data Types (L1.java)
 * Checks the 12 expressions, the 5 print experiments, and that the
 * explanation comments are there. 5 points.
 */
public class Tests {

    // The exact values Java prints for each expression, computed the same way.
    static String[] expressions() {
        char c0 = '$', c1 = 'W';
        byte b0 = 15, b1 = 4;
        short s0 = 5577, s1 = 1234;
        int i0 = 12345, i1 = -99999;
        long l0 = 8000000000L, l1 = -7000000000L;
        float f0 = 1.2345F, f1 = 66.7788F;
        double d0 = 0.00001, d1 = 83475.29837;
        return new String[] {
            String.valueOf(b0 + b1),
            String.valueOf((b0 + b1) / 4),
            String.valueOf((b0 + b1) / 4.0),
            String.valueOf(s0 / 1000),
            String.valueOf(s0 / 1000.0),
            String.valueOf(s1 % 100),
            String.valueOf((i0 - 2345) * 10),
            String.valueOf(i0 - 2345 * 10),
            String.valueOf(l1 + i1),
            String.valueOf((f0 + f1) / (d0 * d1)),
            String.valueOf(0.1 + 0.2 - 0.3),
            String.valueOf(6 % 4 + 12 - 3 * (8 + 3) / 2),
        };
    }

    static String[] experiments() {
        char c0 = '$', c1 = 'W';
        c0++;
        c1++;
        short s0 = 5577, s1 = 1234;
        double d0 = 0.00001, d1 = 83475.29837;
        return new String[] {
            c0 + "," + c1,
            "5577 + 1234 = " + s0 + s1,
            String.format("5577 + 1234 = %d", s0 + s1),
            String.format("0.00001 + 83475.29837 = %.2f", d0 + d1),
            String.format("0.00001 + 83475.29837 = %.5f", d0 + d1),
        };
    }

    static void checkLines(Grader g, int from, String[] expected, String[] labels) {
        List<String> ls = g.lines(g.runMain("L1", ""));
        int right = 0;
        StringBuilder wrong = new StringBuilder();
        for (int k = 0; k < expected.length; k++) {
            int lineNo = from + k;
            String got = lineNo <= ls.size() ? ls.get(lineNo - 1) : "(missing)";
            if (got.equals(expected[k])) right++;
            else wrong.append("Line ").append(lineNo).append(" (").append(labels[k]).append(")\n  expected: ")
                    .append(expected[k]).append("\n  yours:    ").append(got).append("\n");
        }
        g.partialCredit((double) right / expected.length);
        if (right < expected.length) {
            g.fail(right + " of " + expected.length + " lines are right.\n" + wrong);
        }
    }

    public static void run(Grader g) {
        String[] exprLabels = {
            "b0 + b1", "(b0 + b1) / 4", "(b0 + b1) / 4.0", "s0 / 1000", "s0 / 1000.0", "s1 % 100",
            "(i0 - 2345) * 10", "i0 - 2345 * 10", "l1 + i1", "(f0 + f1) / (d0 * d1)",
            "0.1 + 0.2 - 0.3", "6 % 4 + 12 - 3 * (8 + 3) / 2"
        };
        String[] expLabels = {
            "c0 + \",\" + c1 after incrementing", "\"5577 + 1234 = \" + s0 + s1",
            "printf %d", "printf %.2f", "printf %.5f"
        };

        g.test("Lines 1-6: byte and short expressions", 1.5, () -> {
            String[] all = expressions();
            String[] e = new String[6]; String[] l = new String[6];
            System.arraycopy(all, 0, e, 0, 6); System.arraycopy(exprLabels, 0, l, 0, 6);
            checkLines(g, 1, e, l);
        });

        g.test("Lines 7-12: int, long, float, and double expressions", 1.5, () -> {
            String[] all = expressions();
            String[] e = new String[6]; String[] l = new String[6];
            System.arraycopy(all, 6, e, 0, 6); System.arraycopy(exprLabels, 6, l, 0, 6);
            checkLines(g, 7, e, l);
        });

        g.test("Lines 13-17: print experiments", 1.5, () -> {
            checkLines(g, 13, experiments(), expLabels);
        });

        g.test("Comments explain the results", 0.5, () -> {
            String c = g.commentsOnly("L1.java");
            int lines = 0;
            for (String s : c.split("\n")) if (s.trim().split("\\s+").length >= 4) lines++;
            g.assertTrue(lines >= 6,
                    "Add a comment next to the print statements answering each of the 6 questions. "
                    + "Found " + lines + " comment" + (lines == 1 ? "" : "s") + " with at least four words.");
        });
    }
}
