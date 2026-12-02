package com.evandev.spicedcider.compat.boatload;

import com.evandev.spicedcider.SpicedCider;
import com.teamabnormals.blueprint.common.item.BlueprintBoatItem;
import com.teamabnormals.blueprint.core.registry.BlueprintBoatTypes;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class LuminousBoats {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "luminous");
    private static final ResourceLocation PLANKS = ResourceLocation.fromNamespaceAndPath("infernalexp", "luminous_planks");

    private static DeferredItem<Item> BOAT;
    private static DeferredItem<Item> CHEST_BOAT;
    private static DeferredItem<Item> FURNACE_BOAT;
    private static DeferredItem<Item> LARGE_BOAT;

    public static List<DeferredItem<Item>> register(DeferredRegister.Items items) {
        BOAT = items.register("luminous_boat", () -> new BlueprintBoatItem(false, ID, new Item.Properties().stacksTo(1)));
        CHEST_BOAT = items.register("luminous_chest_boat", () -> new BlueprintBoatItem(true, ID, new Item.Properties().stacksTo(1)));
        BlueprintBoatTypes.registerType(ID, BOAT, CHEST_BOAT, () -> BuiltInRegistries.BLOCK.getOptional(PLANKS).orElse(Blocks.CRIMSON_PLANKS), false);
        BoatloadBoatType type = BoatloadBoatType.register(BoatloadBoatType.create(ID,
                () -> BuiltInRegistries.ITEM.getOptional(PLANKS).orElse(Items.CRIMSON_PLANKS),
                () -> BOAT.get(), () -> CHEST_BOAT.get(), () -> FURNACE_BOAT.get(), () -> LARGE_BOAT.get(), true, false));
        FURNACE_BOAT = items.register("luminous_furnace_boat", () -> new FurnaceBoatItem(type));
        LARGE_BOAT = items.register("large_luminous_boat", () -> new LargeBoatItem(type));
        return List.of(BOAT, CHEST_BOAT, FURNACE_BOAT, LARGE_BOAT);
    }

}
