package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.spicedcider.compat.create.BasinStirring;
import com.evandev.spicedcider.content.dripping.DryMortars;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("manual_labour")
@Mixin(targets = "com.evandev.manual_labour.compat.create.impl.CreateIntegrationImpl")
public class MortarStirringBasinParityMixin {
    @WrapOperation(method = "findMortarMixing", at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/recipe/ManualProcessingExclusions;isExcluded(Lnet/minecraft/resources/ResourceLocation;)Z"))
    private boolean spicedcider$basinRecipesOnly(ResourceLocation id, Operation<Boolean> original, @Local MixingRecipe recipe) {
        return original.call(id) || !BasinStirring.handMixable(recipe)
                || DryMortars.enabled() && (!recipe.getFluidIngredients().isEmpty() || !recipe.getFluidResults().isEmpty());
    }
}
