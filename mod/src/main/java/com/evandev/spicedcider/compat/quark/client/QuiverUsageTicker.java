package com.evandev.spicedcider.compat.quark.client;

import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.mehvahdjukaar.supplementaries.common.items.components.QuiverContent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import org.violetmoon.quark.api.event.UsageTickerEvent;

public class QuiverUsageTicker {

    public static void register() {
        NeoForge.EVENT_BUS.addListener(QuiverUsageTicker::onCount);
    }

    private static void onCount(UsageTickerEvent.GetCount event) {
        ItemStack arrow = event.currentStack;
        if (arrow.isEmpty() || event.player == null) return;
        ItemStack quiver = QuiverItem.findActiveQuiver(event.player);
        if (!(quiver.getItem() instanceof QuiverItem item)) return;
        QuiverContent content = quiver.get(item.getComponentType());
        if (content == null) return;
        int stored = 0;
        for (ItemStack stack : content.getContentCopy()) {
            if (ItemStack.isSameItemSameComponents(stack, arrow)) stored += stack.getCount();
        }
        if (stored == 0) return;
        int carried = 0;
        Inventory inventory = event.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (ItemStack.isSameItemSameComponents(stack, arrow)) carried += stack.getCount();
        }
        event.setResultCount(carried + stored);
    }
}
