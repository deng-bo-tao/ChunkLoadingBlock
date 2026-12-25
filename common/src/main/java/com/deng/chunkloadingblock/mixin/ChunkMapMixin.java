package com.deng.chunkloadingblock.mixin;

import com.deng.chunkloadingblock.ChunkLoaderPresence;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Treats each active loader block's centre as a virtual player for ChunkMap's
 * 128-block horizontal natural-spawn proximity check.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Inject(method = "anyPlayerCloseEnoughForSpawning", at = @At("HEAD"), cancellable = true)
    private void chunkloadingblock$coveredByLoader(ChunkPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (ChunkLoaderPresence.isNearActiveBlock((ChunkMap) (Object) this, pos)) {
            cir.setReturnValue(true);
        }
    }
}
