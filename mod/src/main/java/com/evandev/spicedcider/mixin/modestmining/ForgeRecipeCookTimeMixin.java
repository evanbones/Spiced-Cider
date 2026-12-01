package com.evandev.spicedcider.mixin.modestmining;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modestmining")
@Mixin(targets = "com.baisylia.modestmining.recipe.AbstractForgeRecipe", remap = false)
public class ForgeRecipeCookTimeMixin {

    @ModifyReturnValue(method = "getCookTime", at = @At("RETURN"))
    private int spicedcider$minimumCookTime(int cookTime) {
        return Math.max(cookTime, SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.forgeMinimumCookTime, 0));
    }
}
