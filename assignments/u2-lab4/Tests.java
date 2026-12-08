/**
 * Unit 2, Lab 4: Interfaces (Convert.java implements L4IF, plus Test.java)
 * L4IF.java is provided. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("Convert implements L4IF", 0.5, () -> {
            g.requireImplements("Convert", "L4IF");
        });

        g.test("toPounds(10) returns 22.046226218487757", 0.75, () -> {
            Object c = g.newInstance("Convert");
            g.assertClose(10 / L4IF.LB_KG_CONST, g.call(c, "toPounds", 10.0), 1e-9, "toPounds(10)");
            g.assertClose(2.5 / L4IF.LB_KG_CONST, g.call(c, "toPounds", 2.5), 1e-9, "toPounds(2.5)");
        });

        g.test("toFahrenheit converts Celsius to Fahrenheit", 0.75, () -> {
            Object c = g.newInstance("Convert");
            g.assertClose(68.0, g.call(c, "toFahrenheit", 20.0), 1e-9, "toFahrenheit(20)");
            g.assertClose(212.0, g.call(c, "toFahrenheit", 100.0), 1e-9, "toFahrenheit(100)");
            g.assertClose(-40.0, g.call(c, "toFahrenheit", -40.0), 1e-9, "toFahrenheit(-40)");
            g.assertClose(98.6, g.call(c, "toFahrenheit", 37.0), 1e-9,
                    "toFahrenheit(37). If you got 69.0, check for integer division in 9/5.");
        });

        g.test("toASCII returns a character's code", 0.75, () -> {
            Object c = g.newInstance("Convert");
            g.assertEquals(65, g.call(c, "toASCII", 'A'), "toASCII('A')");
            g.assertEquals(122, g.call(c, "toASCII", 'z'), "toASCII('z')");
            g.assertEquals(48, g.call(c, "toASCII", '0'), "toASCII('0')");
        });

        g.test("webify turns \"google\" into https://www.google.com", 0.75, () -> {
            Object c = g.newInstance("Convert");
            g.assertEquals("https://www.google.com", g.call(c, "webify", "google"), "webify(\"google\")");
            g.assertEquals("https://www.wikipedia.com", g.call(c, "webify", "wikipedia"), "webify(\"wikipedia\")");
        });

        g.test("isEven", 0.75, () -> {
            Object c = g.newInstance("Convert");
            g.assertEquals(false, g.call(c, "isEven", 3), "isEven(3)");
            g.assertEquals(true, g.call(c, "isEven", 10), "isEven(10)");
            g.assertEquals(true, g.call(c, "isEven", 0), "isEven(0)");
            g.assertEquals(false, g.call(c, "isEven", -7), "isEven(-7)");
        });

        g.test("Test.java prints the 5 expected lines", 0.75, () -> {
            String out = g.runMain("Test", "");
            g.assertOutputEquals("22.046226218487757\n68.0\n65\nhttps://www.google.com\nfalse", out,
                    "Finish the print statements in Test.java so they match its comment.");
        });
    }
}
