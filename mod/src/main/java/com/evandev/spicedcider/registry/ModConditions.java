package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.BoatloadConfigCondition;
import com.evandev.spicedcider.config.FeatureCondition;
import com.evandev.spicedcider.config.SupplementariesFlagCondition;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModConditions {
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, SpicedCider.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<FeatureCondition>> FEATURE =
            CONDITION_CODECS.register("feature", () -> FeatureCondition.CODEC);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<SupplementariesFlagCondition>> SUPPLEMENTARIES_FLAG =
            CONDITION_CODECS.register("supplementaries_flag", () -> SupplementariesFlagCondition.CODEC);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<BoatloadConfigCondition>> BOATLOAD_CONFIG =
            CONDITION_CODECS.register("boatload_config", () -> BoatloadConfigCondition.CODEC);
}
