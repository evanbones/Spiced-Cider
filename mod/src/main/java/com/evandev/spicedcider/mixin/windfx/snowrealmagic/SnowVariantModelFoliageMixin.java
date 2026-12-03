package com.evandev.spicedcider.mixin.windfx.snowrealmagic;

import com.evandev.spicedcider.client.windfx.model.FoliageModel;
import com.evandev.spicedcider.client.windfx.model.FoliageModels;
import com.evandev.spicedcider.client.windfx.model.FoliageRenderContext;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("snowrealmagic")
@Mixin(targets = "snownee.snow.client.model.SnowVariantModel", remap = false)
public abstract class SnowVariantModelFoliageMixin {
    @Shadow
    @Final
    @Mutable
    private BakedModel variantModel;

    @Inject(method = "<init>(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/client/resources/model/BakedModel;Z)V", at = @At("RETURN"), require = 0)
    private void spicedcider$wrapVariant(BakedModel model, BakedModel variant, boolean required, CallbackInfo ci) {
        if (!(variantModel instanceof FoliageModel)) variantModel = FoliageModels.wrap(variantModel);
    }

    @Inject(method = "emitBlockQuads", at = @At("HEAD"), require = 0)
    private void spicedcider$pushContext(CallbackInfo ci, @Local(argsOnly = true) BlockAndTintGetter level, @Local(argsOnly = true) BlockPos pos) {
        if (pos != null) FoliageRenderContext.push(level, pos);
    }

    @Inject(method = "emitBlockQuads", at = @At("RETURN"), require = 0)
    private void spicedcider$popContext(CallbackInfo ci, @Local(argsOnly = true) BlockPos pos) {
        if (pos != null) FoliageRenderContext.pop();
    }
}
