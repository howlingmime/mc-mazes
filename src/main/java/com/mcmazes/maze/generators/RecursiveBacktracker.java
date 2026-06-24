package com.mcmazes.maze.generators;

import com.mcmazes.maze.MazeGrid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RecursiveBacktracker {

    public static MazeGrid generate(int width, int height, Random rand) {
        MazeGrid grid = new MazeGrid(width, height);
        carve(grid, 0, 0, rand);
        return grid;
    }

    private static void carve(MazeGrid grid, int x, int y, Random rand) {
        List<Integer> dirs = new ArrayList<>(List.of(MazeGrid.N, MazeGrid.S, MazeGrid.E, MazeGrid.W));
        Collections.shuffle(dirs, rand);

        for (int dir : dirs) {
            int nx = x + MazeGrid.dx[dirIndex(dir)];
            int ny = y + MazeGrid.dy[dirIndex(dir)];
            if (grid.inBounds(nx, ny) && grid.get(nx, ny) == (MazeGrid.N | MazeGrid.S | MazeGrid.E | MazeGrid.W)) {
                grid.carvePassage(x, y, nx, ny, dir);
                carve(grid, nx, ny, rand);
            }
        }
    }

    private static int dirIndex(int dir) {
        return switch (dir) {
            case MazeGrid.N -> 0;
            case MazeGrid.S -> 1;
            case MazeGrid.E -> 2;
            case MazeGrid.W -> 3;
            default -> 0;
        };
    }
}
