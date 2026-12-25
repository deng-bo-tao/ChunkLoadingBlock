package com.deng.chunkloadingblock;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Version-specific block property construction (Minecraft 1.21.1). */
public final class ChunkLoaderBlockFactory {
    private ChunkLoaderBlockFactory() {
    }

    public static ChunkLoaderBlock create() {
        // Inherit all vanilla dirt properties (hardness, map colour, tool, etc.)
        // and change only the sound type to stone.
        return new ChunkLoaderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).sound(SoundType.STONE));
    }
}
