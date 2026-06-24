package com.mcmazes.maze;

/**
 * Represents a 2D grid of cells. Each cell stores wall bits: N=1, S=2, E=4, W=8.
 * A wall bit set means the wall exists (passage not carved).
 */
public class MazeGrid {
    public static final int N = 1, S = 2, E = 4, W = 8;
    public static final int OPPOSITE_N = S, OPPOSITE_S = N, OPPOSITE_E = W, OPPOSITE_W = E;

    public final int width;
    public final int height;
    private final int[] cells;

    public MazeGrid(int width, int height) {
        this.width = width;
        this.height = height;
        this.cells = new int[width * height];
        // Start with all walls
        for (int i = 0; i < cells.length; i++) cells[i] = N | S | E | W;
    }

    public int get(int x, int y) {
        return cells[y * width + x];
    }

    public void removeWall(int x, int y, int wall) {
        cells[y * width + x] &= ~wall;
    }

    public boolean hasWall(int x, int y, int wall) {
        return (cells[y * width + x] & wall) != 0;
    }

    public void set(int x, int y, int value) {
        cells[y * width + x] = value;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public void carvePassage(int x1, int y1, int x2, int y2, int dir) {
        removeWall(x1, y1, dir);
        int opp = opposite(dir);
        removeWall(x2, y2, opp);
    }

    public static int opposite(int dir) {
        return switch (dir) {
            case N -> S;
            case S -> N;
            case E -> W;
            case W -> E;
            default -> 0;
        };
    }

    public static int[] dx = {0, 0, 1, -1};
    public static int[] dy = {-1, 1, 0, 0};
    public static int[] dirs = {N, S, E, W};
}
