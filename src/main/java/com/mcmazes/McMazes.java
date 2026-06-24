package com.mcmazes;

import com.mcmazes.block.ModBlocks;
import com.mcmazes.block.entity.ModBlockEntities;
import com.mcmazes.command.MazeCommand;
import com.mcmazes.event.ModEvents;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(McMazes.MOD_ID)
public class McMazes {
    public static final String MOD_ID = "mcmazes";
    public static final Logger LOGGER = LogUtils.getLogger();

    public McMazes() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);

        MinecraftForge.EVENT_BUS.register(ModEvents.class);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        MazeCommand.register(event.getDispatcher());
    }
}
