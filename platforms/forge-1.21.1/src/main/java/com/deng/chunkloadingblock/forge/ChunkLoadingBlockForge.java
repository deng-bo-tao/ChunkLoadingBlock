package com.deng.chunkloadingblock.forge;

import com.deng.chunkloadingblock.ChunkLoaderBlock;
import com.deng.chunkloadingblock.ChunkLoaderBlockFactory;
import com.deng.chunkloadingblock.ChunkLoaderCommands;
import com.deng.chunkloadingblock.ChunkLoaderConstants;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ChunkLoaderConstants.MOD_ID)
public final class ChunkLoadingBlockForge {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ChunkLoaderConstants.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ChunkLoaderConstants.MOD_ID);

    private static final RegistryObject<ChunkLoaderBlock> BLOCK =
            BLOCKS.register(ChunkLoaderConstants.BLOCK_NAME, ChunkLoaderBlockFactory::create);
    private static final RegistryObject<BlockItem> ITEM =
            ITEMS.register(ChunkLoaderConstants.BLOCK_NAME, () -> new BlockItem(BLOCK.get(), new Item.Properties()));

    public ChunkLoadingBlockForge(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ChunkLoadingBlockForge::onBuildCreativeTab);
        MinecraftForge.EVENT_BUS.addListener(ChunkLoadingBlockForge::onRegisterCommands);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().toString().equals("minecraft:building_blocks")) {
            event.accept(() -> ITEM.get());
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        ChunkLoaderCommands.register(event.getDispatcher());
    }
}
