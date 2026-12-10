package com.evandev.spicedcider.compat.raised;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.resources.ResourceLocation;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.Consumer;

public final class RaisedLayers {
    private static final String HOTBAR = "minecraft:hotbar";

    public static void linkToHotbar(ResourceLocation layerId) {
        try {
            Class<?> position = Class.forName("dev.yurisuika.raised.client.gui.layer.Layer$Position");
            Object bottom = position.getMethod("valueOf", String.class).invoke(null, "BOTTOM");
            Class.forName("dev.yurisuika.raised.api.RaisedApi")
                    .getMethod("register", ResourceLocation.class, position).invoke(null, layerId, bottom);

            Class<?> config = Class.forName("dev.yurisuika.raised.config.Config");
            Method createLayer = Class.forName("dev.yurisuika.raised.client.gui.layer.Layers").getMethod("createLayer", position);
            String key = layerId.toString();
            Consumer<Object> link = options -> {
                try {
                    for (Object group : groups(options).values()) {
                        Map<String, Object> layers = layers(group);
                        Object hotbar = layers.get(HOTBAR);
                        if (hotbar == null || layers.containsKey(key)) continue;
                        layers.put(key, createLayer.invoke(null, hotbar.getClass().getMethod("getPosition").invoke(hotbar)));
                    }
                } catch (ReflectiveOperationException e) {
                    SpicedCider.LOGGER.warn("Could not link {} to the Raised hotbar group", key, e);
                }
            };
            Object options = config.getMethod("getOptions").invoke(null);
            for (Object group : groups(options).values()) {
                if (layers(group).containsKey(key)) return;
            }
            config.getMethod("update", Consumer.class).invoke(null, link);
        } catch (ReflectiveOperationException | RuntimeException e) {
            SpicedCider.LOGGER.warn("Could not register {} with Raised", layerId, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> groups(Object options) throws ReflectiveOperationException {
        return (Map<String, Object>) options.getClass().getMethod("getGroups").invoke(options);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> layers(Object group) throws ReflectiveOperationException {
        return (Map<String, Object>) group.getClass().getMethod("getLayers").invoke(group);
    }
}
