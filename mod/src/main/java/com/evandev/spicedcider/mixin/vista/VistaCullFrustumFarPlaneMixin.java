package com.evandev.spicedcider.mixin.vista;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.vista.api.VistaClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("vista")
@Mixin(LevelRenderer.class)
public class VistaCullFrustumFarPlaneMixin {

    @ModifyVariable(method = "prepareCullFrustum", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private Matrix4f spicedcider$tightenCullFarPlane(Matrix4f projectionMatrix) {
        if (!VistaClientApi.isRenderingVistaPass() || !SpicedCiderConfig.CLIENT.vistaMirrorPerfFixes.get()) {
            return projectionMatrix;
        }
        float renderDistanceBlocks = Minecraft.getInstance().gameRenderer.getRenderDistance();
        float cullFar = Math.max(renderDistanceBlocks, 32f) * 1.15f + 32f;
        return spicedcider$tightenFarPlane(projectionMatrix, cullFar);
    }

    @Unique
    private static Matrix4f spicedcider$tightenFarPlane(Matrix4f proj, float maxFar) {
        float a = proj.m22();
        float b = proj.m32();
        float near = b / (a - 1f);
        float far = b / (a + 1f);
        if (!(near > 0f) || !Float.isFinite(far) || far <= maxFar) return proj;

        Matrix4f tightened = new Matrix4f(proj);
        tightened.m22((maxFar + near) / (near - maxFar));
        tightened.m32(2f * maxFar * near / (near - maxFar));
        return tightened;
    }
}
