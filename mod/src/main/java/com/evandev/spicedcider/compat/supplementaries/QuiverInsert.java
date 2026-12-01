package com.evandev.spicedcider.compat.supplementaries;

import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class QuiverInsert {

    public static ItemStack insert(Player player, ItemStack stack) {
        if (!QuiverItem.canAcceptItem(stack) || QuiverItem.findActiveQuiver(player).isEmpty()) return stack;
        ItemStack[] leftover = {stack};
        QuiverItem.modifyActiveQuiver(player, content -> {
            ItemStack rest = content.tryAdding(leftover[0]);
            boolean changed = rest.getCount() != leftover[0].getCount();
            leftover[0] = rest;
            return changed;
        });
        return leftover[0];
    }
}
