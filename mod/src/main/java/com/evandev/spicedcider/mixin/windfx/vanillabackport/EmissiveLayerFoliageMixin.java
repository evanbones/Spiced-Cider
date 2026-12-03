package com.evandev.spicedcider.mixin.windfx.vanillabackport;

import com.evandev.spicedcider.client.windfx.model.FoliageModels;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.resources.model.BakedModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("vanillabackport")
@Mixin(targets = "com.blackgear.vanillabackport.core.neoforge.emissive.EmissiveModelWrapper", remap = false)
public abstract class EmissiveLayerFoliageMixin {
    @Shadow
    @Final
    @Mutable
    private BakedModel baseModel;

    @Shadow
    @Final
    @Mutable
    private BakedModel emissiveModel;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void spicedcider$wrapLayers(BakedModel base, BakedModel emissive, CallbackInfo ci) {
        baseModel = FoliageModels.wrap(baseModel);
        emissiveModel = FoliageModels.wrap(emissiveModel);
    }
}
