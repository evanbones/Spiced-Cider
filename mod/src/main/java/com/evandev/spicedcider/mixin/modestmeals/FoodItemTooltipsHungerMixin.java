package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.modest_meals.client.tooltip.IconRowTooltip;
import com.evandev.spicedcider.client.hunger.HungerSprites;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.client.tooltip.FoodItemTooltips", remap = false)
public class FoodItemTooltipsHungerMixin {
    @WrapOperation(method = "addStatRows", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lcom/evandev/modest_meals/client/tooltip/FoodItemTooltips;HEART_SPRITES:Lcom/evandev/modest_meals/client/tooltip/IconRowTooltip$Sprites;"))
    private static IconRowTooltip.Sprites spicedcider$hungerIcons(Operation<IconRowTooltip.Sprites> original) {
        if (!Hunger.enabled()) return original.call();
        return new IconRowTooltip.Sprites(HungerSprites.EMPTY, HungerSprites.FULL, HungerSprites.HALF);
    }
}
