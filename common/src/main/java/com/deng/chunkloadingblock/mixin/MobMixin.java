package com.deng.chunkloadingblock.mixin;

import com.deng.chunkloadingblock.ChunkLoaderPresence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents natural mobs inside a loader block's circle from despawning just
 * because the nearest real player is far away. Peaceful difficulty and
 * persistence checks in Mob#checkDespawn still run normally.
 */
@Mixin(Mob.class)
public abstract class MobMixin {
    @Redirect(method = "checkDespawn", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D"))
    private double chunkloadingblock$despawnDistance(Entity target, Entity mob) {
        return ChunkLoaderPresence.mobDespawnDistance(target, (Entity) (Object) this);
    }
}
