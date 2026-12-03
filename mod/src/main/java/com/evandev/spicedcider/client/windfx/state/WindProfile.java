package com.evandev.spicedcider.client.windfx.state;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;

public record WindProfile(ResourceLocation id, int priority, float strength, float gustStrength, float gustFrequency,
                          float turbulence, float directionInstability, float altitudeInfluence, boolean everything,
                          Set<ResourceLocation> biomes, Set<TagKey<Biome>> tags) {
    public static final WindProfile NEUTRAL = new WindProfile(ResourceLocation.fromNamespaceAndPath("spicedcider", "neutral"),
            0, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, true, Set.of(), Set.of());
}
