package com.evandev.spicedcider.client.options;

import com.evandev.better_cloud_shadows.config.ModConfig;
import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.compat.lambdynlights.DynamicLightsSetting;
import com.evandev.spicedcider.compat.modulation.ImprovedFogSettings;
import com.evandev.spicedcider.compat.polytone.GodraysSettings;
import com.evandev.spicedcider.compat.sodium.SodiumSetting;
import com.evandev.spicedcider.compat.voxy.VoxyGpuSupport;
import com.evandev.spicedcider.config.FogQuality;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class GraphicsPresets {
    private static final Object ANY = new Object();
    private static final Object DEFAULT = new Object();
    private static final long REFRESH_MS = 250L;
    public static final int LOD_DISTANCE = 32;

    private static long lastBasisCheck;

    public enum Preset {
        POTATO, LOW, MEDIUM, HIGH;

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public record Knob(String id, Supplier<Object> current, Consumer<Object> set, Supplier<Object> defaultValue, Object[] targets) {
        Object target(Preset preset) {
            Object target = targets[preset.ordinal()];
            return target == DEFAULT ? defaultValue.get() : target;
        }

        boolean matches(Preset preset) {
            Object target = target(preset);
            if (target == ANY) return true;
            Object value = current.get();
            if (value instanceof Enum<?> e && target instanceof String name) return e.name().equals(name);
            return Objects.equals(value, target);
        }

        boolean hasOwnDefault() {
            Object target = targets[basis().ordinal()];
            return target != ANY && target != DEFAULT;
        }

        public Optional<Boolean> isDefault() {
            return hasOwnDefault() ? Optional.of(matches(basis())) : Optional.empty();
        }

        public boolean reset() {
            if (!hasOwnDefault()) return false;
            apply(basis());
            if (SettingsScreen.useSodium()) SodiumSetting.apply();
            return true;
        }

        void apply(Preset preset) {
            Object target = target(preset);
            if (target == ANY || target == null || matches(preset)) return;
            set.accept(target);
        }
    }

    @Nullable
    public static Preset current() {
        List<Knob> knobs = knobs();
        for (Preset preset : Preset.values()) {
            if (knobs.stream().allMatch(knob -> knob.matches(preset))) return preset;
        }
        return null;
    }

    public static Preset basis() {
        ModConfigSpec.EnumValue<Preset> saved = SpicedCiderConfig.CLIENT.graphicsPreset;
        long now = Util.getMillis();
        if (now - lastBasisCheck >= REFRESH_MS) {
            lastBasisCheck = now;
            Preset current = current();
            if (current != null) remember(current);
        }
        return saved.get();
    }

    private static void remember(Preset preset) {
        ModConfigSpec.EnumValue<Preset> saved = SpicedCiderConfig.CLIENT.graphicsPreset;
        if (saved.get() == preset) return;
        saved.set(preset);
        saved.save();
    }

    public static Map<String, Knob> byId() {
        Map<String, Knob> byId = new HashMap<>();
        for (Knob knob : knobs()) byId.put(knob.id(), knob);
        return byId;
    }

    public static void apply(Preset preset) {
        remember(preset);
        for (Knob knob : knobs()) knob.apply(preset);
        if (SettingsScreen.useSodium()) SodiumSetting.apply();
        Options options = Minecraft.getInstance().options;
        options.save();
        if (Minecraft.getInstance().levelRenderer != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().levelRenderer.allChanged();
        }
    }

    private static List<Knob> knobs() {
        Options o = Minecraft.getInstance().options;
        List<Knob> knobs = new ArrayList<>();
        boolean sodium = SettingsScreen.useSodium();
        option(knobs, sodium, "sodium:general.render_distance", o.renderDistance(), 4, 6, 8, DEFAULT);
        option(knobs, sodium, "sodium:general.simulation_distance", o.simulationDistance(), 5, 5, 6, DEFAULT);
        option(knobs, sodium, "sodium:quality.graphics", o.graphicsMode(), "FAST", "FAST", "FANCY", DEFAULT);
        option(knobs, sodium, "sodium:quality.ao", o.ambientOcclusion(), false, true, true, DEFAULT);
        option(knobs, sodium, "sodium:quality.clouds", o.cloudStatus(), "OFF", "FAST", DEFAULT, DEFAULT);
        option(knobs, sodium, "sodium:quality.particles", o.particles(), "DECREASED", DEFAULT, DEFAULT, DEFAULT);
        option(knobs, sodium, "sodium:quality.entity_shadows", o.entityShadows(), false, DEFAULT, DEFAULT, DEFAULT);
        option(knobs, sodium, "sodium:quality.mipmap_levels", o.mipmapLevels(), 0, ANY, ANY, DEFAULT);
        if (sodium) {
            sodiumOnly(knobs, "sodium:quality.leaves", "FAST", "FAST", "DEFAULT", DEFAULT);
            sodiumOnly(knobs, "sodium:quality.weather", "FAST", "FAST", "DEFAULT", DEFAULT);
            if (SodiumSetting.get("voxy:enabled") != null && !VoxyGpuSupport.unsupported()) {
                sodiumOnly(knobs, "voxy:enabled", false, false, true, true);
                sodiumOnly(knobs, "voxy:render_distance", ANY, ANY, 16, LOD_DISTANCE);
            }
        }
        config(knobs, "render_scale", SpicedCiderConfig.CLIENT.renderScale, 75, DEFAULT, DEFAULT, DEFAULT);
        config(knobs, "foliage_sway", WindFx.config().foliageWind, false, false, true, true);
        config(knobs, "heat_haze", SpicedCiderConfig.CLIENT.netherHeatHaze, false, false, DEFAULT, DEFAULT);
        config(knobs, "volumetric_fog", SpicedCiderConfig.CLIENT.volumetricFog, FogQuality.SIMPLE, FogQuality.LOW, FogQuality.MEDIUM, FogQuality.HIGH);
        if (ModList.get().isLoaded("sodium")) config(knobs, "water_caustics", SpicedCiderConfig.CLIENT.waterCaustics, false, DEFAULT, DEFAULT, DEFAULT);
        if (ModList.get().isLoaded("better_cloud_shadows")) {
            knobs.add(new Knob("cloud_shadows", () -> ModConfig.get().cloudShadows, value -> {
                ModConfig.get().cloudShadows = (Boolean) value;
                ModConfig.save();
            }, () -> true, new Object[]{false, false, DEFAULT, DEFAULT}));
        }
        if (ModList.get().isLoaded("polytone")) {
            knobs.add(new Knob("godrays", GodraysSettings::enabled, value -> GodraysSettings.setEnabled((Boolean) value), () -> true, new Object[]{false, false, false, DEFAULT}));
        }
        if (ModList.get().isLoaded("modulation")) {
            knobs.add(new Knob("improved_fog", ImprovedFogSettings::enabled, value -> ImprovedFogSettings.setEnabled((Boolean) value), () -> true, new Object[]{false, false, false, DEFAULT}));
        }
        if (ModList.get().isLoaded("lambdynlights") && DynamicLightsSetting.modeName() != null) {
            knobs.add(new Knob("dynamic_lights", DynamicLightsSetting::modeName, value -> DynamicLightsSetting.setMode((String) value), () -> "FANCY", new Object[]{"OFF", "FAST", DEFAULT, DEFAULT}));
        }
        return knobs;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void option(List<Knob> knobs, boolean sodium, String sodiumId, OptionInstance<?> option, Object... targets) {
        OptionInstance<Object> vanilla = (OptionInstance<Object>) option;
        if (sodium && SodiumSetting.get(sodiumId) != null) {
            knobs.add(new Knob(sodiumId, () -> SodiumSetting.get(sodiumId), value -> SodiumSetting.set(sodiumId, resolve(SodiumSetting.get(sodiumId), value)),
                    () -> PackDefaults.value(vanilla).map(GraphicsPresets::plain).orElseGet(() -> plain(SodiumSetting.defaultOf(sodiumId))), targets));
            return;
        }
        knobs.add(new Knob(sodiumId, vanilla::get, value -> vanilla.set(resolve(vanilla.get(), value)),
                () -> PackDefaults.value(vanilla).map(GraphicsPresets::plain).orElse(ANY), targets));
    }

    private static void sodiumOnly(List<Knob> knobs, String id, Object... targets) {
        if (SodiumSetting.get(id) == null) return;
        knobs.add(new Knob(id, () -> SodiumSetting.get(id), value -> SodiumSetting.set(id, resolve(SodiumSetting.get(id), value)), () -> plain(SodiumSetting.defaultOf(id)), targets));
    }

    @SuppressWarnings("unchecked")
    private static <T> void config(List<Knob> knobs, String id, ModConfigSpec.ConfigValue<T> value, Object... targets) {
        knobs.add(new Knob(id, value::get, target -> {
            value.set((T) target);
            value.save();
        }, value::getDefault, targets));
    }

    @Nullable
    private static Object plain(@Nullable Object value) {
        return value instanceof Enum<?> e ? e.name() : value;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object resolve(@Nullable Object current, Object target) {
        if (current instanceof Enum<?> e && target instanceof String name) {
            return Enum.valueOf((Class) e.getDeclaringClass(), name);
        }
        return target;
    }
}
