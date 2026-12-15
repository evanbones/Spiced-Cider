package com.evandev.spicedcider.compat.boatload;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBoatTypes;
import com.evandev.spicedcider.registry.ModItems;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class TwistedBoats {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "twisted");

    private static DeferredItem<Item> FURNACE_BOAT;
    private static DeferredItem<Item> LARGE_BOAT;

    public static List<DeferredItem<Item>> register(DeferredRegister.Items items) {
        BoatloadBoatType type = BoatloadBoatType.register(BoatloadBoatType.create(ID, ModBoatTypes.TWISTED.getValue(),
                () -> ModItems.TWISTED_BOAT.get(), () -> ModItems.TWISTED_CHEST_BOAT.get(),
                () -> FURNACE_BOAT.get(), () -> LARGE_BOAT.get(), false));
        FURNACE_BOAT = items.register("twisted_furnace_boat", () -> new FurnaceBoatItem(type));
        LARGE_BOAT = items.register("large_twisted_boat", () -> new LargeBoatItem(type));
        return List.of(FURNACE_BOAT, LARGE_BOAT);
    }
}
