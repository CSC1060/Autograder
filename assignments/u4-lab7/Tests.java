/**
 * Unit 4, Lab 7: Scanners, Strings, Characters (L7.java)
 * Ten lines of output, steps D through P. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("D: the concatenated sentence", 0.5, () -> {
            g.assertLine(1, "Java is a Programming Language.", g.runMain("L7", ""));
        });

        g.test("E: sum of the lengths is 19", 0.5, () -> {
            g.assertLine(2, "19", g.runMain("L7", ""));
            g.assertTrue(g.codeOnly("L7.java").contains(".length()"), "Use the length() method.");
        });

        g.test("F: 2nd, 4th, and 7th characters of Programming", 0.5, () -> {
            java.util.List<String> ls = g.lines(g.runMain("L7", ""));
            String got = ls.size() >= 3 ? ls.get(2) : "(missing)";
            g.assertTrue(got.replace(" ", "").equals("r,g,m"),
                    "Line 3 should be r,g,m (the 2nd, 4th and 7th characters, separated by commas).\nYour line 3:\n" + got);
            g.assertTrue(g.codeOnly("L7.java").contains(".charAt("), "Use the charAt() method.");
        });

        g.test("G: index of 'a' in Java is 1", 0.5, () -> {
            g.assertLine(4, "1", g.runMain("L7", ""));
            g.assertTrue(g.codeOnly("L7.java").contains(".indexOf("), "Use the indexOf() method.");
        });

        g.test("H: LANGUAGE in uppercase", 0.5, () -> {
            g.assertLine(5, "LANGUAGE", g.runMain("L7", ""));
            g.assertTrue(g.codeOnly("L7.java").contains(".toUpperCase("), "Use the toUpperCase() method.");
        });

        g.test("I: 3rd through 8th characters of Programming", 0.5, () -> {
            g.assertLine(6, "ogramm", g.runMain("L7", ""));
            g.assertTrue(g.codeOnly("L7.java").contains(".substring("), "Use the substring() method.");
        });

        g.test("J-M: == is false and equals is true", 1, () -> {
            String out = g.runMain("L7", "");
            g.assertLine(7, "false", out);
            g.assertLine(8, "true", out);
            String code = g.codeOnly("L7.java").replaceAll("\\s", "");
            g.assertTrue(code.contains("newString("),
                    "Create myString3 and myString4 with the new operator: new String(\"Whatever!\")");
        });

        g.test("N-O: the characters separated by semicolons", 0.5, () -> {
            java.util.List<String> ls = g.lines(g.runMain("L7", ""));
            String got = ls.size() >= 9 ? ls.get(8) : "(missing)";
            g.assertTrue(got.replace(" ", "").equals("^;G;7"),
                    "Line 9 should be ^;G;7\nYour line 9:\n" + got);
        });

        g.test("P: their ASCII values separated by commas", 0.5, () -> {
            java.util.List<String> ls = g.lines(g.runMain("L7", ""));
            g.assertTrue(ls.size() == 10, "Your program should print 10 lines. It printed " + ls.size() + ".");
            String got = ls.get(9);
            g.assertTrue(got.replace(" ", "").equals("94,71,55"),
                    "Line 10 should be 94,71,55\nYour line 10:\n" + got);
        });
    }
}
