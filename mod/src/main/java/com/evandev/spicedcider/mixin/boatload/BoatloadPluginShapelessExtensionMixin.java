package com.evandev.spicedcider.mixin.boatload;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("boatload")
@Mixin(targets = "com.teamabnormals.boatload.integration.jei.BoatloadPlugin", remap = false)
public class BoatloadPluginShapelessExtensionMixin {

    @ModifyExpressionValue(method = "registerVanillaCategoryExtensions", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/item/crafting/ShapelessRecipe"))
    private Class<?> spicedcider$onlyDecorationRecipes(Class<?> original) {
        return Void.class;
    }
}
