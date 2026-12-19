package com.evandev.spicedcider.content.wallpaper;

import net.minecraft.util.StringRepresentable;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SkirtingBoard implements StringRepresentable {
    private static final Map<String, SkirtingBoard> BY_NAME = new LinkedHashMap<>();

    public static final SkirtingBoard NONE = new SkirtingBoard("none", null);

    static {
        add("stone", null);
        add("andesite", null);
        add("diorite", null);
        add("granite", null);
        add("deepslate", null);
        add("tuff", null);
        add("calcite", null);
        add("dripstone", null);
        add("basalt", null);
        add("blackstone", null);
        add("netherrack", null);
        add("sulfur", "vanillabackport");
        add("jasper", "quark");
        add("limestone", "quark");
        add("shale", "quark");
        add("permafrost", "quark");
        add("siltstone", "nomansland");
        add("sugilite", "caverns_and_chasms");
        add("dimstone", "infernalexp");
        add("dullstone", "infernalexp");
        add("quartz", null);
        add("prismarine", null);
        add("dark_prismarine", null);
        add("gold", null);
    }

    private final String name;
    @Nullable
    private final String mod;

    private SkirtingBoard(String name, @Nullable String mod) {
        this.name = name;
        this.mod = mod;
    }

    private static void add(String name, @Nullable String mod) {
        BY_NAME.put(name, new SkirtingBoard(name, mod));
    }

    public static List<SkirtingBoard> values() {
        List<SkirtingBoard> boards = new ArrayList<>();
        for (SkirtingBoard board : BY_NAME.values()) {
            if (board.mod == null || ModList.get().isLoaded(board.mod)) boards.add(board);
        }
        return boards;
    }

    public static SkirtingBoard byName(String name) {
        SkirtingBoard board = BY_NAME.get(name);
        return board == null || (board.mod != null && !ModList.get().isLoaded(board.mod)) ? NONE : board;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
