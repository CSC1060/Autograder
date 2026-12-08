/**
 * Unit 7, Project P9: Point Cloud (Point.java and Cloud.java)
 * Uses the method names in the starter files (euclidDist, centerP, ...). 25 points.
 */
public class Tests {

    static Object pt(Grader g, double x, double y) {
        return g.newInstance("Point", x, y);
    }

    static Object cloud(Grader g, double[][] coords) {
        Object c = g.newInstance("Cloud");
        for (double[] p : coords) g.call(c, "addPoint", pt(g, p[0], p[1]));
        return c;
    }

    static final double[][] DIAMOND = {{3, 1}, {2, 2}, {4, 2}, {3, 3}};

    public static void run(Grader g) {

        // ---------------- Point ----------------

        g.test("Point(x, y), getX, and getY", 2, () -> {
            Object p = pt(g, 3.5, -2.0);
            g.assertEquals(3.5, g.call(p, "getX"), "getX()");
            g.assertEquals(-2.0, g.call(p, "getY"), "getY()");
            g.assertEquals("(3.5,-2.0)", String.valueOf(p), "toString()");
        });

        g.test("Point() is the origin", 1, () -> {
            Object p = g.newInstance("Point");
            g.assertEquals("(0.0,0.0)", String.valueOf(p), "new Point()");
            g.assertTrue(g.codeOnly("Point.java").replaceAll("\\s", "").contains("this(0"),
                    "Point() should call the Point(x, y) constructor using this(...).");
        });

        g.test("equals uses EPSILON", 2, () -> {
            Object a = pt(g, 3.0000001, 3.9999999);
            Object b = pt(g, 3.0, 4.0);
            g.assertEquals(true, g.call(a, "equals", b), "(3.0000001,3.9999999) equals (3.0,4.0)");
            g.assertEquals(false, g.call(b, "equals", pt(g, 3.0, 4.001)), "(3.0,4.0) does not equal (3.0,4.001)");
            g.assertEquals(false, g.call(b, "equals", pt(g, 3.1, 4.0)), "(3.0,4.0) does not equal (3.1,4.0)");
        });

        g.test("euclidDist", 2, () -> {
            Object origin = g.newInstance("Point");
            g.assertClose(4.0, g.call(origin, "euclidDist", pt(g, 0, 4)), 1e-9, "origin to (0,4)");
            g.assertClose(5.0, g.call(pt(g, 3, 4), "euclidDist", origin), 1e-9, "(3,4) to origin");
            g.assertClose(13.0, g.call(pt(g, 0, 5), "euclidDist", pt(g, 12, 0)), 1e-9, "(0,5) to (12,0)");
        });

        // ---------------- Cloud ----------------

        g.test("isEmpty and size", 2, () -> {
            Object c = g.newInstance("Cloud");
            g.assertEquals(true, g.call(c, "isEmpty"), "A new cloud should be empty");
            g.assertEquals(0, g.call(c, "size"), "A new cloud has size 0");
            c = cloud(g, DIAMOND);
            g.assertEquals(false, g.call(c, "isEmpty"), "isEmpty() after adding 4 points");
            g.assertEquals(4, g.call(c, "size"), "size() after adding 4 points");
        });

        g.test("addPoint adds to the end and skips duplicates", 2, () -> {
            Object c = cloud(g, DIAMOND);
            g.assertEquals("[(3.0,1.0), (2.0,2.0), (4.0,2.0), (3.0,3.0)]", String.valueOf(c), "The cloud after adding 4 points");
            g.call(c, "addPoint", pt(g, 2.0000001, 2.0));
            g.assertEquals(4, g.call(c, "size"), "Adding a point that's already there (within EPSILON) shouldn't change the size");
        });

        g.test("hasPoint", 2, () -> {
            Object c = cloud(g, DIAMOND);
            g.assertEquals(false, g.call(c, "hasPoint", pt(g, 7, 7)), "hasPoint((7,7))");
            g.assertEquals(true, g.call(c, "hasPoint", pt(g, 4, 2)), "hasPoint((4,2))");
        });

        g.test("extremes: left, right, top, bottom", 3, () -> {
            g.assertEquals(null, g.call(g.newInstance("Cloud"), "extremes"), "extremes() of an empty cloud");
            g.assertEquals(new double[] {2.0, 4.0, 3.0, 1.0}, g.call(cloud(g, DIAMOND), "extremes"),
                    "extremes() of [(3,1), (2,2), (4,2), (3,3)]");
            g.assertEquals(new double[] {0.0, 2.0, 1.0, -1.0},
                    g.call(cloud(g, new double[][] {{0, 0}, {1, 1}, {2, 0}, {1, -1}}), "extremes"),
                    "extremes() of [(0,0), (1,1), (2,0), (1,-1)]");
        });

        g.test("centerP", 2, () -> {
            g.assertEquals(null, g.call(g.newInstance("Cloud"), "centerP"), "centerP() of an empty cloud");
            g.assertEquals("(3.0,2.0)", String.valueOf(g.call(cloud(g, DIAMOND), "centerP")), "centerP() of the diamond");
            g.assertEquals("(1.5,2.5)", String.valueOf(g.call(cloud(g, new double[][] {{0, 0}, {3, 5}}), "centerP")),
                    "centerP() of [(0,0), (3,5)]");
        });

        g.test("minDist", 3, () -> {
            g.assertClose(0.0, g.call(g.newInstance("Cloud"), "minDist"), 1e-9, "minDist() of an empty cloud");
            g.assertClose(0.0, g.call(cloud(g, new double[][] {{0, 0}}), "minDist"), 1e-9, "minDist() with one point");
            g.assertClose(Math.sqrt(2), g.call(cloud(g, DIAMOND), "minDist"), 1e-9, "minDist() of the diamond");
            g.assertClose(0.5, g.call(cloud(g, new double[][] {{0, 0}, {10, 10}, {10, 10.5}, {5, 0}}), "minDist"), 1e-9,
                    "minDist() when the closest pair is the last two points checked");
        });

        g.test("crop to a rectangle", 2, () -> {
            Object c = cloud(g, new double[][] {{0, 0}, {1, 1}, {2, 2}, {0.5, 0.25}, {-1, 0.5}, {1, 0}});
            g.call(c, "crop", pt(g, 1, 1), pt(g, 0, 0));
            g.assertEquals("[(0.0,0.0), (1.0,1.0), (0.5,0.25), (1.0,0.0)]", String.valueOf(c),
                    "After crop((1,1), (0,0)), only points in that square should remain, in order");
        });

        g.test("crop to a line or a single point", 2, () -> {
            Object c = cloud(g, new double[][] {{0, 0}, {0, 1}, {0, 0.5}, {0.5, 0.5}, {0, 2}});
            g.call(c, "crop", pt(g, 0, 0), pt(g, 0, 1));
            g.assertEquals("[(0.0,0.0), (0.0,1.0), (0.0,0.5)]", String.valueOf(c),
                    "After crop((0,0), (0,1)), only points on that line segment should remain");
            Object d = cloud(g, DIAMOND);
            g.call(d, "crop", pt(g, 4, 2), pt(g, 4, 2));
            g.assertEquals("[(4.0,2.0)]", String.valueOf(d), "crop((4,2), (4,2)) should leave only (4,2)");
        });
    }
}
