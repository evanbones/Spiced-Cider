package com.evandev.spicedcider.compat.firevariants;

import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModFireBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import vectorwing.blockbox.common.block.BrazierBlock;

import java.util.ArrayList;
import java.util.List;

public class PyreBlocks {
    public static final List<DeferredBlock<Block>> PYRES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> PYRE_ITEMS = new ArrayList<>();

    public static void register(boolean glowlight, boolean cupric) {
        pyre("sulfur_pyre", Blocks.SOUL_LANTERN, ModFireBlocks.SULFUR_LIGHT);
        if (glowlight) pyre("glowlight_pyre", Blocks.LANTERN, 15);
        if (cupric) pyre("cupric_pyre", Blocks.SOUL_LANTERN, 10);
    }

    private static void pyre(String name, Block base, int light) {
        DeferredBlock<Block> block = ModBlocks.BLOCKS.register(name, () -> new BrazierBlock(1, BlockBehaviour.Properties.ofFullCopy(base)
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? light : 0)));
        PYRES.add(block);
        PYRE_ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block));
    }
}
