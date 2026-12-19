package com.evandev.spicedcider.content.wallpaper;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Wallpapers {
    public static final Map<String, MapColor> DESIGNS = new LinkedHashMap<>();
    public static final TagKey<Block> WALLPAPERABLE = BlockTags.create(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wallpaperable"));
    public static final Map<String, DeferredItem<WallpaperRollItem>> ROLLS = new LinkedHashMap<>();
    public static DeferredBlock<WallpaperBlock> WALLPAPER;
    public static final Map<SkirtingBoard, DeferredItem<SkirtingBoardItem>> SKIRTING_BOARDS = new EnumMap<>(SkirtingBoard.class);

    static {
        DESIGNS.put("white", MapColor.SNOW);
        DESIGNS.put("light_gray", MapColor.COLOR_LIGHT_GRAY);
        DESIGNS.put("gray", MapColor.COLOR_GRAY);
        DESIGNS.put("black", MapColor.COLOR_BLACK);
        DESIGNS.put("brown", MapColor.COLOR_BROWN);
        DESIGNS.put("red", MapColor.COLOR_RED);
        DESIGNS.put("orange", MapColor.COLOR_ORANGE);
        DESIGNS.put("yellow", MapColor.COLOR_YELLOW);
        DESIGNS.put("lime", MapColor.COLOR_LIGHT_GREEN);
        DESIGNS.put("green", MapColor.COLOR_GREEN);
        DESIGNS.put("cyan", MapColor.COLOR_CYAN);
        DESIGNS.put("light_blue", MapColor.COLOR_LIGHT_BLUE);
        DESIGNS.put("blue", MapColor.COLOR_BLUE);
        DESIGNS.put("purple", MapColor.COLOR_PURPLE);
        DESIGNS.put("magenta", MapColor.COLOR_MAGENTA);
        DESIGNS.put("pink", MapColor.COLOR_PINK);
        DESIGNS.put("maroon", MapColor.COLOR_RED);
        DESIGNS.put("rose", MapColor.COLOR_PINK);
        DESIGNS.put("coral", MapColor.COLOR_ORANGE);
        DESIGNS.put("ginger", MapColor.COLOR_ORANGE);
        DESIGNS.put("tan", MapColor.COLOR_BROWN);
        DESIGNS.put("beige", MapColor.COLOR_BROWN);
        DESIGNS.put("amber", MapColor.COLOR_ORANGE);
        DESIGNS.put("olive", MapColor.COLOR_GREEN);
        DESIGNS.put("forest", MapColor.COLOR_GREEN);
        DESIGNS.put("verdant", MapColor.COLOR_GREEN);
        DESIGNS.put("teal", MapColor.COLOR_CYAN);
        DESIGNS.put("mint", MapColor.COLOR_LIGHT_GREEN);
        DESIGNS.put("aqua", MapColor.COLOR_CYAN);
        DESIGNS.put("slate", MapColor.COLOR_GRAY);
        DESIGNS.put("navy", MapColor.COLOR_BLUE);
        DESIGNS.put("indigo", MapColor.COLOR_PURPLE);
        DESIGNS.put("primary", MapColor.COLOR_BLUE);
        DESIGNS.put("frosted", MapColor.ICE);
        DESIGNS.put("clouds", MapColor.SNOW);
        DESIGNS.put("stars", MapColor.COLOR_BLUE);
        DESIGNS.put("bricks", MapColor.COLOR_RED);
        DESIGNS.put("cozy", MapColor.COLOR_ORANGE);
        DESIGNS.put("oasis", MapColor.SAND);
        DESIGNS.put("floral", MapColor.COLOR_PINK);
        DESIGNS.put("pineapple", MapColor.COLOR_YELLOW);
        DESIGNS.put("ocean", MapColor.COLOR_CYAN);
        DESIGNS.put("ash", MapColor.COLOR_LIGHT_GRAY);
    }

    public static void register() {
        WALLPAPER = ModBlocks.BLOCKS.register("wallpaper", () -> new WallpaperBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(ModSounds.WALLPAPER).ignitedByLava()));
        DESIGNS.keySet().forEach(name -> ROLLS.put(name, ModItems.ITEMS.register(name + "_wallpaper_roll", () -> new WallpaperRollItem(new Item.Properties(), name))));
        for (SkirtingBoard board : SkirtingBoard.values()) {
            if (board == SkirtingBoard.NONE) continue;
            SKIRTING_BOARDS.put(board, ModItems.ITEMS.register(board.getSerializedName() + "_skirting_board", () -> new SkirtingBoardItem(new Item.Properties(), board)));
        }
    }

    public static boolean canPaper(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(WALLPAPERABLE) && !state.hasBlockEntity() && state.isCollisionShapeFullBlock(level, pos);
    }

    public static Item roll(String design) {
        return ROLLS.get(design).get();
    }

    public static Item skirtingBoard(SkirtingBoard board) {
        return SKIRTING_BOARDS.get(board).get();
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            ROLLS.values().forEach(item -> event.accept(item.get(), vis));
            SKIRTING_BOARDS.values().forEach(item -> event.accept(item.get(), vis));
        }
    }
}
