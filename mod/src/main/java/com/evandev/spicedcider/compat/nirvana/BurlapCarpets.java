package com.evandev.spicedcider.compat.nirvana;

import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class BurlapCarpets {
    public static final List<String> COLORS = List.of("", "white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow",
            "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink");
    public static final List<String> KINDS = List.of("burlap", "woven_burlap");

    public static final List<DeferredBlock<CarpetBlock>> BLOCKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    public static boolean isLoaded() {
        return ModList.get().isLoaded("nirvana");
    }

    public static List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (String kind : KINDS) {
            for (String color : COLORS) {
                ids.add((color.isEmpty() ? "" : color + "_") + kind + "_carpet");
            }
        }
        return ids;
    }

    public static Stream<ResourceLocation> locations() {
        return ids().stream().map(id -> ResourceLocation.fromNamespaceAndPath("spicedcider", id));
    }

    public static void register() {
        if (!isLoaded()) return;
        for (String id : ids()) {
            boolean woven = id.contains("woven");
            DeferredBlock<CarpetBlock> block = ModBlocks.BLOCKS.register(id, () -> woven
                    ? new WovenBurlapCarpetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CARPET))
                    : new BurlapCarpetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CARPET)));
            BLOCKS.add(block);
            ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        BLOCKS.forEach(block -> fire.setFlammable(block.get(), 60, 20));
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            ITEMS.forEach(item -> event.accept(item.get(), vis));
        }
    }
}
