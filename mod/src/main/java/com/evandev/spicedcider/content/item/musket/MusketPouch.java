package com.evandev.spicedcider.content.item.musket;

import com.evandev.spicedcider.compat.supplementaries.AmmoPouches;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public class MusketPouch {

    public static ItemStack selected(Player player) {
        return ModList.get().isLoaded("supplementaries") ? AmmoPouches.selectedAmmo(player) : ItemStack.EMPTY;
    }

    public static Item take(Player player) {
        return ModList.get().isLoaded("supplementaries") ? AmmoPouches.takeAmmo(player) : null;
    }
}
