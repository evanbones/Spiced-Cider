package com.evandev.spicedcider.mixin.chimes;

import com.cicada.chimes.block.entity.WindChimeBE;
import com.cicada.chimes.client.renderer.AmethystBERenderer;
import com.evandev.spicedcider.compat.chimes.ChimesWindClient;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("chimes")
@Mixin(value = AmethystBERenderer.class, remap = false)
public class AmethystChimeRendererWindMixin {

    @ModifyVariable(method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$AmethystBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), name = "f1")
    private float spicedcider$windPhase(float time, WindChimeBE.AmethystBE chime, float partialTicks) {
        return ChimesWindClient.phase(partialTicks, ChimesWindClient.anchor(chime));
    }

    @ModifyVariable(method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$AmethystBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), name = "a")
    private float spicedcider$windAmplitude(float value, WindChimeBE.AmethystBE chime) {
        return value * Mth.clamp(0.5F + 0.35F * ChimesWindClient.amplitude(ChimesWindClient.anchor(chime)), 0.55F, 1.35F);
    }

    @ModifyVariable(method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$AmethystBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), name = "f")
    private float spicedcider$unscaledRingTime(float value, WindChimeBE.AmethystBE chime, float partialTicks) {
        return chime.interactTicks == 0 ? 0.0F : chime.interactTicks + partialTicks;
    }

    @ModifyVariable(method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$AmethystBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), name = "fe")
    private float spicedcider$unscaledRingStrength(float value, WindChimeBE.AmethystBE chime) {
        return chime.interactTicks == 0 ? 0.0F : 1.0F;
    }
}
