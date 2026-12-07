package com.evandev.spicedcider.mixin.particular;

import com.evandev.spicedcider.compat.particular.SubmergedCascades;
import com.leclowndu93150.particular.particles.CuboidParticleType;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("particular")
@Mixin(targets = "com.leclowndu93150.particular.particles.CuboidParticle$Factory", remap = false)
public class CuboidSprayUnderwaterMixin {

    @Inject(method = "createParticle(Lcom/leclowndu93150/particular/particles/CuboidParticleType$Options;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void spicedcider$skipSubmerged(CuboidParticleType.Options options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> cir) {
        if (options.mode() == CuboidParticleType.Mode.WATERFALL_SPRAY && SubmergedCascades.submerged(level, x, y, z)) cir.setReturnValue(null);
    }
}
