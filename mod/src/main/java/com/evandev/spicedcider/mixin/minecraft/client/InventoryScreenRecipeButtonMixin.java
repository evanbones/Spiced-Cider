package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.inventory.RecipeBookMiniButton;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenRecipeButtonMixin {
    @Unique
    @Nullable
    private RecipeBookMiniButton spicedcider$bookButton;

    @ModifyExpressionValue(method = "init", at = @At(value = "NEW", target = "net/minecraft/client/gui/components/ImageButton"))
    private ImageButton spicedcider$replaceBookButton(ImageButton button) {
        this.spicedcider$bookButton = RecipeBookMiniButton.enabled() ? new RecipeBookMiniButton((InventoryScreen) (Object) this, button) : null;
        return this.spicedcider$bookButton == null ? button : this.spicedcider$bookButton;
    }

    @Inject(method = "renderBg", at = @At("HEAD"))
    private void spicedcider$placeBookButton(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.spicedcider$bookButton != null) this.spicedcider$bookButton.place();
    }
}
