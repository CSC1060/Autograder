import java.util.List;

/**
 * Unit 1, Lab 0: Your first Java Program (P0.java)
 * Seven lines of output, checked the same way as the provided Tester.java.
 * 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("Line 1 is \"Java programming is great!\"", 0.5, () -> {
            g.assertLine(1, "Java programming is great!", g.runMain("P0", ""));
        });

        g.test("Line 2 is your name as Last, First", 1, () -> {
            List<String> ls = g.lines(g.runMain("P0", ""));
            g.assertTrue(ls.size() >= 2, "Your program should print at least 2 lines.");
            g.assertTrue(ls.get(1).matches("[A-Z][a-zA-Z'-]*, [A-Z][a-zA-Z'-]*"),
                    "Line 2 should be your last name, a comma, a space, and your first name, "
                    + "each starting with a capital letter (like: Mustard, Colonel).\nYour line 2:\n"
                    + ls.get(1));
        });

        g.test("Line 3 has your favorite thing", 0.5, () -> {
            List<String> ls = g.lines(g.runMain("P0", ""));
            g.assertTrue(ls.size() >= 3 && !ls.get(2).trim().isEmpty(),
                    "Line 3 should have your favorite thing (or CSC 1060). It can't be blank.");
        });

        g.test("Line 4 is 2468", 0.5, () -> {
            g.assertLine(4, "2468", g.runMain("P0", ""));
        });

        g.test("The computer does the math for 1234 x 2", 0.5, () -> {
            String code = g.codeOnly("P0.java");
            g.assertFalse(code.contains("2468"),
                    "Don't type 2468 yourself. Have Java compute 1234 * 2.");
            g.assertTrue(code.replaceAll("\\s", "").matches("(?s).*1234\\*2.*|.*2\\*1234.*"),
                    "Your code should compute 1234 * 2.");
        });

        g.test("Lines 5 and 6: 01/23/1996 and AP Computer Science A", 1, () -> {
            String out = g.runMain("P0", "");
            g.assertLine(5, "01/23/1996", out);
            g.assertLine(6, "AP Computer Science A", out);
        });

        g.test("Line 7 is a sentence of 60 to 80 characters", 1, () -> {
            List<String> ls = g.lines(g.runMain("P0", ""));
            g.assertTrue(ls.size() >= 7, "Your program should print 7 lines. It printed " + ls.size() + ".");
            g.assertTrue(ls.size() == 7, "Your program should print exactly 7 lines. It printed " + ls.size() + ".");
            String s = ls.get(6);
            g.assertTrue(s.length() >= 60 && s.length() <= 80,
                    "Line 7 must be 60 to 80 characters long, counting spaces. Yours is "
                    + s.length() + ":\n" + s);
            g.assertTrue(Character.isUpperCase(s.charAt(0)), "Line 7 must start with a capital letter.");
            g.assertTrue(s.endsWith("."), "Line 7 must end with a period.");
        });
    }
}
