package com.evandev.spicedcider.compat.beams;

import com.evandev.spicedcider.SpicedCider;
import com.syl.beams.items.BeamItem;
import com.syl.beams.registry.BeamsWoodTypeRegistry;
import com.evandev.spicedcider.registry.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class BeamsContent {
    public static Item castIronBeam() {
        return new BeamItem(new Item.Properties().stacksTo(64), BeamsCompat.CAST_IRON);
    }

    public static Item stoneBeam(StoneBeams.Entry entry) {
        return new StoneBeamItem(new Item.Properties().stacksTo(64), entry.woodType(), entry.stone());
    }

    public static void registerCastIron(Supplier<Item> item) {
        BeamsWoodTypeRegistry.register(BeamsCompat.CAST_IRON, item.get(), ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "block/cast_iron_beam"));
        BeamMaterials.register(BeamsCompat.CAST_IRON, () -> ModBlocks.CAST_IRON_BLOCK.get().defaultBlockState());
    }

    public static void registerStone(StoneBeams.Entry entry, Supplier<Item> item) {
        BeamsWoodTypeRegistry.register(entry.woodType(), item.get(), entry.texture());
        BeamMaterials.register(entry.woodType(), () -> BuiltInRegistries.BLOCK.get(entry.stone()).defaultBlockState());
    }
}
