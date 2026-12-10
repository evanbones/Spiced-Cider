package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.content.block.thatch.ThatchBlock;
import com.evandev.spicedcider.content.block.thatch.ThatchSlabBlock;
import com.evandev.spicedcider.content.block.thatch.ThatchStairBlock;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class ModBuildingBlocks {
    public enum Kind { CUBE, PILLAR, STAIRS, SLAB, WALL }

    public enum Craft { NONE, SHAPE, MOSSY, POLISH, PILLAR, TILES }

    public record Def(String id, Kind kind, @Nullable String mod, String properties, @Nullable String parent,
                      String side, String top, String bottom, Craft craft, @Nullable String craftFrom,
                      List<String> cut, List<String> requires, String tool, @Nullable String needs,
                      @Nullable String gridFrom, boolean thatch) {
        public String path() {
            return ResourceLocation.parse(id).getPath();
        }

        public ResourceLocation location() {
            return ResourceLocation.parse(id);
        }

        public boolean available() {
            return mod == null || registrationMods().stream().allMatch(ModList.get()::isLoaded);
        }

        public List<String> registrationMods() {
            if (mod == null) return List.of();
            return Stream.concat(Stream.of(mod), requires.stream()).distinct().toList();
        }
    }

    public static final List<Def> DEFS = load();
    public static final Map<String, DeferredBlock<Block>> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> ITEMS = new LinkedHashMap<>();

    private static List<Def> load() {
        try (InputStream in = ModBuildingBlocks.class.getResourceAsStream("/spicedcider/building_blocks.json")) {
            return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<List<Def>>() {
            }.getType());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read building block definitions", e);
        }
    }

    public static void register() {
        for (Def def : DEFS) {
            if (!def.available()) continue;
            DeferredBlock<Block> block = ModBlocks.BLOCKS.register(def.path(), () -> create(def));
            BLOCKS.put(def.id(), block);
            ITEMS.put(def.id(), ModItems.ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (Def def : DEFS) {
            DeferredBlock<Block> block = BLOCKS.get(def.id());
            if (def.thatch() && block != null) fire.setFlammable(block.get(), 60, 20);
        }
    }

    private static Block lookup(String id) {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
        if (block == Blocks.AIR) {
            throw new IllegalStateException("Building block source " + id + " is not registered yet");
        }
        return block;
    }

    private static Block create(Def def) {
        Block source = lookup(def.properties());
        BlockState sourceState = source.defaultBlockState();
        int light = sourceState.getLightEmission();
        MapColor mapColor = source.defaultMapColor();
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(source)
                .lightLevel(state -> light)
                .mapColor(mapColor);
        if (def.thatch()) {
            properties.strength(0.5F).sound(SoundType.GRASS).noOcclusion();
            return switch (def.kind()) {
                case STAIRS -> new ThatchStairBlock(lookup(def.parent()).defaultBlockState(), properties);
                case SLAB -> new ThatchSlabBlock(properties);
                default -> new ThatchBlock(properties);
            };
        }
        return switch (def.kind()) {
            case CUBE -> new Block(properties);
            case PILLAR -> new RotatedPillarBlock(properties);
            case STAIRS -> new StairBlock(lookup(def.parent()).defaultBlockState(), properties);
            case SLAB -> new SlabBlock(properties);
            case WALL -> new WallBlock(properties.forceSolidOn());
        };
    }
}
