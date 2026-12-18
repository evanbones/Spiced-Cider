package com.evandev.spicedcider.mixin.particular;

import com.evandev.spicedcider.weather.client.GroundFog;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@IfModLoaded("particular")
@Mixin(targets = "com.leclowndu93150.particular.utils.Rainbow", remap = false)
public class RainbowFogMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
    private static float spicedcider$fadeInFog(ClientLevel level, float partialTick, Operation<Float> original) {
        return Math.max(original.call(level, partialTick), GroundFog.cameraDensity());
    }

    @ModifyConstant(method = "render", constant = @Constant(floatValue = 0.22F))
    private static float spicedcider$noInnerGlow(float strength) {
        return 0.0F;
    }
}
