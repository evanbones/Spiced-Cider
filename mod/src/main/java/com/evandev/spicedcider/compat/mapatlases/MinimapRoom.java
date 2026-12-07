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

    public static int offset(int position, String overlay) {
        if (!LOADED || broken || !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.minimapMovesOverlays, false)) return position;
        try {
            resolve();
            if (onLeft(overlay)) return position;
            if (!minimapOnRight()) return position - TOP_GAP;
            double size = ((Number) scale.get()).doubleValue();
            int vertical = ((Number) verticalOffset.get()).intValue();
            int shift = (int) Math.round(MAP_HEIGHT * (size - 1.0)) + vertical;
            return position + shift + MINIMAP_MARGIN + effectShift(vertical);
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

    private static int effectShift(int vertical) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 0;
        boolean beneficial = false;
        boolean harmful = false;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            if (effect.getEffect().value().isBeneficial()) beneficial = true;
            else harmful = true;
        }
        int offset = ((Number) effectOffset.get()).intValue();
        int minimap = harmful ? Math.max(0, 2 * offset - vertical) : beneficial ? Math.max(0, offset - vertical) : 0;
        int overlays = harmful ? 42 : beneficial ? 16 : 0;
        return Math.max(0, minimap - overlays);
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
        resolved = true;
    }
}
