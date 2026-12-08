/**
 * Unit 5, Lab 10: Interpreting Java (Interpret.java)
 * The answers are written in comments, so this checks that every question has
 * an answer that names types. Read the answers themselves before grading. 5 points.
 */
public class Tests {

    static String comments(Grader g) {
        return g.commentsOnly("Interpret.java");
    }

    static void requireMentions(Grader g, String comments, String[][] items) {
        int found = 0;
        StringBuilder missing = new StringBuilder();
        for (String[] item : items) {
            boolean hit = false;
            for (int i = 1; i < item.length; i++) if (comments.contains(item[i])) hit = true;
            if (hit) found++;
            else missing.append("\n  ").append(item[0]);
        }
        g.partialCredit((double) found / items.length);
        if (found < items.length) g.fail("No answer found in your comments for:" + missing);
    }

    public static void run(Grader g) {

        g.test("Interpret.java compiles and has comments", 1, () -> {
            g.assertTrue(g.hasClass("Interpret"), "Make a class named Interpret.");
            g.assertTrue(comments(g).trim().length() > 40, "Write your answers in comments in Interpret.java.");
        });

        g.test("Answers for the 7 Java methods", 2, () -> {
            String c = comments(g);
            int stringUpper = c.split("toUpperCase", -1).length - 1;
            requireMentions(g, c, new String[][] {
                {"Math.pow()", "pow"},
                {"Math.sin()", "sin"},
                {"String.length()", "length"},
                {"String.toUpperCase() and Character.toUpperCase()", stringUpper >= 2 ? "toUpperCase" : "\u0000"},
                {"Scanner.hasNextDouble()", "hasNextDouble"},
                {"System.out.println()", "println"},
            });
        });

        g.test("Answers for the 4 mystery method calls", 1.5, () -> {
            requireMentions(g, comments(g), new String[][] {
                {"computeNumberOfLetters", "computeNumberOfLetters"},
                {"findRatio", "findRatio"},
                {"someMethod", "someMethod"},
                {"anotherMethod", "anotherMethod"},
            });
        });

        g.test("Answers name return and parameter types", 0.5, () -> {
            String c = comments(g);
            String[] types = {"double", "int", "boolean", "String", "char", "void", "float"};
            int found = 0;
            for (String t : types) if (c.contains(t)) found++;
            g.assertTrue(found >= 6, "Your answers should name the types (double, int, boolean, String, char, void, float). Found "
                    + found + " of 7.");
        });
    }
}
