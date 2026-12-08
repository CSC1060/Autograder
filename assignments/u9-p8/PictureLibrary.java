// PictureLibrary.java (autograder version)
// Same methods as the PictureLibrary students use in Eclipse. Reading and
// writing real .pgm files still works. Paths that start with "mem:" read and
// write images kept in memory instead, which is how the autograder tests
// student code quickly without large image files.

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class PictureLibrary {

    // Maximum intensity
    public static final int MAXVAL = 255;

    /** In-memory images, by "mem:" name. Used by the autograder. */
    public static final Map<String, int[][]> MEMORY = new HashMap<>();

    // Image data
    private int[][] image;

    public int getHeight() {
        return image.length;
    }

    public int getWidth() {
        return image[0].length;
    }

    public int[][] getData() {
        return image;
    }

    public void setData(int[][] data) {
        image = data;
    }

    public void readPGM(String path) throws Exception {
        if (path.startsWith("mem:")) {
            int[][] stored = MEMORY.get(path);
            if (stored == null) throw new Exception("ERROR: cannot read .pgm file " + path);
            image = copy(stored);
            return;
        }
        int width;
        int height;
        int maxval;
        try {
            Scanner in = new Scanner(new File(path));
            String magic = in.next();
            if (!magic.equals("P2")) {
                in.close();
                throw new Exception("ERROR: cannot read .pgm file " + path);
            }
            width = in.nextInt();
            height = in.nextInt();
            maxval = in.nextInt();
            image = new int[height][width];
            for (int y = 0; y < height; y++)
                for (int x = 0; x < width; x++)
                    image[y][x] = in.nextInt();
            in.close();
        } catch (IOException e) {
            throw new Exception("ERROR: cannot read .pgm file " + path);
        }
        if (maxval != MAXVAL)
            for (int j = 0; j < height; j++)
                for (int i = 0; i < width; i++)
                    image[j][i] = (image[j][i] * MAXVAL) / maxval;
    }

    public void writePGM(String path) throws Exception {
        if (path.startsWith("mem:")) {
            MEMORY.put(path, image == null ? null : copy(image));
            return;
        }
        int height = getHeight();
        int width = getWidth();
        try {
            PrintStream output = new PrintStream(new FileOutputStream(path));
            output.println("P2");
            output.println(width + " " + height);
            output.println(MAXVAL);
            for (int row = 0; row < height; row++)
                for (int col = 0; col < width; col++)
                    output.println(image[row][col]);
            output.close();
        } catch (IOException e) {
            throw new Exception("ERROR: cannot write .pgm file " + path);
        }
    }

    private static int[][] copy(int[][] a) {
        int[][] c = new int[a.length][];
        for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
        return c;
    }
}
