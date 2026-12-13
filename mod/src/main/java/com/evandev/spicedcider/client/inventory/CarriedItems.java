package com.evandev.spicedcider.client.inventory;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public class CarriedItems {

    public static ItemStack find(Player player, ResourceLocation id, boolean searchContainers) {
        Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null) return ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack found = match(player.getInventory().getItem(i), item, searchContainers);
            if (!found.isEmpty()) return found;
        }
        ItemStack held = match(player.containerMenu.getCarried(), item, searchContainers);
        if (!held.isEmpty()) return held;
        ItemStack worn = CuriosCompat.findEquipped(player, stack -> stack.is(item));
        if (!worn.isEmpty() || !searchContainers) return worn;
        ItemStack backpack = WornBackpackItems.find(player, stack -> !match(stack, item, true).isEmpty());
        return backpack.isEmpty() ? ItemStack.EMPTY : match(backpack, item, true);
    }

    private static ItemStack match(ItemStack stack, Item item, boolean searchContainers) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (stack.is(item)) return stack;
        if (!searchContainers) return ItemStack.EMPTY;
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStack inner : bundle.items()) {
                if (inner.is(item)) return inner;
            }
        }
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (ItemStack inner : container.nonEmptyItems()) {
                if (inner.is(item)) return inner;
            }
        }
        return ItemStack.EMPTY;
    }
}
