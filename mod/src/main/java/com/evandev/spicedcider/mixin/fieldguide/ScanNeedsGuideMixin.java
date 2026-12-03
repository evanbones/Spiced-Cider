package com.evandev.spicedcider.mixin.fieldguide;

import com.evandev.spicedcider.compat.fieldguide.FieldGuideCarry;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("fieldguide")
@Mixin(targets = "com.evandev.fieldguide.client.scan.manager.FieldGuideScanManager", remap = false)
public class ScanNeedsGuideMixin {

    @Inject(method = "getScanDistance", at = @At("HEAD"), cancellable = true)
    private void spicedcider$needsGuide(Minecraft minecraft, CallbackInfoReturnable<Double> cir) {
        if (minecraft.player != null && !FieldGuideCarry.carriesGuide(minecraft.player)) cir.setReturnValue(0.0);
    }
}
