package com.deng.chunkloadingblock.mixin;

import com.deng.chunkloadingblock.ChunkLoaderPresence;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Allows chunks inside a loader block's circle to take part in vanilla natural
 * spawning even when no real player is close to them, and makes the server
 * regard them as "near a player" for mob despawning.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Inject(method = "anyPlayerCloseEnoughForSpawning", at = @At("HEAD"), cancellable = true)
    private void chunkloadingblock$coveredByLoader(ChunkPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (ChunkLoaderPresence.isCovered((ChunkMap) (Object) this, pos)) {
            cir.setReturnValue(true);
        }
    }
}
