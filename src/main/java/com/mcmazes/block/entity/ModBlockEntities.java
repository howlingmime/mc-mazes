package com.mcmazes.block.entity;

import com.mcmazes.McMazes;
import com.mcmazes.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, McMazes.MOD_ID);

    public static final RegistryObject<BlockEntityType<TeleporterBlockEntity>> TELEPORTER_BE =
            BLOCK_ENTITIES.register("teleporter",
                    () -> BlockEntityType.Builder
                            .of(TeleporterBlockEntity::new, ModBlocks.TELEPORTER.get())
                            .build(null));
}
