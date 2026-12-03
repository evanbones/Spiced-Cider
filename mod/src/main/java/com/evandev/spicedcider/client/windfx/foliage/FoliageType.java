package com.evandev.spicedcider.client.windfx.foliage;

import java.util.Locale;

public enum FoliageType {
    NONE(false, false, false, false),
    GRASS(true, false, false, false),
    FOLIAGE(true, false, false, false),
    CROP(true, false, false, false),
    TALL_FOLIAGE(true, true, false, false),
    RIGID_COLUMN(true, true, false, true),
    HANGING_FOLIAGE(true, true, true, false),
    LEAVES(false, false, false, false);

    private final boolean plant;
    private final boolean column;
    private final boolean hanging;
    private final boolean coherent;

    FoliageType(boolean plant, boolean column, boolean hanging, boolean coherent) {
        this.plant = plant;
        this.column = column;
        this.hanging = hanging;
        this.coherent = coherent;
    }

    public boolean plant() {
        return plant;
    }

    public boolean leaves() {
        return this == LEAVES;
    }

    public boolean column() {
        return column;
    }

    public boolean hanging() {
        return hanging;
    }

    public boolean coherent() {
        return coherent;
    }

    public boolean defaultInteractive() {
        return plant;
    }

    public static FoliageType parse(String name) {
        return valueOf(name.trim().toUpperCase(Locale.ROOT));
    }
}
