package com.evandev.spicedcider.compat.emi;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.screen.EmiScreenManager;
import dev.emi.emi.screen.widget.EmiSearchWidget;
import dev.emi.emi.search.EmiSearch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public final class EmiSlotSearch {
    private static String cachedText;
    private static Object cachedIndex;
    private static EmiSearch.CompiledQuery cachedQuery;

    public static Boolean test(ItemStack stack, String text) {
        try {
            EmiSearch.CompiledQuery query = query(text.trim());
            if (query == null) return null;
            if (query.isEmpty()) return true;
            return matches(query, stack, 0);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean highlight() {
        EmiSearchWidget search = EmiScreenManager.search;
        return search != null && search.highlight;
    }

    public static String text() {
        EmiSearchWidget search = EmiScreenManager.search;
        return search == null ? "" : search.getValue();
    }

    public static void set(boolean highlight, String text) {
        EmiSearchWidget search = EmiScreenManager.search;
        if (search == null) return;
        search.highlight = highlight;
        if (highlight && !search.getValue().equals(text)) search.setValue(text);
    }

    private static EmiSearch.CompiledQuery query(String text) {
        Object index = EmiSearch.names;
        if (index == null || EmiSearch.bakedStacks == null) return null;
        if (cachedQuery == null || cachedIndex != index || !text.equals(cachedText)) {
            cachedQuery = new EmiSearch.CompiledQuery(text);
            cachedIndex = index;
            cachedText = text;
        }
        return cachedQuery;
    }

    private static boolean matches(EmiSearch.CompiledQuery query, ItemStack stack, int depth) {
        if (stack.isEmpty()) return false;
        if (query.test(EmiStack.of(stack))) return true;
        if (depth >= 2) return false;
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (ItemStack inner : container.nonEmptyItems()) {
                if (matches(query, inner, depth + 1)) return true;
            }
        }
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStack inner : bundle.items()) {
                if (matches(query, inner, depth + 1)) return true;
            }
        }
        return false;
    }
}
