package com.deng.chunkloadingblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Pure geometry for the chunk-loading area.
 *
 * <p>The area is a circle centred on the loader block (using the block's exact
 * x/z position). A chunk is loaded when its centre (chunkX * 16 + 8,
 * chunkZ * 16 + 8) is inside a circle of radius {@code radius * 16} blocks.
 * Radius is expressed in chunks. Radius 0 loads nothing.</p>
 */
public final class ChunkLoaderRules {
    private ChunkLoaderRules() {
    }

    public static int clampRadius(int radius) {
        return Math.max(0, Math.min(ChunkLoaderConstants.MAX_RADIUS, radius));
    }

    public static Set<Long> chunksForBlock(BlockPos blockPos, int radius) {
        int r = clampRadius(radius);
        if (r == 0) {
            return Collections.emptySet();
        }
        double centerX = blockPos.getX() + 0.5;
        double centerZ = blockPos.getZ() + 0.5;
        double limit = r * 16.0;
        double limitSquared = limit * limit;
        int baseChunkX = blockPos.getX() >> 4;
        int baseChunkZ = blockPos.getZ() >> 4;
        int span = r + 1;
        Set<Long> result = new HashSet<>();
        for (int chunkX = baseChunkX - span; chunkX <= baseChunkX + span; chunkX++) {
            double chunkCenterX = (chunkX << 4) + 8.0;
            double dx = chunkCenterX - centerX;
            for (int chunkZ = baseChunkZ - span; chunkZ <= baseChunkZ + span; chunkZ++) {
                double chunkCenterZ = (chunkZ << 4) + 8.0;
                double dz = chunkCenterZ - centerZ;
                if (dx * dx + dz * dz <= limitSquared + 1.0E-9) {
                    result.add(ChunkPos.asLong(chunkX, chunkZ));
                }
            }
        }
        return result;
    }
}
