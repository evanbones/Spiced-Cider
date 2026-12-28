package com.evandev.spicedcider.compat.modestmeals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ThermalEffectRemap {
    private static final String COLD = "modest_meals:cold_resistance";
    private static final String HEAT = "modest_meals:heat_resistance";
    private static final Map<String, String> TRAIT_EFFECTS = Map.of(
            COLD, "minecraft:strength",
            HEAT, "minecraft:fire_resistance");

    public static Map<ResourceLocation, JsonElement> traits(Map<ResourceLocation, JsonElement> resources) {
        Map<ResourceLocation, JsonElement> out = new LinkedHashMap<>(resources);
        for (Map.Entry<ResourceLocation, JsonElement> entry : out.entrySet()) {
            String text = entry.getValue().toString();
            if (!text.contains(COLD) && !text.contains(HEAT)) continue;
            JsonElement copy = entry.getValue().deepCopy();
            walk(copy);
            entry.setValue(copy);
        }
        return out;
    }

    private static void walk(JsonElement element) {
        if (element instanceof JsonArray array) {
            for (JsonElement child : array) walk(child);
        } else if (element instanceof JsonObject object) {
            if (object.get("effect") instanceof JsonPrimitive primitive && primitive.isString()) {
                String replacement = TRAIT_EFFECTS.get(primitive.getAsString());
                if (replacement != null) {
                    object.addProperty("effect", replacement);
                }
            }
            for (Map.Entry<String, JsonElement> child : object.entrySet()) walk(child.getValue());
        }
    }
}
