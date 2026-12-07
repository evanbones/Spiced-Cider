package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.client.level.particle.GeyserPlumeParticle;
import com.evandev.spicedcider.compat.vanillabackport.GeyserTint;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("vanillabackport")
@Mixin(GeyserPlumeParticle.class)
public class GeyserPlumeTintMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$tint(CallbackInfo ci) {
        float[] tint = GeyserTint.current;
        if (tint != null) ((Particle) (Object) this).setColor(tint[0], tint[1], tint[2]);
    }
}
