package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.recipe.ReplacedDishRecipes", remap = false)
public class ReplacedDishRecipesNoMealsMixin {
    @ModifyReturnValue(method = "replacedResults", at = @At("RETURN"))
    private static Set<String> spicedcider$keepDishRecipes(Set<String> results) {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.noDynamicMeals, false) ? Set.of() : results;
    }
}
