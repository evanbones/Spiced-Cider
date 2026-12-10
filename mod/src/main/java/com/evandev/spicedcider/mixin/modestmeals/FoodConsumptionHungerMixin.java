package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.modest_meals.food.FoodValues;
import com.evandev.modest_meals.regen.PlayerHealthRegen;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.food.FoodConsumption", remap = false)
public class FoodConsumptionHungerMixin {
    @WrapOperation(method = "canConsume", at = @At(value = "INVOKE", target = "Lcom/evandev/modest_meals/regen/PlayerHealthRegen;hasHealthRoom()Z"))
    private static boolean spicedcider$tierCap(PlayerHealthRegen regen, Operation<Boolean> original,
                                               @Local(argsOnly = true) Player player, @Local(argsOnly = true) ItemStack stack) {
        if (Hunger.enabled()) return Hunger.canEat(player, stack);
        return original.call(regen);
    }

    @WrapOperation(method = "canConsume", at = @At(value = "INVOKE", target = "Lcom/evandev/modest_meals/food/FoodValues;hasUtility(Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean spicedcider$effectsNeedRoom(ItemStack stack, Operation<Boolean> original) {
        if (Hunger.enabled() && FoodValues.healthPoints(stack) > 0) return false;
        return original.call(stack);
    }
}
