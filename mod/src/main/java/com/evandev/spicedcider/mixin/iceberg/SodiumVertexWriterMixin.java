package com.evandev.spicedcider.mixin.iceberg;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@IfModLoaded("iceberg")
@Mixin(targets = "com.anthonyhilyard.iceberg.neoforge.services.NeoForgeBufferSourceFactory$1$1", remap = false)
public abstract class SodiumVertexWriterMixin implements VertexBufferWriter {

    @Shadow
    public abstract void push(MemoryStack stack, long pointer, int count, VertexFormat format);

    @Override
    public void sodium$push(MemoryStack stack, long pointer, int count, VertexFormat format) {
        push(stack, pointer, count, format);
    }
}
