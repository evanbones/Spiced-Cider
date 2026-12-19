package com.evandev.spicedcider.compat.boatload;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBoatTypes;
import com.teamabnormals.blueprint.common.item.BlueprintBoatItem;
import com.teamabnormals.blueprint.core.registry.BlueprintBoatTypes;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class PowderyBoats {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "powdery");
    private static final ResourceLocation PLANKS = ResourceLocation.fromNamespaceAndPath("mynethersdelight", "powdery_planks");

    private static DeferredItem<Item> BOAT;
    private static DeferredItem<Item> CHEST_BOAT;
    private static DeferredItem<Item> FURNACE_BOAT;
    private static DeferredItem<Item> LARGE_BOAT;

    public static List<DeferredItem<Item>> register(DeferredRegister.Items items) {
        BOAT = items.register("powdery_raft", () -> new BlueprintBoatItem(false, ID, new Item.Properties().stacksTo(1)));
        CHEST_BOAT = items.register("powdery_chest_raft", () -> new BlueprintBoatItem(true, ID, new Item.Properties().stacksTo(1)));
        BlueprintBoatTypes.registerType(ID, BOAT, CHEST_BOAT, () -> BuiltInRegistries.BLOCK.getOptional(PLANKS).orElse(Blocks.BAMBOO_PLANKS), true);
        BoatloadBoatType type = BoatloadBoatType.register(BoatloadBoatType.create(ID, ModBoatTypes.POWDERY.getValue(),
                () -> BOAT.get(), () -> CHEST_BOAT.get(), () -> FURNACE_BOAT.get(), () -> LARGE_BOAT.get(), true));
        FURNACE_BOAT = items.register("powdery_furnace_raft", () -> new FurnaceBoatItem(type));
        LARGE_BOAT = items.register("wide_powdery_raft", () -> new LargeBoatItem(type));
        return List.of(BOAT, CHEST_BOAT, FURNACE_BOAT, LARGE_BOAT);
    }

}
