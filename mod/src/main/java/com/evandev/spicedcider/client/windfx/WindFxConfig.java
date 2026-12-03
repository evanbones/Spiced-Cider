package com.evandev.spicedcider.client.windfx;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.function.Function;

public final class WindFxConfig {
    public final ModConfigSpec.BooleanValue foliageWind;
    public final ModConfigSpec.BooleanValue foliageWindOnSodium;
    public final ModConfigSpec.BooleanValue foliageMotion;
    public final ModConfigSpec.BooleanValue foliagePlantMotion;
    public final ModConfigSpec.BooleanValue foliageLeafMotion;
    public final ModConfigSpec.DoubleValue foliageMotionScale;
    public final ModConfigSpec.DoubleValue foliageCalmMotion;
    public final ModConfigSpec.DoubleValue foliageRainMotion;
    public final ModConfigSpec.DoubleValue foliageStormMotion;
    public final ModConfigSpec.DoubleValue foliageBendStart;
    public final ModConfigSpec.BooleanValue foliageSteppedAnimation;
    public final ModConfigSpec.DoubleValue foliageStepsPerSecond;
    public final ModConfigSpec.BooleanValue foliageShimmer;
    public final ModConfigSpec.DoubleValue foliageShimmerScale;
    public final ModConfigSpec.DoubleValue foliageCalmShimmer;
    public final ModConfigSpec.DoubleValue foliageRainShimmer;
    public final ModConfigSpec.DoubleValue foliageStormShimmer;
    public final ModConfigSpec.BooleanValue foliageTint;
    public final ModConfigSpec.DoubleValue foliageTintScale;
    public final ModConfigSpec.BooleanValue foliagePush;
    public final ModConfigSpec.DoubleValue foliagePushScale;
    public final ModConfigSpec.BooleanValue lanternSwing;
    public final ModConfigSpec.DoubleValue lanternSwingScale;
    public final ModConfigSpec.BooleanValue bannerFlapping;
    public final ModConfigSpec.IntValue bannerFlapRange;
    public final ModConfigSpec.DoubleValue bannerFlapScale;
    public final ModConfigSpec.DoubleValue bannerGustScale;
    public final ModConfigSpec.DoubleValue bannerRippleScale;
    public final ModConfigSpec.DoubleValue bannerDroopScale;
    public final ModConfigSpec.DoubleValue bannerChurnScale;
    public final ModConfigSpec.BooleanValue airStreaks;
    public final ModConfigSpec.DoubleValue airStreakAmount;
    public final ModConfigSpec.DoubleValue airStreakDensity;
    public final ModConfigSpec.DoubleValue airStreakOpacity;
    public final ModConfigSpec.DoubleValue airStreakWidth;
    public final ModConfigSpec.BooleanValue windShelter;
    public final ModConfigSpec.IntValue windShelterRange;
    public final ModConfigSpec.BooleanValue windBiomeVariation;
    public final ModConfigSpec.DoubleValue windHeightBoost;
    public final ModConfigSpec.DoubleValue windGustiness;
    public final ModConfigSpec.BooleanValue windWeatherGustiness;
    public final ModConfigSpec.DoubleValue windFallbackStrength;
    public final ModConfigSpec.DoubleValue windFallbackCalm;
    public final ModConfigSpec.DoubleValue windFallbackRain;
    public final ModConfigSpec.DoubleValue windFallbackStorm;

    public WindFxConfig(ModConfigSpec.Builder builder, Function<String, String> tooltip) {
        foliageWind = builder.comment(tooltip.apply("foliageWind")).translation("option.spicedcider.foliageWind").define("foliageWind", false);
        foliageWindOnSodium = builder.comment(tooltip.apply("foliageWindOnSodium")).translation("option.spicedcider.foliageWindOnSodium").define("foliageWindOnSodium", true);
        foliageMotion = builder.comment(tooltip.apply("foliageMotion")).translation("option.spicedcider.foliageMotion").define("foliageMotion", true);
        foliagePlantMotion = builder.comment(tooltip.apply("foliagePlantMotion")).translation("option.spicedcider.foliagePlantMotion").define("foliagePlantMotion", true);
        foliageLeafMotion = builder.comment(tooltip.apply("foliageLeafMotion")).translation("option.spicedcider.foliageLeafMotion").define("foliageLeafMotion", true);
        foliageMotionScale = builder.comment(tooltip.apply("foliageMotionScale")).translation("option.spicedcider.foliageMotionScale").defineInRange("foliageMotionScale", 1.0, 0.0, 3.0);
        foliageCalmMotion = builder.comment(tooltip.apply("foliageCalmMotion")).translation("option.spicedcider.foliageCalmMotion").defineInRange("foliageCalmMotion", 0.0, 0.0, 5.0);
        foliageRainMotion = builder.comment(tooltip.apply("foliageRainMotion")).translation("option.spicedcider.foliageRainMotion").defineInRange("foliageRainMotion", 1.5, 0.0, 5.0);
        foliageStormMotion = builder.comment(tooltip.apply("foliageStormMotion")).translation("option.spicedcider.foliageStormMotion").defineInRange("foliageStormMotion", 2.0, 0.0, 5.0);
        foliageBendStart = builder.comment(tooltip.apply("foliageBendStart")).translation("option.spicedcider.foliageBendStart").defineInRange("foliageBendStart", 0.6, 0.0, 1.0);
        foliageSteppedAnimation = builder.comment(tooltip.apply("foliageSteppedAnimation")).translation("option.spicedcider.foliageSteppedAnimation").define("foliageSteppedAnimation", false);
        foliageStepsPerSecond = builder.comment(tooltip.apply("foliageStepsPerSecond")).translation("option.spicedcider.foliageStepsPerSecond").defineInRange("foliageStepsPerSecond", 10.0, 2.0, 30.0);
        foliageShimmer = builder.comment(tooltip.apply("foliageShimmer")).translation("option.spicedcider.foliageShimmer").define("foliageShimmer", true);
        foliageShimmerScale = builder.comment(tooltip.apply("foliageShimmerScale")).translation("option.spicedcider.foliageShimmerScale").defineInRange("foliageShimmerScale", 1.0, 0.0, 3.0);
        foliageCalmShimmer = builder.comment(tooltip.apply("foliageCalmShimmer")).translation("option.spicedcider.foliageCalmShimmer").defineInRange("foliageCalmShimmer", 0.0, 0.0, 5.0);
        foliageRainShimmer = builder.comment(tooltip.apply("foliageRainShimmer")).translation("option.spicedcider.foliageRainShimmer").defineInRange("foliageRainShimmer", 1.5, 0.0, 5.0);
        foliageStormShimmer = builder.comment(tooltip.apply("foliageStormShimmer")).translation("option.spicedcider.foliageStormShimmer").defineInRange("foliageStormShimmer", 2.0, 0.0, 5.0);
        foliageTint = builder.comment(tooltip.apply("foliageTint")).translation("option.spicedcider.foliageTint").define("foliageTint", true);
        foliageTintScale = builder.comment(tooltip.apply("foliageTintScale")).translation("option.spicedcider.foliageTintScale").defineInRange("foliageTintScale", 0.25, 0.0, 1.0);
        foliagePush = builder.comment(tooltip.apply("foliagePush")).translation("option.spicedcider.foliagePush").define("foliagePush", false);
        foliagePushScale = builder.comment(tooltip.apply("foliagePushScale")).translation("option.spicedcider.foliagePushScale").defineInRange("foliagePushScale", 1.0, 0.0, 3.0);

        lanternSwing = builder.comment(tooltip.apply("lanternSwing")).translation("option.spicedcider.lanternSwing").define("lanternSwing", false);
        lanternSwingScale = builder.comment(tooltip.apply("lanternSwingScale")).translation("option.spicedcider.lanternSwingScale").defineInRange("lanternSwingScale", 1.0, 0.0, 3.0);

        bannerFlapping = builder.comment(tooltip.apply("bannerFlapping")).translation("option.spicedcider.bannerFlapping").define("bannerFlapping", false);
        bannerFlapRange = builder.comment(tooltip.apply("bannerFlapRange")).translation("option.spicedcider.bannerFlapRange").defineInRange("bannerFlapRange", 64, 8, 256);
        bannerFlapScale = builder.comment(tooltip.apply("bannerFlapScale")).translation("option.spicedcider.bannerFlapScale").defineInRange("bannerFlapScale", 1.0, 0.0, 3.0);
        bannerGustScale = builder.comment(tooltip.apply("bannerGustScale")).translation("option.spicedcider.bannerGustScale").defineInRange("bannerGustScale", 1.0, 0.0, 3.0);
        bannerRippleScale = builder.comment(tooltip.apply("bannerRippleScale")).translation("option.spicedcider.bannerRippleScale").defineInRange("bannerRippleScale", 0.75, 0.0, 3.0);
        bannerDroopScale = builder.comment(tooltip.apply("bannerDroopScale")).translation("option.spicedcider.bannerDroopScale").defineInRange("bannerDroopScale", 1.0, 0.0, 3.0);
        bannerChurnScale = builder.comment(tooltip.apply("bannerChurnScale")).translation("option.spicedcider.bannerChurnScale").defineInRange("bannerChurnScale", 0.65, 0.0, 3.0);

        airStreaks = builder.comment(tooltip.apply("airStreaks")).translation("option.spicedcider.airStreaks").define("airStreaks", false);
        airStreakAmount = builder.comment(tooltip.apply("airStreakAmount")).translation("option.spicedcider.airStreakAmount").defineInRange("airStreakAmount", 0.5, 0.0, 4.0);
        airStreakDensity = builder.comment(tooltip.apply("airStreakDensity")).translation("option.spicedcider.airStreakDensity").defineInRange("airStreakDensity", 1.0, 0.0, 4.0);
        airStreakOpacity = builder.comment(tooltip.apply("airStreakOpacity")).translation("option.spicedcider.airStreakOpacity").defineInRange("airStreakOpacity", 0.65, 0.0, 1.0);
        airStreakWidth = builder.comment(tooltip.apply("airStreakWidth")).translation("option.spicedcider.airStreakWidth").defineInRange("airStreakWidth", 2.25, 1.0, 4.0);

        windShelter = builder.comment(tooltip.apply("windShelter")).translation("option.spicedcider.windShelter").define("windShelter", true);
        windShelterRange = builder.comment(tooltip.apply("windShelterRange")).translation("option.spicedcider.windShelterRange").defineInRange("windShelterRange", 5, 2, 8);
        windBiomeVariation = builder.comment(tooltip.apply("windBiomeVariation")).translation("option.spicedcider.windBiomeVariation").define("windBiomeVariation", true);
        windHeightBoost = builder.comment(tooltip.apply("windHeightBoost")).translation("option.spicedcider.windHeightBoost").defineInRange("windHeightBoost", 0.5, 0.0, 2.0);
        windGustiness = builder.comment(tooltip.apply("windGustiness")).translation("option.spicedcider.windGustiness").defineInRange("windGustiness", 1.0, 0.0, 3.0);
        windWeatherGustiness = builder.comment(tooltip.apply("windWeatherGustiness")).translation("option.spicedcider.windWeatherGustiness").define("windWeatherGustiness", true);
        windFallbackStrength = builder.comment(tooltip.apply("windFallbackStrength")).translation("option.spicedcider.windFallbackStrength").defineInRange("windFallbackStrength", 1.0, 0.0, 3.0);
        windFallbackCalm = builder.comment(tooltip.apply("windFallbackCalm")).translation("option.spicedcider.windFallbackCalm").defineInRange("windFallbackCalm", 0.25, 0.0, 5.0);
        windFallbackRain = builder.comment(tooltip.apply("windFallbackRain")).translation("option.spicedcider.windFallbackRain").defineInRange("windFallbackRain", 0.75, 0.0, 5.0);
        windFallbackStorm = builder.comment(tooltip.apply("windFallbackStorm")).translation("option.spicedcider.windFallbackStorm").defineInRange("windFallbackStorm", 2.0, 0.0, 5.0);
    }

    private static <T> T read(ModConfigSpec.ConfigValue<T> value) {
        return SpicedCiderConfig.CLIENT_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public boolean foliageWind() {
        return read(foliageWind);
    }

    public boolean foliageWindOnSodium() {
        return read(foliageWindOnSodium);
    }

    public boolean foliageMotion() {
        return read(foliageMotion);
    }

    public boolean foliagePlantMotion() {
        return read(foliagePlantMotion);
    }

    public boolean foliageLeafMotion() {
        return read(foliageLeafMotion);
    }

    public float foliageMotionScale() {
        return read(foliageMotionScale).floatValue();
    }

    public float foliageCalmMotion() {
        return read(foliageCalmMotion).floatValue();
    }

    public float foliageRainMotion() {
        return read(foliageRainMotion).floatValue();
    }

    public float foliageStormMotion() {
        return read(foliageStormMotion).floatValue();
    }

    public float foliageBendStart() {
        return read(foliageBendStart).floatValue();
    }

    public boolean foliageSteppedAnimation() {
        return read(foliageSteppedAnimation);
    }

    public float foliageStepsPerSecond() {
        return read(foliageStepsPerSecond).floatValue();
    }

    public boolean foliageShimmer() {
        return read(foliageShimmer);
    }

    public float foliageShimmerScale() {
        return read(foliageShimmerScale).floatValue();
    }

    public float foliageCalmShimmer() {
        return read(foliageCalmShimmer).floatValue();
    }

    public float foliageRainShimmer() {
        return read(foliageRainShimmer).floatValue();
    }

    public float foliageStormShimmer() {
        return read(foliageStormShimmer).floatValue();
    }

    public boolean foliageTint() {
        return read(foliageTint);
    }

    public float foliageTintScale() {
        return read(foliageTintScale).floatValue();
    }

    public boolean foliagePush() {
        return read(foliagePush);
    }

    public float foliagePushScale() {
        return read(foliagePushScale).floatValue();
    }

    public boolean lanternSwing() {
        return read(lanternSwing);
    }

    public float lanternSwingScale() {
        return read(lanternSwingScale).floatValue();
    }

    public boolean bannerFlapping() {
        return read(bannerFlapping);
    }

    public int bannerFlapRange() {
        return read(bannerFlapRange);
    }

    public float bannerFlapScale() {
        return read(bannerFlapScale).floatValue();
    }

    public float bannerGustScale() {
        return read(bannerGustScale).floatValue();
    }

    public float bannerRippleScale() {
        return read(bannerRippleScale).floatValue();
    }

    public float bannerDroopScale() {
        return read(bannerDroopScale).floatValue();
    }

    public float bannerChurnScale() {
        return read(bannerChurnScale).floatValue();
    }

    public boolean airStreaks() {
        return read(airStreaks);
    }

    public float airStreakAmount() {
        return read(airStreakAmount).floatValue();
    }

    public float airStreakDensity() {
        return read(airStreakDensity).floatValue();
    }

    public float airStreakOpacity() {
        return read(airStreakOpacity).floatValue();
    }

    public float airStreakWidth() {
        return read(airStreakWidth).floatValue();
    }

    public boolean windShelter() {
        return read(windShelter);
    }

    public int windShelterRange() {
        return read(windShelterRange);
    }

    public boolean windBiomeVariation() {
        return read(windBiomeVariation);
    }

    public float windHeightBoost() {
        return read(windHeightBoost).floatValue();
    }

    public float windGustiness() {
        return read(windGustiness).floatValue();
    }

    public boolean windWeatherGustiness() {
        return read(windWeatherGustiness);
    }

    public float windFallbackStrength() {
        return read(windFallbackStrength).floatValue();
    }

    public float windFallbackCalm() {
        return read(windFallbackCalm).floatValue();
    }

    public float windFallbackRain() {
        return read(windFallbackRain).floatValue();
    }

    public float windFallbackStorm() {
        return read(windFallbackStorm).floatValue();
    }
}
