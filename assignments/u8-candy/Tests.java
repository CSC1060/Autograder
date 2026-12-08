/**
 * Unit 8, Lab: Build me a Class, Candy (Candy.java)
 * Mirrors the provided CandyTester.java. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("Four private fields, with the type final", 1, () -> {
            g.requirePrivateFields("Candy");
            g.assertEquals(4, g.instanceFields("Candy").size(), "Candy should have 4 instance variables");
            g.requireFinalField("Candy", String.class, "the type of candy");
        });

        g.test("Default constructor sets empty values", 1, () -> {
            Object c = g.newInstance("Candy");
            g.assertEquals("", g.call(c, "getType"), "getType()");
            g.assertEquals(0.0, g.call(c, "getWeight"), "getWeight()");
            g.assertEquals(0.0, g.call(c, "getPrice"), "getPrice()");
            g.assertEquals(false, g.call(c, "isSold"), "isSold()");
        });

        g.test("4-parameter constructor and getters", 0.75, () -> {
            Object c = g.newInstance("Candy", "Chocolate", 12.54, 2.05, false);
            g.assertEquals("Chocolate", g.call(c, "getType"), "getType()");
            g.assertEquals(12.54, g.call(c, "getWeight"), "getWeight()");
            g.assertEquals(2.05, g.call(c, "getPrice"), "getPrice()");
            g.assertEquals(false, g.call(c, "isSold"), "isSold()");
            g.assertEquals(true, g.call(g.newInstance("Candy", "Gum", 1.0, 1.0, true), "isSold"),
                    "new Candy(\"Gum\", 1.0, 1.0, true).isSold()");
        });

        g.test("3-parameter constructor starts unsold", 0.75, () -> {
            Object c = g.newInstance("Candy", "Sour", 4.54, 1.05);
            g.assertEquals("Sour", g.call(c, "getType"), "getType()");
            g.assertEquals(4.54, g.call(c, "getWeight"), "getWeight()");
            g.assertEquals(1.05, g.call(c, "getPrice"), "getPrice()");
            g.assertEquals(false, g.call(c, "isSold"), "isSold()");
        });

        g.test("setPrice and sell", 0.75, () -> {
            Object c = g.newInstance("Candy", "Sour", 4.54, 1.05);
            g.call(c, "setPrice", 0.89);
            g.assertEquals(0.89, g.call(c, "getPrice"), "getPrice() after setPrice(0.89)");
            g.call(c, "sell");
            g.assertEquals(true, g.call(c, "isSold"), "isSold() after sell()");
        });

        g.test("toString matches CandyTester", 0.75, () -> {
            Object c = g.newInstance("Candy", "Sour", 4.54, 1.05);
            g.call(c, "setPrice", 0.89);
            g.call(c, "sell");
            g.assertEquals("\ntype: Sour\ncost: $0.89\nweight: 4.54oz\nsold: true", String.valueOf(c),
                    "toString() (note the new line at the start)");
        });
    }
}
