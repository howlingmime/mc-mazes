package com.mcmazes.block;

import com.mcmazes.block.entity.TeleporterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TeleporterBlock extends BaseEntityBlock {

    private static final long COOLDOWN_TICKS = 40L;

    public TeleporterBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(3.5f)
                .lightLevel(s -> 7)
                .requiresCorrectToolForDrops()
                .noOcclusion());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TeleporterBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                               BlockPos pos, CollisionContext ctx) {
        return Shapes.box(0, 0, 0, 1, 0.125, 1);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide || !(entity instanceof Player player)) return;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TeleporterBlockEntity tbe)) return;

        BlockPos dest = tbe.getDestination();
        if (dest == null) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.literal("[Teleporter] Not linked to a destination."));
            }
            return;
        }

        // Cooldown check
        long lastUse = tbe.getLastUseTime();
        long now = level.getGameTime();
        if (now - lastUse < COOLDOWN_TICKS) return;
        tbe.setLastUseTime(now);

        if (player instanceof ServerPlayer sp && level instanceof ServerLevel sl) {
            sp.teleportTo(sl, dest.getX() + 0.5, dest.getY() + 1.0, dest.getZ() + 0.5,
                    sp.getYRot(), sp.getXRot());
            sp.sendSystemMessage(Component.literal("[Teleporter] Transported!"));

            // Set cooldown on destination too
            BlockEntity destBe = sl.getBlockEntity(dest);
            if (destBe instanceof TeleporterBlockEntity destTbe) {
                destTbe.setLastUseTime(now);
            }
        }
    }
}
