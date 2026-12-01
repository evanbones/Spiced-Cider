package com.evandev.spicedcider.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemUtils.class)
public class ItemUtilsMergeFilledMixin {

    @ModifyReturnValue(method = "createFilledResult(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private static ItemStack spicedcider$mergeIntoExistingStack(ItemStack result, ItemStack emptyStack, Player player, ItemStack filledStack, boolean preventDuplicates) {
        if (result != filledStack || !emptyStack.isEmpty() || player.hasInfiniteMaterials() || !filledStack.isStackable()) {
            return result;
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack != emptyStack && ItemStack.isSameItemSameComponents(stack, filledStack)
                    && stack.getCount() + filledStack.getCount() <= stack.getMaxStackSize()) {
                stack.grow(filledStack.getCount());
                inventory.setChanged();
                return ItemStack.EMPTY;
            }
        }
        return result;
    }
}
