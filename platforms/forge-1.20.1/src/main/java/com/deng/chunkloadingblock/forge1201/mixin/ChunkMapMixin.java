package com.deng.chunkloadingblock.forge1201.mixin;

import com.deng.chunkloadingblock.ChunkLoaderPresence;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** SRG-named variant for the 1.20.1 Forge / NeoForge 47 runtime. */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Inject(method = "m_183879_", at = @At("HEAD"), cancellable = true)
    private void chunkloadingblock$coveredByLoader(ChunkPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (ChunkLoaderPresence.isNearActiveBlock((ChunkMap) (Object) this, pos)) {
            cir.setReturnValue(true);
        }
    }
}
