/**
 * Unit 10, Lab 21: Recursion (Recursion.java implements IR21)
 * The instructions name the class Recursion; the key names it Lab21. Either works.
 * IR21.java is provided. No loops allowed. 5 points.
 */
public class Tests {

    static String cls(Grader g) {
        return g.firstClass("Recursion", "Lab21");
    }

    static long seq2(int n) { return n == 0 ? 1 : n == 1 ? 2 : n == 2 ? 3 : seq2(n - 1) + seq2(n - 2) + seq2(n - 3); }
    static long seq3(int n) { return n == 0 ? 1 : n == 1 ? 2 : n == 2 ? 7 : 2 * seq3(n - 1) + 3 * seq3(n - 2); }

    public static void run(Grader g) {

        g.test("The class implements IR21", 0.5, () -> {
            g.requireImplements(cls(g), "IR21");
        });

        g.test("pracSeq1: 1, 2, 4, 8, ...", 1, () -> {
            Object r = g.newInstance(cls(g));
            g.assertEquals(32, g.call(r, "pracSeq1", 5), "pracSeq1(5)");
            g.assertEquals(128, g.call(r, "pracSeq1", 7), "pracSeq1(7)");
            g.assertEquals(1, g.call(r, "pracSeq1", 0), "pracSeq1(0)");
        });

        g.test("sequence2: 1, 2, 3, 6, 11, 20, ...", 1.5, () -> {
            Object r = g.newInstance(cls(g));
            g.assertEquals(11, g.call(r, "sequence2", 4), "sequence2(4)");
            g.assertEquals(20, g.call(r, "sequence2", 5), "sequence2(5)");
            for (int n = 0; n <= 12; n++) g.assertEquals(seq2(n), g.call(r, "sequence2", n), "sequence2(" + n + ")");
        });

        g.test("sequence3: 1, 2, 7, 20, ...", 1.5, () -> {
            Object r = g.newInstance(cls(g));
            g.assertEquals(7, g.call(r, "sequence3", 2), "sequence3(2)");
            g.assertEquals(20, g.call(r, "sequence3", 3), "sequence3(3)");
            g.assertEquals(547, g.call(r, "sequence3", 6), "sequence3(6)");
            for (int n = 0; n <= 12; n++) g.assertEquals(seq3(n), g.call(r, "sequence3", n), "sequence3(" + n + ")");
        });

        g.test("No loops", 0.5, () -> {
            String file = cls(g) + ".java";
            g.assertFalse(g.usesLoop(g.source(file)), "This lab must use recursion only. Remove every for and while loop.");
            Object r = g.newInstance(cls(g));
            g.assertEquals(32, g.call(r, "pracSeq1", 5), "No loops found, but pracSeq1 doesn't work yet. This check counts once your methods work.\npracSeq1(5)");
        });
    }
}
