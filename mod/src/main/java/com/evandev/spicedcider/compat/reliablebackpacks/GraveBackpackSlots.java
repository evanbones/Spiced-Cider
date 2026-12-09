package com.evandev.spicedcider.compat.reliablebackpacks;

import com.evandev.reliable_backpacks.registry.BPItems;
import com.evandev.spicedcider.content.block.entity.GraveBlockEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.fml.ModList;

import java.util.List;

public class GraveBackpackSlots {
    public static final int FIRST_SLOT = 1000;

    public static boolean isBackpackSlot(int slot) {
        return slot >= FIRST_SLOT && slot < FIRST_SLOT + WornBackpackContainer.SIZE;
    }

    public static void snapshot(Player player, List<GraveBlockEntity.Entry> slots) {
        if (!ModList.get().isLoaded("reliable_backpacks")) return;
        ItemStack backpack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!backpack.is(BPItems.BACKPACK)) return;
        ItemContainerContents contents = backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (int i = 0; i < Math.min(contents.getSlots(), WornBackpackContainer.SIZE); i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty()) slots.add(new GraveBlockEntity.Entry(FIRST_SLOT + i, stack.copy()));
        }
    }

    public static boolean restore(Player player, int slot, ItemStack stack) {
        if (!ModList.get().isLoaded("reliable_backpacks") || !isBackpackSlot(slot)) return false;
        ItemStack backpack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!backpack.is(BPItems.BACKPACK)) return false;
        NonNullList<ItemStack> items = NonNullList.withSize(WornBackpackContainer.SIZE, ItemStack.EMPTY);
        backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        int index = slot - FIRST_SLOT;
        if (!items.get(index).isEmpty()) return false;
        items.set(index, stack);
        backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        return true;
    }
}
