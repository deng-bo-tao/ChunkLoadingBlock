package com.deng.chunkloadingblock.neoforge;

import com.deng.chunkloadingblock.ChunkLoaderBlock;
import com.deng.chunkloadingblock.ChunkLoaderBlockFactory;
import com.deng.chunkloadingblock.ChunkLoaderCommands;
import com.deng.chunkloadingblock.ChunkLoaderConstants;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ChunkLoaderConstants.MOD_ID)
public final class ChunkLoadingBlockNeoForge {
    private static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ChunkLoaderConstants.MOD_ID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ChunkLoaderConstants.MOD_ID);

    private static final DeferredBlock<ChunkLoaderBlock> BLOCK =
            BLOCKS.register(ChunkLoaderConstants.BLOCK_NAME, ChunkLoaderBlockFactory::create);
    private static final DeferredItem<BlockItem> ITEM =
            ITEMS.register(ChunkLoaderConstants.BLOCK_NAME, () -> new BlockItem(BLOCK.get(), new Item.Properties()));

    public ChunkLoadingBlockNeoForge(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ChunkLoadingBlockNeoForge::onBuildCreativeTab);
        NeoForge.EVENT_BUS.addListener(ChunkLoadingBlockNeoForge::onRegisterCommands);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().toString().equals("minecraft:building_blocks")) {
            event.accept(ITEM.get());
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        ChunkLoaderCommands.register(event.getDispatcher());
    }

}
