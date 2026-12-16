package com.evandev.spicedcider.mixin.emi.client;

import com.evandev.spicedcider.compat.emi.EmiSubpanelScroll;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.screen.EmiScreenManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@IfModLoaded("emi")
@Mixin(value = EmiScreenManager.class, remap = false)
public class EmiScreenManagerSubpanelScrollMixin {
    @Shadow
    private static List<EmiScreenManager.SidebarPanel> panels;

    @WrapOperation(method = "createScreenSpace", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private static boolean spicedcider$markSubpanel(List<Object> list, Object space, Operation<Boolean> original) {
        if (space instanceof EmiSubpanelScroll.Subpanel subpanel) subpanel.spicedcider$markSubpanel();
        return original.call(list, space);
    }

    @ModifyVariable(method = "getHoveredStack(IIZZ)Ldev/emi/emi/api/stack/EmiStackInteraction;", at = @At(value = "STORE", ordinal = 0), name = "n")
    private static int spicedcider$offsetSubpanelHover(int n, @Local(name = "space") EmiScreenManager.ScreenSpace space) {
        return n < 0 ? n : n + EmiSubpanelScroll.offset(space);
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$scrollSubpanel(double mouseX, double mouseY, double amount, CallbackInfoReturnable<Boolean> cir) {
        if (amount == 0 || EmiScreenManager.isDisabled()) return;
        for (EmiScreenManager.SidebarPanel panel : panels) {
            if (!panel.isVisible()) continue;
            for (EmiScreenManager.ScreenSpace space : panel.getSpaces()) {
                if (!(space instanceof EmiSubpanelScroll.Subpanel subpanel) || !subpanel.spicedcider$isSubpanel()) continue;
                if (!space.contains((int) mouseX, (int) mouseY)) continue;
                if (EmiSubpanelScroll.scroll(space.getType(), space.tw, space.th, amount > 0 ? -1 : 1)) {
                    space.batcher.repopulate();
                    cir.setReturnValue(true);
                }
                return;
            }
        }
    }
}
