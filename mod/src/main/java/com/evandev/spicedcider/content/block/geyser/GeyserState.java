package com.evandev.spicedcider.content.block.geyser;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum GeyserState implements StringRepresentable {
    DRY("dry"),
    IDLE("idle"),
    DORMANT("dormant"),
    ERUPTING("erupting"),
    CONTINUOUS("continuous");

    private final String name;

    GeyserState(String name) {
        this.name = name;
    }

    public boolean active() {
        return this == ERUPTING || this == CONTINUOUS;
    }

    public boolean periodic() {
        return this == DORMANT || this == ERUPTING;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}
