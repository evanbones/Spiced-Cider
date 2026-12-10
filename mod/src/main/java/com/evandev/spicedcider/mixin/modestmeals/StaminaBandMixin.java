package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.client.hunger.HungerSprites;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded(value = "modest_meals", minVersion = "3.8.0")
@Mixin(targets = "com.evandev.modest_meals.client.StaminaRenderer", remap = false)
public class StaminaBandMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/evandev/modest_meals/client/RenderCompat;blitSprite(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIII)V"))
    private static void spicedcider$hungerBand(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, Operation<Void> original) {
        int tint = HungerSprites.staminaTint(sprite);
        if (tint == -1) {
            original.call(graphics, sprite, x, y, width, height);
            return;
        }
        graphics.setColor((tint >> 16 & 255) / 255.0F, (tint >> 8 & 255) / 255.0F, (tint & 255) / 255.0F, 1.0F);
        original.call(graphics, sprite, x, y, width, height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.flush();
    }
}
