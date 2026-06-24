package com.mcmazes.maze.generators;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates a Chartres-style unicursal labyrinth (single winding path, no dead ends).
 * Built from concentric rings with one entrance, using stone brick for walls.
 */
public class ChurchLabyrinthGenerator {

    public static void generate(ServerLevel level, BlockPos origin, Random rand) {
        int rings = 5;
        int ringSpacing = 3;
        int totalRadius = rings * ringSpacing + 4;

        BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState floor = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState path = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState ceiling = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();

        int wallHeight = 4;
        int cx = origin.getX();
        int y = origin.getY();
        int cz = origin.getZ();

        // Clear area and lay floor
        for (int x = -totalRadius - 2; x <= totalRadius + 2; x++) {
            for (int z = -totalRadius - 2; z <= totalRadius + 2; z++) {
                for (int h = 0; h <= wallHeight; h++) {
                    level.setBlock(new BlockPos(cx + x, y + h, cz + z), Blocks.AIR.defaultBlockState(), 3);
                }
                level.setBlock(new BlockPos(cx + x, y - 1, cz + z), floor, 3);
            }
        }

        // Draw concentric ring walls
        for (int r = 1; r <= rings; r++) {
            int radius = r * ringSpacing;
            drawCircleWall(level, cx, y, cz, radius, wallHeight, wall, r, rings, rand);
        }

        // Outer boundary circle
        drawSolidCircleWall(level, cx, y, cz, rings * ringSpacing + 3, wallHeight, wall);

        // Center altar
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(cx + dx, y, cz + dz), Blocks.GOLD_BLOCK.defaultBlockState(), 3);
                level.setBlock(new BlockPos(cx + dx, y + 1, cz + dz), Blocks.GOLD_BLOCK.defaultBlockState(), 3);
            }
        }
        level.setBlock(new BlockPos(cx, y + 2, cz), Blocks.BEACON.defaultBlockState(), 3);

        // Add torches along path
        for (int r = 1; r <= rings; r++) {
            int radius = r * ringSpacing - 1;
            placeTorchesOnRing(level, cx, y, cz, radius);
        }

        // Entrance path from south
        int entranceZ = rings * ringSpacing + 3;
        for (int ez = entranceZ; ez >= 0; ez--) {
            for (int h = 0; h <= wallHeight; h++) {
                level.setBlock(new BlockPos(cx, y + h, cz + ez), Blocks.AIR.defaultBlockState(), 3);
            }
            level.setBlock(new BlockPos(cx, y - 1, cz + ez), path, 3);
        }
    }

    private static void drawCircleWall(ServerLevel level, int cx, int y, int cz,
                                        int radius, int height, BlockState wall,
                                        int ringIdx, int totalRings, Random rand) {
        // Gap placement alternates quarter for each ring (classic labyrinth pattern)
        // Gaps at N, E, S, W alternating by ring
        int gapAngle = (ringIdx % 4) * 90;
        int gapWidth = 25; // degrees

        for (int angle = 0; angle < 360; angle++) {
            double rad = Math.toRadians(angle);
            int x = (int) Math.round(cx + radius * Math.cos(rad));
            int z = (int) Math.round(cz + radius * Math.sin(rad));

            boolean inGap = Math.abs(((angle - gapAngle + 360) % 360) - 0) < gapWidth ||
                            Math.abs(((angle - gapAngle + 360) % 360) - 360) < gapWidth;

            if (!inGap) {
                for (int h = 0; h < height; h++) {
                    level.setBlock(new BlockPos(x, y + h, z), wall, 3);
                }
            }
        }
    }

    private static void drawSolidCircleWall(ServerLevel level, int cx, int y, int cz,
                                             int radius, int height, BlockState wall) {
        for (int angle = 0; angle < 360; angle++) {
            double rad = Math.toRadians(angle);
            int x = (int) Math.round(cx + radius * Math.cos(rad));
            int z = (int) Math.round(cz + radius * Math.sin(rad));
            for (int h = 0; h < height; h++) {
                level.setBlock(new BlockPos(x, y + h, z), wall, 3);
            }
        }
        // Single entrance gap at south
        int entranceRadius = radius;
        for (int dz = 0; dz <= 3; dz++) {
            for (int h = 0; h < height; h++) {
                level.setBlock(new BlockPos(cx, y + h, cz + entranceRadius - dz), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void placeTorchesOnRing(ServerLevel level, int cx, int y, int cz, int radius) {
        int[] angles = {45, 135, 225, 315};
        for (int angle : angles) {
            double rad = Math.toRadians(angle);
            int x = (int) Math.round(cx + radius * Math.cos(rad));
            int z = (int) Math.round(cz + radius * Math.sin(rad));
            level.setBlock(new BlockPos(x, y + 1, z), Blocks.TORCH.defaultBlockState(), 3);
        }
    }
}
