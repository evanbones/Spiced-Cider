package com.evandev.spicedcider.mixin.chimes;

import com.cicada.chimes.block.entity.WindBellBE;
import com.cicada.chimes.client.renderer.GlassBERenderer;
import com.evandev.spicedcider.compat.chimes.ChimesWindClient;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("chimes")
@Mixin(value = GlassBERenderer.class, remap = false)
public class GlassChimeRendererWindMixin {

    @ModifyVariable(method = "render(Lcom/cicada/chimes/block/entity/WindBellBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), name = "f1")
    private float spicedcider$windPhase(float time, WindBellBE chime, float partialTicks) {
        return ChimesWindClient.phase(partialTicks, ChimesWindClient.anchor(chime));
    }

    @ModifyVariable(method = "render(Lcom/cicada/chimes/block/entity/WindBellBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), name = "a")
    private float spicedcider$windAmplitude(float value, WindBellBE chime, float partialTicks) {
        return value * ChimesWindClient.amplitude(ChimesWindClient.anchor(chime))
                * ChimesWindClient.ringBoost(chime, chime.isSwinging, chime.chimeTicks, partialTicks);
    }

    @ModifyExpressionValue(method = "render(Lcom/cicada/chimes/block/entity/WindBellBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "FIELD", target = "Lcom/cicada/chimes/block/entity/WindBellBE;isSwinging:Z"))
    private boolean spicedcider$swayInsteadOfSnapping(boolean swinging) {
        return false;
    }
}
