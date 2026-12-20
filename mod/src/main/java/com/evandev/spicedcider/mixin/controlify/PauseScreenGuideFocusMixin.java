package com.evandev.spicedcider.mixin.controlify;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.api.buttonguide.ButtonGuideApi;
import dev.isxander.controlify.api.buttonguide.ButtonGuidePredicate;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.screenop.compat.vanilla.PauseScreenProcessor;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@IfModLoaded("controlify")
@Mixin(value = PauseScreenProcessor.class, remap = false)
public class PauseScreenGuideFocusMixin {

    @WrapOperation(method = {"lambda$onWidgetRebuild$0", "lambda$onWidgetRebuild$1"}, at = @At(value = "INVOKE", target = "Ldev/isxander/controlify/api/buttonguide/ButtonGuideApi;addGuideToButton(Ljava/lang/Object;Ldev/isxander/controlify/api/bind/InputBindingSupplier;Ldev/isxander/controlify/api/buttonguide/ButtonGuidePredicate;)V"))
    private static <T> void spicedcider$pressWhenFocused(T button, InputBindingSupplier binding, ButtonGuidePredicate<T> predicate, Operation<Void> original) {
        if (!(button instanceof AbstractWidget widget)) {
            original.call(button, binding, predicate);
            return;
        }
        Supplier<InputBindingSupplier> focused = () -> widget.isFocused() ? ControlifyBindings.GUI_PRESS : binding;
        ButtonGuideApi.addGuideToButton(button, focused, predicate);
    }
}
