package com.evandev.spicedcider.mixin.emi.client;

import com.evandev.spicedcider.compat.emi.EmiSubpanelScroll;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("emi")
@Mixin(targets = "dev.emi.emi.screen.EmiScreenManager$SidebarPanel", remap = false)
public class EmiSidebarPanelSubpanelScrollMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Ldev/emi/emi/screen/EmiScreenManager$ScreenSpace;render(Ldev/emi/emi/runtime/EmiDrawContext;IIFI)V", ordinal = 1))
    private void spicedcider$scrollSubpanel(EmiScreenManager.ScreenSpace space, EmiDrawContext context, int mouseX, int mouseY, float delta, int startIndex, Operation<Void> original) {
        original.call(space, context, mouseX, mouseY, delta, startIndex + EmiSubpanelScroll.offset(space));
    }
}
