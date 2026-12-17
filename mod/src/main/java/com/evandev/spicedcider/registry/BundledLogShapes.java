package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.content.block.CabinSlabBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;

public class BundledLogShapes {
    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();

    public static List<DeferredItem<BlockItem>> register(String baseName, DeferredBlock<? extends Block> base) {
        String stem = baseName.substring(0, baseName.length() - 1);
        DeferredBlock<StairBlock> stairs = ModBlocks.BLOCKS.register(stem + "_stairs",
                () -> new StairBlock(base.get().defaultBlockState(), properties(base.get())));
        DeferredBlock<CabinSlabBlock> slab = ModBlocks.BLOCKS.register(stem + "_slab",
                () -> new CabinSlabBlock(properties(base.get())));
        BLOCKS.add(stairs);
        BLOCKS.add(slab);
        return List.of(ModItems.ITEMS.registerSimpleBlockItem(stairs), ModItems.ITEMS.registerSimpleBlockItem(slab));
    }

    private static BlockBehaviour.Properties properties(Block base) {
        return BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor());
    }

    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        BLOCKS.forEach(block -> fire.setFlammable(block.get(), 5, 5));
    }
}
