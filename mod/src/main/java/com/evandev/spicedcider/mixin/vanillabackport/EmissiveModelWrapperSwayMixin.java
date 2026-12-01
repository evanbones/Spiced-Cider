package com.evandev.spicedcider.mixin.vanillabackport;

import com.jvn.wherewindsblow.client.foliage.ResponsiveFoliage;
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
@IfModLoaded("where_winds_blow")
@Mixin(targets = "com.blackgear.vanillabackport.core.neoforge.emissive.EmissiveModelWrapper", remap = false)
public class EmissiveModelWrapperSwayMixin {

    @Shadow
    @Final
    @Mutable
    private BakedModel emissiveModel;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void spicedcider$swayEmissiveLayer(BakedModel baseModel, BakedModel emissive, CallbackInfo ci) {
        emissiveModel = ResponsiveFoliage.wrapSnowRealMagicVariant(emissiveModel);
    }
}
