import java.util.ArrayList;
import java.util.Arrays;

/**
 * Unit 10, Project P12: Recursion (P12.java implements IP12)
 * IP12.java is provided (with the ArrayList import it was missing). Recursion
 * only: a loop anywhere in P12.java is a zero, per the instructions. 25 points.
 */
public class Tests {

    static String pattern(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= n; i++) {
            for (int s = 0; s < i; s++) sb.append('*');
            for (int s = 0; s < n - i; s++) sb.append('-');
            sb.append('\n');
        }
        return sb.toString();
    }

    static ArrayList<String> list(String... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    static String patternOut(Grader g, int n) throws Throwable {
        Object p = g.newInstance("P12");
        // The key prints underscores; the instructions say stripes ("-"). Accept both.
        return g.captureOutput(() -> g.call(p, "printPattern", n)).replace('_', '-');
    }

    public static void run(Grader g) {

        g.test("P12 implements IP12", 1, () -> {
            g.requireImplements("P12", "IP12");
        });

        g.test("No loops anywhere in P12.java", 4, () -> {
            g.assertFalse(g.usesLoop(g.source("P12.java")),
                    "This assignment is recursion only. Programs with loops get a zero, so remove every for and while loop.");
            g.assertTrue(!patternOut(g, 2).trim().isEmpty(),
                    "No loops found, but printPattern doesn't print anything yet. This check counts once your methods work.");
        });

        g.test("printPattern(3) matches the example", 4, () -> {
            g.assertOutputEquals("---\n*--\n**-\n***", patternOut(g, 3), "printPattern(3)");
        });

        g.test("printPattern works for 1 and 6", 3, () -> {
            g.assertOutputEquals(pattern(1), patternOut(g, 1), "printPattern(1)");
            g.assertOutputEquals(pattern(6), patternOut(g, 6), "printPattern(6)");
        });

        g.test("convertNum({1, 2, 3}) returns 123", 3, () -> {
            Object p = g.newInstance("P12");
            g.assertEquals(123, g.call(p, "convertNum", (Object) new int[] {1, 2, 3}), "convertNum({1,2,3})");
        });

        g.test("convertNum with zeros and a single digit", 3, () -> {
            Object p = g.newInstance("P12");
            g.assertEquals(7, g.call(p, "convertNum", (Object) new int[] {7}), "convertNum({7})");
            g.assertEquals(1050, g.call(p, "convertNum", (Object) new int[] {1, 0, 5, 0}), "convertNum({1,0,5,0})");
            g.assertEquals(42, g.call(p, "convertNum", (Object) new int[] {0, 4, 2}), "convertNum({0,4,2})");
            g.assertEquals(987654321, g.call(p, "convertNum", (Object) new int[] {9, 8, 7, 6, 5, 4, 3, 2, 1}),
                    "convertNum({9,8,7,6,5,4,3,2,1})");
        });

        g.test("intersection of [a, b, c] and [b, c, d, e] is [b, c]", 3, () -> {
            Object p = g.newInstance("P12");
            g.assertEquals(list("b", "c"), g.call(p, "intersection", list("a", "b", "c"), list("b", "c", "d", "e")),
                    "intersection([a, b, c], [b, c, d, e])");
        });

        g.test("intersection keeps AL1's order and changes neither list", 4, () -> {
            Object p = g.newInstance("P12");
            ArrayList<String> a1 = list("pear", "fig", "kiwi", "apple", "plum");
            ArrayList<String> a2 = list("apple", "grape", "kiwi", "pear");
            g.assertEquals(list("pear", "kiwi", "apple"), g.call(p, "intersection", a1, a2),
                    "intersection([pear, fig, kiwi, apple, plum], [apple, grape, kiwi, pear])");
            g.assertEquals(list("pear", "fig", "kiwi", "apple", "plum"), a1, "AL1 should be unchanged");
            g.assertEquals(list("apple", "grape", "kiwi", "pear"), a2, "AL2 should be unchanged");
            g.assertEquals(list(), g.call(p, "intersection", list("x", "y"), list("z")), "intersection([x, y], [z])");
        });
    }
}
