package com.deng.chunkloadingblock.forge1201.mixin;

import com.deng.chunkloadingblock.ChunkLoaderPresence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** SRG-named variant for the 1.20.1 Forge / NeoForge 47 runtime. */
@Mixin(Mob.class)
public abstract class MobMixin {
    @Redirect(method = "m_6043_", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;m_20280_(Lnet/minecraft/world/entity/Entity;)D"))
    private double chunkloadingblock$despawnDistance(Entity target, Entity mob) {
        return ChunkLoaderPresence.mobDespawnDistance(target, (Entity) (Object) this);
    }
}
