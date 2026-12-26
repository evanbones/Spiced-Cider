package com.evandev.spicedcider.mixin.emi;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.registry.EmiRegistryImpl;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@IfModLoaded("emi")
@Mixin(value = EmiRegistryImpl.class, remap = false)
public class EmiRegistryHauntingMixin {
    private static final Set<ResourceLocation> SPICEDCIDER$FAN_ONLY = Set.of(
            ResourceLocation.fromNamespaceAndPath("create", "fan_washing"),
            ResourceLocation.fromNamespaceAndPath("create", "fan_blasting"),
            ResourceLocation.fromNamespaceAndPath("create", "fan_smoking")
    );

    @Inject(method = "addRecipe", at = @At("HEAD"), cancellable = true)
    private void spicedcider$dropFanOnlyRecipes(EmiRecipe recipe, CallbackInfo ci) {
        EmiRecipeCategory category = recipe.getCategory();
        if (category != null && SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.emiCreateFanRework, false) && SPICEDCIDER$FAN_ONLY.contains(category.getId())) ci.cancel();
    }
}
