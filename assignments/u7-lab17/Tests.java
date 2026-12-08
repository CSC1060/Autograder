import java.util.List;

/**
 * Unit 7, Lab 17: ArrayLists (Animal.java and GuinnessBook.java)
 * animalList.txt is provided. 5 points.
 */
public class Tests {

    static final String[][] ANIMALS = {
        {"giraffe", "32"}, {"pronghorn", "60"}, {"reindeer", "32"}, {"mongolian wild ass", "40"},
        {"wildebeest", "56"}, {"jackal", "35"}, {"lion", "50"}, {"gray fox", "42"}, {"horse", "50"},
        {"elk", "45"}, {"mule deer", "36"}, {"human", "27"}, {"whippet", "35"}, {"cape hunting dog", "45"},
        {"coyote", "43"}, {"hyena", "40"}, {"cheetah", "68"}, {"zebra", "50"}, {"greyhound", "45"},
        {"rabbit", "49"}, {"gazelle", "57"},
    };

    /** "Name: elephant     Top Speed: 25" with any spacing. */
    static boolean animalLine(String line, String name, String speed) {
        return line.trim().matches("Name:\\s*" + java.util.regex.Pattern.quote(name) + "\\s+Top Speed:\\s*" + speed);
    }

    public static void run(Grader g) {

        g.test("Animal constructor, getters, and toString", 1, () -> {
            g.requirePrivateFields("Animal");
            Object a = g.newInstance("Animal", "elephant", 25);
            g.assertEquals("elephant", g.call(a, "getName"), "getName()");
            g.assertEquals(25, g.call(a, "getTopSpeed"), "getTopSpeed()");
            String s = String.valueOf(a);
            g.assertTrue(animalLine(s, "elephant", "25"),
                    "toString() should look like: Name: elephant     Top Speed: 25\nYours:\n" + s);
        });

        g.test("setTopSpeed rejects speeds over 70 or below 0", 1, () -> {
            Object a = g.newInstance("Animal", "lion", 50);
            g.call(a, "setTopSpeed", 80);
            g.assertEquals(50, g.call(a, "getTopSpeed"), "After setTopSpeed(80), the speed should stay 50");
            g.call(a, "setTopSpeed", -5);
            g.assertEquals(50, g.call(a, "getTopSpeed"), "After setTopSpeed(-5), the speed should stay 50");
            g.call(a, "setTopSpeed", 70);
            g.assertEquals(70, g.call(a, "getTopSpeed"), "setTopSpeed(70) is allowed");
            g.call(a, "setName", "tiger");
            g.assertEquals("tiger", g.call(a, "getName"), "setName(\"tiger\")");
        });

        g.test("equals: speeds within 2 mph are equal", 1, () -> {
            Object a = g.newInstance("Animal", "a", 30);
            g.assertEquals(true, g.call(a, "equals", g.newInstance("Animal", "b", 32)), "30 mph equals 32 mph");
            g.assertEquals(true, g.call(a, "equals", g.newInstance("Animal", "c", 29)), "30 mph equals 29 mph");
            g.assertEquals(false, g.call(a, "equals", g.newInstance("Animal", "d", 33)), "30 mph does not equal 33 mph");
            g.assertEquals(false, g.call(a, "equals", g.newInstance("Animal", "e", 20)), "30 mph does not equal 20 mph");
        });

        g.test("GuinnessBook reads every animal from the file", 1, () -> {
            Object book = g.newInstance("GuinnessBook", g.dataPath("animalList.txt"));
            List<String> ls = g.lines(String.valueOf(book));
            ls.removeIf(s -> s.trim().isEmpty());
            g.assertEquals(ANIMALS.length, ls.size(),
                    "toString() should have one line per animal (" + ANIMALS.length + " in animalList.txt)");
            for (int i = 0; i < ANIMALS.length; i++) {
                g.assertTrue(animalLine(ls.get(i), ANIMALS[i][0], ANIMALS[i][1]),
                        "Line " + (i + 1) + " should be the " + ANIMALS[i][0] + " (" + ANIMALS[i][1] + " mph).\nYours:\n" + ls.get(i));
            }
        });

        g.test("Finding animals with contains and indexOf", 1, () -> {
            Object book = g.newInstance("GuinnessBook", g.dataPath("animalList.txt"));
            Object list = g.getField(book, "landAnimals");
            g.assertEquals(true, g.call(list, "contains", g.newInstance("Animal", "fast animal", 70)),
                    "landAnimals.contains(new Animal(\"fast animal\", 70)) should be true (the cheetah runs 68)");
            Object idx = g.call(list, "indexOf", g.newInstance("Animal", "slow animal", 35));
            g.assertEquals(5, idx, "indexOf(new Animal(\"slow animal\", 35)) should find the jackal (35 mph) at index 5");
        });
    }
}
