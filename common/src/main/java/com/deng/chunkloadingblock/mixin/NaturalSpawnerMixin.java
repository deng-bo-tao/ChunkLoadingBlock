package com.deng.chunkloadingblock.mixin;

import com.deng.chunkloadingblock.ChunkLoaderPresence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces the two "is there a player nearby?" checks in NaturalSpawner for
 * positions inside a loader block's circle with a virtual player distance.
 * The vanilla spawn lists, biome rules, mob caps and block checks still run.
 */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    private static final String SPAWN_CATEGORY_FOR_POSITION =
            "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;"
                    + "Lnet/minecraft/server/level/ServerLevel;"
                    + "Lnet/minecraft/world/level/chunk/ChunkAccess;"
                    + "Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;"
                    + "Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V";

    @Redirect(method = SPAWN_CATEGORY_FOR_POSITION, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getNearestPlayer(DDDDZ)Lnet/minecraft/world/entity/player/Player;"))
    private static Player chunkloadingblock$nearestPlayer(ServerLevel level, double x, double y, double z,
                                                          double radius, boolean checkSpawnRules) {
        return ChunkLoaderPresence.nearestOrFallback(level, x, y, z, radius, checkSpawnRules);
    }

    @Redirect(method = SPAWN_CATEGORY_FOR_POSITION, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;distanceToSqr(DDD)D"))
    private static double chunkloadingblock$playerDistance(Player player, double x, double y, double z) {
        return ChunkLoaderPresence.virtualDistance(player, x, y, z);
    }
}
