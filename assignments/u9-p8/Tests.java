import java.util.Random;

/**
 * Unit 9, Project P8: Manipulating Images (Transforms.java implements ImageInterface)
 * PictureLibrary.java and ImageInterface.java are provided. Each test scrambles
 * a 500 x 328 image (the size of Cam.pgm), runs the student's method, and checks
 * that the original comes back. 25 points.
 */
public class Tests {

    static final int WIDTH = 500, HEIGHT = 328;

    static int[][] original() {
        Random r = new Random(1996);
        int[][] img = new int[HEIGHT][WIDTH];
        for (int row = 0; row < HEIGHT; row++)
            for (int col = 0; col < WIDTH; col++)
                img[row][col] = r.nextInt(256);
        img[0][0] = 115; // the example pixel from the instructions
        img[0][1] = 114;
        return img;
    }

    static int[][] copy(int[][] a) {
        int[][] c = new int[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
        return c;
    }

    // Each scramble is its own inverse, matching the instructions.
    static int decodePixel(int p) { return (15 - p / 16) * 16 + p % 16; }
    static int swapPixel(int p) { return ((p & 0b11) << 6) | (p & 0b00111100) | ((p & 0b11000000) >> 6); }

    static int[][] scrambled(String kind) {
        int[][] img = original();
        switch (kind) {
            case "decode":
                for (int[] row : img) for (int c = 0; c < WIDTH; c++) row[c] = decodePixel(row[c]);
                break;
            case "swap":
                for (int[] row : img) for (int c = 0; c < WIDTH; c++) row[c] = swapPixel(row[c]);
                break;
            case "mirror":
                for (int r = 0; r < HEIGHT / 2; r++) { int[] t = img[r]; img[r] = img[HEIGHT - 1 - r]; img[HEIGHT - 1 - r] = t; }
                break;
            case "exchange":
                for (int r = 10; r < 310; r++)
                    for (int c = 10; c < 160; c++) { int t = img[r][c]; img[r][c] = img[r][c + 300]; img[r][c + 300] = t; }
                break;
        }
        return img;
    }

    static Object load(Grader g, int[][] image) {
        PictureLibrary.MEMORY.put("mem:in.pgm", copy(image));
        Object t = g.newInstance("Transforms");
        g.call(t, "readImage", "mem:in.pgm");
        return t;
    }

    static void compare(Grader g, int[][] want, int[][] before, Object got, String what) {
        g.assertTrue(got instanceof int[][], what + ": imageData() should return the int[][] image.");
        int[][] a = (int[][]) got;
        g.assertTrue(a.length == HEIGHT && a[0].length == WIDTH,
                what + ": the image should still be " + HEIGHT + " rows by " + WIDTH + " columns.");
        int wrong = 0, firstR = -1, firstC = -1;
        for (int r = 0; r < HEIGHT; r++)
            for (int c = 0; c < WIDTH; c++)
                if (a[r][c] != want[r][c]) { if (wrong++ == 0) { firstR = r; firstC = c; } }
        if (wrong > 0) {
            g.fail(what + ": " + wrong + " of " + (HEIGHT * WIDTH) + " pixels are wrong.\nThe first is at row "
                    + firstR + ", column " + firstC + ": it was " + before[firstR][firstC] + " and should become "
                    + want[firstR][firstC] + ", but yours is " + a[firstR][firstC] + ".");
        }
    }

    static void restore(Grader g, String method) {
        int[][] scr = scrambled(method);
        Object t = load(g, scr);
        g.call(t, method);
        compare(g, original(), scr, g.call(t, "imageData"), "After " + method + "()");
    }

    public static void run(Grader g) {

        g.test("Transforms implements ImageInterface", 1, () -> {
            g.requireImplements("Transforms", "ImageInterface");
        });

        g.test("readImage and imageData", 3, () -> {
            int[][] img = original();
            Object t = load(g, img);
            compare(g, img, img, g.call(t, "imageData"), "After readImage");
        });

        g.test("imageData returns a copy", 2, () -> {
            Object t = load(g, original());
            int[][] a = (int[][]) g.call(t, "imageData");
            a[5][5] = (a[5][5] + 1) % 256;
            int[][] b = (int[][]) g.call(t, "imageData");
            g.assertTrue(a != b && b[5][5] != a[5][5],
                    "imageData() should return a copy of the image array, so changing what it returns doesn't change the image.");
        });

        g.test("writeImage saves the image", 2, () -> {
            Object t = load(g, original());
            PictureLibrary.MEMORY.remove("mem:out.pgm");
            g.call(t, "writeImage", "mem:out.pgm");
            g.assertTrue(PictureLibrary.MEMORY.get("mem:out.pgm") != null,
                    "writeImage should call setData with your image and then writePGM with the file name.");
            g.assertEquals(original(), PictureLibrary.MEMORY.get("mem:out.pgm"), "The written image");
        });

        g.test("decode restores the upper four bits (115 becomes 131)", 4, () -> restore(g, "decode"));
        g.test("swap exchanges the upper and lower two bits", 4, () -> restore(g, "swap"));
        g.test("mirror flips the image top to bottom", 4, () -> restore(g, "mirror"));
        g.test("exchange swaps the two 150 x 300 rectangles", 5, () -> restore(g, "exchange"));
    }
}
