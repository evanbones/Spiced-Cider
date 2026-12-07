package com.evandev.spicedcider.mixin.particular;

import com.evandev.spicedcider.compat.particular.SubmergedCascades;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.SimpleParticleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("particular")
@Mixin(targets = "com.leclowndu93150.particular.particles.WaterfallSprayParticle$Factory", remap = false)
public class WaterfallSprayUnderwaterMixin {

    @Inject(method = "createParticle(Lnet/minecraft/core/particles/SimpleParticleType;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void spicedcider$skipSubmerged(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> cir) {
        if (SubmergedCascades.submerged(level, x, y, z)) cir.setReturnValue(null);
    }
}
