package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.client.CameraFluids;
import com.farcr.nomansland.client.ambience.FogModifierHandler;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Camera;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("nomansland")
@Mixin(value = FogModifierHandler.class, remap = false)
public class FogModifierHandlerFluidMixin {

    @Inject(method = "renderFog", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$skipFogInsideFluids(ViewportEvent.RenderFog event, CallbackInfo ci) {
        if (spicedcider$insideFluid(event.getCamera())) ci.cancel();
    }

    @Inject(method = "renderColor", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$skipColorInsideFluids(ViewportEvent.ComputeFogColor event, CallbackInfo ci) {
        if (spicedcider$insideFluid(event.getCamera())) ci.cancel();
    }

    private static boolean spicedcider$insideFluid(Camera camera) {
        FogType type = camera.getFluidInCamera();
        if (type == FogType.LAVA || type == FogType.POWDER_SNOW) return true;
        return type == FogType.NONE && CameraFluids.submerged(camera);
    }
}
