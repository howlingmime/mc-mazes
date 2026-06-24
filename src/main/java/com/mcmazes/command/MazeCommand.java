package com.mcmazes.command;

import com.mcmazes.maze.MazeBuilder;
import com.mcmazes.maze.MazeType;
import com.mcmazes.maze.generators.ChurchLabyrinthGenerator;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Random;

public class MazeCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("maze")
            .requires(src -> src.hasPermission(2))
            .then(Commands.literal("generate")
                .then(Commands.argument("type", StringArgumentType.word())
                    .suggests((ctx, builder) -> {
                        for (MazeType t : MazeType.values()) builder.suggest(t.id);
                        return builder.buildFuture();
                    })
                    .executes(ctx -> generateMaze(ctx, 10, 10, new Random().nextLong()))
                    .then(Commands.argument("width", IntegerArgumentType.integer(4, 40))
                        .then(Commands.argument("height", IntegerArgumentType.integer(4, 40))
                            .executes(ctx -> generateMaze(ctx,
                                    IntegerArgumentType.getInteger(ctx, "width"),
                                    IntegerArgumentType.getInteger(ctx, "height"),
                                    new Random().nextLong()))
                            .then(Commands.argument("seed", LongArgumentType.longArg())
                                .executes(ctx -> generateMaze(ctx,
                                        IntegerArgumentType.getInteger(ctx, "width"),
                                        IntegerArgumentType.getInteger(ctx, "height"),
                                        LongArgumentType.getLong(ctx, "seed"))))))))
            .then(Commands.literal("list")
                .executes(ctx -> listTypes(ctx))));
    }

    private static int generateMaze(CommandContext<CommandSourceStack> ctx,
                                     int width, int height, long seed) {
        CommandSourceStack src = ctx.getSource();
        String typeId = StringArgumentType.getString(ctx, "type");
        MazeType type = MazeType.fromId(typeId);

        ServerPlayer player;
        try {
            player = src.getPlayerOrException();
        } catch (Exception e) {
            src.sendFailure(Component.literal("Must be run by a player."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition().offset(2, 0, 2);

        src.sendSuccess(() -> Component.literal(
                String.format("[Mazes] Generating %s (%dx%d) at %d,%d,%d seed=%d",
                        type.displayName, width, height,
                        pos.getX(), pos.getY(), pos.getZ(), seed)), true);

        if (type == MazeType.CHURCH) {
            ChurchLabyrinthGenerator.generate(level, pos, new Random(seed));
        } else {
            MazeBuilder.build(level, pos, type, width, height, seed);
        }

        src.sendSuccess(() -> Component.literal("[Mazes] Done! Maze entrance is just ahead."), false);
        return 1;
    }

    private static int listTypes(CommandContext<CommandSourceStack> ctx) {
        StringBuilder sb = new StringBuilder("[Mazes] Available types:\n");
        for (MazeType t : MazeType.values()) {
            sb.append("  ").append(t.id)
              .append(" - ").append(t.displayName)
              .append(t.hasTeleporters ? " (has teleporters)" : "")
              .append("\n");
        }
        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
        return 1;
    }
}
