package com.evandev.spicedcider.compat.firevariants;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModFireBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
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
        pit("calcite_sulfur_fire_ring", "stone_sulfur_fire_ring", ModFireBlocks.SULFUR_LIGHT - 5, MapColor.TERRACOTTA_WHITE, SoundType.CALCITE);
        if (glowlight) pit("dimstone_glowlight_fire_ring", "stone_glowlight_fire_ring", 10, MapColor.TERRACOTTA_BROWN, SoundType.STONE);
        if (cupric) pit("dripstone_cupric_fire_ring", "stone_cupric_fire_ring", 5, MapColor.TERRACOTTA_BROWN, SoundType.DRIPSTONE_BLOCK);
    }

    private static void pit(String name, String oldName, int light, MapColor color, SoundType sound) {
        DeferredBlock<Block> block = ModBlocks.BLOCKS.register(name, () -> new FireRingBlock(false, 1, 210, BlockBehaviour.Properties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F)
                .sound(sound)
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? light : 0)
                .noOcclusion()
                .ignitedByLava()));
        DeferredItem<BlockItem> item = ModItems.ITEMS.registerSimpleBlockItem(block);
        ResourceLocation old = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, oldName);
        ModBlocks.BLOCKS.addAlias(old, block.getId());
        ModItems.ITEMS.addAlias(old, item.getId());
        FIRE_PITS.add(block);
        FIRE_PIT_ITEMS.add(item);
    }

    public static void addToBlockEntity(BlockEntityTypeAddBlocksEvent event) {
        event.modify(PPBlockEntities.FIRE_RING.get(), FIRE_PITS.stream().map(DeferredBlock::get).toArray(Block[]::new));
    }
}
