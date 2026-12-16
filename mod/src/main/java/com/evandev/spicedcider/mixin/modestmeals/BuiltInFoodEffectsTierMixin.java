package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.modest_meals.food.FoodEffect;
import com.evandev.spicedcider.content.food.FoodTiers;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.food.BuiltInFoodEffects", remap = false)
public class BuiltInFoodEffectsTierMixin {
    @ModifyReturnValue(method = "of", at = @At("RETURN"))
    private static List<FoodEffect> spicedcider$dropTierBonuses(List<FoodEffect> effects, @Local(argsOnly = true) ItemStack stack) {
        if (FoodTiers.activeTier(stack).isEmpty()) return effects;
        return effects.stream().filter(effect -> !FoodTiers.replacesBonus(stack, effect.effect().getEffect())
                && !FoodTiers.replacesNourishment(stack, effect.effect().getEffect())).toList();
    }

    @ModifyReturnValue(method = "isKept", at = @At("RETURN"))
    private static boolean spicedcider$keepOnlyTierBonus(boolean kept, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) MobEffectInstance effect) {
        return kept && !FoodTiers.replacesBonus(stack, effect.getEffect()) && !FoodTiers.replacesNourishment(stack, effect.getEffect());
    }
}
