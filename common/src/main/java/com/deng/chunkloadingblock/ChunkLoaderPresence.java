package com.deng.chunkloadingblock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Player-presence simulation hooks used by the Mixins.
 *
 * <p>Vanilla only lets chunks close to a real player participate in natural
 * spawning and only suppresses mob despawning near a real player. The presence
 * helper makes chunks inside a loader block's configured circle behave as if a
 * player were nearby. It does not add a fake ServerPlayer or extra chunk
 * tickets; the loader's forced chunks remain the only area affected.</p>
 */
public final class ChunkLoaderPresence {
    /** 32 blocks: greater than the 24-block anti-spawn radius and at the no-despawn threshold. */
    public static final double VIRTUAL_DISTANCE_SQ = 1024.0D;

    private static final Map<ChunkMap, ServerLevel> LEVEL_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private ChunkLoaderPresence() {
    }

    public static ServerLevel levelOf(ChunkMap chunkMap) {
        synchronized (LEVEL_CACHE) {
            ServerLevel cached = LEVEL_CACHE.get(chunkMap);
            if (cached != null) {
                return cached;
            }
            Class<?> type = chunkMap.getClass();
            while (type != null) {
                for (Field field : type.getDeclaredFields()) {
                    if (ServerLevel.class.isAssignableFrom(field.getType())) {
                        try {
                            field.setAccessible(true);
                            ServerLevel level = (ServerLevel) field.get(chunkMap);
                            if (level != null) {
                                LEVEL_CACHE.put(chunkMap, level);
                                return level;
                            }
                        } catch (ReflectiveOperationException ignored) {
                            // Try the next field / superclass.
                        }
                    }
                }
                type = type.getSuperclass();
            }
            return null;
        }
    }

    public static boolean isCovered(ChunkMap chunkMap, ChunkPos pos) {
        ServerLevel level = levelOf(chunkMap);
        return level != null && isCovered(level, pos);
    }

    public static boolean isCovered(ServerLevel level, ChunkPos pos) {
        return ChunkLoaderManager.get(level).isChunkCovered(level, pos.toLong());
    }

    public static boolean isCoveredAt(ServerLevel level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        return isCovered(level, new ChunkPos(pos));
    }

    /**
     * Stand-in for ServerLevel#getNearestPlayer used by NaturalSpawner.
     * Vanilla's distance checks still run afterwards using virtualDistance;
     * a real online player is only needed to make the vanilla global natural
     * spawn count and nearest-player non-null check pass.
     */
    public static Player nearestOrFallback(ServerLevel level, double x, double y, double z,
                                           double radius, boolean checkSpawnRules) {
        Player nearest = level.getNearestPlayer(x, y, z, radius, checkSpawnRules);
        if (nearest == null && isCoveredAt(level, x, y, z) && !level.players().isEmpty()) {
            return level.players().get(0);
        }
        return nearest;
    }

    /** Distance override for NaturalSpawner's player-distance gates. */
    public static double virtualDistance(Player player, double x, double y, double z) {
        if (player != null) {
            Level level = player.level();
            if (level instanceof ServerLevel serverLevel && isCoveredAt(serverLevel, x, y, z)) {
                return VIRTUAL_DISTANCE_SQ;
            }
            return player.distanceToSqr(x, y, z);
        }
        return 0.0D;
    }

    /** Distance override for Mob#checkDespawn, so simulated mobs do not despawn when players are far. */
    public static double mobDespawnDistance(Entity target, Entity mob) {
        if (mob != null && mob.level() instanceof ServerLevel level
                && isCoveredAt(level, mob.getX(), mob.getY(), mob.getZ())) {
            return VIRTUAL_DISTANCE_SQ;
        }
        return target.distanceToSqr(mob);
    }
}
