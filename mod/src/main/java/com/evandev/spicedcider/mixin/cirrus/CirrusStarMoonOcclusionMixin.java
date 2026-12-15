package com.evandev.spicedcider.mixin.cirrus;

import com.evandev.spicedcider.client.sky.MoonStarOcclusion;
import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusStarRenderer;
import com.jvn.cirrus.client.util.CirrusCelestialRenderState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("cirrus")
@Mixin(value = CirrusStarRenderer.class, remap = false)
public class CirrusStarMoonOcclusionMixin {
    @Unique
    private final Vector3f spicedcider$moonDirection = new Vector3f();

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V", remap = true))
    private void spicedcider$hideStarsBehindMoon(VertexBuffer buffer, Matrix4f modelView, Matrix4f projection, ShaderInstance shader,
                                                 Operation<Void> original, @Local(argsOnly = true) ClientLevel level,
                                                 @Local(argsOnly = true, ordinal = 1) Matrix4f skyModelView, @Local(argsOnly = true) float partialTick) {
        CirrusCelestialRenderState.moonDirection(this.spicedcider$moonDirection, level.getTimeOfDay(partialTick), CirrusSky.moonOrbitEnabled(level));
        MoonStarOcclusion.drawMasked(this.spicedcider$moonDirection, skyModelView, () -> {
            buffer.bind();
            original.call(buffer, modelView, projection, shader);
        });
    }
}
