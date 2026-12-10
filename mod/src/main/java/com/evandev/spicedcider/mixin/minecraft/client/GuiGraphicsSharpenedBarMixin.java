package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.content.handler.GrindstoneSharpeningEvents;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsSharpenedBarMixin {
    @Unique
    private static final int SHARPENED_COLOR = 0xFFFFE15C;

    @WrapOperation(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V", ordinal = 1))
    private void spicedcider$sharpenedBar(GuiGraphics graphics, RenderType type, int minX, int minY, int maxX, int maxY, int color,
                                          Operation<Void> original, Font font, ItemStack stack, int x, int y, String text) {
        original.call(graphics, type, minX, minY, maxX, maxY, color);
        if (!stack.has(ModDataComponents.SHARPENED.get())) return;
        int bonusStart = minX + Math.round(13.0F / GrindstoneSharpeningEvents.SHARPENED_BONUS);
        if (maxX > bonusStart) {
            original.call(graphics, type, bonusStart, minY, maxX, maxY, SHARPENED_COLOR);
        }
    }
}
