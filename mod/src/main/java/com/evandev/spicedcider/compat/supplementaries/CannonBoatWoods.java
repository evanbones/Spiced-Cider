package com.evandev.spicedcider.compat.supplementaries;

import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class CannonBoatWoods {
    private static final Map<ResourceLocation, ResourceLocation> BOATS = Map.of(
            ResourceLocation.withDefaultNamespace("crimson"), ResourceLocation.fromNamespaceAndPath("boatload", "crimson_boat"),
            ResourceLocation.withDefaultNamespace("warped"), ResourceLocation.fromNamespaceAndPath("boatload", "warped_boat"),
            ResourceLocation.fromNamespaceAndPath("infernalexp", "luminous"), ResourceLocation.fromNamespaceAndPath("spicedcider", "luminous_boat"),
            ResourceLocation.fromNamespaceAndPath("architects_palette", "twisted"), ResourceLocation.fromNamespaceAndPath("spicedcider", "twisted_boat"),
            ResourceLocation.fromNamespaceAndPath("mynethersdelight", "powdery"), ResourceLocation.fromNamespaceAndPath("spicedcider", "powdery_raft"));

    @Nullable
    public static Item boat(WoodType wood) {
        ResourceLocation id = BOATS.get(wood.getId());
        return id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
    }
}
