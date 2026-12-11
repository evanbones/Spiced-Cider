package com.evandev.spicedcider.compat.mapatlases;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class MinimapRoom {
    private static final double MAP_HEIGHT = 67.0;
    private static final int TOP_GAP = 64;
    private static final int MINIMAP_MARGIN = 6;
    private static final int MAP_EDGE = 5;
    private static final int TALL_CLOCK_GROWTH = 5;
    private static final int HIDDEN_CLOCK_LIFT = 24;
    private static final int EFFECT_ICON_GAP = 6;
    private static final boolean LOADED = ModList.get().isLoaded("map_atlases");
    private static final Map<String, Field> SIDE_FIELDS = new HashMap<>();

    private static boolean resolved;
    private static boolean broken;
    private static Supplier<?> drawMiniMap;
    private static Supplier<?> hideWhenInHand;
    private static Supplier<?> hideWhenDebug;
    private static Supplier<?> anchoring;
    private static Supplier<?> scale;
    private static Supplier<?> verticalOffset;
    private static Supplier<?> effectOffset;
    private static Method activeAtlas;
    @Nullable
    private static Method overlayConfig;
    @Nullable
    private static Method clockVisible;
    private static Field clockWeather;
    private static Method showMoon;

    public static int offset(int position, String overlay) {
        if (!LOADED || broken || !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.minimapMovesOverlays, false)) return position;
        try {
            resolve();
            position += tallClockShift(position, overlay) + hiddenClockShift(position, overlay);
            if (onLeft(overlay)) return position;
            if (!minimapOnRight()) return position - TOP_GAP + effectIconGap();
            double size = ((Number) scale.get()).doubleValue();
            int vertical = ((Number) verticalOffset.get()).intValue();
            int shift = (int) Math.round(MAP_HEIGHT * (size - 1.0)) + vertical;
            return position + shift + MINIMAP_MARGIN + effectShift(vertical, size);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            broken = true;
            SpicedCider.LOGGER.warn("Couldn't line up overlays with the minimap", e);
            return position;
        }
    }

    private static boolean minimapOnRight() throws ReflectiveOperationException {
        if (!Boolean.TRUE.equals(drawMiniMap.get())) return false;
        if (!String.valueOf(anchoring.get()).equals("UPPER_RIGHT")) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        if (Boolean.TRUE.equals(hideWhenDebug.get()) && mc.getDebugOverlay().showDebugScreen()) return false;
        ItemStack atlas = (ItemStack) activeAtlas.invoke(null);
        if (atlas == null || atlas.isEmpty()) return false;
        return !(Boolean.TRUE.equals(hideWhenInHand.get()) && mc.player.isHolding(atlas.getItem()));
    }

    private static int effectShift(int vertical, double size) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 0;
        boolean beneficial = false;
        boolean harmful = false;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            if (effect.getEffect().value().isBeneficial()) beneficial = true;
            else harmful = true;
        }
        int offset = ((Number) effectOffset.get()).intValue();
        int top = MAP_EDGE + (int) (vertical / size);
        int target = harmful ? 2 * offset : beneficial ? offset : 0;
        int minimap = (int) Math.round(Math.max(0, target - top) * size);
        int overlays = !movedByEffects() ? 0 : harmful ? 42 : beneficial ? 16 : 0;
        return minimap - overlays;
    }

    private static int effectIconGap() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getActiveEffects().isEmpty() || !movedByEffects()) return 0;
        return EFFECT_ICON_GAP;
    }

    private static boolean movedByEffects() {
        if (overlayConfig == null) return false;
        try {
            Object config = overlayConfig.invoke(null);
            return config.getClass().getField("moved_by_effects").getBoolean(config);
        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

    private static int hiddenClockShift(int position, String overlay) throws ReflectiveOperationException {
        if (clockVisible == null || !overlay.equals("biome")) return 0;
        Object config = overlayConfig.invoke(null);
        Class<?> type = config.getClass();
        if (!type.getField("avoid_overlapping").getBoolean(config)) return 0;
        if (type.getField("clock_enable").getBoolean(config) && Boolean.TRUE.equals(clockVisible.invoke(null))) return 0;
        int clock = type.getField("clock_vertical_position").getInt(config);
        if (position <= clock || onLeft(overlay) != type.getField("clock_horizontal_position_left").getBoolean(config)) return 0;
        return HIDDEN_CLOCK_LIFT - (position - clock);
    }

    private static int tallClockShift(int position, String overlay) throws ReflectiveOperationException {
        if (clockVisible == null || overlay.equals("clock")) return 0;
        Object config = overlayConfig.invoke(null);
        Class<?> type = config.getClass();
        if (!type.getField("clock_enable").getBoolean(config) || position <= type.getField("clock_vertical_position").getInt(config)) return 0;
        if (onLeft(overlay) != type.getField("clock_horizontal_position_left").getBoolean(config)) return 0;
        if (!Boolean.TRUE.equals(clockVisible.invoke(null))) return 0;
        boolean moon = type.getField("moon_reduced_info").getBoolean(config) && Boolean.TRUE.equals(showMoon.invoke(null, Minecraft.getInstance()));
        return clockWeather.getBoolean(null) || moon ? TALL_CLOCK_GROWTH : 0;
    }

    private static boolean onLeft(String overlay) throws ReflectiveOperationException {
        if (overlayConfig == null) return false;
        Object config = overlayConfig.invoke(null);
        Field field = SIDE_FIELDS.get(overlay);
        if (field == null) {
            field = config.getClass().getField(overlay + "_horizontal_position_left");
            SIDE_FIELDS.put(overlay, field);
        }
        return field.getBoolean(config);
    }

    private static void resolve() throws ReflectiveOperationException {
        if (resolved) return;
        Class<?> config = Class.forName("pepjebs.mapatlases.config.MapAtlasesClientConfig");
        drawMiniMap = (Supplier<?>) config.getField("drawMiniMapHUD").get(null);
        hideWhenInHand = (Supplier<?>) config.getField("hideWhenInHand").get(null);
        hideWhenDebug = (Supplier<?>) config.getField("hideWhenDebugScreenOpen").get(null);
        anchoring = (Supplier<?>) config.getField("miniMapAnchoring").get(null);
        scale = (Supplier<?>) config.getField("miniMapScale").get(null);
        verticalOffset = (Supplier<?>) config.getField("miniMapVerticalOffset").get(null);
        effectOffset = (Supplier<?>) config.getField("activePotionVerticalOffset").get(null);
        activeAtlas = Class.forName("pepjebs.mapatlases.client.MapAtlasesClient").getMethod("getCurrentActiveAtlas");
        overlayConfig = Class.forName("cc.cassian.immersiveoverlays.config.ModConfig").getMethod("get");
        Class<?> clock = Class.forName("cc.cassian.immersiveoverlays.overlay.ClockOverlay");
        clockVisible = clock.getMethod("isVisible");
        clockWeather = clock.getField("showWeather");
        showMoon = Class.forName("cc.cassian.immersiveoverlays.overlay.MoonOverlay").getMethod("showMoon", Minecraft.class);
        resolved = true;
    }
}
