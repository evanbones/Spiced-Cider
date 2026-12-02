package com.evandev.spicedcider.mixin.vista;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.vista.client.ViewFinderController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vista")
@Mixin(value = ViewFinderController.class, remap = false)
public class ViewFinderNotScopingMixin {

    @ModifyReturnValue(method = "isZooming", at = @At("RETURN"))
    private static boolean spicedcider$notSpyglassScoping(boolean zooming) {
        return false;
    }
}
