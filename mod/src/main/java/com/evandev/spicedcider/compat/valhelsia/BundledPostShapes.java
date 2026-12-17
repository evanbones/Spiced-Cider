package com.evandev.spicedcider.compat.valhelsia;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.block.CabinSlabBlock;
import com.evandev.spicedcider.resource.MemoryPack;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BundledPostShapes {
    private static final Pattern BUNDLED = Pattern.compile("((?:[^/]+/)*)bundled_(.+)_posts");
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private record Entry(String stem, ResourceLocation base, String texture, Block stairs, Block slab) {
    }

    public static void register(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.POTION)) return;
        List<ResourceLocation> bases = BuiltInRegistries.BLOCK.keySet().stream()
                .filter(id -> !id.getNamespace().equals(SpicedCider.MOD_ID) && BUNDLED.matcher(id.getPath()).matches())
                .filter(id -> BuiltInRegistries.BLOCK.get(id).asItem() != Items.AIR)
                .sorted(Comparator.comparing((ResourceLocation id) -> !id.getNamespace().equals("valhelsia_structures")).thenComparing(ResourceLocation::toString))
                .toList();
        Set<String> used = new HashSet<>();
        for (ResourceLocation id : bases) {
            Matcher matcher = BUNDLED.matcher(id.getPath());
            if (!matcher.matches()) continue;
            String dir = matcher.group(1);
            String stem = "bundled_" + matcher.group(2) + "_post";
            if (!used.add(stem)) {
                String[] parts = dir.split("/");
                stem = (parts.length > 0 && !parts[parts.length - 1].isEmpty() ? parts[parts.length - 1] : id.getNamespace()) + "_" + stem;
                if (!used.add(stem)) continue;
            }
            Block base = BuiltInRegistries.BLOCK.get(id);
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor());
            Block stairs = register(stem + "_stairs", new Stairs(base, properties));
            Block slab = register(stem + "_slab", new Slab(base, properties));
            String texture = id.getNamespace() + ":block/" + dir + "bundled_posts/bundled_" + matcher.group(2) + "_posts";
            ENTRIES.add(new Entry(stem, id, texture, stairs, slab));
        }
        if (!ENTRIES.isEmpty()) SpicedCider.LOGGER.info("Registered stairs and slabs for {} bundled post blocks", ENTRIES.size());
    }

    private static Block register(String name, Block block) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, name);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()) {
            @Override
            public Component getName(ItemStack stack) {
                return block.getName();
            }
        });
        return block;
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() != CreativeModeTabs.BUILDING_BLOCKS) return;
        for (Entry entry : ENTRIES) {
            event.accept(entry.stairs(), vis);
            event.accept(entry.slab(), vis);
        }
    }

    public static void addPacks(AddPackFindersEvent event) {
        if (ENTRIES.isEmpty()) return;
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            MemoryPack pack = new MemoryPack("spicedcider_bundled_post_shapes", PackType.CLIENT_RESOURCES);
            JsonObject lang = new JsonObject();
            JsonElement stairsState = template("blockstates/bundled_cherry_post_stairs.json");
            JsonElement slabState = template("blockstates/bundled_cherry_post_slab.json");
            for (Entry entry : ENTRIES) {
                String stairs = entry.stem() + "_stairs";
                String slab = entry.stem() + "_slab";
                String model = SpicedCider.MOD_ID + ":block/";
                pack.add(file("blockstates/" + stairs + ".json"), JsonParser.parseString(stairsState.toString()
                        .replace("spicedcider:block/bundled_cherry_post_stairs", model + stairs)));
                pack.add(file("blockstates/" + slab + ".json"), JsonParser.parseString(slabState.toString()
                        .replace("spicedcider:block/bundled_cherry_post_slab", model + slab)));
                pack.add(file("models/block/" + stairs + ".json"), shapeModel("minecraft:block/stairs", entry.texture()));
                pack.add(file("models/block/" + stairs + "_inner.json"), shapeModel("minecraft:block/inner_stairs", entry.texture()));
                pack.add(file("models/block/" + stairs + "_outer.json"), shapeModel("minecraft:block/outer_stairs", entry.texture()));
                pack.add(file("models/block/" + slab + ".json"), cabinModel("slab", entry.texture()));
                pack.add(file("models/block/" + slab + "_top.json"), cabinModel("slab_top", entry.texture()));
                pack.add(file("models/block/" + slab + "_double.json"), cabinModel("slab_double", entry.texture()));
                pack.add(file("models/item/" + stairs + ".json"), parent(model + stairs));
                pack.add(file("models/item/" + slab + ".json"), parent(model + slab));
                lang.addProperty("block.spicedcider." + stairs, title(stairs));
                lang.addProperty("block.spicedcider." + slab, title(slab));
            }
            pack.add(file("lang/en_us.json"), lang);
            pack.addToRepository(event);
        } else if (event.getPackType() == PackType.SERVER_DATA) {
            MemoryPack pack = new MemoryPack("spicedcider_bundled_post_shapes", PackType.SERVER_DATA);
            boolean sawmill = ModList.get().isLoaded("woodworks");
            JsonArray stairsTag = new JsonArray();
            JsonArray slabTag = new JsonArray();
            for (Entry entry : ENTRIES) {
                String stairs = SpicedCider.MOD_ID + ":" + entry.stem() + "_stairs";
                String slab = SpicedCider.MOD_ID + ":" + entry.stem() + "_slab";
                stairsTag.add(stairs);
                slabTag.add(slab);
                pack.add(file("loot_table/blocks/" + entry.stem() + "_stairs.json"), loot(stairs, false));
                pack.add(file("loot_table/blocks/" + entry.stem() + "_slab.json"), loot(slab, true));
                pack.add(file("recipe/bundled_logs/" + entry.stem() + "_stairs.json"), shaped(entry.base(), stairs, 4, "bundled_log_stairs", "#  ", "## ", "###"));
                pack.add(file("recipe/bundled_logs/" + entry.stem() + "_slab.json"), shaped(entry.base(), slab, 6, "bundled_log_slab", "###"));
                if (sawmill) {
                    pack.add(file("recipe/bundled_logs/" + entry.stem() + "_stairs_sawing.json"), sawing(entry.base(), stairs));
                    pack.add(file("recipe/bundled_logs/" + entry.stem() + "_slab_sawing.json"), sawing(entry.base(), slab));
                }
            }
            JsonObject shapes = new JsonObject();
            for (Entry entry : ENTRIES) {
                JsonArray group = new JsonArray();
                group.add(SpicedCider.MOD_ID + ":" + entry.stem() + "_stairs");
                group.add(SpicedCider.MOD_ID + ":" + entry.stem() + "_slab");
                group.add("clutternomore:" + SpicedCider.MOD_ID + "/" + entry.stem() + "_step");
                group.add("clutternomore:" + SpicedCider.MOD_ID + "/vertical_" + entry.stem() + "_slab");
                shapes.add(entry.base().toString(), group);
            }
            JsonObject shapeMap = new JsonObject();
            shapeMap.addProperty("priority", 1000);
            shapeMap.add("add", shapes);
            pack.add(ResourceLocation.fromNamespaceAndPath("clutternomore", "shape_map/bundled_post_shapes.json"), shapeMap);
            JsonArray all = new JsonArray();
            all.addAll(stairsTag);
            all.addAll(slabTag);
            for (String kind : List.of("block", "item")) {
                pack.add(tag("minecraft", kind + "/wooden_stairs"), tagJson(stairsTag));
                pack.add(tag("minecraft", kind + "/wooden_slabs"), tagJson(slabTag));
            }
            pack.add(tag("minecraft", "block/mineable/axe"), tagJson(all));
            pack.addToRepository(event);
        }
    }

    private static JsonElement template(String path) {
        try (InputStream stream = BundledPostShapes.class.getResourceAsStream("/assets/spicedcider/" + path)) {
            if (stream == null) throw new IOException("missing " + path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ResourceLocation file(String path) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, path);
    }

    private static ResourceLocation tag(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, "tags/" + path + ".json");
    }

    private static JsonObject variant(String model) {
        JsonObject object = new JsonObject();
        object.addProperty("model", model);
        return object;
    }

    private static JsonObject parent(String model) {
        JsonObject object = new JsonObject();
        object.addProperty("parent", model);
        return object;
    }

    private static JsonObject shapeModel(String parent, String texture) {
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", texture + "_top");
        textures.addProperty("top", texture + "_top");
        textures.addProperty("side", texture);
        JsonObject model = parent(parent);
        model.add("textures", textures);
        return model;
    }

    private static JsonObject cabinModel(String shape, String texture) {
        JsonObject textures = new JsonObject();
        textures.addProperty("end", texture + "_top");
        textures.addProperty("side", texture);
        textures.addProperty("top", texture + "_top");
        textures.addProperty("bottom", texture + "_top");
        JsonObject model = parent(SpicedCider.MOD_ID + ":block/template_cabin_" + shape);
        model.add("textures", textures);
        return model;
    }

    private static String title(String path) {
        StringBuilder out = new StringBuilder();
        for (String word : path.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return out.toString();
    }

    private static JsonObject tagJson(JsonArray values) {
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        tag.add("values", values);
        return tag;
    }

    private static JsonObject item(String id, int count) {
        JsonObject result = new JsonObject();
        result.addProperty("id", id);
        result.addProperty("count", count);
        return result;
    }

    private static JsonObject shaped(ResourceLocation base, String result, int count, String group, String... pattern) {
        JsonObject key = new JsonObject();
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", base.toString());
        key.add("#", ingredient);
        JsonArray rows = new JsonArray();
        for (String row : pattern) rows.add(row);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "building");
        recipe.addProperty("group", group);
        recipe.add("key", key);
        recipe.add("pattern", rows);
        recipe.add("result", item(result, count));
        return recipe;
    }

    private static JsonObject sawing(ResourceLocation base, String result) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", base.toString());
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "woodworks:sawmill");
        recipe.add("ingredient", ingredient);
        recipe.add("result", item(result, 1));
        return recipe;
    }

    private static JsonObject loot(String id, boolean slab) {
        JsonArray functions = new JsonArray();
        if (slab) {
            JsonObject properties = new JsonObject();
            properties.addProperty("type", "double");
            JsonObject condition = new JsonObject();
            condition.addProperty("condition", "minecraft:block_state_property");
            condition.addProperty("block", id);
            condition.add("properties", properties);
            JsonArray conditions = new JsonArray();
            conditions.add(condition);
            JsonObject setCount = new JsonObject();
            setCount.addProperty("function", "minecraft:set_count");
            setCount.addProperty("count", 2.0);
            setCount.addProperty("add", false);
            setCount.add("conditions", conditions);
            functions.add(setCount);
        }
        JsonObject decay = new JsonObject();
        decay.addProperty("function", "minecraft:explosion_decay");
        functions.add(decay);
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", id);
        entry.add("functions", functions);
        JsonArray entries = new JsonArray();
        entries.add(entry);
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        pool.add("entries", entries);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        table.add("pools", pools);
        return table;
    }

    private static MutableComponent shapeName(Block base, String shape) {
        String name = Language.getInstance().getOrDefault(base.getDescriptionId());
        if (name.endsWith("s")) name = name.substring(0, name.length() - 1);
        return Component.translatable("block.spicedcider.bundled_post_" + shape, name);
    }

    private static class Stairs extends StairBlock {
        private final Block base;

        Stairs(Block base, Properties properties) {
            super(base.defaultBlockState(), properties);
            this.base = base;
        }

        @Override
        public MutableComponent getName() {
            return shapeName(base, "stairs");
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return base.defaultBlockState().getFlammability(level, pos, direction);
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return base.defaultBlockState().getFireSpreadSpeed(level, pos, direction);
        }
    }

    private static class Slab extends CabinSlabBlock {
        private final Block base;

        Slab(Block base, Properties properties) {
            super(properties);
            this.base = base;
        }

        @Override
        public MutableComponent getName() {
            return shapeName(base, "slab");
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return base.defaultBlockState().getFlammability(level, pos, direction);
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return base.defaultBlockState().getFireSpreadSpeed(level, pos, direction);
        }
    }
}
