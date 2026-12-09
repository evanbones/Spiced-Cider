package com.evandev.spicedcider.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AxeItem.class)
public class AxeItemShieldIntentMixin {

    @WrapOperation(method = "playerHasShieldUseIntent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean spicedcider$anyShield(ItemStack offhand, Item shield, Operation<Boolean> original) {
        return original.call(offhand, shield) || offhand.canPerformAction(ItemAbilities.SHIELD_BLOCK) || offhand.is(Tags.Items.TOOLS_SHIELD)
                || offhand.getUseAnimation() == UseAnim.BLOCK;
    }
}
