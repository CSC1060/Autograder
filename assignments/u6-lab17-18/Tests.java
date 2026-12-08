/**
 * Unit 6, Lab 17/18: Object Oriented Programming (Species.java)
 * Instance variable names are up to the student, so everything is checked
 * through the constructor, toString, and the methods. 5 points.
 */
public class Tests {

    static String flat(Object o) {
        return String.valueOf(o).replaceAll("\\s+", " ").trim();
    }

    static void requireShows(Grader g, Object species, String what, String value) {
        String s = String.valueOf(species);
        g.assertTrue(s.matches("(?s).*(?<![0-9])" + java.util.regex.Pattern.quote(value) + "(?![0-9]).*"),
                "toString() should show the " + what + " (" + value + ").\nYour toString():\n" + s);
    }

    public static void run(Grader g) {

        g.test("Constructor and toString show name, population, and growth rate", 1, () -> {
            Object s = g.newInstance("Species", "cat", 1200, 12);
            requireShows(g, s, "name", "cat");
            requireShows(g, s, "population", "1200");
            requireShows(g, s, "growth rate", "12");
        });

        g.test("Constructor keeps population between 1 and 1500", 1, () -> {
            Object big = g.newInstance("Species", "ant", 100000000, 5);
            requireShows(g, big, "population (set to 1500)", "1500");
            Object small = g.newInstance("Species", "panda", -20, 5);
            requireShows(g, small, "population (set to 1)", "1");
        });

        g.test("Constructor keeps growth rate between 1 and 20", 0.5, () -> {
            Object fast = g.newInstance("Species", "rabbit", 100, 45);
            requireShows(g, fast, "growth rate (set to 20)", "20");
            Object slow = g.newInstance("Species", "sloth", 100, 0);
            g.assertEquals(101, g.call(slow, "populationInXYears", 1),
                    "A growth rate of 0 should be raised to 1, so sloth population 100 is 101 after 1 year");
        });

        g.test("populationInXYears: 100 rabbits at 10% for 2 years is 121", 1, () -> {
            Object s = g.newInstance("Species", "rabbits", 100, 10);
            String before = flat(s);
            g.assertEquals(121, g.call(s, "populationInXYears", 2), "populationInXYears(2)");
            g.assertEquals(before, flat(s),
                    "populationInXYears shouldn't change the population. Your toString changed after calling it.");
            g.assertEquals(100, g.call(s, "populationInXYears", 0), "populationInXYears(0)");
        });

        g.test("grow increases the population by the growth rate", 0.75, () -> {
            Object s = g.newInstance("Species", "frog", 100, 10);
            g.call(s, "grow");
            requireShows(g, s, "population after grow()", "110");
            g.call(s, "grow");
            requireShows(g, s, "population after growing twice", "121");
        });

        g.test("mergeSpecies adds populations, joins names, keeps the bigger rate", 0.75, () -> {
            Object a = g.newInstance("Species", "cat", 300, 5);
            Object b = g.newInstance("Species", "dog", 200, 15);
            g.call(a, "mergeSpecies", b);
            String s = String.valueOf(a);
            g.assertTrue(s.replace(" ", "").contains("catdog"),
                    "After merging, the name should be catdog.\nYour toString():\n" + s);
            requireShows(g, a, "merged population", "500");
            requireShows(g, a, "larger growth rate", "15");
        });
    }
}
