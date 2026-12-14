package com.evandev.spicedcider.mixin.moonlight;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("moonlight")
@Mixin(value = WindHelper.class, remap = false)
public class ParticleWindHelperMixin {

    @Inject(method = "getParticleWind", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$particlesUseCiderWind(Level level, double x, double y, double z, double scale, CallbackInfoReturnable<Vec3> cir) {
        cir.setReturnValue(Vec3.ZERO);
    }
}
