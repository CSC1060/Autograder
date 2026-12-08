/**
 * Unit 5, Lab 9: Methods and Parameters (L9.java)
 * smallestNumber, middleChar, countVowels, reverseCase. The methods can be
 * static or not. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("smallestNumber returns the smallest of three ints", 1.25, () -> {
            g.assertEquals(1, g.callAny("L9", "smallestNumber", 1, 2, 3), "smallestNumber(1, 2, 3)");
            g.assertEquals(2, g.callAny("L9", "smallestNumber", 5, 9, 2), "smallestNumber(5, 9, 2)");
            g.assertEquals(-4, g.callAny("L9", "smallestNumber", 7, -4, 0), "smallestNumber(7, -4, 0)");
            g.assertEquals(6, g.callAny("L9", "smallestNumber", 6, 6, 6), "smallestNumber(6, 6, 6)");
        });

        g.test("middleChar returns the middle character", 1.25, () -> {
            g.assertEquals('c', g.callAny("L9", "middleChar", "abcde"), "middleChar(\"abcde\")");
            g.assertEquals('x', g.callAny("L9", "middleChar", "x"), "middleChar(\"x\")");
            g.assertEquals('v', g.callAny("L9", "middleChar", "Java"),
                    "middleChar(\"Java\"): for an even length, return the middle character with the higher index");
            g.assertEquals('d', g.callAny("L9", "middleChar", "abcdef"), "middleChar(\"abcdef\")");
        });

        g.test("countVowels counts a, e, i, o, u", 1.25, () -> {
            g.assertEquals(5, g.callAny("L9", "countVowels", "education"), "countVowels(\"education\")");
            g.assertEquals(0, g.callAny("L9", "countVowels", "rhythm"), "countVowels(\"rhythm\")");
            g.assertEquals(5, g.callAny("L9", "countVowels", "programming is fun"), "countVowels(\"programming is fun\")");
        });

        g.test("reverseCase swaps upper and lower case", 1.25, () -> {
            g.assertEquals("hELLO wORLD", g.callAny("L9", "reverseCase", "Hello World"), "reverseCase(\"Hello World\")");
            g.assertEquals("jAVA 17!", g.callAny("L9", "reverseCase", "Java 17!"),
                    "reverseCase(\"Java 17!\"): digits and symbols stay the same");
            g.assertEquals("", g.callAny("L9", "reverseCase", ""), "reverseCase(\"\")");
            g.assertTrue(g.usesLoop(g.source("L9.java")), "reverseCase must use a for or while loop.");
        });
    }
}
