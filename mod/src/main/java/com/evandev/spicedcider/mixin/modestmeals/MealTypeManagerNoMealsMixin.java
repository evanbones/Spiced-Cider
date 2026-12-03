package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.google.gson.JsonElement;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Map;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.food.meal.MealTypeManager", remap = false)
public class MealTypeManagerNoMealsMixin {
    @ModifyVariable(method = "apply", at = @At("HEAD"), argsOnly = true)
    private Map<ResourceLocation, JsonElement> spicedcider$noDynamicMeals(Map<ResourceLocation, JsonElement> resources) {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.noDynamicMeals, false) ? Map.of() : resources;
    }
}
