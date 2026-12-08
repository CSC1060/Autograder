/**
 * Unit 2, Lab 3: Method Basics (L3.java)
 * circleArea, sphereVolume, round, pluralize. 5 points.
 */
public class Tests {
    public static void run(Grader g) {

        g.test("circleArea(2.0) returns PI * 2.0 squared", 1.25, () -> {
            g.requireReturnType("L3", "circleArea", double.class, double.class);
            g.assertClose(Math.PI * 4.0, g.callAny("L3", "circleArea", 2.0), 1e-6, "circleArea(2.0)");
            g.assertClose(Math.PI * 30.25, g.callAny("L3", "circleArea", 5.5), 1e-6, "circleArea(5.5)");
            g.assertClose(0.0, g.callAny("L3", "circleArea", 0.0), 1e-9, "circleArea(0.0)");
        });

        g.test("sphereVolume returns (4/3) * PI * radius cubed", 1.25, () -> {
            g.requireReturnType("L3", "sphereVolume", double.class, double.class);
            g.assertClose(4.0 / 3.0 * Math.PI * 27.0, g.callAny("L3", "sphereVolume", 3.0), 1e-6,
                    "sphereVolume(3.0). If you got 3.14 * 27, check for integer division in 4/3.");
            g.assertClose(4.0 / 3.0 * Math.PI * 1.0, g.callAny("L3", "sphereVolume", 1.0), 1e-6, "sphereVolume(1.0)");
        });

        g.test("round returns the nearest int", 1.25, () -> {
            g.requireReturnType("L3", "round", int.class, double.class);
            g.assertEquals(3, g.callAny("L3", "round", 2.5), "round(2.5)");
            g.assertEquals(2, g.callAny("L3", "round", 2.49), "round(2.49)");
            g.assertEquals(8, g.callAny("L3", "round", 7.8), "round(7.8)");
            g.assertEquals(0, g.callAny("L3", "round", 0.2), "round(0.2)");
        });

        g.test("pluralize adds an s", 1.25, () -> {
            g.requireReturnType("L3", "pluralize", String.class, String.class);
            g.assertEquals("robots", g.callAny("L3", "pluralize", "robot"), "pluralize(\"robot\")");
            g.assertEquals("Cats", g.callAny("L3", "pluralize", "Cat"), "pluralize(\"Cat\")");
            g.assertEquals("s", g.callAny("L3", "pluralize", ""), "pluralize(\"\")");
        });
    }
}
