package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.modest_meals.trait.FoodTrait;
import com.evandev.spicedcider.compat.modestmeals.FoodTierTraits;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.food.FoodValues", remap = false)
public class FoodValuesTierMixin {
    @ModifyReturnValue(method = "effectiveTraits(Lnet/minecraft/world/item/ItemStack;I)Ljava/util/List;", at = @At("RETURN"))
    private static List<FoodTrait> spicedcider$foodTiers(List<FoodTrait> traits, @Local(argsOnly = true) ItemStack stack) {
        return FoodTierTraits.apply(stack, traits);
    }
}
