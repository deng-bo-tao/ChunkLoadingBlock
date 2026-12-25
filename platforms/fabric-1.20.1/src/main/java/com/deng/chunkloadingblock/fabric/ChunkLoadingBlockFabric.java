package com.deng.chunkloadingblock.fabric;

import com.deng.chunkloadingblock.ChunkLoaderBlockFactory;
import com.deng.chunkloadingblock.ChunkLoaderConstants;
import com.deng.chunkloadingblock.ChunkLoaderCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ChunkLoadingBlockFabric implements ModInitializer {
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.tryParse("minecraft:building_blocks"));

    @Override
    public void onInitialize() {
        ResourceLocation id = ResourceLocation.tryParse(ChunkLoaderConstants.BLOCK_ID);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, ChunkLoaderBlockFactory.create());
        Item item = Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
        // Make the item findable in the vanilla Building Blocks creative tab.
        ItemGroupEvents.modifyEntriesEvent(BUILDING_BLOCKS).register(entries -> entries.accept(item));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ChunkLoaderCommands.register(dispatcher));
    }
}
