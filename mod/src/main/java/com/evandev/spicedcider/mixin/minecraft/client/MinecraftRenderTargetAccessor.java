package com.evandev.spicedcider.mixin.minecraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftRenderTargetAccessor {
    @Mutable
    @Accessor("mainRenderTarget")
    void spicedcider$setMainRenderTarget(RenderTarget target);
}
