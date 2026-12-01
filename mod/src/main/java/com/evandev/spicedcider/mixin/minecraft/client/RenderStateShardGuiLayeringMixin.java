package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.RenderStateShard;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderStateShard.class)
public class RenderStateShardGuiLayeringMixin {

    @Unique
    private static final float spicedcider$GUI_LAYER_OFFSET = 0.0625F;

    @WrapOperation(method = "lambda$static$22",
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4fStack;scale(FFF)Lorg/joml/Matrix4f;"))
    private static Matrix4f spicedcider$offsetTowardGuiViewer(Matrix4fStack stack, float x, float y, float z, Operation<Matrix4f> original) {
        if (RenderSystem.getVertexSorting() == VertexSorting.ORTHOGRAPHIC_Z) {
            return stack.translate(0.0F, 0.0F, spicedcider$GUI_LAYER_OFFSET);
        }
        return original.call(stack, x, y, z);
    }
}
