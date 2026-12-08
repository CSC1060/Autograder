/**
 * Unit 9, Lab 15/16: Image Processing (Image.java implements RecitationInterface)
 * PictureLibrary.java and RecitationInterface.java are provided. Images are
 * loaded from memory ("mem:" paths) so no .pgm files are needed. 5 points.
 */
public class Tests {

    static final int[][] SAMPLE = {
        {0, 10, 16, 100, 127},
        {128, 129, 200, 239, 240},
        {250, 255, 64, 32, 15},
        {17, 140, 1, 254, 128},
    };

    static int[][] copy(int[][] a) {
        int[][] c = new int[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
        return c;
    }

    static Object load(Grader g) {
        PictureLibrary.MEMORY.put("mem:sample.pgm", copy(SAMPLE));
        Object img = g.newInstance("Image");
        g.call(img, "readImage", "mem:sample.pgm");
        return img;
    }

    static void compare(Grader g, int[][] want, Object got, String what) {
        g.assertTrue(got instanceof int[][], what + ": imageData() should return the int[][] image.");
        int[][] a = (int[][]) got;
        g.assertTrue(a.length == want.length && a[0].length == want[0].length,
                what + ": the image should be " + want.length + " rows by " + want[0].length + " columns.");
        for (int r = 0; r < want.length; r++)
            for (int c = 0; c < want[0].length; c++)
                if (a[r][c] != want[r][c])
                    g.fail(what + ": at row " + r + ", column " + c + " the pixel was " + SAMPLE[r][c]
                            + ", so it should become " + want[r][c] + ", but yours is " + a[r][c] + ".");
    }

    public static void run(Grader g) {

        g.test("Image implements RecitationInterface", 0.5, () -> {
            g.requireImplements("Image", "RecitationInterface");
        });

        g.test("readImage and imageData", 1, () -> {
            compare(g, SAMPLE, g.call(load(g), "imageData"), "After readImage");
        });

        g.test("writeImage saves the image", 0.5, () -> {
            Object img = load(g);
            PictureLibrary.MEMORY.remove("mem:out.pgm");
            g.call(img, "writeImage", "mem:out.pgm");
            g.assertTrue(PictureLibrary.MEMORY.get("mem:out.pgm") != null,
                    "writeImage should call setData and then writePGM with the file name.");
            g.assertEquals(SAMPLE, PictureLibrary.MEMORY.get("mem:out.pgm"), "The written image");
        });

        g.test("negateImage subtracts each pixel from MAXVAL", 1, () -> {
            Object img = load(g);
            g.call(img, "negateImage");
            int[][] want = copy(SAMPLE);
            for (int[] row : want) for (int c = 0; c < row.length; c++) row[c] = 255 - row[c];
            compare(g, want, g.call(img, "imageData"), "After negateImage");
        });

        g.test("increaseContrast, clamped to 0 and 255", 1, () -> {
            Object img = load(g);
            g.call(img, "increaseContrast");
            int[][] want = copy(SAMPLE);
            for (int[] row : want)
                for (int c = 0; c < row.length; c++)
                    row[c] = row[c] <= 127 ? Math.max(0, row[c] - 16) : Math.min(255, row[c] + 16);
            compare(g, want, g.call(img, "imageData"), "After increaseContrast");
        });

        g.test("decreaseContrast", 1, () -> {
            Object img = load(g);
            g.call(img, "decreaseContrast");
            int[][] want = copy(SAMPLE);
            for (int[] row : want)
                for (int c = 0; c < row.length; c++)
                    row[c] = row[c] <= 127 ? row[c] + 16 : row[c] - 16;
            compare(g, want, g.call(img, "imageData"), "After decreaseContrast");
        });
    }
}
