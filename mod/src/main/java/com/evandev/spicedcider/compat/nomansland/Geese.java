package com.evandev.spicedcider.compat.nomansland;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;

public class Geese {
    public static final boolean EGGS = ModList.get().isLoaded("nomansland") && ModList.get().isLoaded("upgrade_aquatic");
    private static final ResourceLocation GOOSE = ResourceLocation.fromNamespaceAndPath("nomansland", "goose");
    private static EntityType<?> type;

    public static EntityType<?> type() {
        if (type == null) type = BuiltInRegistries.ENTITY_TYPE.getOptional(GOOSE).orElse(null);
        return type;
    }

    public static boolean is(Entity entity) {
        EntityType<?> goose = type();
        return goose != null && entity.getType() == goose;
    }
}
