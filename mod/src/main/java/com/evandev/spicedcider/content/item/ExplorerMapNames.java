package com.evandev.spicedcider.content.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;

public class ExplorerMapNames {
    private static final String TARGET = "item.spicedcider.cartographers_quill.target";
    private static final String GENERIC = "filled_map.spicedcider.explorer";

    public static Component explorerMap(Component target) {
        return Component.translatable(TARGET, target);
    }

    public static Component structure(ResourceLocation id) {
        return Component.translatableWithFallback("structure." + id.getNamespace() + "." + id.getPath().replace('/', '.'), readable(id.getPath()));
    }

    public static Component key(String key) {
        String path = key.substring(key.lastIndexOf('.') + 1);
        return Component.translatableWithFallback(key, readable(path));
    }

    public static boolean isSpecificLootName(Component name) {
        return name != null && name.getContents() instanceof TranslatableContents contents
                && contents.getKey().startsWith("filled_map.") && !contents.getKey().equals(GENERIC);
    }

    public static String readable(String path) {
        String last = path.substring(path.lastIndexOf('/') + 1);
        StringBuilder out = new StringBuilder();
        for (String word : last.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }
}
