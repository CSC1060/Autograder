/**
 * Unit 3, Lab 5: Booleans, Comparisons, Conditionals (L5.java)
 * Runs the program with different inputs. 5 points.
 */
public class Tests {

    static String run(Grader g, int a, int b, String state) {
        return g.runMain("L5", a + "\n" + b + "\n" + state + "\n");
    }

    static final String[] REGIONS = {"Southern State", "Western State", "Northern State", "Eastern State",
            "Not sure where that is, must be in the Midwest!"};

    /** The state prints its own region and no other (catches a missing break). */
    static void region(Grader g, String state, String want) {
        String out = run(g, 1, 2, state);
        g.assertOutputContains(want, out, "For " + state + ":");
        for (String r : REGIONS) {
            if (!r.equals(want) && out.contains(r)) {
                g.fail("For " + state + ", only \"" + want + "\" should print, but \"" + r
                        + "\" printed too. Check for a missing break.");
            }
        }
    }

    public static void run(Grader g) {

        g.test("Prints the two boolean variables", 0.5, () -> {
            String out = run(g, 123, 234, "Colorado");
            g.assertLine(1, "boolean0 is true.", out);
            g.assertLine(2, "boolean1 is false.", out);
        });

        g.test("Prints the four comparisons", 1, () -> {
            String out = run(g, 123, 234, "Colorado");
            g.assertLine(3, "(11 == 33) is false", out);
            g.assertLine(4, "(22 != 44) is true", out);
            g.assertLine(5, "(15 > 25) is false", out);
            g.assertLine(6, "(-11 < 13) is true", out);
        });

        g.test("If/else: second integer larger (123, 234)", 0.5, () -> {
            String out = run(g, 123, 234, "Colorado");
            g.assertOutputContains("Enter first integer: ", out);
            g.assertOutputContains("Enter second integer: ", out);
            g.assertOutputContains("Second integer is larger than the first.", out);
        });

        g.test("If/else: first integer larger (500, 20)", 0.5, () -> {
            String out = run(g, 500, 20, "Colorado");
            g.assertOutputContains("First integer is larger than the second.", out);
        });

        g.test("If/else: equal integers (7, 7)", 0.5, () -> {
            String out = run(g, 7, 7, "Colorado");
            g.assertOutputContains("Both integers are equal.", out);
        });

        g.test("Switch: Colorado and Utah are Western", 0.5, () -> {
            g.assertOutputContains("Enter a state: ", run(g, 1, 2, "Colorado"));
            region(g, "Colorado", "Western State");
            region(g, "Utah", "Western State");
        });

        g.test("Switch: Southern, Northern, and Eastern states", 1, () -> {
            region(g, "Alabama", "Southern State");
            region(g, "Florida", "Southern State");
            region(g, "Michigan", "Northern State");
            region(g, "Wisconsin", "Northern State");
            region(g, "Delaware", "Eastern State");
            region(g, "Maine", "Eastern State");
        });

        g.test("Switch: any other state is the Midwest", 0.5, () -> {
            region(g, "Iowa", "Not sure where that is, must be in the Midwest!");
        });
    }
}
