// Maze.java (autograder version)
// Same methods as the Maze class students use in Eclipse, but with no window
// and no delay. It records every move so the tests can check the exact path.
// The maze files are built in, so new Maze("Maze1.txt") works without files.

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Maze {

    /** Thrown when the Falcon reaches Leia. Ends the program like System.exit did. */
    public static class FoundLeia extends Error {
        public FoundLeia() { super("The Falcon found Leia, congratulations!"); }
    }

    /** Thrown when the Falcon tries to leave the maze. */
    public static class WentOutside extends Error {
        public WentOutside(int row, int col) {
            super("The Falcon went outside the maze (tried to move to row " + row + ", column " + col + ").");
        }
    }

    /** Thrown when the Falcon keeps trying to fly into the same Tie-Fighter. */
    public static class StuckAtTieFighter extends Error {
        public StuckAtTieFighter(int row, int col) {
            super("The Falcon kept trying to move into the Tie-Fighter at row " + row + ", column " + col
                    + ". When a move returns false, do a Solo Special to get around it.");
        }
    }

    /** Thrown after far too many moves, which means the code is going in circles. */
    public static class TooManyMoves extends Error {
        public TooManyMoves() { super("The Falcon made over 5000 moves without finding Leia."); }
    }

    public static final Map<String, String> MAZES = new HashMap<>();
    static {
        MAZES.put("Maze1.txt", "6 5 F----L --T--- ----T- -T---- ---T--");
        MAZES.put("Maze2.txt", "6 5 F----- --T--L ----T- -T---- ---T--");
        MAZES.put("Maze3.txt", "6 5 F----- -L---- ----T- -T---- ---T--");
        MAZES.put("Maze4.txt", "6 5 F----- ------ ------ ------ -----L");
        MAZES.put("Maze5.txt", "8 5 F--T---L -------- -------- -------- --------");
        MAZES.put("Maze6.txt", "8 5 F------- -L--T--- -------- -------- --------");
        MAZES.put("HardMaze.txt", "10 10 F----T---- --T------- -------T-- --T--T---- -------T-- "
                + "----T----- --T---T--- ----T----- --T----T-- L---------");
    }

    /** Every successful move, as "row,col". Reset by each new Maze. */
    public static List<String> moves = new ArrayList<>();
    /** How the last run ended: "found", "outside", "too many", or "" if it just stopped. */
    public static String outcome = "";

    private char[][] mazeData;
    private int mazeWidth;
    private int mazeHeight;
    private int currRow;
    private int currCol;
    private int blockedTries;

    public Maze(String fileName) {
        String name = fileName.replace('\\', '/');
        if (name.contains("/")) name = name.substring(name.lastIndexOf('/') + 1);
        String text = MAZES.get(name);
        if (text == null) throw new IllegalArgumentException("Cannot read maze: " + fileName);
        String[] parts = text.trim().split("\\s+");
        mazeWidth = Integer.parseInt(parts[0]);
        mazeHeight = Integer.parseInt(parts[1]);
        mazeData = new char[mazeHeight][mazeWidth];
        for (int row = 0; row < mazeHeight; row++) {
            for (int col = 0; col < mazeWidth; col++) {
                mazeData[row][col] = parts[2 + row].charAt(col);
                if (mazeData[row][col] == 'F') {
                    currRow = row;
                    currCol = col;
                }
            }
        }
        moves = new ArrayList<>();
        outcome = "";
    }

    public int getWidth() { return mazeWidth; }
    public int getHeight() { return mazeHeight; }
    public int getRow() { return currRow; }
    public int getColumn() { return currCol; }

    public boolean moveRight() { return makeMove(currRow, currCol + 1); }
    public boolean moveLeft() { return makeMove(currRow, currCol - 1); }
    public boolean moveUp() { return makeMove(currRow - 1, currCol); }
    public boolean moveDown() { return makeMove(currRow + 1, currCol); }

    private boolean makeMove(int row, int col) {
        if (row < 0 || row >= mazeHeight || col < 0 || col >= mazeWidth) {
            outcome = "outside";
            throw new WentOutside(row, col);
        }
        if (mazeData[row][col] == 'T') {
            if (++blockedTries > 1000) {
                outcome = "stuck";
                throw new StuckAtTieFighter(row, col);
            }
            return false;
        }
        blockedTries = 0;
        currRow = row;
        currCol = col;
        moves.add(row + "," + col);
        System.err.println("Moved to row " + row + ", column " + col);
        if (moves.size() > 5000) {
            outcome = "too many";
            throw new TooManyMoves();
        }
        if (mazeData[row][col] == 'L') {
            outcome = "found";
            throw new FoundLeia();
        }
        return true;
    }
}
