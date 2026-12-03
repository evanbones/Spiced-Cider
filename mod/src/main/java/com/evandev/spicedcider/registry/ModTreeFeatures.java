package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.worldgen.BiomeClearancePlacement;
import com.evandev.spicedcider.content.worldgen.CacaoTrunkPlacer;
import com.evandev.spicedcider.content.worldgen.CaveRootFeature;
import com.evandev.spicedcider.content.worldgen.ConnectLogsDecorator;
import com.evandev.spicedcider.content.worldgen.CrownTrunkPlacer;
import com.evandev.spicedcider.content.worldgen.DeadTreeFeature;
import com.evandev.spicedcider.content.worldgen.GeyserPatchFeature;
import com.evandev.spicedcider.content.worldgen.HydrothermalVentFeature;
import com.evandev.spicedcider.content.worldgen.MineshaftEntrance;
import com.evandev.spicedcider.content.worldgen.PrismarineSpikeFeature;
import com.evandev.spicedcider.content.worldgen.SpindlyTrunkPlacer;
import com.evandev.spicedcider.content.worldgen.SpringPoolFeature;
import com.evandev.spicedcider.content.worldgen.StripeFeature;
import com.evandev.spicedcider.content.worldgen.StrippedDriftwoodFeature;
import com.evandev.spicedcider.content.worldgen.TrunkCreakingHeartDecorator;
import com.evandev.spicedcider.content.worldgen.BananaDigSiteFeature;
import com.evandev.spicedcider.content.worldgen.TreeWithMobsFeature;
import com.evandev.spicedcider.content.worldgen.TrunkShootsDecorator;
import com.evandev.spicedcider.content.worldgen.TubewormPatchFeature;
import com.evandev.spicedcider.content.worldgen.UnderwaterPlantFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModTreeFeatures {
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS = DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, SpicedCider.MOD_ID);
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATORS = DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, SpicedCider.MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, SpicedCider.MOD_ID);
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIERS = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, SpicedCider.MOD_ID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, SpicedCider.MOD_ID);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> MINESHAFT_ENTRANCE = STRUCTURE_PIECES.register("mineshaft_entrance",
            () -> (StructurePieceType) MineshaftEntrance::new);

    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<SpindlyTrunkPlacer>> SPINDLY_TRUNK_PLACER = TRUNK_PLACERS.register("spindly_trunk_placer",
            () -> new TrunkPlacerType<>(SpindlyTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<CacaoTrunkPlacer>> CACAO_TRUNK_PLACER = TRUNK_PLACERS.register("cacao_trunk_placer",
            () -> new TrunkPlacerType<>(CacaoTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<CrownTrunkPlacer>> CROWN_TRUNK_PLACER = TRUNK_PLACERS.register("crown_trunk_placer",
            () -> new TrunkPlacerType<>(CrownTrunkPlacer.CODEC));

    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<TrunkCreakingHeartDecorator>> TRUNK_CREAKING_HEART = TREE_DECORATORS.register("trunk_creaking_heart",
            () -> new TreeDecoratorType<>(TrunkCreakingHeartDecorator.CODEC));

    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<TrunkShootsDecorator>> TRUNK_SHOOTS = TREE_DECORATORS.register("trunk_shoots",
            () -> new TreeDecoratorType<>(TrunkShootsDecorator.CODEC));

    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<ConnectLogsDecorator>> CONNECT_LOGS = TREE_DECORATORS.register("connect_logs",
            () -> new TreeDecoratorType<>(ConnectLogsDecorator.CODEC));

    public static final DeferredHolder<Feature<?>, CaveRootFeature> CAVE_ROOT = FEATURES.register("cave_root", CaveRootFeature::new);
    public static final DeferredHolder<Feature<?>, StripeFeature> STRIPES = FEATURES.register("stripes", StripeFeature::new);
    public static final DeferredHolder<Feature<?>, HydrothermalVentFeature> HYDROTHERMAL_VENT = FEATURES.register("hydrothermal_vent", HydrothermalVentFeature::new);
    public static final DeferredHolder<Feature<?>, PrismarineSpikeFeature> PRISMARINE_SPIKE = FEATURES.register("prismarine_spike", PrismarineSpikeFeature::new);
    public static final DeferredHolder<Feature<?>, TubewormPatchFeature> TUBEWORM_PATCH = FEATURES.register("tubeworm_patch", TubewormPatchFeature::new);
    public static final DeferredHolder<Feature<?>, UnderwaterPlantFeature> UNDERWATER_PLANT = FEATURES.register("underwater_plant", UnderwaterPlantFeature::new);
    public static final DeferredHolder<Feature<?>, SpringPoolFeature> SPRING_POOL = FEATURES.register("spring_pool", SpringPoolFeature::new);
    public static final DeferredHolder<Feature<?>, GeyserPatchFeature> GEYSER_PATCH = FEATURES.register("geyser_patch", GeyserPatchFeature::new);
    public static final DeferredHolder<Feature<?>, DeadTreeFeature> DEAD_TREE = FEATURES.register("dead_tree", DeadTreeFeature::new);
    public static final DeferredHolder<Feature<?>, BananaDigSiteFeature> BANANA_DIG_SITE = FEATURES.register("banana_dig_site", BananaDigSiteFeature::new);
    public static final DeferredHolder<Feature<?>, TreeWithMobsFeature> TREE_WITH_MOBS = FEATURES.register("tree_with_mobs", TreeWithMobsFeature::new);
    public static final DeferredHolder<Feature<?>, StrippedDriftwoodFeature> STRIPPED_DRIFTWOOD = FEATURES.register("stripped_driftwood", StrippedDriftwoodFeature::new);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<BiomeClearancePlacement>> BIOME_CLEARANCE = PLACEMENT_MODIFIERS.register("biome_clearance",
            () -> () -> BiomeClearancePlacement.CODEC);

    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOAMWOOD = key("gloamwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOOMWOOD = key("gloomwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CACAO = key("cacao");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PEAR = key("pear");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BANANA = key("banana");

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, name));
    }
}
