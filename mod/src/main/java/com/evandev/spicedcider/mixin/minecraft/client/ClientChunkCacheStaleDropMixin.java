package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.atomic.AtomicReferenceArray;

@Mixin(ClientChunkCache.class)
public abstract class ClientChunkCacheStaleDropMixin {
    @Shadow
    private static int calculateStorageRange(int viewDistance) {
        throw new AssertionError();
    }

    @ModifyExpressionValue(method = "drop", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientChunkCache$Storage;inRange(II)Z"))
    private boolean spicedcider$dropOutOfRangeChunks(boolean inRange) {
        return true;
    }

    @Inject(method = "updateViewCenter", at = @At("TAIL"))
    private void spicedcider$unloadAfterRecenter(int x, int z, CallbackInfo ci) {
        ClientChunkCacheStorageAccessor storage = (ClientChunkCacheStorageAccessor) (Object) ((ClientChunkCache) (Object) this).storage;
        spicedcider$unloadOutside(storage, storage.spicedcider$viewCenterX(), storage.spicedcider$viewCenterZ(), storage.spicedcider$chunkRadius());
    }

    @Inject(method = "updateViewRadius", at = @At("HEAD"))
    private void spicedcider$unloadBeforeResize(int viewDistance, CallbackInfo ci) {
        ClientChunkCacheStorageAccessor storage = (ClientChunkCacheStorageAccessor) (Object) ((ClientChunkCache) (Object) this).storage;
        int radius = calculateStorageRange(viewDistance);
        if (radius < storage.spicedcider$chunkRadius()) {
            spicedcider$unloadOutside(storage, storage.spicedcider$viewCenterX(), storage.spicedcider$viewCenterZ(), radius);
        }
    }

    @Unique
    private static void spicedcider$unloadOutside(ClientChunkCacheStorageAccessor storage, int centerX, int centerZ, int radius) {
        AtomicReferenceArray<LevelChunk> chunks = storage.spicedcider$chunks();
        for (int i = 0; i < chunks.length(); i++) {
            LevelChunk chunk = chunks.get(i);
            if (chunk == null) continue;
            ChunkPos pos = chunk.getPos();
            if (Math.abs(pos.x - centerX) <= radius && Math.abs(pos.z - centerZ) <= radius) continue;
            NeoForge.EVENT_BUS.post(new ChunkEvent.Unload(chunk));
            storage.spicedcider$replace(i, chunk, null);
        }
    }
}
