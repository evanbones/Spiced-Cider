package com.evandev.spicedcider.content.food;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class FoodTiers {

    public record Tier(String name, TagKey<Item> tag, float health, int ticksPerHealth, int nourishmentTicks, float bonusScale, boolean keepHealth,
                       List<Float> healthByIngredients, int hungerCap, int eatTicks) {
        public float health(ItemStack stack) {
            if (healthByIngredients.isEmpty()) return health;
            float ingredients = FoodIngredientCounts.of(stack);
            if (ingredients < 0) return health;
            int index = Math.clamp(Math.round(ingredients), 1, healthByIngredients.size()) - 1;
            return healthByIngredients.get(index);
        }

        public int digestTicks(float health) {
            return (int) Math.ceil(health) * Math.max(0, ticksPerHealth - 1);
        }
    }

    public record Bonus(Holder<MobEffect> effect, int ticks) {
    }

    public record Hunger(int max, int start, int adrenalineTicks, int briefAdrenalineTicks, int healInterval, float scratchHealth,
                         int scratchInterval, float costPerStaminaRefill, int slowBelow, int fastAbove, float slowRegain,
                         float fastRegain, int defaultCap, int placedCap) {
        static final Hunger DEFAULT = new Hunger(20, 10, 100, 30, 10, 0.0F, 600, 0.2F, 8, 16, 0.6F, 1.7F, 12, 20);
    }

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("spicedcider/food_tiers.json");
    private static final String NONE = "none";
    private static final ResourceLocation FD_NOURISHMENT = ResourceLocation.fromNamespaceAndPath("farmersdelight", "nourishment");
    private static FoodTiers instance;

    private final List<Tier> tiers = new ArrayList<>();
    private final Map<ResourceLocation, Integer> classSeconds = new HashMap<>();
    private final Map<ResourceLocation, ResourceLocation> bonusOverrides = new HashMap<>();
    private final Map<ResourceLocation, Integer> bonusOverrideSeconds = new HashMap<>();
    private final Map<ResourceLocation, Integer> cooldowns = new HashMap<>();
    private final Map<ResourceLocation, Float> eatSeconds = new HashMap<>();
    private ResourceLocation nourishment;
    private ResourceLocation defaultBonus;
    private TagKey<Item> defaultBonusTag;
    private Hunger hunger = Hunger.DEFAULT;
    private int moveEatTicks;
    private final Map<ResourceLocation, Float> healthByItem = new HashMap<>();

    private FoodTiers() {
    }

    public static FoodTiers get() {
        if (instance == null) instance = load();
        return instance;
    }

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.foodTiers, false) && !get().tiers.isEmpty();
    }

    public Optional<Tier> tierOf(ItemStack stack) {
        if (stack.isEmpty()) return Optional.empty();
        for (Tier tier : tiers) {
            if (stack.is(tier.tag())) return Optional.of(tier);
        }
        return Optional.empty();
    }

    public static Optional<Tier> activeTier(ItemStack stack) {
        return enabled() ? get().tierOf(stack) : Optional.empty();
    }

    public static boolean replacesBonus(ItemStack stack, Holder<MobEffect> effect) {
        return effect.value().getCategory() == MobEffectCategory.BENEFICIAL && activeTier(stack).isPresent() && get().classified(effect);
    }

    public static boolean replacesNourishment(ItemStack stack, Holder<MobEffect> effect) {
        ResourceLocation id = effect.unwrapKey().map(ResourceKey::location).orElse(null);
        if (id == null || !(id.equals(FD_NOURISHMENT) || id.equals(get().nourishment))) return false;
        return activeTier(stack).filter(tier -> !tier.keepHealth()).isPresent();
    }

    public boolean classified(Holder<MobEffect> effect) {
        return effect.unwrapKey().map(key -> classSeconds.containsKey(key.location())).orElse(false);
    }

    public Optional<Holder<MobEffect>> nourishmentEffect() {
        return effect(nourishment);
    }

    public Optional<Bonus> bonus(ItemStack stack, Tier tier, List<Holder<MobEffect>> candidates) {
        if (tier.bonusScale() <= 0) return Optional.empty();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        ResourceLocation chosen = bonusOverrides.get(itemId);
        if (chosen != null && chosen.getPath().equals(NONE) && chosen.getNamespace().equals(SpicedCider.MOD_ID)) {
            return Optional.empty();
        }
        if (chosen == null) {
            for (Holder<MobEffect> candidate : candidates) {
                ResourceLocation id = candidate.unwrapKey().map(ResourceKey::location).orElse(null);
                if (id != null && classSeconds.containsKey(id) && !id.equals(nourishment)) {
                    chosen = id;
                    break;
                }
            }
        }
        if (chosen == null && defaultBonus != null && defaultBonusTag != null && stack.is(defaultBonusTag)) {
            chosen = defaultBonus;
        }
        if (chosen == null) return Optional.empty();
        Integer fixed = bonusOverrideSeconds.get(itemId);
        Integer seconds = fixed != null ? fixed : classSeconds.get(chosen);
        if (seconds == null) return Optional.empty();
        int ticks = fixed != null ? seconds * 20 : Math.round(seconds * 20 * tier.bonusScale());
        if (ticks <= 0) return Optional.empty();
        return effect(chosen).map(e -> new Bonus(e, ticks));
    }

    public Hunger hunger() {
        return hunger;
    }

    public int hungerCap(ItemStack stack) {
        int fallback = stack.has(DataComponents.FOOD) ? hunger.defaultCap() : hunger.placedCap();
        int cap = tierOf(stack).map(Tier::hungerCap).filter(c -> c > 0).orElse(fallback);
        return Math.min(cap, hunger.max());
    }

    public int cooldown(Item item) {
        return cooldowns.getOrDefault(BuiltInRegistries.ITEM.getKey(item), 0);
    }

    public Optional<Float> healthOverride(ItemStack stack) {
        if (healthByItem.isEmpty() || stack.isEmpty()) return Optional.empty();
        return Optional.ofNullable(healthByItem.get(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public int moveEatTicks() {
        return moveEatTicks;
    }

    public Map<ResourceLocation, Float> eatSeconds() {
        return eatSeconds;
    }

    private static Optional<Holder<MobEffect>> effect(ResourceLocation id) {
        if (id == null) return Optional.empty();
        return BuiltInRegistries.MOB_EFFECT.getHolder(id).map(h -> (Holder<MobEffect>) h);
    }

    private static FoodTiers load() {
        FoodTiers tiers = new FoodTiers();
        if (!Files.isRegularFile(FILE)) return tiers;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            tiers.read(root);
        } catch (IOException | RuntimeException e) {
            SpicedCider.LOGGER.error("Failed to read {}", FILE, e);
            return new FoodTiers();
        }
        return tiers;
    }

    private void read(JsonObject root) {
        JsonObject tierJson = root.getAsJsonObject("tiers");
        if (tierJson != null) {
            for (Map.Entry<String, JsonElement> e : tierJson.entrySet()) {
                JsonObject t = e.getValue().getAsJsonObject();
                TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(t.get("tag").getAsString()));
                tiers.add(new Tier(e.getKey(), tag,
                        optFloat(t, "health"),
                        Math.max(1, Math.round(optFloat(t, "seconds_per_health") * 20)),
                        Math.round(optFloat(t, "nourishment_seconds") * 20),
                        optFloat(t, "bonus_scale"),
                        t.has("keep_health") && t.get("keep_health").getAsBoolean(),
                        floats(t, "health_by_ingredients"),
                        Math.round(optFloat(t, "hunger_cap")),
                        Math.round(optFloat(t, "eat_seconds") * 20)));
            }
        }
        JsonObject classes = root.getAsJsonObject("bonus_classes");
        if (classes != null) {
            for (Map.Entry<String, JsonElement> e : classes.entrySet()) {
                JsonObject c = e.getValue().getAsJsonObject();
                int seconds = c.get("seconds").getAsInt();
                for (JsonElement effect : c.getAsJsonArray("effects")) {
                    classSeconds.put(ResourceLocation.parse(effect.getAsString()), seconds);
                }
            }
        }
        if (root.has("nourishment")) nourishment = ResourceLocation.parse(root.get("nourishment").getAsString());
        JsonObject fallback = root.getAsJsonObject("default_bonus");
        if (fallback != null) {
            defaultBonus = ResourceLocation.parse(fallback.get("effect").getAsString());
            defaultBonusTag = TagKey.create(Registries.ITEM, ResourceLocation.parse(fallback.get("tag").getAsString()));
        }
        JsonObject bonuses = root.getAsJsonObject("bonuses");
        if (bonuses != null) {
            for (Map.Entry<String, JsonElement> e : bonuses.entrySet()) {
                ResourceLocation item = ResourceLocation.parse(e.getKey());
                String value;
                if (e.getValue().isJsonObject()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    value = o.get("effect").getAsString();
                    if (o.has("seconds")) bonusOverrideSeconds.put(item, o.get("seconds").getAsInt());
                } else {
                    value = e.getValue().getAsString();
                }
                bonusOverrides.put(item, value.equals(NONE) ? ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, NONE) : ResourceLocation.parse(value));
            }
        }
        JsonObject h = root.getAsJsonObject("hunger");
        if (h != null) {
            Hunger d = Hunger.DEFAULT;
            hunger = new Hunger(
                    Math.max(2, Math.round(or(h, "max", d.max()))),
                    Math.round(or(h, "start", d.start())),
                    Math.round(or(h, "adrenaline_seconds", d.adrenalineTicks() / 20F) * 20),
                    Math.round(or(h, "brief_adrenaline_seconds", d.briefAdrenalineTicks() / 20F) * 20),
                    Math.max(1, Math.round(or(h, "heal_interval_ticks", d.healInterval()))),
                    or(h, "scratch_health", d.scratchHealth()),
                    Math.round(or(h, "scratch_interval_seconds", d.scratchInterval() / 20F) * 20),
                    or(h, "cost_per_stamina_refill", d.costPerStaminaRefill()),
                    Math.round(or(h, "slow_below", d.slowBelow())),
                    Math.round(or(h, "fast_above", d.fastAbove())),
                    or(h, "slow_regain", d.slowRegain()),
                    or(h, "fast_regain", d.fastRegain()),
                    Math.round(or(h, "default_cap", d.defaultCap())),
                    Math.round(or(h, "placed_food_cap", d.placedCap())));
        }
        moveEatTicks = Math.round(optFloat(root, "eat_on_the_move_seconds") * 20);
        JsonObject healthJson = root.getAsJsonObject("health_by_item");
        if (healthJson != null) {
            for (Map.Entry<String, JsonElement> e : healthJson.entrySet()) {
                healthByItem.put(ResourceLocation.parse(e.getKey()), e.getValue().getAsFloat());
            }
        }
        JsonObject cooldownJson = root.getAsJsonObject("cooldowns");
        if (cooldownJson != null) {
            for (Map.Entry<String, JsonElement> e : cooldownJson.entrySet()) {
                cooldowns.put(ResourceLocation.parse(e.getKey()), e.getValue().getAsInt());
            }
        }
        JsonObject fast = root.getAsJsonObject("eat_seconds");
        if (fast != null) {
            for (Map.Entry<String, JsonElement> e : fast.entrySet()) {
                eatSeconds.put(ResourceLocation.parse(e.getKey()), e.getValue().getAsFloat());
            }
        }
    }

    private static List<Float> floats(JsonObject o, String key) {
        if (!o.has(key)) return List.of();
        List<Float> values = new ArrayList<>();
        for (JsonElement element : o.getAsJsonArray(key)) values.add(element.getAsFloat());
        return List.copyOf(values);
    }

    private static float or(JsonObject o, String key, float fallback) {
        return o.has(key) ? o.get(key).getAsFloat() : fallback;
    }

    private static float optFloat(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsFloat() : 0F;
    }
}
