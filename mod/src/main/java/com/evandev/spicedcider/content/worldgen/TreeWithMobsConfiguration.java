package com.evandev.spicedcider.content.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record TreeWithMobsConfiguration(Holder<ConfiguredFeature<?, ?>> feature, ResourceLocation entity, TagKey<Biome> biomes, float chance,
                                        IntProvider attempts, int maxGroupSize, int radius) implements FeatureConfiguration {
    public static final Codec<TreeWithMobsConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ConfiguredFeature.CODEC.fieldOf("feature").forGetter(TreeWithMobsConfiguration::feature),
            ResourceLocation.CODEC.fieldOf("entity").forGetter(TreeWithMobsConfiguration::entity),
            TagKey.codec(Registries.BIOME).fieldOf("biomes").forGetter(TreeWithMobsConfiguration::biomes),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(TreeWithMobsConfiguration::chance),
            IntProvider.codec(0, 64).fieldOf("attempts").forGetter(TreeWithMobsConfiguration::attempts),
            Codec.intRange(1, 32).fieldOf("max_group_size").forGetter(TreeWithMobsConfiguration::maxGroupSize),
            Codec.intRange(1, 16).fieldOf("radius").forGetter(TreeWithMobsConfiguration::radius)
    ).apply(instance, TreeWithMobsConfiguration::new));
}
