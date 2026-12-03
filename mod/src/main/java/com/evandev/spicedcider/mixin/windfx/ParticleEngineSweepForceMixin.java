package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.interact.FoliageForces;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleEngine.class)
public class ParticleEngineSweepForceMixin {

    @ModifyReturnValue(method = "createParticle", at = @At("RETURN"))
    private Particle spicedcider$sweepForce(Particle particle, ParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        if (particle != null && options.getType() == ParticleTypes.SWEEP_ATTACK) FoliageForces.sweep(x, y, z);
        return particle;
    }
}
