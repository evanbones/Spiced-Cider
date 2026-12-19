package com.evandev.spicedcider.compat.nomansland;

import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.List;

public class TrimmedPlankShapes {
    public static final List<String> WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped");
    private static final List<String> FIREPROOF = List.of("crimson", "warped");
    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();
    public static DeferredBlock<StairBlock> OAK_STAIRS;
    public static DeferredBlock<SlabBlock> OAK_SLAB;

    public static void register() {
        for (String wood : WOODS) {
            DeferredBlock<StairBlock> stairs = ModBlocks.BLOCKS.register("trimmed_" + wood + "_stairs",
                    () -> new StairBlock(trimmed(wood).defaultBlockState(), properties(trimmed(wood))));
            DeferredBlock<SlabBlock> slab = ModBlocks.BLOCKS.register("trimmed_" + wood + "_slab", () -> new SlabBlock(properties(trimmed(wood))));
            ModItems.ITEMS.registerSimpleBlockItem(stairs);
            ModItems.ITEMS.registerSimpleBlockItem(slab);
            if (!FIREPROOF.contains(wood)) {
                BLOCKS.add(stairs);
                BLOCKS.add(slab);
            }
            if (wood.equals("oak")) {
                OAK_STAIRS = stairs;
                OAK_SLAB = slab;
            }
        }
    }

    private static Block trimmed(String wood) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("nomansland", "trimmed_" + wood + "_planks")).orElse(Blocks.OAK_PLANKS);
    }

    public static BlockBehaviour.Properties properties(Block base) {
        return BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor());
    }

    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        BLOCKS.forEach(block -> fire.setFlammable(block.get(), 5, 20));
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() != CreativeModeTabs.BUILDING_BLOCKS) return;
        for (String wood : WOODS) {
            event.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("spicedcider", "trimmed_" + wood + "_stairs")), vis);
            event.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("spicedcider", "trimmed_" + wood + "_slab")), vis);
        }
    }
}
