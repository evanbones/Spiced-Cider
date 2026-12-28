package com.evandev.spicedcider.mixin.modulation;

import com.evandev.spicedcider.compat.picturemode.PictureModeClouds;
import com.evandev.spicedcider.compat.vista.VistaFeeds;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded(value = "modulation", minVersion = "5.0.2")
@IfModLoaded("roxy")
@Mixin(targets = "com.evandev.modulation.client.ImprovedFog", remap = false)
public abstract class ImprovedFogHiddenLodsMixin {

    @ModifyReturnValue(method = "terrainDistance", at = @At("RETURN"))
    private static float spicedcider$ignoreHiddenLods(float distance) {
        if (!VistaFeeds.rendering() && !PictureModeClouds.active()) return distance;
        return Math.max(Minecraft.getInstance().gameRenderer.getRenderDistance(), 32.0F);
    }
}
