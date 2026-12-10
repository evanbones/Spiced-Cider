package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.content.food.hunger.Hunger;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.client.hud.PreviewFood", remap = false)
public class PreviewFoodHungerMixin {
    @ModifyReturnValue(method = "healthPoints", at = @At("RETURN"))
    private static float spicedcider$noHeartPreview(float points) {
        return Hunger.enabled() ? 0.0F : points;
    }
}
