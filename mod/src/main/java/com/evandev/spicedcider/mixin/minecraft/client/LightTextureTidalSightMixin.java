package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.content.handler.TidalGearEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
public class LightTextureTidalSightMixin {

    @WrapOperation(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean spicedcider$tidalSight(LocalPlayer player, Holder<MobEffect> effect, Operation<Boolean> original) {
        if (original.call(player, effect)) return true;
        return effect.is(MobEffects.CONDUIT_POWER) && TidalGearEvents.hasUnderwaterSight(player);
    }
}
