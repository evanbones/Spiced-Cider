package com.evandev.spicedcider.content.wallpaper;

import net.minecraft.util.StringRepresentable;

public enum SkirtingBoard implements StringRepresentable {
    NONE("none"),
    STONE("stone"),
    ANDESITE("andesite"),
    DIORITE("diorite"),
    GRANITE("granite"),
    DEEPSLATE("deepslate"),
    TUFF("tuff"),
    CALCITE("calcite"),
    DRIPSTONE("dripstone"),
    BLACKSTONE("blackstone"),
    QUARTZ("quartz"),
    PRISMARINE("prismarine"),
    DARK_PRISMARINE("dark_prismarine"),
    GOLD("gold");

    private final String name;

    SkirtingBoard(String name) {
        this.name = name;
    }

    public static SkirtingBoard byName(String name) {
        for (SkirtingBoard board : values()) if (board.name.equals(name)) return board;
        return NONE;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
