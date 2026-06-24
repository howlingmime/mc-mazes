package com.mcmazes.maze;

import com.mcmazes.block.ModBlocks;
import com.mcmazes.maze.generators.RecursiveBacktracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

public class MazeBuilder {

    // Cell size in blocks (interior passable space + walls)
    private static final int CELL = 5;
    private static final int WALL_H = 5;

    public static void build(ServerLevel level, BlockPos origin, MazeType type, int gridW, int gridH, long seed) {
        Random rand = new Random(seed);

        switch (type) {
            case MINOTAUR  -> buildMinotaur(level, origin, gridW, gridH, rand);
            case EGYPTIAN  -> buildEgyptian(level, origin, gridW, gridH, rand);
            case CAVERN    -> buildCavern(level, origin, gridW, gridH, rand);
            case HEDGE     -> buildHedge(level, origin, gridW, gridH, rand);
            case CELTIC    -> buildCeltic(level, origin, gridW, gridH, rand);
            default        -> buildMinotaur(level, origin, gridW, gridH, rand);
        }
    }

    // ── Minotaur Labyrinth ────────────────────────────────────────────────────

    private static void buildMinotaur(ServerLevel level, BlockPos origin, int gw, int gh, Random rand) {
        MazeGrid grid = RecursiveBacktracker.generate(gw, gh, rand);
        BlockState wall   = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState floor  = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        BlockState roof   = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        BlockState pillar = Blocks.STONE_BRICK_WALL.defaultBlockState();

        placeGridMaze(level, origin, grid, gw, gh, wall, floor, roof, WALL_H, CELL);

        // Pillars at corridor intersections
        for (int cy = 0; cy < gh; cy++) {
            for (int cx = 0; cx < gw; cx++) {
                int wx = origin.getX() + cx * CELL;
                int wz = origin.getZ() + cy * CELL;
                for (int h = 0; h < WALL_H; h++) {
                    level.setBlock(new BlockPos(wx, origin.getY() + h, wz), pillar, 3);
                }
            }
        }

        // Teleporters: place pairs inside the maze
        List<int[]> cells = shuffledCells(gw, gh, rand);
        placeTeleporterPairs(level, origin, cells, 3, rand);

        // Boss room at center
        int bx = origin.getX() + (gw / 2) * CELL + 1;
        int bz = origin.getZ() + (gh / 2) * CELL + 1;
        carveRoom(level, origin.getY(), bx, bz, 3, 3, WALL_H,
                  Blocks.NETHER_BRICKS.defaultBlockState(),
                  Blocks.SOUL_SAND.defaultBlockState());
        level.setBlock(new BlockPos(bx + 1, origin.getY(), bz + 1), Blocks.SPAWNER.defaultBlockState(), 3);
    }

    // ── Egyptian Pyramid Maze ─────────────────────────────────────────────────

    private static void buildEgyptian(ServerLevel level, BlockPos origin, int gw, int gh, Random rand) {
        MazeGrid grid = RecursiveBacktracker.generate(gw, gh, rand);
        BlockState wall  = Blocks.SANDSTONE.defaultBlockState();
        BlockState floor = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        BlockState roof  = Blocks.CHISELED_SANDSTONE.defaultBlockState();

        placeGridMaze(level, origin, grid, gw, gh, wall, floor, roof, WALL_H, CELL);

        // Pyramid exterior shell
        int totalW = gw * CELL + 1;
        int totalH = gh * CELL + 1;
        int layers = Math.min(totalW, totalH) / 2;
        for (int layer = 0; layer < layers; layer++) {
            int py = origin.getY() + WALL_H + layer;
            for (int x = layer; x < totalW - layer; x++) {
                for (int z = layer; z < totalH - layer; z++) {
                    boolean edge = (x == layer || x == totalW - layer - 1 ||
                                   z == layer || z == totalH - layer - 1);
                    if (edge) {
                        level.setBlock(new BlockPos(origin.getX() + x, py, origin.getZ() + z),
                                Blocks.SANDSTONE.defaultBlockState(), 3);
                    }
                }
            }
        }

        // Sarcophagus in center
        int cx = origin.getX() + (gw / 2) * CELL + 2;
        int cz = origin.getZ() + (gh / 2) * CELL + 2;
        level.setBlock(new BlockPos(cx, origin.getY(), cz), Blocks.CHEST.defaultBlockState(), 3);

        // Teleporters
        List<int[]> cells = shuffledCells(gw, gh, rand);
        placeTeleporterPairs(level, origin, cells, 2, rand);

        // Hieroglyph-like decoration: place item frames with maps
        placeTorchRow(level, origin, gw, gh, CELL);
    }

    // ── Hedge Maze ────────────────────────────────────────────────────────────

    private static void buildHedge(ServerLevel level, BlockPos origin, int gw, int gh, Random rand) {
        MazeGrid grid = RecursiveBacktracker.generate(gw, gh, rand);
        BlockState hedge = Blocks.OAK_LEAVES.defaultBlockState();
        BlockState floor = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState trunk = Blocks.OAK_LOG.defaultBlockState();

        // No roof for hedge maze — open top
        placeGridMazeNoRoof(level, origin, grid, gw, gh, hedge, floor, WALL_H, CELL);

        // Trunk posts at corners
        for (int cy = 0; cy <= gh; cy++) {
            for (int cx2 = 0; cx2 <= gw; cx2++) {
                int wx = origin.getX() + cx2 * CELL;
                int wz = origin.getZ() + cy * CELL;
                for (int h = 0; h < WALL_H; h++) {
                    level.setBlock(new BlockPos(wx, origin.getY() + h, wz), trunk, 3);
                }
            }
        }

        // Flowers scattered on floor
        for (int cy = 0; cy < gh; cy++) {
            for (int cx2 = 0; cx2 < gw; cx2++) {
                if (rand.nextInt(4) == 0) {
                    int fx = origin.getX() + cx2 * CELL + 2;
                    int fz = origin.getZ() + cy * CELL + 2;
                    level.setBlock(new BlockPos(fx, origin.getY() + 1, fz),
                            Blocks.POPPY.defaultBlockState(), 3);
                }
            }
        }
    }

    // ── Cavern Maze ───────────────────────────────────────────────────────────

    private static void buildCavern(ServerLevel level, BlockPos origin, int gw, int gh, Random rand) {
        MazeGrid grid = RecursiveBacktracker.generate(gw, gh, rand);
        BlockState wall  = Blocks.DEEPSLATE.defaultBlockState();
        BlockState floor = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState roof  = Blocks.DEEPSLATE_TILES.defaultBlockState();

        placeGridMaze(level, origin, grid, gw, gh, wall, floor, roof, WALL_H, CELL);

        // Stalactites (pointed dripstone) hanging from ceiling
        int y = origin.getY();
        for (int cy = 0; cy < gh; cy++) {
            for (int cx2 = 0; cx2 < gw; cx2++) {
                if (rand.nextInt(3) == 0) {
                    int sx = origin.getX() + cx2 * CELL + 1 + rand.nextInt(3);
                    int sz = origin.getZ() + cy * CELL + 1 + rand.nextInt(3);
                    level.setBlock(new BlockPos(sx, y + WALL_H - 1, sz),
                            Blocks.POINTED_DRIPSTONE.defaultBlockState(), 3);
                }
            }
        }

        // Glowstone patches for light
        for (int cy = 0; cy < gh; cy++) {
            for (int cx2 = 0; cx2 < gw; cx2++) {
                if (rand.nextInt(5) == 0) {
                    int sx = origin.getX() + cx2 * CELL + 2;
                    int sz = origin.getZ() + cy * CELL + 2;
                    level.setBlock(new BlockPos(sx, y + WALL_H, sz),
                            Blocks.GLOWSTONE.defaultBlockState(), 3);
                }
            }
        }

        // Teleporters
        List<int[]> cells = shuffledCells(gw, gh, rand);
        placeTeleporterPairs(level, origin, cells, 4, rand);
    }

    // ── Celtic Knot Labyrinth ─────────────────────────────────────────────────

    private static void buildCeltic(ServerLevel level, BlockPos origin, int gw, int gh, Random rand) {
        // Celtic uses Prim's to create a more organic feel
        MazeGrid grid = generatePrims(gw, gh, rand);
        BlockState wall  = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState floor = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState roof  = Blocks.MOSS_BLOCK.defaultBlockState();

        placeGridMaze(level, origin, grid, gw, gh, wall, floor, roof, WALL_H, CELL);

        // Vines on walls
        for (int cy = 0; cy < gh; cy++) {
            for (int cx2 = 0; cx2 < gw; cx2++) {
                if (rand.nextInt(3) == 0) {
                    int vx = origin.getX() + cx2 * CELL + 1;
                    int vz = origin.getZ() + cy * CELL;
                    level.setBlock(new BlockPos(vx, origin.getY() + 1, vz),
                            Blocks.VINE.defaultBlockState(), 3);
                }
            }
        }
    }

    // ── Prim's Algorithm ──────────────────────────────────────────────────────

    private static MazeGrid generatePrims(int w, int h, Random rand) {
        MazeGrid grid = new MazeGrid(w, h);
        boolean[] visited = new boolean[w * h];
        List<int[]> frontier = new ArrayList<>();

        int sx = rand.nextInt(w), sy = rand.nextInt(h);
        visited[sy * w + sx] = true;
        addNeighbors(sx, sy, grid, visited, frontier);

        while (!frontier.isEmpty()) {
            int[] edge = frontier.remove(rand.nextInt(frontier.size()));
            int x1 = edge[0], y1 = edge[1], dir = edge[2];
            int x2 = x1 + MazeGrid.dx[dirIndex(dir)];
            int y2 = y1 + MazeGrid.dy[dirIndex(dir)];
            if (!visited[y2 * w + x2]) {
                grid.carvePassage(x1, y1, x2, y2, dir);
                visited[y2 * w + x2] = true;
                addNeighbors(x2, y2, grid, visited, frontier);
            }
        }
        return grid;
    }

    private static void addNeighbors(int x, int y, MazeGrid grid, boolean[] visited, List<int[]> frontier) {
        int w = grid.width;
        for (int i = 0; i < 4; i++) {
            int nx = x + MazeGrid.dx[i], ny = y + MazeGrid.dy[i];
            if (grid.inBounds(nx, ny) && !visited[ny * w + nx]) {
                frontier.add(new int[]{x, y, MazeGrid.dirs[i]});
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

    // ── Block Placement Helpers ───────────────────────────────────────────────

    private static void placeGridMaze(ServerLevel level, BlockPos origin,
                                       MazeGrid grid, int gw, int gh,
                                       BlockState wall, BlockState floor, BlockState roof,
                                       int wallH, int cell) {
        int ox = origin.getX(), oy = origin.getY(), oz = origin.getZ();
        int totalW = gw * cell + 1;
        int totalD = gh * cell + 1;

        // Clear space
        for (int x = 0; x < totalW; x++) {
            for (int z = 0; z < totalD; z++) {
                level.setBlock(new BlockPos(ox + x, oy - 1, oz + z), floor, 3);
                for (int h = 0; h <= wallH; h++) {
                    level.setBlock(new BlockPos(ox + x, oy + h, oz + z), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // Place walls based on grid
        for (int cy = 0; cy < gh; cy++) {
            for (int cx = 0; cx < gw; cx++) {
                int wx = ox + cx * cell;
                int wz = oz + cy * cell;

                // North wall
                if (grid.hasWall(cx, cy, MazeGrid.N)) {
                    for (int dx = 0; dx < cell; dx++) {
                        for (int h = 0; h < wallH; h++) {
                            level.setBlock(new BlockPos(wx + dx, oy + h, wz), wall, 3);
                        }
                    }
                }
                // West wall
                if (grid.hasWall(cx, cy, MazeGrid.W)) {
                    for (int dz = 0; dz < cell; dz++) {
                        for (int h = 0; h < wallH; h++) {
                            level.setBlock(new BlockPos(wx, oy + h, wz + dz), wall, 3);
                        }
                    }
                }
            }
        }

        // East boundary
        int ex = ox + gw * cell;
        for (int cy = 0; cy <= gh; cy++) {
            for (int dz = 0; dz < cell; dz++) {
                for (int h = 0; h < wallH; h++) {
                    level.setBlock(new BlockPos(ex, oy + h, oz + cy * cell + dz), wall, 3);
                }
            }
        }
        // South boundary
        int sz2 = oz + gh * cell;
        for (int cx = 0; cx <= gw; cx++) {
            for (int dx = 0; dx < cell; dx++) {
                for (int h = 0; h < wallH; h++) {
                    level.setBlock(new BlockPos(ox + cx * cell + dx, oy + h, sz2), wall, 3);
                }
            }
        }

        // Roof
        for (int x = 0; x < totalW; x++) {
            for (int z = 0; z < totalD; z++) {
                level.setBlock(new BlockPos(ox + x, oy + wallH, oz + z), roof, 3);
            }
        }

        // Entrance: remove north wall of (0,0)
        for (int dx = 1; dx < cell; dx++) {
            for (int h = 0; h < wallH; h++) {
                level.setBlock(new BlockPos(ox + dx, oy + h, oz), Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Exit: remove south wall of (gw-1, gh-1)
        int exitX = ox + (gw - 1) * cell;
        int exitZ = oz + gh * cell;
        for (int dx = 1; dx < cell; dx++) {
            for (int h = 0; h < wallH; h++) {
                level.setBlock(new BlockPos(exitX + dx, oy + h, exitZ), Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Wall torches every few cells
        placeTorchRow(level, origin, gw, gh, cell);
    }

    private static void placeGridMazeNoRoof(ServerLevel level, BlockPos origin,
                                             MazeGrid grid, int gw, int gh,
                                             BlockState wall, BlockState floor,
                                             int wallH, int cell) {
        // Delegate but pass AIR as roof
        int ox = origin.getX(), oy = origin.getY(), oz = origin.getZ();
        int totalW = gw * cell + 1;
        int totalD = gh * cell + 1;

        for (int x = 0; x < totalW; x++) {
            for (int z = 0; z < totalD; z++) {
                level.setBlock(new BlockPos(ox + x, oy - 1, oz + z), floor, 3);
                for (int h = 0; h < wallH + 2; h++) {
                    level.setBlock(new BlockPos(ox + x, oy + h, oz + z), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        for (int cy = 0; cy < gh; cy++) {
            for (int cx = 0; cx < gw; cx++) {
                int wx = ox + cx * cell;
                int wz = oz + cy * cell;
                if (grid.hasWall(cx, cy, MazeGrid.N)) {
                    for (int dx = 0; dx < cell; dx++) {
                        for (int h = 0; h < wallH; h++) {
                            level.setBlock(new BlockPos(wx + dx, oy + h, wz), wall, 3);
                        }
                    }
                }
                if (grid.hasWall(cx, cy, MazeGrid.W)) {
                    for (int dz = 0; dz < cell; dz++) {
                        for (int h = 0; h < wallH; h++) {
                            level.setBlock(new BlockPos(wx, oy + h, wz + dz), wall, 3);
                        }
                    }
                }
            }
        }

        int ex = ox + gw * cell;
        for (int cy = 0; cy <= gh; cy++) {
            for (int dz = 0; dz < cell; dz++) {
                for (int h = 0; h < wallH; h++) {
                    level.setBlock(new BlockPos(ex, oy + h, oz + cy * cell + dz), wall, 3);
                }
            }
        }
        int sz2 = oz + gh * cell;
        for (int cx = 0; cx <= gw; cx++) {
            for (int dx = 0; dx < cell; dx++) {
                for (int h = 0; h < wallH; h++) {
                    level.setBlock(new BlockPos(ox + cx * cell + dx, oy + h, sz2), wall, 3);
                }
            }
        }

        // Entrance
        for (int dx = 1; dx < cell; dx++) {
            for (int h = 0; h < wallH; h++) {
                level.setBlock(new BlockPos(ox + dx, oy + h, oz), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void carveRoom(ServerLevel level, int y, int rx, int rz,
                                   int w, int d, int h,
                                   BlockState wall, BlockState floor) {
        for (int x = -1; x <= w; x++) {
            for (int z = -1; z <= d; z++) {
                boolean edge = (x == -1 || x == w || z == -1 || z == d);
                for (int dh = -1; dh <= h; dh++) {
                    BlockPos p = new BlockPos(rx + x, y + dh, rz + z);
                    if (dh == -1) level.setBlock(p, floor, 3);
                    else if (dh == h || edge) level.setBlock(p, wall, 3);
                    else level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void placeTorchRow(ServerLevel level, BlockPos origin, int gw, int gh, int cell) {
        int ox = origin.getX(), oy = origin.getY(), oz = origin.getZ();
        for (int cy = 0; cy < gh; cy++) {
            for (int cx = 0; cx < gw; cx++) {
                // Place torch on south face of north wall every other cell
                if ((cx + cy) % 2 == 0) {
                    int wx = ox + cx * cell + 1;
                    int wz = oz + cy * cell + 1;
                    level.setBlock(new BlockPos(wx, oy + 2, wz), Blocks.WALL_TORCH.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void placeTeleporterPairs(ServerLevel level, BlockPos origin,
                                              List<int[]> cells, int pairs, Random rand) {
        int cell = CELL;
        int used = 0;
        for (int i = 0; i + 1 < cells.size() && used < pairs; i += 2) {
            int[] c1 = cells.get(i);
            int[] c2 = cells.get(i + 1);

            BlockPos p1 = new BlockPos(
                    origin.getX() + c1[0] * cell + 2,
                    origin.getY(),
                    origin.getZ() + c1[1] * cell + 2);
            BlockPos p2 = new BlockPos(
                    origin.getX() + c2[0] * cell + 2,
                    origin.getY(),
                    origin.getZ() + c2[1] * cell + 2);

            level.setBlock(p1, ModBlocks.TELEPORTER.get().defaultBlockState(), 3);
            level.setBlock(p2, ModBlocks.TELEPORTER.get().defaultBlockState(), 3);

            // Store link in block entity
            var be1 = level.getBlockEntity(p1);
            var be2 = level.getBlockEntity(p2);
            if (be1 instanceof com.mcmazes.block.entity.TeleporterBlockEntity t1 &&
                be2 instanceof com.mcmazes.block.entity.TeleporterBlockEntity t2) {
                t1.setDestination(p2);
                t2.setDestination(p1);
            }

            // Mark with end rod above
            level.setBlock(p1.above(), Blocks.END_ROD.defaultBlockState(), 3);
            level.setBlock(p2.above(), Blocks.END_ROD.defaultBlockState(), 3);

            used++;
        }
    }

    private static List<int[]> shuffledCells(int gw, int gh, Random rand) {
        List<int[]> list = new ArrayList<>();
        for (int cy = 0; cy < gh; cy++) {
            for (int cx = 0; cx < gw; cx++) {
                list.add(new int[]{cx, cy});
            }
        }
        Collections.shuffle(list, rand);
        return list;
    }
}
