package com.deng.chunkloadingblock;

import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Block-state property shared by the 1.20.1 and 1.21.1 block implementations. */
public final class ChunkLoaderBlockProperties {
    public static final IntegerProperty RADIUS =
            IntegerProperty.create("radius", 0, ChunkLoaderConstants.MAX_RADIUS);

    private ChunkLoaderBlockProperties() {
    }
}
