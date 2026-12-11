package com.evandev.spicedcider.mixin.quark;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.violetmoon.quark.base.components.QuarkDataComponents;
import org.violetmoon.quark.content.tools.item.PathfindersQuillItem;

@IfModLoaded("quark")
@Mixin(value = PathfindersQuillItem.class, remap = false)
public class PathfindersQuillStackMixin {

    @WrapOperation(method = "inventoryTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private void spicedcider$spendOneOffhand(Player player, InteractionHand hand, ItemStack result, Operation<Void> original,
                                             @Local(argsOnly = true) ItemStack stack) {
        if (!spicedcider$spendOne(player, stack, result)) original.call(player, hand, result);
    }

    @WrapOperation(method = "inventoryTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private void spicedcider$spendOne(Inventory inventory, int slot, ItemStack result, Operation<Void> original,
                                      @Local(argsOnly = true) ItemStack stack) {
        if (!spicedcider$spendOne(inventory.player, stack, result)) original.call(inventory, slot, result);
    }

    private static boolean spicedcider$spendOne(Player player, ItemStack stack, ItemStack result) {
        if (stack.getCount() <= 1 || result == stack) return false;
        stack.shrink(1);
        stack.remove(QuarkDataComponents.IS_SEARCHING);
        stack.remove(QuarkDataComponents.TAG_SOURCE_X);
        stack.remove(QuarkDataComponents.TAG_SOURCE_Z);
        stack.remove(QuarkDataComponents.TAG_POS_X);
        stack.remove(QuarkDataComponents.TAG_POS_Z);
        stack.remove(QuarkDataComponents.TAG_POS_LEG);
        stack.remove(QuarkDataComponents.TAG_POS_LEG_INDEX);
        if (!result.isEmpty() && !player.getInventory().add(result)) player.drop(result, false);
        return true;
    }
}
