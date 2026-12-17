package com.evandev.spicedcider.mixin.environmental;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.environmental.common.levelgen.feature.ZebraDazzleFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("environmental")
@Mixin(value = ZebraDazzleFeature.class, remap = false)
public class ZebraDazzleHerdSizeMixin {
    @ModifyVariable(method = "place", at = @At(value = "STORE"), ordinal = 1)
    private int spicedcider$smallerHerd(int count, @Local(argsOnly = true) FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return SpicedCiderConfig.feature("smallZebraHerds") ? 4 + context.random().nextInt(5) : count;
    }

    @ModifyConstant(method = "place", constant = @Constant(intValue = 16))
    private int spicedcider$smallerHerdMinimum(int minimum) {
        return SpicedCiderConfig.feature("smallZebraHerds") ? 3 : minimum;
    }
}
