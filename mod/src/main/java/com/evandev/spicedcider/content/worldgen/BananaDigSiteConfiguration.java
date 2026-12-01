package com.evandev.spicedcider.content.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

public record BananaDigSiteConfiguration(Holder<ConfiguredFeature<?, ?>> feature, TagKey<Biome> biomes, float chance,
                                         ResourceKey<LootTable> commonLoot, ResourceKey<LootTable> rareLoot, int rareMin) implements FeatureConfiguration {
    public static final Codec<BananaDigSiteConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ConfiguredFeature.CODEC.fieldOf("feature").forGetter(BananaDigSiteConfiguration::feature),
            TagKey.codec(Registries.BIOME).fieldOf("biomes").forGetter(BananaDigSiteConfiguration::biomes),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(BananaDigSiteConfiguration::chance),
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("common_loot").forGetter(BananaDigSiteConfiguration::commonLoot),
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("rare_loot").forGetter(BananaDigSiteConfiguration::rareLoot),
            Codec.intRange(0, 16).fieldOf("rare_min").forGetter(BananaDigSiteConfiguration::rareMin)
    ).apply(instance, BananaDigSiteConfiguration::new));
}
