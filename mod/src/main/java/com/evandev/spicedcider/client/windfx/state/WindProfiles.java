package com.evandev.spicedcider.client.windfx.state;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.windfx.WindFx;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.biome.Biome;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class WindProfiles {
    public static final FileToIdConverter LISTER = FileToIdConverter.json("windfx/wind_profiles");
    private static final int CACHE_SIZE = 512;
    private static final Map<ResourceKey<Biome>, WindProfile> CACHE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ResourceKey<Biome>, WindProfile> eldest) {
            return size() > CACHE_SIZE;
        }
    };
    private static volatile List<WindProfile> profiles = List.of();

    public static WindProfile get(Holder<Biome> biome) {
        if (!WindFx.config().windBiomeVariation()) return WindProfile.NEUTRAL;
        ResourceKey<Biome> key = biome.unwrapKey().orElse(null);
        if (key == null) return select(biome, null);
        synchronized (CACHE) {
            WindProfile cached = CACHE.get(key);
            if (cached != null) return cached;
        }
        WindProfile resolved = select(biome, key);
        synchronized (CACHE) {
            CACHE.put(key, resolved);
        }
        return resolved;
    }

    public static List<WindProfile> all() {
        return profiles;
    }

    public static void clearCache() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }

    private static WindProfile select(Holder<Biome> biome, ResourceKey<Biome> key) {
        List<WindProfile> current = profiles;
        if (current.isEmpty()) return WindProfile.NEUTRAL;
        ResourceLocation id = key == null ? null : key.location();
        for (WindProfile profile : current) {
            if (profile.everything() || (id != null && profile.biomes().contains(id))) return profile;
            for (TagKey<Biome> tag : profile.tags()) {
                if (biome.is(tag)) return profile;
            }
        }
        return WindProfile.NEUTRAL;
    }

    static void apply(List<WindProfile> loaded) {
        List<WindProfile> sorted = new ArrayList<>(loaded);
        sorted.sort(Comparator.comparingInt(WindProfile::priority).reversed()
                .thenComparing(profile -> profile.id().toString()));
        profiles = List.copyOf(sorted);
        clearCache();
    }

    public static SimplePreparableReloadListener<List<WindProfile>> reloadListener() {
        return new SimplePreparableReloadListener<>() {
            @Override
            protected List<WindProfile> prepare(ResourceManager manager, ProfilerFiller profiler) {
                List<WindProfile> loaded = new ArrayList<>();
                for (Map.Entry<ResourceLocation, Resource> entry : LISTER.listMatchingResources(manager).entrySet()) {
                    ResourceLocation file = LISTER.fileToId(entry.getKey());
                    JsonObject root;
                    try (Reader reader = entry.getValue().openAsReader()) {
                        root = JsonParser.parseReader(reader).getAsJsonObject();
                    } catch (Exception e) {
                        SpicedCider.LOGGER.warn("Skipping wind profile file {}: {}", file, e.getMessage());
                        continue;
                    }
                    for (Map.Entry<String, JsonElement> named : root.entrySet()) {
                        ResourceLocation id = file.withSuffix("/" + named.getKey());
                        try {
                            loaded.add(parse(id, named.getValue().getAsJsonObject()));
                        } catch (Exception e) {
                            SpicedCider.LOGGER.warn("Skipping wind profile {}: {}", id, e.getMessage());
                        }
                    }
                }
                return loaded;
            }

            @Override
            protected void apply(List<WindProfile> loaded, ResourceManager manager, ProfilerFiller profiler) {
                WindProfiles.apply(loaded);
            }
        };
    }

    public static WindProfile parse(ResourceLocation id, JsonObject json) {
        int priority = json.has("priority") ? json.get("priority").getAsInt() : 0;
        if (priority < -10000 || priority > 10000) throw new IllegalArgumentException("priority out of range");
        boolean everything = false;
        Set<ResourceLocation> biomes = new HashSet<>();
        Set<TagKey<Biome>> tags = new HashSet<>();
        for (JsonElement element : json.getAsJsonArray("biomes")) {
            String selector = element.getAsString();
            if (selector.equals("*")) {
                everything = true;
            } else if (selector.startsWith("#")) {
                tags.add(TagKey.create(Registries.BIOME, ResourceLocation.parse(selector.substring(1))));
            } else {
                biomes.add(ResourceLocation.parse(selector));
            }
        }
        if (!everything && biomes.isEmpty() && tags.isEmpty()) throw new IllegalArgumentException("no biomes");
        return new WindProfile(id, priority,
                number(json, "strength", 4.0F),
                number(json, "gust_strength", 4.0F),
                number(json, "gust_frequency", 4.0F),
                number(json, "turbulence", 4.0F),
                number(json, "direction_instability", 4.0F),
                number(json, "altitude_influence", 2.0F),
                everything, Set.copyOf(biomes), Set.copyOf(tags));
    }

    private static float number(JsonObject json, String key, float max) {
        if (!json.has(key)) return 1.0F;
        float value = json.get(key).getAsFloat();
        if (!(value >= 0.0F && value <= max)) throw new IllegalArgumentException(key + " out of range");
        return value;
    }
}
