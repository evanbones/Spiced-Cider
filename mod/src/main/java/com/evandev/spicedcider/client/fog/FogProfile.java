package com.evandev.spicedcider.client.fog;

import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.Tags;

record FogProfile(float weather, float ambient, float thickness, float red, float green, float blue, float biomeTint) {
    static final FogProfile DEFAULT = new FogProfile(1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
    static final FogProfile SWAMP = new FogProfile(1.5F, 0.4F, 1.0F, 0.42F, 0.5F, 0.37F, 0.3F);
    static final FogProfile JUNGLE = new FogProfile(1.3F, 0.25F, 1.1F, 0.9F, 0.97F, 0.88F);
    static final FogProfile RIVER = new FogProfile(1.4F, 0.2F, 0.8F, 0.94F, 0.97F, 1.0F);
    static final FogProfile OCEAN = new FogProfile(1.15F, 0.0F, 1.4F, 0.86F, 0.9F, 0.96F);
    static final FogProfile SNOWY = new FogProfile(1.0F, 0.0F, 1.0F, 1.04F, 1.05F, 1.08F);
    static final FogProfile FOREST = new FogProfile(1.15F, 0.08F, 1.0F, 0.95F, 0.98F, 0.95F);
    static final FogProfile MOUNTAIN = new FogProfile(0.7F, 0.0F, 0.8F, 1.0F, 1.0F, 1.02F);
    static final FogProfile DRY = new FogProfile(0.25F, 0.0F, 0.7F, 1.04F, 0.98F, 0.9F);

    FogProfile(float weather, float ambient, float thickness, float red, float green, float blue) {
        this(weather, ambient, thickness, red, green, blue, 1.0F);
    }

    static FogProfile of(Holder<Biome> biome) {
        if (biome.is(Tags.Biomes.IS_SWAMP)) return SWAMP;
        if (biome.is(BiomeTags.IS_RIVER)) return RIVER;
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH)) return OCEAN;
        if (biome.is(BiomeTags.IS_JUNGLE)) return JUNGLE;
        if (biome.is(Tags.Biomes.IS_DESERT) || biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.IS_SAVANNA)) return DRY;
        if (biome.is(Tags.Biomes.IS_SNOWY)) return SNOWY;
        if (biome.is(BiomeTags.IS_MOUNTAIN)) return MOUNTAIN;
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) return FOREST;
        return DEFAULT;
    }

    float tint(float base, int biomeChannel) {
        return base / 1.1F * Mth.lerp(biomeTint, 1.0F, biomeChannel / 255.0F);
    }
}
