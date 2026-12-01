package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.config.SidebarPages;
import dev.emi.emi.config.SidebarType;
import dev.emi.emi.screen.EmiScreenManager;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public final class EmiSidebarSettings {
    private static final List<SidebarType> TYPES = List.of(SidebarType.INDEX, SidebarType.CRAFTABLES, SidebarType.FAVORITES,
            SidebarType.LOOKUP_HISTORY, SidebarType.CRAFT_HISTORY, SidebarType.NONE);

    public static Entry left() {
        return side("left", () -> EmiConfig.leftSidebarPages, SidebarType.CRAFTABLES);
    }

    public static Entry right() {
        return side("right", () -> EmiConfig.rightSidebarPages, SidebarType.INDEX);
    }

    private static Entry side(String key, Supplier<SidebarPages> pages, SidebarType fallback) {
        return new SettingEntry(new CycleSetting<>(
                Component.translatable("spicedcider.options.emi_" + key + "_panel"),
                () -> TYPES,
                () -> current(pages.get()),
                type -> set(pages.get(), type),
                type -> Component.translatable("spicedcider.options.emi_panel." + type.name().toLowerCase(Locale.ROOT))
        ).defaultValue(fallback).tooltip(Component.translatable("spicedcider.options.emi_" + key + "_panel.tooltip")));
    }

    private static SidebarType current(SidebarPages pages) {
        return pages.pages.isEmpty() ? SidebarType.NONE : pages.pages.getFirst().type;
    }

    private static void set(SidebarPages pages, SidebarType type) {
        pages.pages.clear();
        if (type != SidebarType.NONE) pages.pages.add(new SidebarPages.SidebarPage(type));
        EmiConfig.writeConfig();
        EmiScreenManager.forceRecalculate();
    }
}
