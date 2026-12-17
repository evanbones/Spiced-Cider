package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.level.components.UseEffects;
import com.evandev.spicedcider.content.food.QuickFood;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(UseEffects.class)
public class UseEffectsQuickFoodMixin {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private static UseEffects spicedcider$sprintWhileSnacking(UseEffects effects, ItemStack stack) {
        if (effects.canSprint() || !QuickFood.eatenOnTheMove(stack)) return effects;
        return new UseEffects(true, effects.interactVibrations(), 1.0F);
    }
}
