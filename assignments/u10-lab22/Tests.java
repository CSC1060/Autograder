/**
 * Unit 10, Lab 22: Recursion Again (RecursionAgain.java implements IR22)
 * The instructions name the class RecursionAgain; the key names it Lab22. Either
 * works. IR22.java is provided. No loops allowed. 5 points.
 */
public class Tests {

    static String cls(Grader g) {
        return g.firstClass("RecursionAgain", "Lab22");
    }

    public static void run(Grader g) {

        g.test("The class implements IR22", 0.5, () -> {
            g.requireImplements(cls(g), "IR22");
        });

        g.test("starString returns x stars", 1, () -> {
            Object r = g.newInstance(cls(g));
            g.assertEquals("*", g.call(r, "starString", 1), "starString(1)");
            g.assertEquals("*****", g.call(r, "starString", 5), "starString(5)");
            g.assertEquals("************", g.call(r, "starString", 12), "starString(12)");
        });

        g.test("starPattern(5) prints 5 lines of stars down to 1", 1.5, () -> {
            Object r = g.newInstance(cls(g));
            String out = g.captureOutput(() -> g.call(r, "starPattern", 5));
            g.assertOutputEquals("*****\n****\n***\n**\n*", out, "starPattern(5)");
            out = g.captureOutput(() -> g.call(r, "starPattern", 1));
            g.assertOutputEquals("*", out, "starPattern(1)");
        });

        g.test("palindrome", 1.5, () -> {
            Object r = g.newInstance(cls(g));
            g.assertEquals(true, g.call(r, "palindrome", "x"), "palindrome(\"x\")");
            g.assertEquals(false, g.call(r, "palindrome", "car"), "palindrome(\"car\")");
            g.assertEquals(true, g.call(r, "palindrome", "racecar"), "palindrome(\"racecar\")");
            g.assertEquals(true, g.call(r, "palindrome", "hannah"), "palindrome(\"hannah\")");
            g.assertEquals(false, g.call(r, "palindrome", "banana"), "palindrome(\"banana\")");
            g.assertEquals(true, g.call(r, "palindrome", ""), "palindrome(\"\")");
            g.assertEquals(false, g.call(r, "palindrome", "abca"), "palindrome(\"abca\")");
        });

        g.test("No loops; starPattern uses starString", 0.5, () -> {
            String src = g.source(cls(g) + ".java");
            g.assertFalse(g.usesLoop(src), "This lab must use recursion only. Remove every for and while loop.");
            Object r = g.newInstance(cls(g));
            g.assertEquals("*****", g.call(r, "starString", 5), "No loops found, but starString doesn't work yet. This check counts once your methods work.\nstarString(5)");
            String code = g.codeOnly(cls(g) + ".java");
            g.assertTrue(code.split("starString\\s*\\(", -1).length - 1 >= 3,
                    "starPattern should call your recursive starString method.");
        });
    }
}
