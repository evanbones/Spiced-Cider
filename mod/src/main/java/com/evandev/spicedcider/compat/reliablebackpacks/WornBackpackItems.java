package com.evandev.spicedcider.compat.reliablebackpacks;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

public class WornBackpackItems {
    private static final Map<ItemStack, Integer> LENT = Collections.synchronizedMap(new WeakHashMap<>());

    public static ItemStack find(Player player, TagKey<Item> tag) {
        int slot = slotOf(player, stack -> stack.is(tag));
        return slot < 0 ? ItemStack.EMPTY : new WornBackpackContainer(player).getItem(slot);
    }

    public static ItemStack find(Player player, Predicate<ItemStack> predicate) {
        int slot = slotOf(player, predicate);
        return slot < 0 ? ItemStack.EMPTY : new WornBackpackContainer(player).getItem(slot);
    }

    public static ItemStack takeOne(Player player, TagKey<Item> tag) {
        int slot = slotOf(player, stack -> stack.is(tag));
        return slot < 0 ? ItemStack.EMPTY : new WornBackpackContainer(player).removeItem(slot, 1);
    }

    public static ItemStack lend(Player player, Predicate<ItemStack> predicate) {
        int slot = slotOf(player, predicate);
        if (slot < 0) return ItemStack.EMPTY;
        ItemStack stack = new WornBackpackContainer(player).getItem(slot);
        LENT.put(stack, slot);
        return stack;
    }

    public static void returnLent(LivingEntity entity, ItemStack stack) {
        if (!(entity instanceof Player player)) return;
        Integer slot = LENT.get(stack);
        if (slot == null) return;
        WornBackpackContainer backpack = new WornBackpackContainer(player);
        if (!backpack.isOpen()) return;
        if (stack.isEmpty()) LENT.remove(stack);
        backpack.setItem(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
    }

    private static int slotOf(Player player, Predicate<ItemStack> predicate) {
        if (!ModList.get().isLoaded("reliable_backpacks")) return -1;
        WornBackpackContainer backpack = new WornBackpackContainer(player);
        if (!backpack.isOpen()) return -1;
        for (int i = 0; i < backpack.getContainerSize(); i++) {
            if (!backpack.getItem(i).isEmpty() && predicate.test(backpack.getItem(i))) return i;
        }
        return -1;
    }
}
