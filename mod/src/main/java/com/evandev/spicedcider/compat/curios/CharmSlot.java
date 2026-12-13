package com.evandev.spicedcider.compat.curios;

import com.evandev.spicedcider.content.inventory.ExtraInventorySlot;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.List;

public class CharmSlot extends SlotItemHandler implements ExtraInventorySlot {
    public static final int X = 77;
    public static final List<Layout> LAYOUT = List.of(
            new Layout("charm", 0, 8),
            new Layout("charm", 1, 26),
            new Layout("belt", 0, 44));

    private final String identifier;

    public CharmSlot(Player player, Layout layout) {
        super(new CurioSlotHandler(player, layout.identifier()), layout.index(), X, layout.y());
        this.identifier = layout.identifier();
    }

    public String identifier() {
        return this.identifier;
    }

    @Override
    public boolean isActive() {
        return this.getSlotIndex() < this.getItemHandler().getSlots();
    }

    @Override
    public boolean mayPickup(Player player) {
        return !this.hasItem() || super.mayPickup(player);
    }

    @Override
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return Pair.of(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath("curios", "slot/empty_" + this.identifier + "_slot"));
    }

    public record Layout(String identifier, int index, int y) {
    }
}
