package com.evandev.spicedcider.client.windfx.foliage;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.windfx.WindFx;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class FoliageProfiles {
    public static final FileToIdConverter LISTER = FileToIdConverter.json("windfx/foliage_profiles");
    private static final Object NO_PROFILE = new Object();
    private static final Map<Block, Object> CACHE = new ConcurrentHashMap<>();
    private static volatile List<FoliageProfile> profiles = List.of();

    @Nullable
    public static FoliageProfile get(BlockState state) {
        return get(state.getBlock());
    }

    @Nullable
    public static FoliageProfile get(Block block) {
        Object cached = CACHE.get(block);
        if (cached == null) {
            FoliageProfile resolved = resolve(block);
            cached = resolved == null ? NO_PROFILE : resolved;
            CACHE.put(block, cached);
        }
        return cached == NO_PROFILE ? null : (FoliageProfile) cached;
    }

    @Nullable
    public static FoliageProfile resolveUncached(Block block) {
        return resolve(block);
    }

    public static List<FoliageProfile> all() {
        return profiles;
    }

    public static void clearCache() {
        CACHE.clear();
    }

    @Nullable
    private static FoliageProfile resolve(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        Holder<Block> holder = block.builtInRegistryHolder();
        for (FoliageProfile profile : profiles) {
            if (matches(profile, id, holder)) {
                return profile.type() == FoliageType.NONE ? null : profile;
            }
        }
        return null;
    }

    private static boolean matches(FoliageProfile profile, ResourceLocation id, Holder<Block> holder) {
        if (profile.blocks().contains(id)) return true;
        for (TagKey<Block> tag : profile.tags()) {
            if (holder.is(tag)) return true;
        }
        return false;
    }

    static void apply(List<FoliageProfile> loaded) {
        List<FoliageProfile> sorted = new ArrayList<>(loaded);
        sorted.sort(Comparator.comparingInt(FoliageProfile::priority).reversed()
                .thenComparing(profile -> profile.id().toString()));
        profiles = List.copyOf(sorted);
        CACHE.clear();
    }

    public static SimplePreparableReloadListener<List<FoliageProfile>> reloadListener() {
        return new SimplePreparableReloadListener<>() {
            @Override
            protected List<FoliageProfile> prepare(ResourceManager manager, ProfilerFiller profiler) {
                return load(manager);
            }

            @Override
            protected void apply(List<FoliageProfile> loaded, ResourceManager manager, ProfilerFiller profiler) {
                FoliageProfiles.apply(loaded);
                WindFx.onProfilesReloaded();
            }
        };
    }

    static List<FoliageProfile> load(ResourceManager manager) {
        List<FoliageProfile> loaded = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> entry : LISTER.listMatchingResources(manager).entrySet()) {
            ResourceLocation file = LISTER.fileToId(entry.getKey());
            JsonObject root;
            try (Reader reader = entry.getValue().openAsReader()) {
                root = JsonParser.parseReader(reader).getAsJsonObject();
            } catch (Exception e) {
                SpicedCider.LOGGER.warn("Skipping foliage profile file {}: {}", file, e.getMessage());
                continue;
            }
            for (Map.Entry<String, JsonElement> named : root.entrySet()) {
                ResourceLocation id = file.withSuffix("/" + named.getKey());
                try {
                    loaded.add(parse(id, named.getValue().getAsJsonObject()));
                } catch (Exception e) {
                    SpicedCider.LOGGER.warn("Skipping foliage profile {}: {}", id, e.getMessage());
                }
            }
        }
        return loaded;
    }

    public static FoliageProfile parse(ResourceLocation id, JsonObject json) {
        FoliageType type = FoliageType.parse(json.get("type").getAsString());
        int priority = json.has("priority") ? json.get("priority").getAsInt() : 0;
        if (priority < -10000 || priority > 10000) throw new IllegalArgumentException("priority out of range");
        boolean interactive = json.has("interactive") ? json.get("interactive").getAsBoolean() : type.defaultInteractive();
        float start = number(json, "sway_start", 1.0F, 0.0F, 4.0F);
        float heightScale = number(json, "height_scale", 1.0F, 0.0625F, 16.0F);
        float interactionHeight = number(json, "interaction_height_scale", 1.0F, 0.0625F, 16.0F);
        float sway = number(json, "sway_strength", 1.0F, 0.0F, 4.0F);
        float interaction = number(json, "interaction_strength", 1.0F, 0.0F, 4.0F);
        Set<ResourceLocation> blocks = new HashSet<>();
        Set<TagKey<Block>> tags = new HashSet<>();
        JsonElement selectors = json.get("blocks");
        JsonArray list;
        if (selectors.isJsonArray()) {
            list = selectors.getAsJsonArray();
        } else {
            list = new JsonArray();
            list.add(selectors);
        }
        for (JsonElement element : list) {
            String selector = element.getAsString();
            if (selector.startsWith("#")) {
                tags.add(TagKey.create(Registries.BLOCK, ResourceLocation.parse(selector.substring(1))));
            } else {
                blocks.add(ResourceLocation.parse(selector));
            }
        }
        if (blocks.isEmpty() && tags.isEmpty()) throw new IllegalArgumentException("no blocks");
        if (type == FoliageType.LEAVES || type == FoliageType.NONE) interactive = false;
        return new FoliageProfile(id, type, priority, interactive, start, heightScale, interactionHeight, sway, interaction,
                Set.copyOf(blocks), Set.copyOf(tags));
    }

    private static float number(JsonObject json, String key, float fallback, float min, float max) {
        if (!json.has(key)) return fallback;
        float value = json.get(key).getAsFloat();
        if (!(value >= min && value <= max)) throw new IllegalArgumentException(key + " out of range");
        return value;
    }
}
