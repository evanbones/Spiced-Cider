package com.evandev.spicedcider.content.item.musket;

import net.minecraft.world.item.Item;

public class MusketAmmoItem extends Item {
    public enum Type {
        LEAD, RUBBER, SILVER
    }

    private final Type type;

    public MusketAmmoItem(Properties properties, Type type) {
        super(properties);
        this.type = type;
    }

    public Type type() {
        return type;
    }
}
