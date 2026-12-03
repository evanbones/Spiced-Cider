package com.evandev.spicedcider.compat.chimes;

import com.cicada.chimes.block.BambooWindChimeBlock;
import com.cicada.chimes.block.CarvedBambooWindChimeBlock;
import com.cicada.chimes.block.ChimesBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RedBambooChimes {
    public static DeferredBlock<BambooWindChimeBlock> CHIMES;
    public static DeferredBlock<CarvedBambooWindChimeBlock> CARVED_CHIMES;
    private static DeferredItem<BlockItem> chimesItem;
    private static DeferredItem<BlockItem> carvedChimesItem;

    public static void registerBlocks(DeferredRegister.Blocks blocks) {
        CHIMES = blocks.register("red_bamboo_chimes", () -> new BambooWindChimeBlock(BlockBehaviour.Properties.of()
                .strength(0.5F, 0.25F).sound(SoundType.BAMBOO)));
        CARVED_CHIMES = blocks.register("carved_red_bamboo_chimes", () -> new CarvedBambooWindChimeBlock(BlockBehaviour.Properties.of()
                .strength(0.5F, 0.25F).sound(SoundType.SCAFFOLDING)));
    }

    public static void registerItems(DeferredRegister.Items items) {
        chimesItem = items.registerSimpleBlockItem(CHIMES);
        carvedChimesItem = items.registerSimpleBlockItem(CARVED_CHIMES);
    }

    public static boolean isLoaded() {
        return CHIMES != null;
    }

    public static boolean isRed(BlockState state) {
        return isLoaded() && state.is(CHIMES.get());
    }

    public static boolean isRedCarved(BlockState state) {
        return isLoaded() && state.is(CARVED_CHIMES.get());
    }

    public static boolean isAnyRed(BlockState state) {
        return isRed(state) || isRedCarved(state);
    }

    public static Block asBambooEquivalent(Block block) {
        if (!isLoaded()) return block;
        if (block == CHIMES.get()) return ChimesBlocks.BAMBOO_WIND_CHIME;
        if (block == CARVED_CHIMES.get()) return ChimesBlocks.CARVED_BAMBOO_WIND_CHIME;
        return block;
    }

    public static void addToBlockEntity(BlockEntityTypeAddBlocksEvent event) {
        if (!isLoaded()) return;
        event.modify(ChimesBlocks.BAMBOO_WIND_CHIME_BLOCK_ENTITY, CHIMES.get(), CARVED_CHIMES.get());
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (!isLoaded() || event.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) return;
        event.accept(chimesItem.get(), vis);
        event.accept(carvedChimesItem.get(), vis);
    }
}
