package com.mcmazes.block;

import com.mcmazes.McMazes;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, McMazes.MOD_ID);

    public static final RegistryObject<TeleporterBlock> TELEPORTER =
            BLOCKS.register("teleporter", TeleporterBlock::new);
}
