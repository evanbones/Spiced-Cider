package com.evandev.spicedcider.compat.valhelsia;

import com.evandev.spicedcider.content.block.BundledLogBlock;
import com.evandev.spicedcider.registry.BundledLogShapes;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import com.stal111.valhelsia_structures.common.block.CutPostBlock;
import com.stal111.valhelsia_structures.common.block.PostBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;

public class CherryPosts {
    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    public static void register() {
        add(ModBlocks.BLOCKS.register("cherry_post",
                () -> new PostBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG).noOcclusion())));
        add(ModBlocks.BLOCKS.register("stripped_cherry_post",
                () -> new PostBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG).noOcclusion())));
        add(ModBlocks.BLOCKS.register("cut_cherry_post",
                () -> new CutPostBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG).mapColor(MapColor.TERRACOTTA_GRAY).noOcclusion())));
        add(ModBlocks.BLOCKS.register("cut_stripped_cherry_post",
                () -> new CutPostBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG).mapColor(MapColor.TERRACOTTA_PINK).noOcclusion())));
        DeferredBlock<BundledLogBlock> bundledStripped = ModBlocks.BLOCKS.register("bundled_stripped_cherry_posts",
                () -> new BundledLogBlock(null, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG)));
        DeferredBlock<BundledLogBlock> bundled = ModBlocks.BLOCKS.register("bundled_cherry_posts",
                () -> new BundledLogBlock(bundledStripped, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG)));
        add(bundled);
        ITEMS.addAll(BundledLogShapes.register("bundled_cherry_posts", bundled));
        add(bundledStripped);
        ITEMS.addAll(BundledLogShapes.register("bundled_stripped_cherry_posts", bundledStripped));
    }

    private static void add(DeferredBlock<? extends Block> block) {
        BLOCKS.add(block);
        ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block));
    }

    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        BLOCKS.forEach(block -> fire.setFlammable(block.get(), 5, 5));
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            ITEMS.forEach(item -> event.accept(item.get(), vis));
        }
    }
}
