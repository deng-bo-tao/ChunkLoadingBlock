package com.deng.chunkloadingblock.fabric;

import com.deng.chunkloadingblock.ChunkLoaderBlockFactory;
import com.deng.chunkloadingblock.ChunkLoaderConstants;
import com.deng.chunkloadingblock.ChunkLoaderCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ChunkLoadingBlockFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ResourceLocation id = ResourceLocation.tryParse(ChunkLoaderConstants.BLOCK_ID);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, ChunkLoaderBlockFactory.create());
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ChunkLoaderCommands.register(dispatcher));
    }
}
