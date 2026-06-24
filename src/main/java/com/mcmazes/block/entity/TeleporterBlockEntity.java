package com.mcmazes.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TeleporterBlockEntity extends BlockEntity {

    @Nullable private BlockPos destination;
    private long lastUseTime = -100L;

    public TeleporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEPORTER_BE.get(), pos, state);
    }

    public @Nullable BlockPos getDestination() { return destination; }
    public void setDestination(@Nullable BlockPos dest) {
        this.destination = dest;
        setChanged();
    }

    public long getLastUseTime() { return lastUseTime; }
    public void setLastUseTime(long t) { this.lastUseTime = t; }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (destination != null) {
            tag.putInt("destX", destination.getX());
            tag.putInt("destY", destination.getY());
            tag.putInt("destZ", destination.getZ());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("destX")) {
            destination = new BlockPos(tag.getInt("destX"), tag.getInt("destY"), tag.getInt("destZ"));
        }
    }
}
