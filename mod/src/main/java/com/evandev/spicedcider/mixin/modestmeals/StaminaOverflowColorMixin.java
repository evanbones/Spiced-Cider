package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded(value = "modest_meals", minVersion = "3.8.0")
@Mixin(targets = "com.evandev.modest_meals.client.StaminaRenderer", remap = false)
public class StaminaOverflowColorMixin {

    @Shadow
    @Final
    private static int[] LAYER_COLORS;

    @Unique
    private static final ResourceLocation spicedcider$LEVEL = ResourceLocation.fromNamespaceAndPath("spicedcider", "hud/stamina_overflow_level");
    @Unique
    private static final ResourceLocation spicedcider$LEVEL_HALF = ResourceLocation.fromNamespaceAndPath("spicedcider", "hud/stamina_overflow_level_half");

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/evandev/modest_meals/client/RenderCompat;blitSprite(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIIII)V"))
    private static void spicedcider$tealOverflowLayer(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (color == LAYER_COLORS[0] && "modest_meals".equals(sprite.getNamespace())
                && SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.tealStaminaOverflow, false)) {
            if (sprite.getPath().equals("hud/stamina_level")) {
                original.call(graphics, spicedcider$LEVEL, x, y, width, height, -1);
                return;
            }
            if (sprite.getPath().equals("hud/stamina_level_half")) {
                original.call(graphics, spicedcider$LEVEL_HALF, x, y, width, height, -1);
                return;
            }
        }
        original.call(graphics, sprite, x, y, width, height, color);
    }
}
