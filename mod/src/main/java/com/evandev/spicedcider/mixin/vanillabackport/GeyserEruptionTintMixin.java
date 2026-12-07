package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.client.level.particle.GeyserEruptionParticle;
import com.evandev.spicedcider.compat.vanillabackport.GeyserTint;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("vanillabackport")
@Mixin(GeyserEruptionParticle.class)
public class GeyserEruptionTintMixin {
    @Unique
    private float[] spicedcider$tint = GeyserTint.SULFUR;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$captureTint(CallbackInfo ci) {
        if (GeyserTint.current != null) this.spicedcider$tint = GeyserTint.current;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private void spicedcider$tintChildren(ClientLevel level, ParticleOptions particle, double x, double y, double z, double xa, double ya, double za, Operation<Void> original) {
        GeyserTint.run(this.spicedcider$tint, () -> original.call(level, particle, x, y, z, xa, ya, za));
    }
}
