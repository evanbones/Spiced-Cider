package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.locator.HudBarPose;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiExperienceBarPoseMixin {
    @Inject(method = "maybeRenderExperienceBar", at = @At("HEAD"))
    private void spicedcider$captureBarHeight(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        HudBarPose.y = graphics.pose().last().pose().m31();
    }
}
