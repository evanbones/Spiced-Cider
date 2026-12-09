package com.evandev.spicedcider.mixin.create;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(targets = "com.simibubi.create.content.kinetics.millstone.MillingRecipe", remap = false)
public class MillingRecipeOutputCapMixin {
    @ModifyReturnValue(method = "getMaxOutputCount", at = @At("RETURN"))
    private int spicedcider$fiveOutputs(int original) {
        return Math.max(original, 5);
    }
}
