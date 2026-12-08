import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Unit 8, Project P11: Inheritance (StoreItem, Candy, Meat, Steak, Chicken)
 * Mirrors the provided StoreItemTester.java. A "package storeItems;" line is
 * fine; the autograder removes it. 25 points.
 */
public class Tests {

    static String base(String type, String cost, String weight, String sold) {
        return "\nStore Item of Type: " + type + "\nCost: $" + cost + "\nWeight: " + weight + "oz\nSold: " + sold;
    }

    /** Builds an item, checks getters, then sells it, sets the price to 5.05, and cooks meat. */
    static Object exercise(Grader g, String cls, String arg, String type, boolean meat) {
        Object s = g.newInstance(cls, arg, 8.02, 5.55);
        g.assertEquals(8.02, g.call(s, "getWeight"), cls + ".getWeight()");
        g.assertEquals(5.55, g.call(s, "getPrice"), cls + ".getPrice()");
        g.assertEquals(false, g.call(s, "isSold"), cls + ".isSold() before selling");
        g.assertEquals(type, g.call(s, "getType"), cls + ".getType()");
        if (meat) g.assertEquals(false, g.call(s, "isCooked"), cls + ".isCooked() before cooking");
        g.call(s, "sell");
        g.call(s, "setPrice", 5.05);
        if (meat) g.call(s, "cook");
        g.assertEquals(5.05, g.call(s, "getPrice"), cls + ".getPrice() after setPrice(5.05)");
        g.assertEquals(true, g.call(s, "isSold"), cls + ".isSold() after sell()");
        if (meat) g.assertEquals(true, g.call(s, "isCooked"), cls + ".isCooked() after cook()");
        return s;
    }

    public static void run(Grader g) {

        // ---------------- StoreItem ----------------

        g.test("StoreItem has 4 protected fields, with the type final", 2, () -> {
            int count = 0;
            for (Field f : g.instanceFields("StoreItem")) {
                count++;
                g.assertTrue(Modifier.isProtected(f.getModifiers()),
                        "The field " + f.getName() + " in StoreItem should be protected");
            }
            g.assertEquals(4, count, "StoreItem should have 4 instance variables");
            g.requireFinalField("StoreItem", String.class, "the type of item");
        });

        g.test("StoreItem constructors", 2, () -> {
            Object d = g.newInstance("StoreItem");
            g.assertEquals("", g.call(d, "getType"), "Default constructor: getType()");
            g.assertEquals(0.0, g.call(d, "getPrice"), "Default constructor: getPrice()");
            g.assertEquals(0.0, g.call(d, "getWeight"), "Default constructor: getWeight()");
            g.assertEquals(false, g.call(d, "isSold"), "Default constructor: isSold()");
            Object four = g.newInstance("StoreItem", "Item", 1.5, 2.25, true);
            g.assertEquals(true, g.call(four, "isSold"), "4-parameter constructor with sold = true");
            g.assertEquals(2.25, g.call(four, "getPrice"), "4-parameter constructor: getPrice()");
        });

        g.test("StoreItem getters, setters, and toString", 3, () -> {
            Object s = exercise(g, "StoreItem", "Item", "Item", false);
            g.assertEquals(base("Item", "5.05", "8.02", "true"), String.valueOf(s), "StoreItem toString()");
        });

        // ---------------- Candy ----------------

        g.test("Candy extends StoreItem and adds a final candyType", 1.5, () -> {
            g.requireExtends("Candy", "StoreItem");
            g.requireFinalField("Candy", String.class, "candyType");
            Object d = g.newInstance("Candy");
            g.assertEquals("", g.call(d, "getCandyType"), "Default constructor: getCandyType()");
        });

        g.test("Candy works and prints its candy type", 3, () -> {
            Object s = exercise(g, "Candy", "Sour", "Candy", false);
            g.assertEquals("Sour", g.call(s, "getCandyType"), "getCandyType()");
            g.assertEquals(base("Candy", "5.05", "8.02", "true") + "\nCandy type: Sour", String.valueOf(s),
                    "Candy toString()");
        });

        // ---------------- Meat ----------------

        g.test("Meat extends StoreItem, with a final meatType", 1.5, () -> {
            g.requireExtends("Meat", "StoreItem");
            g.requireFinalField("Meat", String.class, "meatType");
            Object d = g.newInstance("Meat");
            g.assertEquals("", g.call(d, "getMeatType"), "Default constructor: getMeatType()");
            g.assertEquals(false, g.call(d, "isCooked"), "Default constructor: isCooked()");
        });

        g.test("Meat works, cooks, and prints its type", 3, () -> {
            Object s = exercise(g, "Meat", "Ground Beef", "Meat", true);
            g.assertEquals("Ground Beef", g.call(s, "getMeatType"), "getMeatType()");
            g.assertEquals(base("Meat", "5.05", "8.02", "true") + "\nMeat type is: Ground Beef\nCooked: true",
                    String.valueOf(s), "Meat toString()");
        });

        // ---------------- Steak and Chicken ----------------

        g.test("Steak and Chicken extend Meat", 1.5, () -> {
            g.requireExtends("Steak", "Meat");
            g.requireExtends("Chicken", "Meat");
            g.requireFinalField("Steak", String.class, "steakCut");
            g.requireFinalField("Chicken", String.class, "chickenCut");
            g.assertEquals("", g.call(g.newInstance("Steak"), "getSteakCut"), "new Steak().getSteakCut()");
            g.assertEquals("", g.call(g.newInstance("Chicken"), "getChickenCut"), "new Chicken().getChickenCut()");
        });

        g.test("Steak works and prints its cut", 3, () -> {
            Object s = exercise(g, "Steak", "Ribeye", "Meat", true);
            g.assertEquals("Steak", g.call(s, "getMeatType"), "Steak getMeatType()");
            g.assertEquals("Ribeye", g.call(s, "getSteakCut"), "getSteakCut()");
            g.assertEquals(base("Meat", "5.05", "8.02", "true") + "\nMeat type is: Steak\nCooked: true\nSteak cut: Ribeye",
                    String.valueOf(s), "Steak toString()");
        });

        g.test("Chicken works and prints its cut", 3, () -> {
            Object s = exercise(g, "Chicken", "Breast", "Meat", true);
            g.assertEquals("Chicken", g.call(s, "getMeatType"), "Chicken getMeatType()");
            g.assertEquals("Breast", g.call(s, "getChickenCut"), "getChickenCut()");
            g.assertEquals(base("Meat", "5.05", "8.02", "true") + "\nMeat type is: Chicken\nCooked: true\nChicken cut: Breast",
                    String.valueOf(s), "Chicken toString()");
        });

        g.test("Subclasses build on super.toString()", 1.5, () -> {
            for (String f : new String[] {"Candy.java", "Meat.java", "Steak.java", "Chicken.java"}) {
                g.assertTrue(g.codeOnly(f).replaceAll("\\s", "").contains("super.toString()"),
                        f + ": toString() should call super.toString() and add to it.");
            }
        });
    }
}
