package com.evandev.spicedcider.compat.mapatlases;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public final class MinimapSettings {
    private static final String CONFIG = "pepjebs.mapatlases.config.MapAtlasesClientConfig";
    private static final String ANCHORING = "pepjebs.mapatlases.client.Anchoring";
    private static final String CLIENT = "pepjebs.mapatlases.client.platform.MapAtlasesClientImpl";
    private static final List<Double> SCALES = List.of(0.5, 0.75, 1.0, 1.25, 1.5, 2.0);

    @Nullable
    public static Entry position() {
        Object value = value("miniMapAnchoring");
        if (value == null) return null;
        return new SettingEntry(new CycleSetting<>(
                Component.translatable("spicedcider.options.minimap_position"),
                () -> List.of(false, true),
                () -> String.valueOf(read(value)).endsWith("RIGHT"),
                right -> writeAnchoring(value, right),
                right -> Component.translatable(right ? "spicedcider.options.minimap_position.right" : "spicedcider.options.minimap_position.left")
        ).defaultValue(true).tooltip(Component.translatable("spicedcider.options.minimap_position.tooltip")));
    }

    @Nullable
    public static Entry scale() {
        Object value = value("miniMapScale");
        if (value == null) return null;
        return new SettingEntry(new CycleSetting<>(
                Component.translatable("spicedcider.options.minimap_scale"),
                () -> SCALES,
                () -> nearest(read(value)),
                scale -> {
                    write(value, scale);
                    refreshHud();
                },
                scale -> Component.literal(Math.round(scale * 100) + "%")
        ).defaultValue(1.0).tooltip(Component.translatable("spicedcider.options.minimap_scale.tooltip")));
    }

    @Nullable
    public static Entry rotation() {
        Object value = value("miniMapRotate");
        if (value == null) return null;
        return new SettingEntry(CycleSetting.toggle(
                Component.translatable("spicedcider.options.minimap_rotation"),
                () -> !Boolean.FALSE.equals(read(value)),
                rotate -> write(value, rotate)
        ).defaultValue(true).tooltip(Component.translatable("spicedcider.options.minimap_rotation.tooltip")));
    }

    private static double nearest(@Nullable Object current) {
        double target = current instanceof Number number ? number.doubleValue() : 1.0;
        double best = SCALES.getFirst();
        for (double scale : SCALES) {
            if (Math.abs(scale - target) < Math.abs(best - target)) best = scale;
        }
        return best;
    }

    private static void writeAnchoring(Object value, boolean right) {
        Object current = read(value);
        boolean up = current == null || !String.valueOf(current).startsWith("LOWER");
        String name = (up ? "UPPER_" : "LOWER_") + (right ? "RIGHT" : "LEFT");
        try {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object anchoring = Enum.valueOf((Class) Class.forName(ANCHORING, false, value.getClass().getClassLoader()), name);
            write(value, anchoring);
        } catch (ReflectiveOperationException | LinkageError e) {
            SpicedCider.LOGGER.warn("Couldn't set minimap position", e);
        }
    }

    @Nullable
    private static Object value(String field) {
        try {
            return Class.forName(CONFIG).getField(field).get(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            SpicedCider.LOGGER.warn("Minimap config unavailable", e);
            return null;
        }
    }

    @Nullable
    private static Object read(Object value) {
        try {
            return value.getClass().getMethod("get").invoke(value);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static void write(Object value, Object newValue) {
        try {
            Method set = findMethod(value.getClass(), "setValue");
            set.setAccessible(true);
            set.invoke(value, newValue);
            Field original = findField(value.getClass(), "original");
            original.setAccessible(true);
            if (original.get(value) instanceof ModConfigSpec.ConfigValue<?> config) config.save();
        } catch (ReflectiveOperationException e) {
            SpicedCider.LOGGER.warn("Couldn't save minimap config", e);
        }
    }

    private static void refreshHud() {
        try {
            Field hudField = Class.forName(CLIENT).getDeclaredField("HUD");
            hudField.setAccessible(true);
            Object hud = hudField.get(null);
            if (hud == null) return;
            Field needsInit = findField(hud.getClass(), "needsInit");
            needsInit.setAccessible(true);
            needsInit.setBoolean(hud, true);
        } catch (ReflectiveOperationException | LinkageError e) {
            SpicedCider.LOGGER.warn("Couldn't refresh minimap", e);
        }
    }

    private static Method findMethod(Class<?> type, String name) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 1) return method;
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }
}
