package com.evandev.spicedcider.mixin.minecraft.client;

import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.concurrent.atomic.AtomicReferenceArray;

@Mixin(targets = "net.minecraft.client.multiplayer.ClientChunkCache$Storage")
public interface ClientChunkCacheStorageAccessor {
    @Accessor("chunks")
    AtomicReferenceArray<LevelChunk> spicedcider$chunks();

    @Accessor("chunkRadius")
    int spicedcider$chunkRadius();

    @Accessor("viewCenterX")
    int spicedcider$viewCenterX();

    @Accessor("viewCenterZ")
    int spicedcider$viewCenterZ();

    @Invoker("replace")
    LevelChunk spicedcider$replace(int index, LevelChunk chunk, LevelChunk replaceWith);
}
