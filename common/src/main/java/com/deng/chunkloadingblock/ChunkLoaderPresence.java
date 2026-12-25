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

    /**
     * ChunkMap's real check requires the player to be horizontally within 128
     * blocks of the chunk centre. Use the same rule for a virtual fake player
     * located at each active loader block's centre.
     */
    public static boolean isNearActiveBlock(ChunkMap chunkMap, ChunkPos pos) {
        ServerLevel level = levelOf(chunkMap);
        if (level == null) {
            return false;
        }
        double chunkX = (pos.x << 4) + 8.0;
        double chunkZ = (pos.z << 4) + 8.0;
        return ChunkLoaderManager.get(level)
                .nearestActiveBlockHorizontalDistanceSquared(level, chunkX, chunkZ) < 16384.0D;
    }

    /**
     * Stand-in for ServerLevel#getNearestPlayer used by NaturalSpawner.
     * Returns the vanilla nearest real player; the distance redirect below
     * compares it with the simulated fake player at the loader block centre.
     * A real online player in the same level is still required for vanilla's
     * natural spawn chunk count and nearest-player non-null check.
     */
    public static Player nearestOrFallback(ServerLevel level, double x, double y, double z,
                                           double radius, boolean checkSpawnRules) {
        return level.getNearestPlayer(x, y, z, radius, checkSpawnRules);
    }

    /**
     * NaturalSpawner's distance gate uses the nearest of (real player,
     * virtual fake players at active loader blocks). The caller still applies
     * vanilla's 24-block no-spawn radius and 128-block despawn-distance limit.
     */
    public static double virtualDistance(Player player, double x, double y, double z) {
        if (player == null) {
            return 0.0D;
        }
        double realDistance = player.distanceToSqr(x, y, z);
        Level level = player.level();
        if (level instanceof ServerLevel serverLevel) {
            double fakeDistance = ChunkLoaderManager.get(serverLevel)
                    .nearestActiveBlockDistanceSquared(serverLevel, x, y, z);
            if (fakeDistance < realDistance) {
                return fakeDistance;
            }
        }
        return realDistance;
    }

    /**
     * Mob#checkDespawn uses the nearest of the real player and the virtual
     * fake player at the active loader block centre. This reproduces vanilla's
     * 24/32/128-block despawn and no-action behaviour around the fake player.
     */
    public static double mobDespawnDistance(Entity target, Entity mob) {
        double realDistance = target.distanceToSqr(mob);
        if (mob != null && mob.level() instanceof ServerLevel level) {
            double fakeDistance = ChunkLoaderManager.get(level)
                    .nearestActiveBlockDistanceSquared(level, mob.getX(), mob.getY(), mob.getZ());
            if (fakeDistance < realDistance) {
                return fakeDistance;
            }
        }
        return realDistance;
    }
}
