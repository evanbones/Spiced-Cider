package com.evandev.spicedcider.client.locator;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;

import java.util.HashMap;
import java.util.Map;

public class LodestoneCompasses {
    public static Map<String, GlobalPos> positions(LocalPlayer player) {
        Map<String, GlobalPos> keyed = new HashMap<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
            if (tracker == null || tracker.target().isEmpty()) continue;
            GlobalPos target = tracker.target().get();
            keyed.put(Long.toString(target.pos().asLong()), target);
        }
        return keyed;
    }
}
