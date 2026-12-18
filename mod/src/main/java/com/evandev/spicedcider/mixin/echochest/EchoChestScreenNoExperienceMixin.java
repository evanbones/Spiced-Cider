package com.evandev.spicedcider.mixin.echochest;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("echochest")
@Mixin(targets = "fuzs.echochest.client.gui.screens.inventory.EchoChestScreen")
public class EchoChestScreenNoExperienceMixin {

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lfuzs/echochest/client/gui/screens/inventory/EchoChestScreen;isHovering(IIIIDD)Z"))
    private boolean spicedcider$noExperienceTooltip(boolean hovering) {
        return false;
    }
}
