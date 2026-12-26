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
    private static final String[] spicedcider$LAYERS = {"stamina_overflow_level", "stamina_overflow_purple", "stamina_overflow_violet"};

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/evandev/modest_meals/client/RenderCompat;blitSprite(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIIII)V"))
    private static void spicedcider$recolorOverflowLayers(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, int color, Operation<Void> original) {
        String suffix = switch (sprite.toString()) {
            case "modest_meals:hud/stamina_level" -> "";
            case "modest_meals:hud/stamina_level_half" -> "_half";
            default -> null;
        };
        if (suffix != null && SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.tealStaminaOverflow, false)) {
            for (int layer = 0; layer < spicedcider$LAYERS.length && layer < LAYER_COLORS.length; layer++) {
                if (color != LAYER_COLORS[layer]) continue;
                original.call(graphics, ResourceLocation.fromNamespaceAndPath("spicedcider", "hud/" + spicedcider$LAYERS[layer] + suffix), x, y, width, height, -1);
                return;
            }
        }
        original.call(graphics, sprite, x, y, width, height, color);
    }
}
