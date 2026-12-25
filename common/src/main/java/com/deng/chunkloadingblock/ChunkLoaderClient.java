package com.deng.chunkloadingblock;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Client-only screen opener; only invoked from the client side of the block use path. */
public final class ChunkLoaderClient {
    private ChunkLoaderClient() {
    }

    public static void openConfigScreen(BlockPos pos, int radius) {
        Minecraft.getInstance().setScreen(new ChunkLoaderConfigScreen(pos, radius));
    }
}
