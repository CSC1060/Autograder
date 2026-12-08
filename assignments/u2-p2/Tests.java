import java.util.Random;

/**
 * Unit 2, Project P2: Strange Formulas Methods (P2.java implements P2IF)
 * P2IF.java is provided. Mirrors the provided Tester_P2.java, plus the program's
 * output. 25 points.
 */
public class Tests {

    static double rnd(Random r) {
        return (r.nextInt(1000) + 1) / 10.0;
    }

    public static void run(Grader g) {

        g.test("P2 implements P2IF", 2, () -> {
            g.requireImplements("P2", "P2IF");
        });

        g.test("hbu(5.0, 2.0) returns 10.0", 3, () -> {
            Object p = g.newInstance("P2");
            g.assertClose(10.0, g.call(p, "hbu", 5.0, 2.0), 1e-9, "hbu(5.0, 2.0)");
        });

        g.test("hbu is correct for 1000 random inputs", 5, () -> {
            Object p = g.newInstance("P2");
            Random r = new Random(1060);
            int right = 0;
            String firstWrong = null;
            for (int i = 0; i < 1000; i++) {
                double alpha = rnd(r), ounces = rnd(r);
                Object got = g.call(p, "hbu", alpha, ounces);
                if (got instanceof Double && (Double) got == alpha * ounces) right++;
                else if (firstWrong == null) firstWrong = "hbu(" + alpha + ", " + ounces + ") should be "
                        + (alpha * ounces) + " but was " + got;
            }
            g.partialCredit(right / 1000.0);
            if (right < 1000) g.fail(right + "/1000 correct. For example:\n" + firstWrong);
        });

        g.test("srm(1.0, 80.0, 5.0) returns 9.5", 3, () -> {
            Object p = g.newInstance("P2");
            g.assertClose(9.5, g.call(p, "srm", 1.0, 80.0, 5.0), 1e-9, "srm(1.0, 80.0, 5.0)");
        });

        g.test("srm is correct for 1000 random inputs", 5, () -> {
            Object p = g.newInstance("P2");
            Random r = new Random(2060);
            int right = 0;
            String firstWrong = null;
            for (int i = 0; i < 1000; i++) {
                double w = rnd(r), l = rnd(r), v = rnd(r);
                double expected = (0.3 * w * l / v) + 4.7;
                Object got = g.call(p, "srm", w, l, v);
                if (got instanceof Double && Math.abs((Double) got - expected) < 1e-9) right++;
                else if (firstWrong == null) firstWrong = "srm(" + w + ", " + l + ", " + v + ") should be "
                        + expected + " but was " + got;
            }
            g.partialCredit(right / 1000.0);
            if (right < 1000) g.fail(right + "/1000 correct. For example:\n" + firstWrong);
        });

        g.test("Program prints the HBUs and SRM for the sample input", 5, () -> {
            String out = g.runMain("P2", "5.0\n2.0\n1.0\n80.0\n5.0\n");
            g.assertOutputContains("Alpha Acid? ", out);
            g.assertOutputContains("Ounces? ", out);
            g.assertOutputContains("The HBUs are 10.00.", out);
            g.assertOutputContains("Weight? ", out);
            g.assertOutputContains("Lovibond? ", out);
            g.assertOutputContains("Volume? ", out);
            g.assertOutputContains("The SRM value is 9.5000.", out);
        });

        g.test("main calls the hbu and srm methods", 2, () -> {
            String code = g.codeOnly("P2.java");
            int mainAt = code.indexOf("void main");
            g.assertTrue(mainAt >= 0, "P2 needs a main method.");
            String main = code.substring(mainAt);
            g.assertTrue(main.matches("(?s).*\\bhbu\\s*\\(.*") && main.matches("(?s).*\\bsrm\\s*\\(.*"),
                    "Move the calculations into hbu and srm, then call those methods from main.");
        });
    }
}
