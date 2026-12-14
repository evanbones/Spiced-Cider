package com.evandev.spicedcider.mixin.supplementaries.client;

import com.evandev.spicedcider.client.gui.ItemWheel;
import com.evandev.spicedcider.compat.supplementaries.SelectableContainerWheel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("supplementaries")
@Mixin(value = SelectableContainerItemHud.class, remap = false)
public abstract class SelectableContainerItemHudWheelMixin {

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;pose()Lcom/mojang/blaze3d/vertex/PoseStack;", ordinal = 0), cancellable = true)
    private void spicedcider$renderWheel(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci, @Local SelectableContainerContent<?> content) {
        if (!ItemWheel.enabled()) return;
        SelectableContainerWheel.render((SelectableContainerItemHud) (Object) this, graphics, content);
        ci.cancel();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;isKeyDown(JI)Z"))
    private boolean spicedcider$keepKeyWheelOpen(long window, int key, Operation<Boolean> original) {
        return original.call(window, key) || SelectableContainerWheel.openedByKey();
    }

    @Inject(method = "closeHud", at = @At("HEAD"))
    private void spicedcider$closeWheel(CallbackInfo ci) {
        SelectableContainerWheel.close();
    }

    @Inject(method = "setUsingItem", at = @At("TAIL"))
    private void spicedcider$closeWheelWhenDone(CallbackInfo ci) {
        if (!((SelectableContainerItemHud) (Object) this).isActive()) SelectableContainerWheel.close();
    }

    @Inject(method = "ohMouseMoved", at = @At("HEAD"), cancellable = true)
    private void spicedcider$wheelTakesMouse(double dx, CallbackInfo ci) {
        if (SelectableContainerWheel.isOpen()) ci.cancel();
    }
}
