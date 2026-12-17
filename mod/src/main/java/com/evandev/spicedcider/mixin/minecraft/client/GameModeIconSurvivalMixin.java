package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.util.BronzeMenuIcons;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen$GameModeIcon")
public class GameModeIconSurvivalMixin {

    @WrapOperation(method = "drawIcon", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"))
    private void spicedcider$bronzeIcon(GuiGraphics graphics, ItemStack stack, int x, int y, Operation<Void> original) {
        original.call(graphics, BronzeMenuIcons.swap(stack), x, y);
    }
}
