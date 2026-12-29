package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.CombatRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CombatRules.class)
public class CombatRulesFlatArmorMixin {

    @ModifyExpressionValue(method = "getDamageAfterAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 0))
    private static float spicedcider$flatArmor(float original, @Local(argsOnly = true, ordinal = 1) float armor) {
        return SpicedCiderConfig.STARTUP.flatArmor.get() ? Math.min(armor, 20.0F) : original;
    }
}
