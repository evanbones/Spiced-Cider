package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.CarryHint;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiCarryHintMixin {

    @Inject(method = "renderCrosshair", at = @At("TAIL"))
    private void spicedcider$renderCarryHint(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        CarryHint.render(graphics);
    }
}
