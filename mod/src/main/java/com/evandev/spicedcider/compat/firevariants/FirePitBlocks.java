package com.evandev.spicedcider.compat.firevariants;

import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModFireBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import tallestred.piglinproliferation.common.blockentities.PPBlockEntities;
import tallestred.piglinproliferation.common.blocks.FireRingBlock;

import java.util.ArrayList;
import java.util.List;

public class FirePitBlocks {
    public static final List<DeferredBlock<Block>> FIRE_PITS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> FIRE_PIT_ITEMS = new ArrayList<>();

    public static void register(boolean glowlight, boolean cupric) {
        pit("stone_sulfur_fire_ring", ModFireBlocks.SULFUR_LIGHT - 5);
        if (glowlight) pit("stone_glowlight_fire_ring", 10);
        if (cupric) pit("stone_cupric_fire_ring", 5);
    }

    private static void pit(String name, int light) {
        DeferredBlock<Block> block = ModBlocks.BLOCKS.register(name, () -> new FireRingBlock(false, 1, 210, BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? light : 0)
                .noOcclusion()
                .ignitedByLava()));
        FIRE_PITS.add(block);
        FIRE_PIT_ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block));
    }

    public static void addToBlockEntity(BlockEntityTypeAddBlocksEvent event) {
        event.modify(PPBlockEntities.FIRE_RING.get(), FIRE_PITS.stream().map(DeferredBlock::get).toArray(Block[]::new));
    }
}
