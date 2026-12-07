package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DimensionSpecialEffects.class)
public class DimensionEffectsCloudHeightMixin {

    @ModifyReturnValue(method = "getCloudHeight", at = @At("RETURN"))
    private float spicedcider$offsetCloudHeight(float height) {
        if (!((Object) this instanceof DimensionSpecialEffects.OverworldEffects) || Float.isNaN(height)) return height;
        return height + SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.cloudHeightOffset, 0);
    }
}
