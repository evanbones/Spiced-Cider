package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.lantern.LanternAssemblies;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelLanternCacheMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void spicedcider$invalidateLanterns(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo ci) {
        LanternAssemblies.onBlockChanged((ClientLevel) (Object) this, pos, oldState, newState);
    }

    @Inject(method = "unload", at = @At("HEAD"))
    private void spicedcider$unloadLanterns(LevelChunk chunk, CallbackInfo ci) {
        LanternAssemblies.onChunkUnload(chunk);
    }
}
