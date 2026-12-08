import java.util.ArrayList;
import java.util.List;

/**
 * Unit 5, Project P4: Maze Navigation (MazeNavigator.java)
 * Maze.java (a version with no window or delay) is provided. Each test runs the
 * student's main with one maze file and checks the Falcon took the exact path
 * the algorithm specifies, including Solo Specials. 25 points.
 */
public class Tests {

    /** The path the algorithm in the instructions produces, as "row,col" moves. */
    static List<String> expectedPath(String mazeName) {
        String[] parts = Maze.MAZES.get(mazeName).trim().split("\\s+");
        int w = Integer.parseInt(parts[0]), h = Integer.parseInt(parts[1]);
        char[][] grid = new char[h][w];
        for (int r = 0; r < h; r++) grid[r] = parts[2 + r].toCharArray();
        Sim s = new Sim(grid);
        try {
            while (s.row < h) {
                if (s.row % 2 == 0) {
                    while (s.col < w - 1) {
                        if (!s.move(0, 1)) { s.move(1, 0); s.move(0, 1); s.move(0, 1); s.move(-1, 0); }
                    }
                } else {
                    while (s.col > 0) {
                        if (!s.move(0, -1)) { s.move(1, 0); s.move(0, -1); s.move(0, -1); s.move(-1, 0); }
                    }
                }
                s.move(1, 0);
            }
        } catch (RuntimeException done) {
            // Found Leia (or the maze can't be solved, which none of these are).
        }
        return s.path;
    }

    static class Sim {
        char[][] grid;
        int row = 0, col = 0;
        List<String> path = new ArrayList<>();
        Sim(char[][] grid) { this.grid = grid; }
        boolean move(int dr, int dc) {
            int r = row + dr, c = col + dc;
            if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length) throw new RuntimeException("outside");
            if (grid[r][c] == 'T') return false;
            row = r; col = c;
            path.add(r + "," + c);
            if (grid[r][c] == 'L' || path.size() > 5000) throw new RuntimeException("done");
            return true;
        }
    }

    static String show(String move) {
        String[] rc = move.split(",");
        return "row " + rc[0] + ", column " + rc[1];
    }

    static void runMaze(Grader g, String mazeName) {
        String problem = null;
        try {
            g.runMain("MazeNavigator", "", mazeName);
        } catch (Grader.StudentException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Maze.WentOutside || cause instanceof Maze.TooManyMoves
                    || cause instanceof Maze.StuckAtTieFighter) {
                problem = cause.getMessage();
            } else if (!(cause instanceof Maze.FoundLeia)) {
                throw e;
            }
        }

        List<String> want = expectedPath(mazeName);
        List<String> got = Maze.moves;
        for (int i = 0; i < want.size(); i++) {
            if (i >= got.size()) {
                g.fail("Your Falcon stopped after " + got.size() + " moves, at " +
                        (got.isEmpty() ? "the start" : show(got.get(got.size() - 1))) + ".\n"
                        + "Next it should have moved to " + show(want.get(i)) + "."
                        + (problem != null ? "\n" + problem : ""));
            }
            if (!got.get(i).equals(want.get(i))) {
                g.fail("Move " + (i + 1) + " went to " + show(got.get(i)) + ", but the algorithm moves to "
                        + show(want.get(i)) + "."
                        + (i > 0 ? "\nThe move before was to " + show(want.get(i - 1)) + "." : "")
                        + (problem != null ? "\n" + problem : ""));
            }
        }
        g.assertTrue("found".equals(Maze.outcome),
                problem != null ? problem : "The Falcon followed the path but never reached Leia.");
    }

    public static void run(Grader g) {
        g.test("Maze1.txt: Leia on the top row", 3, () -> runMaze(g, "Maze1.txt"));
        g.test("Maze2.txt: Leia on row 1 (moving right to left)", 3, () -> runMaze(g, "Maze2.txt"));
        g.test("Maze3.txt: Leia on row 1, near the left", 3, () -> runMaze(g, "Maze3.txt"));
        g.test("Maze4.txt: Leia in the bottom corner, no Tie-Fighters", 3, () -> runMaze(g, "Maze4.txt"));
        g.test("Maze5.txt: a Solo Special moving right", 4, () -> runMaze(g, "Maze5.txt"));
        g.test("Maze6.txt: a Solo Special and Leia on row 1", 4, () -> runMaze(g, "Maze6.txt"));
        g.test("HardMaze.txt: 10 by 10 with many Tie-Fighters", 5, () -> runMaze(g, "HardMaze.txt"));
    }
}
