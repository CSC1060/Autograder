import java.util.List;

/**
 * Unit 7, Lab 20: More ArrayLists (ArrayListPractice.java)
 * Follows the solar system through each step of the printed output. 5 points.
 */
public class Tests {

    /** Index of the first line that has every word, in order, or -1. */
    static int findLine(List<String> lines, int from, String... words) {
        for (int i = Math.max(0, from); i < lines.size(); i++) {
            String l = lines.get(i);
            int at = 0;
            boolean ok = true;
            for (String w : words) {
                int k = l.indexOf(w, at);
                if (k < 0) { ok = false; break; }
                at = k + w.length();
            }
            if (ok) return i;
        }
        return -1;
    }

    static List<String> output(Grader g) {
        return g.lines(g.runMain("ArrayListPractice", ""));
    }

    public static void run(Grader g) {

        g.test("The program runs all the way through", 1, () -> {
            output(g);
            String code = g.codeOnly("ArrayListPractice.java").replaceAll("\\s", "");
            g.assertTrue(code.contains("ArrayList<String>solarSystem=newArrayList<"),
                    "Step 1: create solarSystem as an ArrayList of Strings.");
        });

        g.test("Steps 2-5: five planets, then the Moon after Earth", 1, () -> {
            List<String> ls = output(g);
            int first = findLine(ls, 0, "Mercury", "Venus", "Earth", "Mars", "Jupiter");
            g.assertTrue(first >= 0, "Step 3 should print Mercury, Venus, Earth, Mars, Jupiter.");
            g.assertFalse(ls.get(first).contains("Moon"), "The first printout should only have the five planets.");
            int moon = findLine(ls, first + 1, "Earth", "Moon", "Mars");
            g.assertTrue(moon >= 0, "Step 5 should print the list with the Moon inserted after Earth (index 3).");
        });

        g.test("Step 6: the Sun first and the Asteroid Belt before Jupiter", 1, () -> {
            List<String> ls = output(g);
            int line = findLine(ls, 0, "Sun", "Mercury", "Venus", "Earth", "Moon", "Mars", "Asteroid", "Jupiter");
            g.assertTrue(line >= 0,
                    "Print the list after step 6. It should go Sun, Mercury, Venus, Earth, Moon, Mars, Asteroid Belt, Jupiter.");
        });

        g.test("Steps 8-9: size is 12 after adding the outer planets and Pluto", 1, () -> {
            List<String> ls = output(g);
            g.assertTrue(ls.stream().anyMatch(l -> l.matches(".*\\b12\\b.*")),
                    "Step 9 should print the size, which is 12 after adding Saturn, Uranus, Neptune and Pluto.");
            g.assertTrue(g.codeOnly("ArrayListPractice.java").contains(".size()"), "Use the .size() method.");
        });

        g.test("Steps 13-17: removals, solarSystem3, == and equals", 1, () -> {
            List<String> ls = output(g);
            String code = g.codeOnly("ArrayListPractice.java");
            g.assertTrue(code.contains("solarSystem3"), "Step 16: make an ArrayList named solarSystem3.");
            int fals = -1, tru = -1;
            for (int i = 0; i < ls.size(); i++) {
                if (ls.get(i).matches(".*\\bfalse\\b.*")) fals = i;
                if (ls.get(i).matches(".*\\btrue\\b.*")) tru = i;
            }
            g.assertTrue(fals >= 0, "Step 17: == should print false (they are different objects).");
            g.assertTrue(tru >= 0,
                    "Step 17: .equals() should print true. If it printed false, check that removing the first seven "
                    + "elements left exactly Jupiter, Saturn, Uranus, Neptune.");
            g.assertTrue(code.contains("==") && code.contains(".equals("), "Step 17: compare with both == and .equals().");
        });
    }
}
