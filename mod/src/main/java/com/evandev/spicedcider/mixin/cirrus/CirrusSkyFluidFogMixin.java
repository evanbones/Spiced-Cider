package com.evandev.spicedcider.mixin.cirrus;

import com.evandev.spicedcider.client.CameraFluids;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("cirrus")
@Mixin(targets = "com.jvn.cirrus.client.CirrusSky", remap = false)
public class CirrusSkyFluidFogMixin {

    @ModifyReturnValue(method = "canTintFog", at = @At("RETURN"))
    private static boolean spicedcider$keepFluidFogColor(boolean tint, Camera camera, ClientLevel level) {
        return tint && !CameraFluids.submerged(camera);
    }
}
