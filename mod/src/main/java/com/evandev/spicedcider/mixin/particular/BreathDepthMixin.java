package com.evandev.spicedcider.mixin.particular;

import com.evandev.spicedcider.client.particle.SoftParticleSheet;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("particular")
@Mixin(targets = "com.leclowndu93150.particular.particles.BreathParticle", remap = false)
public class BreathDepthMixin {

    @ModifyReturnValue(method = "getRenderType", at = @At("RETURN"))
    private ParticleRenderType spicedcider$keepFogBehind(ParticleRenderType original) {
        return SoftParticleSheet.NO_DEPTH_WRITE;
    }
}
