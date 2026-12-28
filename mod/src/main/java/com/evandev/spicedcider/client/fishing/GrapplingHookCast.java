package com.evandev.spicedcider.client.fishing;

import com.evandev.spicedcider.interfaces.IPlayerWithGrapplingHook;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;

public class GrapplingHookCast {

    public static boolean isCast(ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof Player player) || ((IPlayerWithGrapplingHook) player).spicedcider$getHook() == null) {
            return false;
        }
        return isHeldRod(stack, player);
    }

    public static boolean isHeldRod(ItemStack stack, LivingEntity player) {
        boolean mainHand = player.getMainHandItem() == stack;
        boolean offHand = player.getOffhandItem() == stack && !(player.getMainHandItem().getItem() instanceof FishingRodItem);
        return mainHand || offHand;
    }
}
