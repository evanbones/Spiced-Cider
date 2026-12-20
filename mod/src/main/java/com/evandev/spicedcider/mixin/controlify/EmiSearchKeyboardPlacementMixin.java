package com.evandev.spicedcider.mixin.controlify;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.screen.widget.EmiSearchWidget;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.compat.vanilla.EditBoxComponentProcessor;
import dev.isxander.controlify.screenop.keyboard.ComponentKeyboardBehaviour;
import dev.isxander.controlify.screenop.keyboard.InputTarget;
import dev.isxander.controlify.screenop.keyboard.KeyboardLayoutWithId;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("controlify")
@IfModLoaded("emi")
@Mixin(value = EditBoxComponentProcessor.class, remap = false)
public class EmiSearchKeyboardPlacementMixin {

    @Unique
    private static final int spicedcider$GAP = 4;

    @Shadow
    @Final
    private EditBox editBox;

    @Shadow
    private KeyboardLayoutWithId keyboardLayout;

    @Shadow
    private InputTarget inputTarget;

    @Inject(method = "getKeyboardBehaviour(Ldev/isxander/controlify/screenop/ScreenProcessor;Ldev/isxander/controlify/controller/ControllerEntity;)Ldev/isxander/controlify/screenop/keyboard/ComponentKeyboardBehaviour;", at = @At("HEAD"), cancellable = true)
    private void spicedcider$besideEmiSearch(ScreenProcessor<?> screen, ControllerEntity controller, CallbackInfoReturnable<ComponentKeyboardBehaviour> cir) {
        if (!(editBox instanceof EmiSearchWidget search)) return;
        cir.setReturnValue(new ComponentKeyboardBehaviour.Handled(keyboardLayout, inputTarget, (screenWidth, screenHeight) -> {
            int width = (int) (screenWidth * 0.8F);
            int height = Math.min((int) (screenHeight * 0.4F), search.getY() + search.getHeight() - spicedcider$GAP);
            boolean rightSide = search.getX() + search.getWidth() / 2 > screenWidth / 2;
            int left = rightSide ? search.getX() - spicedcider$GAP - width : search.getX() + search.getWidth() + spicedcider$GAP;
            int room = rightSide ? search.getX() - 2 * spicedcider$GAP : screenWidth - left - spicedcider$GAP;
            if (room < width) {
                width = Math.max(room, 0);
                left = rightSide ? spicedcider$GAP : left;
            }
            int top = search.getY() + search.getHeight() - height;
            return new ScreenRectangle(Math.max(left, 0), Math.max(top, 0), width, height);
        }));
    }
}
