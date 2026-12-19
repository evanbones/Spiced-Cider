package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.architectspalette.ArchitectsPaletteCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

public class ModBoatTypes {
    private static final ResourceLocation LUMINOUS_PLANKS = ResourceLocation.fromNamespaceAndPath("infernalexp", "luminous_planks");
    private static final ResourceLocation POWDERY_PLANKS = ResourceLocation.fromNamespaceAndPath("mynethersdelight", "powdery_planks");

    @SuppressWarnings("unused")
    public static final EnumProxy<Boat.Type> TWISTED = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) ArchitectsPaletteCompat::twistedPlanks,
            SpicedCider.MOD_ID + ":twisted",
            (Supplier<Item>) () -> ModItems.TWISTED_BOAT != null ? ModItems.TWISTED_BOAT.get() : Items.AIR,
            (Supplier<Item>) () -> ModItems.TWISTED_CHEST_BOAT != null ? ModItems.TWISTED_CHEST_BOAT.get() : Items.AIR,
            (Supplier<Item>) () -> Items.STICK,
            false);

    @SuppressWarnings("unused")
    public static final EnumProxy<Boat.Type> LUMINOUS = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> BuiltInRegistries.BLOCK.getOptional(LUMINOUS_PLANKS).orElse(Blocks.CRIMSON_PLANKS),
            SpicedCider.MOD_ID + ":luminous",
            (Supplier<Item>) () -> ModItems.LUMINOUS_BOATS.isEmpty() ? Items.AIR : ModItems.LUMINOUS_BOATS.get(0).get(),
            (Supplier<Item>) () -> ModItems.LUMINOUS_BOATS.isEmpty() ? Items.AIR : ModItems.LUMINOUS_BOATS.get(1).get(),
            (Supplier<Item>) () -> Items.STICK,
            false);

    @SuppressWarnings("unused")
    public static final EnumProxy<Boat.Type> POWDERY = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> BuiltInRegistries.BLOCK.getOptional(POWDERY_PLANKS).orElse(Blocks.BAMBOO_PLANKS),
            SpicedCider.MOD_ID + ":powdery",
            (Supplier<Item>) () -> ModItems.POWDERY_BOATS.isEmpty() ? Items.AIR : ModItems.POWDERY_BOATS.get(0).get(),
            (Supplier<Item>) () -> ModItems.POWDERY_BOATS.isEmpty() ? Items.AIR : ModItems.POWDERY_BOATS.get(1).get(),
            (Supplier<Item>) () -> Items.STICK,
            true);
}
