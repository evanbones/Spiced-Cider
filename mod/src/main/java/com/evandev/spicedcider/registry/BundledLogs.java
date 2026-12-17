package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.content.block.BundledLogBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BundledLogs {
    public record Wood(String name, String modid, MapColor bark, MapColor stripped, boolean hasStripped) {
    }

    public static final List<Wood> WOODS = List.of(
            new Wood("cacao", "spicedcider", MapColor.TERRACOTTA_BROWN, MapColor.TERRACOTTA_ORANGE, true),
            new Wood("pear", "spicedcider", MapColor.TERRACOTTA_GRAY, MapColor.TERRACOTTA_WHITE, true),
            new Wood("avocado", "spicedcider", MapColor.TERRACOTTA_BROWN, MapColor.TERRACOTTA_YELLOW, true),
            new Wood("banana", "spicedcider", MapColor.TERRACOTTA_GREEN, MapColor.SAND, true),
            new Wood("apple", "bountifulfares", MapColor.PODZOL, MapColor.WOOD, true),
            new Wood("golden_apple", "bountifulfares", MapColor.GOLD, MapColor.WOOD, false),
            new Wood("orange", "bountifulfares", MapColor.TERRACOTTA_BROWN, MapColor.WOOD, true),
            new Wood("lemon", "bountifulfares", MapColor.TERRACOTTA_BROWN, MapColor.SAND, true),
            new Wood("plum", "bountifulfares", MapColor.TERRACOTTA_PURPLE, MapColor.TERRACOTTA_PINK, true),
            new Wood("palm", "bountifulfares", MapColor.TERRACOTTA_LIGHT_GRAY, MapColor.SAND, true));

    public static final List<DeferredBlock<BundledLogBlock>> BLOCKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    public static boolean isLoaded(Wood wood) {
        return wood.modid().equals("spicedcider") || ModList.get().isLoaded(wood.modid());
    }

    public static void register() {
        Map<String, DeferredBlock<BundledLogBlock>> stripped = new HashMap<>();
        for (Wood wood : WOODS) {
            if (!isLoaded(wood)) continue;
            if (wood.hasStripped()) {
                stripped.put(wood.name(), ModBlocks.BLOCKS.register("bundled_stripped_" + wood.name() + "_logs",
                        () -> new BundledLogBlock(null, properties(wood.stripped()))));
            }
            DeferredBlock<BundledLogBlock> target = stripped.getOrDefault(wood.name(), stripped.get("apple"));
            DeferredBlock<BundledLogBlock> bark = ModBlocks.BLOCKS.register("bundled_" + wood.name() + "_logs",
                    () -> new BundledLogBlock(target, properties(wood.bark())));
            BLOCKS.add(bark);
            ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(bark));
            ITEMS.addAll(BundledLogShapes.register("bundled_" + wood.name() + "_logs", bark));
            if (wood.hasStripped()) {
                BLOCKS.add(stripped.get(wood.name()));
                ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(stripped.get(wood.name())));
                ITEMS.addAll(BundledLogShapes.register("bundled_stripped_" + wood.name() + "_logs", stripped.get(wood.name())));
            }
        }
    }

    private static BlockBehaviour.Properties properties(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).mapColor(color);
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
