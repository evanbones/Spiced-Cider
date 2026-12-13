package com.evandev.spicedcider.content.charm;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class Charms {

    public static boolean isWearing(LivingEntity entity, Item item) {
        if (CuriosCompat.isLoaded()) return !CuriosCompat.findEquipped(entity, stack -> stack.is(item)).isEmpty();
        return entity instanceof Player player && player.getInventory().contains(new ItemStack(item));
    }

    public static List<ItemStack> worn(LivingEntity entity) {
        return CuriosCompat.equipped(entity);
    }
}
