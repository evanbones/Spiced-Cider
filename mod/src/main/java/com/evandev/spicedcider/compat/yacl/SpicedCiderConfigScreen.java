package com.evandev.spicedcider.compat.yacl;

import com.evandev.spicedcider.client.windfx.WindFxConfig;
import com.evandev.spicedcider.compat.ModVersions;
import com.evandev.spicedcider.config.FogQuality;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class SpicedCiderConfigScreen {

    public static Screen create(Screen parent) {
        SpicedCiderConfig.Startup startup = SpicedCiderConfig.STARTUP;
        SpicedCiderConfig.Common common = SpicedCiderConfig.COMMON;
        SpicedCiderConfig.Client client = SpicedCiderConfig.CLIENT;
        ConfigCategory compat = compat(startup, common, client);

        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("title.spicedcider.config"))
                .save(() -> {
                    SpicedCiderConfig.STARTUP_SPEC.save();
                    SpicedCiderConfig.COMMON_SPEC.save();
                    SpicedCiderConfig.CLIENT_SPEC.save();
                })
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.gameplay"))
                        .tooltip(Component.translatable("category.spicedcider.gameplay.tooltip"))
                        .option(toggle("wind", common.wind))
                        .option(toggle("bedExplosionPrevention", common.bedExplosionPrevention))
                        .option(toggle("grindstoneSharpening", common.grindstoneSharpening))
                        .option(toggle("noDiamondGrindstones", common.noDiamondGrindstones))
                        .option(toggle("grindstoneNoMerging", common.grindstoneNoMerging))
                        .option(toggle("sprintStrikes", common.sprintStrikes))
                        .option(toggle("tidalPrismarite", common.tidalPrismarite))
                        .option(toggle("placeableSluiceGrates", common.placeableSluiceGrates))
                        .option(toggle("channelsHoldWater", common.channelsHoldWater))
                        .option(toggle("gentleWaterCurrents", common.gentleWaterCurrents))
                        .option(toggle("respawnAnchorExplosionPrevention", common.respawnAnchorExplosionPrevention))
                        .option(toggle("endCrystalPlaceAnywhere", common.endCrystalPlaceAnywhere))
                        .option(toggle("endCrystalHealing", common.endCrystalHealing))
                        .option(toggle("keepBrokenItems", common.keepBrokenItems))
                        .option(toggle("brokenToolsOnCuttingBoards", common.brokenToolsOnCuttingBoards))
                        .option(toggle("wolvesWearAnyArmor", common.wolvesWearAnyArmor))
                        .option(toggle("unifiedPetArmor", startup.unifiedPetArmor))
                        .option(toggle("flatArmor", startup.flatArmor))
                        .option(toggle("turtleHelmetAir", startup.turtleHelmetAir))
                        .option(toggle("spiderRangedWebAttacks", common.spiderRangedWebAttacks))
                        .option(toggle("removeQuasiConnectivity", common.removeQuasiConnectivity))
                        .option(toggle("harmlessGhastFireballs", common.harmlessGhastFireballs))
                        .option(toggle("logsNeedAxe", common.logsNeedAxe))
                        .option(toggle("stepUp", common.stepUp))
                        .option(toggle("hammersCannotMine", common.hammersCannotMine))
                        .option(toggle("solidBeams", common.solidBeams))
                        .option(toggle("beamPlacementRestrictions", common.beamPlacementRestrictions))
                        .option(toggle("beamGridSnapping", common.beamGridSnapping))
                        .option(toggle("treeBark", common.treeBark))
                        .option(toggle("mossNeedsHoe", common.mossNeedsHoe))
                        .option(toggle("blockDyeing", common.blockDyeing))
                        .option(toggle("composterWorms", common.composterWorms))
                        .option(toggle("azaleaTreePrevention", common.azaleaTreePrevention))
                        .option(toggle("zombieTorches", common.zombieTorches))
                        .option(toggle("drownedRetrieveTridents", common.drownedRetrieveTridents))
                        .option(toggle("sneakUpOnRabbits", common.sneakUpOnRabbits))
                        .option(toggle("noThunderstormSpawning", common.noThunderstormSpawning))
                        .option(toggle("noThunderstormSleeping", common.noThunderstormSleeping))
                        .option(intSlider("totemCooldownSeconds", common.totemCooldownSeconds, 0, 600, 10))
                        .option(toggle("darkMushrooms", common.darkMushrooms))
                        .option(toggle("unlitBraziers", common.unlitBraziers))
                        .option(toggle("piglinWeaponSwap", common.piglinWeaponSwap))
                        .option(toggle("throwablePotionCooldown", common.throwablePotionCooldown))
                        .option(toggle("accurateSignHitboxes", common.accurateSignHitboxes))
                        .option(toggle("petsAvoidCreepers", common.petsAvoidCreepers))
                        .option(toggle("petTamedAnimals", common.petTamedAnimals))
                        .option(toggle("slimesSpawnInDark", common.slimesSpawnInDark))
                        .option(toggle("paleGardenMonsterAvoidance", common.paleGardenMonsterAvoidance))
                        .option(intSlider("bundleCapacity", common.bundleCapacity, 16, 512, 16))
                        .option(intSlider("fallDamageReduction", common.fallDamageReduction, 0, 10, 1))
                        .option(intSlider("naturalRegenerationLimit", common.naturalRegenerationLimit, 0, 20, 1))
                        .option(toggle("noNestedBundles", common.noNestedBundles))
                        .option(toggle("iglooBasementRemoval", common.iglooBasementRemoval))
                        .option(toggle("mineshaftEntrances", common.mineshaftEntrances))
                        .option(toggle("noOpenSkyCaveBiomes", common.noOpenSkyCaveBiomes))
                        .option(toggle("torchflowerLight", startup.torchflowerLight))
                        .option(toggle("skeletonHealthNerf", startup.skeletonHealthNerf))
                        .option(toggle("rangedSkeletons", common.rangedSkeletons))
                        .option(toggle("singleBlazeFireball", common.singleBlazeFireball))
                        .option(toggle("noSkeletonTrapHorses", common.noSkeletonTrapHorses))
                        .option(toggle("bowFatigue", common.bowFatigue))
                        .option(toggle("skeletonArrowNerf", common.skeletonArrowNerf))
                        .option(toggle("skeletonCrudeBows", common.skeletonCrudeBows))
                        .option(toggle("musketSkeletons", common.musketSkeletons))
                        .option(toggle("witherSkeletonHatchets", common.witherSkeletonHatchets))
                        .option(toggle("skeletonHorsesBurn", common.skeletonHorsesBurn))
                        .option(toggle("tameableSkeletonHorses", common.tameableSkeletonHorses))
                        .option(toggle("darkForestEvokers", common.darkForestEvokers))
                        .option(toggle("magneticFishing", common.magneticFishing))
                        .option(toggle("saplingsReplant", common.saplingsReplant))
                        .option(toggle("wrenchConnections", common.wrenchConnections))
                        .option(toggle("keyLockContainers", common.keyLockContainers))
                        .option(toggle("tentRespawnChoice", common.tentRespawnChoice))
                        .option(toggle("tentRugs", common.tentRugs))
                        .option(toggle("itemVaultInterface", common.itemVaultInterface))
                        .option(toggle("crushingWheelsSkipMilling", common.crushingWheelsSkipMilling))
                        .option(toggle("voidWater", common.voidWater))
                        .option(intSlider("voidWaterTrailLength", common.voidWaterTrailLength, 0, 64, 1))
                        .option(doubleSlider("voidWaterTrailDecay", common.voidWaterTrailDecay, 0.25, 8.0, 0.25))
                        .option(toggle("noVanillaCocoaPods", common.noVanillaCocoaPods))
                        .option(toggle("caveMaps", common.caveMaps))
                        .option(toggle("caveMapsUseCreationHeight", common.caveMapsUseCreationHeight))
                        .option(intSlider("caveMapsFixedHeight", common.caveMapsFixedHeight, -64, 320, 1))
                        .option(toggle("gravestoneDecayWithTime", common.gravestoneDecayWithTime))
                        .option(toggle("gravestoneDecayWithDeaths", common.gravestoneDecayWithDeaths))
                        .option(intSlider("gravestoneDecayHours", common.gravestoneDecayHours, 1, 168, 1))
                        .option(intSlider("gravestoneDamageToBreak", common.gravestoneDamageToBreak, 1, 20, 1))
                        .option(toggle("gravestoneStoreExperience", common.gravestoneStoreExperience))
                        .option(toggle("gravestoneKeepAllExperience", common.gravestoneKeepAllExperience))
                        .option(toggle("gravestoneExperienceDecay", common.gravestoneExperienceDecay))
                        .option(intSlider("comfortHealInterval", common.comfortHealInterval, 10, 400, 10))
                        .option(intSlider("comfortRestingHealInterval", common.comfortRestingHealInterval, 10, 400, 10))
                        .option(intSlider("comfortSoupSecondsPerNutrition", common.comfortSoupSecondsPerNutrition, 0, 60, 1))
                        .option(intSlider("comfortSoupMaxSeconds", common.comfortSoupMaxSeconds, 0, 900, 10))
                        .option(intSlider("comfortSleepSeconds", common.comfortSleepSeconds, 0, 600, 10))
                        .option(toggle("springWaterComfort", common.springWaterComfort))
                        .option(toggle("springWaterActsLikeWater", common.springWaterActsLikeWater))
                        .option(toggle("springWaterOxidizesCopper", common.springWaterOxidizesCopper))
                        .option(toggle("frequentValleyGhasts", common.frequentValleyGhasts))
                        .option(toggle("realisticHorses", common.realisticHorses))
                        .option(toggle("staticHorseStats", common.staticHorseStats))
                        .option(doubleSlider("staticHorseSpeed", common.staticHorseSpeed, 0.05, 1.0, 0.0125))
                        .option(doubleSlider("staticHorseJump", common.staticHorseJump, 0.1, 2.0, 0.05))
                        .option(doubleSlider("staticHorseHealth", common.staticHorseHealth, 1.0, 100.0, 1.0))
                        .option(doubleSlider("staticDonkeySpeed", common.staticDonkeySpeed, 0.05, 1.0, 0.0125))
                        .option(doubleSlider("staticDonkeyJump", common.staticDonkeyJump, 0.1, 2.0, 0.05))
                        .option(doubleSlider("staticDonkeyHealth", common.staticDonkeyHealth, 1.0, 100.0, 1.0))
                        .option(doubleSlider("staticMuleSpeed", common.staticMuleSpeed, 0.05, 1.0, 0.0125))
                        .option(doubleSlider("staticMuleJump", common.staticMuleJump, 0.1, 2.0, 0.05))
                        .option(doubleSlider("staticMuleHealth", common.staticMuleHealth, 1.0, 100.0, 1.0))
                        .build())
                .category(features(common))
                .categoryIf(ModList.get().isLoaded("ponder"), ponders(client))
                .categoryIf(compat != null, compat)
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.performance"))
                        .tooltip(Component.translatable("category.spicedcider.performance.tooltip"))
                        .option(toggle("disableRecipeBookTracking", common.disableRecipeBookTracking))
                        .option(toggle("parallelLocate", common.parallelLocate))
                        .option(toggle("revealThreateningMonsters", common.revealThreateningMonsters))
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.client"))
                        .tooltip(Component.translatable("category.spicedcider.client.tooltip"))
                        .option(toggle("randomWorldNaming", client.randomWorldNaming))
                        .option(toggle("customDeathSound", client.customDeathSound))
                        .option(toggle("unmineableBlockSparks", client.unmineableBlockSparks))
                        .option(toggle("tentHitbox", client.tentHitbox))
                        .option(toggle("customWindowTitle", client.customWindowTitle))
                        .option(stringField("windowTitleFormat", client.windowTitleFormat))
                        .option(toggle("customWindowIcon", startup.customWindowIcon))
                        .option(toggle("noChristmasChests", client.noChristmasChests))
                        .option(toggle("copperGolemNoSpin", client.copperGolemNoSpin))
                        .option(toggle("oldProgressScreen", client.oldProgressScreen))
                        .option(toggle("customOptionsScreen", client.customOptionsScreen))
                        .option(toggle("firstLaunchScreen", client.firstLaunchScreen))
                        .option(toggle("anvilHideNameField", client.anvilHideNameField))
                        .option(toggle("bedScreenTips", client.bedScreenTips))
                        .option(toggle("plainChatFormat", client.plainChatFormat))
                        .option(toggle("inventoryTabs", client.inventoryTabs))
                        .option(toggle("moveRecipeBookButton", client.moveRecipeBookButton))
                        .option(toggle("inventoryModelRotation", client.inventoryModelRotation))
                        .option(toggle("invertInventoryModelRotation", client.invertInventoryModelRotation))
                        .option(toggle("musicToastPauseOnly", client.musicToastPauseOnly))
                        .option(toggle("lowDurabilityWarning", client.lowDurabilityWarning))
                        .option(toggle("horseGaits", client.horseGaits))
                        .option(toggle("smoothStepUp", client.smoothStepUp))
                        .option(toggle("stepUpSprintOnly", client.stepUpSprintOnly))
                        .option(toggle("hideArmorBar", client.hideArmorBar))
                        .option(toggle("repairMaterialTooltip", client.repairMaterialTooltip))
                        .option(toggle("softerBlindnessAndDarkness", client.softerBlindnessAndDarkness))
                        .option(toggle("hideSmithingTemplateTooltips", client.hideSmithingTemplateTooltips))
                        .optionIf(ModList.get().isLoaded("supplementaries"), toggle("hideSackContentsTooltip", client.hideSackContentsTooltip))
                        .option(toggle("armorTrimPatternIcons", client.armorTrimPatternIcons))
                        .option(toggle("toolTrimIcons", client.toolTrimIcons))
                        .option(toggle("pictureModeClouds", client.pictureModeClouds))
                        .optionIf(ModList.get().isLoaded("sodium"), toggle("waterDepthFog", client.waterDepthFog))
                        .optionIf(ModList.get().isLoaded("sodium"), toggle("waterCaustics", client.waterCaustics))
                        .build())
                .categoryIf(ModList.get().isLoaded("vista"), ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.vista"))
                        .tooltip(Component.translatable("category.spicedcider.vista.tooltip"))
                        .option(toggle("vistaMirrorPerfFixes", client.vistaMirrorPerfFixes))
                        .option(intSlider("vistaMirrorReflectionDistance", client.vistaMirrorReflectionDistance, 8, 2048, 8))
                        .option(toggle("vistaMirrorFog", client.vistaMirrorFog))
                        .option(intSlider("vistaMirrorFogStart", client.vistaMirrorFogStart, 0, 100, 1))
                        .option(intSlider("vistaMirrorFogEnd", client.vistaMirrorFogEnd, 10, 100, 1))
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.weather"))
                        .tooltip(Component.translatable("category.spicedcider.weather.tooltip"))
                        .option(intSlider("cloudCoverFadeSeconds", client.cloudCoverFadeSeconds, 1, 300, 1))
                        .option(intSlider("cloudHeightOffset", client.cloudHeightOffset, -64, 128, 8))
                        .option(intSlider("cloudCoverCommandFadeSeconds", client.cloudCoverCommandFadeSeconds, 0, 60, 1))
                        .option(toggle("sunDogs", client.sunDogs))
                        .option(toggle("snowfallLeafWhitening", client.snowfallLeafWhitening))
                        .option(intSlider("snowfallLeafWhiteningRadius", client.snowfallLeafWhiteningRadius, 2, 32, 1))
                        .option(toggle("windParticles", client.windParticles))
                        .option(volumetricFog(client.volumetricFog))
                        .option(intSlider("waywardLanternFogRadius", client.waywardLanternFogRadius, 0, 128, 8))
                        .option(intSlider("windParticleStrength", client.windParticleStrength, 0, 300, 5))
                        .option(toggle("windMotes", client.windMotes))
                        .option(toggle("hangingFruitSway", client.hangingFruitSway))
                        .optionIf(ModVersions.connectibleChains(), toggle("chainDecorationSway", client.chainDecorationSway))
                        .build())
                .category(windfx(client.windfx))
                .categoryIf(ModList.get().isLoaded("roxy"), ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.voxy"))
                        .tooltip(Component.translatable("category.spicedcider.voxy.tooltip"))
                        .option(toggle("voxyFogOverride", client.voxyFogOverride))
                        .option(percentSlider("voxyFogStart", client.voxyFogStart, -100))
                        .option(percentSlider("voxyFogEnd", client.voxyFogEnd, 1))
                        .option(percentSlider("voxyWeatherFogDensity", client.voxyWeatherFogDensity, 0))
                        .option(percentSlider("voxyCaveFogDensity", client.voxyCaveFogDensity, 0))
                        .option(percentSlider("voxyNetherFogDensity", client.voxyNetherFogDensity, 0))
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.spicedcider.nether"))
                        .tooltip(Component.translatable("category.spicedcider.nether.tooltip"))
                        .option(toggle("netherHeatHaze", client.netherHeatHaze))
                        .option(toggle("netherMist", client.netherMist))
                        .option(percentSlider("netherAmbientTint", client.netherAmbientTint, 0))
                        .build())
                .build()
                .generateScreen(parent);
    }

    @Nullable
    private static ConfigCategory compat(SpicedCiderConfig.Startup startup, SpicedCiderConfig.Common common, SpicedCiderConfig.Client client) {
        ModList mods = ModList.get();
        List<OptionGroup> groups = new ArrayList<>();
        group(groups, List.of("adaptedmobs"),
                toggle("weakerLeapers", common.weakerLeapers));
        group(groups, List.of("architects_palette"),
                toggle("brightCageLanterns", startup.brightCageLanterns));
        group(groups, List.of("bigbrain"),
                toggle("calmerHerdPanic", common.calmerHerdPanic));
        group(groups, List.of("caverns_and_chasms"),
                toggle("copperGolemBuildingDisabled", common.copperGolemBuildingDisabled));
        group(groups, List.of("chalk"),
                toggle("chalkSymbolsAboveHotbar", common.chalkSymbolsAboveHotbar));
        group(groups, List.of("clutternomore"),
                toggle("clutterNoMoreShapeWheel", client.clutterNoMoreShapeWheel));
        group(groups, List.of("create"),
                toggle("honeySuperGlue", client.honeySuperGlue),
                toggle("soulCampfireHaunting", common.soulCampfireHaunting),
                toggle("windCreateWindmills", common.windCreateWindmills),
                toggle("createTankHandFluids", common.createTankHandFluids),
                toggle("createSawsKeepBlocks", common.createSawsKeepBlocks),
                toggle("basinCampfireHeat", common.basinCampfireHeat),
                toggle("basinDyeing", common.basinDyeing),
                ModList.get().isLoaded("manual_labour") ? toggle("dryMortars", common.dryMortars) : null,
                toggle("createHideItemDescriptions", client.createHideItemDescriptions),
                ModList.get().isLoaded("supplementaries") ? null : toggle("itemWheels", client.itemWheels));
        group(groups, List.of("carryon"),
                toggle("carryHint", client.carryHint));
        group(groups, List.of("culturaldelights"),
                toggle("drinkIntoxication", startup.drinkIntoxication));
        group(groups, List.of("farmersdelight"),
                toggle("replaceFarmersDelightComfort", startup.replaceFarmersDelightComfort));
        group(groups, List.of("armorstatues"),
                toggle("armorStandEmptyHandMenu", common.armorStandEmptyHandMenu));
        group(groups, List.of("easyanvils"),
                toggle("easyAnvilsFreeRepairs", common.easyAnvilsFreeRepairs));
        group(groups, List.of("emi"),
                toggle("emiHideSmithingCategory", client.emiHideSmithingCategory),
                toggle("emiBarteringCategory", client.emiBarteringCategory),
                toggle("emiSniffingCategory", client.emiSniffingCategory),
                toggle("emiArchaeologyCategory", client.emiArchaeologyCategory),
                toggle("emiStructureLootCategory", client.emiStructureLootCategory),
                mods.isLoaded("supplementaries") ? toggle("emiUrnLootCategory", client.emiUrnLootCategory) : null,
                mods.isLoaded("tide") ? toggle("emiFishingCrateCategory", client.emiFishingCrateCategory) : null,
                mods.isLoaded("nomansland") ? toggle("emiTappingCategory", client.emiTappingCategory) : null,
                mods.isLoaded("spelunkery") ? toggle("emiSluicingCategory", client.emiSluicingCategory) : null,
                mods.isLoaded("create") ? toggle("emiCreateFanRework", client.emiCreateFanRework) : null,
                mods.isLoaded("create") ? toggle("fullerBasinFluids", client.fullerBasinFluids) : null);
        group(groups, List.of("bountifulfares"),
                toggle("jackOStrawRotation", common.jackOStrawRotation));
        group(groups, List.of("environmental"),
                toggle("oldWisteriaTrees", common.oldWisteriaTrees),
                toggle("pineconesOnTrees", common.pineconesOnTrees));
        group(groups, List.of("incrementalmining"),
                toggle("incrementalMiningVanillaSpeed", common.incrementalMiningVanillaSpeed));
        group(groups, List.of("jade"),
                toggle("jadeNeedsSpyglassOrMonocle", client.jadeNeedsSpyglassOrMonocle));
        group(groups, List.of("nomansland"),
                toggle("carvingWheel", client.carvingWheel),
                toggle("tapRedstone", common.tapRedstone),
                toggle("tapsPlaceClosed", common.tapsPlaceClosed),
                toggle("witchStewBasin", common.witchStewBasin),
                toggle("noBorderStripBiomes", startup.noBorderStripBiomes));
        group(groups, List.of("piglinproliferation"),
                toggle("fireRingNoPotions", common.fireRingNoPotions));
        group(groups, List.of("quark"),
                toggle("forgottenMuskets", common.forgottenMuskets),
                stringField("forgottenSword", common.forgottenSword),
                toggle("quarkHideHints", client.quarkHideHints),
                toggle("oceanRuinPrismarineChests", common.oceanRuinPrismarineChests));
        group(groups, List.of("curios"),
                toggle("curiosInventorySlots", common.curiosInventorySlots));
        group(groups, List.of("reliable_backpacks"),
                toggle("backpackInventoryRows", common.backpackInventoryRows),
                toggle("backpackAcceptAnything", common.backpackAcceptAnything));
        group(groups, List.of("polytone", "lambdynlights"),
                toggle("matchHeldLightColors", client.matchHeldLightColors));
        group(groups, List.of("polytone", "connectiblechains"),
                toggle("matchChainLightColors", client.matchChainLightColors));
        group(groups, List.of("remi"),
                toggle("remiRightSideTabs", client.remiRightSideTabs));
        group(groups, List.of("tide"),
                toggle("tideSpawnEggs", startup.tideSpawnEggs));
        group(groups, List.of("vanillabackport"),
                toggle("sulfurCavesRework", startup.sulfurCavesRework),
                toggle("vanillaBackportLightTweaks", common.vanillaBackportLightTweaks),
                toggle("creakingBuff", common.creakingBuff),
                toggle("creakingHeartFog", client.creakingHeartFog),
                toggle("copperGolemNoChest", common.copperGolemNoChest),
                toggle("noCushionHopping", common.noCushionHopping),
                toggle("paleOakGrowsGloomwood", common.paleOakGrowsGloomwood),
                toggle("graveLocatorBar", client.graveLocatorBar),
                toggle("toolboxLocatorBar", client.toolboxLocatorBar),
                toggle("lodestoneLocatorBar", client.lodestoneLocatorBar),
                toggle("petLocatorBar", client.petLocatorBar));
        group(groups, List.of("tiny_takeover_backport"),
                toggle("goldenDandelionTempting", common.goldenDandelionTempting),
                toggle("goldenDandelionParticles", client.goldenDandelionParticles));
        group(groups, List.of("getoverit"),
                toggle("ledgeClimbRework", common.ledgeClimbRework),
                toggle("ledgeClimbing", client.ledgeClimbing));
        group(groups, List.of("getoverit", "modest_meals"),
                toggle("ledgeClimbStamina", common.ledgeClimbStamina));
        group(groups, List.of("treeliable", "modest_meals"),
                toggle("treeChoppingStamina", common.treeChoppingStamina));
        group(groups, List.of("personality", "modest_meals"),
                toggle("sittingStaminaRegen", common.sittingStaminaRegen));
        group(groups, List.of("modest_meals"),
                toggle("noFoodStamina", common.noFoodStamina),
                toggle("foodTiers", common.foodTiers),
                toggle("hungerBar", common.hungerBar),
                toggle("tealStaminaOverflow", client.tealStaminaOverflow));
        group(groups, List.of("immersiveoverlays", "map_atlases"),
                toggle("minimapMovesOverlays", client.minimapMovesOverlays));
        group(groups, List.of("modestmining"),
                intSlider("forgeMinimumCookTime", common.forgeMinimumCookTime, 0, 600, 20),
                toggle("bronzeMenuIcons", client.bronzeMenuIcons),
                toggle("bronzeArmorModel", client.bronzeArmorModel));
        group(groups, List.of("quark", "create"),
                toggle("quarkStoolSeats", common.quarkStoolSeats));
        group(groups, List.of("blockbox"),
                toggle("blockBoxSeatMobs", common.blockBoxSeatMobs));
        group(groups, List.of("voicechat"),
                toggle("voiceChatHideSingleplayerHud", client.voiceChatHideSingleplayerHud));
        group(groups, List.of("armorstatues"),
                toggle("hideArmorStandHint", client.hideArmorStandHint));
        group(groups, List.of("reliable_gliders"),
                toggle("windGliders", common.windGliders));
        group(groups, List.of("reliable_gliders", "modest_meals"),
                toggle("gliderClutch", common.gliderClutch));
        group(groups, List.of("spelunkery", "emi"),
                toggle("roughGemsOnGrindstone", client.roughGemsOnGrindstone));
        group(groups, List.of("snowyspirit"),
                toggle("brightGlowLights", startup.brightGlowLights));
        group(groups, List.of("supplementaries"),
                toggle("windVaneSignal", common.windVaneSignal),
                toggle("jugShapedJars", common.jugShapedJars),
                toggle("itemWheels", client.itemWheels));
        group(groups, List.of("upgrade_aquatic"),
                toggle("thrasherStruggling", common.thrasherStruggling),
                intSlider("thrasherSpawnLimit", common.thrasherSpawnLimit, 0, 8, 1));
        group(groups, List.of("spelunkery"),
                toggle("dustBunnySpawners", common.dustBunnySpawners));
        group(groups, List.of("nomansland", "supplementaries"),
                toggle("tapFaucetFluids", common.tapFaucetFluids));
        if (groups.isEmpty()) return null;
        return ConfigCategory.createBuilder()
                .name(Component.translatable("category.spicedcider.compat"))
                .tooltip(Component.translatable("category.spicedcider.compat.tooltip"))
                .groups(groups)
                .build();
    }

    private static void group(List<OptionGroup> groups, List<String> modIds, @Nullable Option<?>... options) {
        ModList mods = ModList.get();
        if (!modIds.stream().allMatch(mods::isLoaded)) return;
        String name = modIds.stream()
                .map(id -> mods.getModContainerById(id).map(container -> container.getModInfo().getDisplayName()).orElse(id))
                .collect(Collectors.joining(" + "));
        groups.add(OptionGroup.createBuilder()
                .name(Component.literal(name))
                .options(Arrays.stream(options).filter(Objects::nonNull).toList())
                .collapsed(false)
                .build());
    }

    private static ConfigCategory features(SpicedCiderConfig.Common common) {
        ConfigCategory.Builder builder = ConfigCategory.createBuilder()
                .name(Component.translatable("category.spicedcider.features"))
                .tooltip(Component.translatable("category.spicedcider.features.tooltip"));
        common.features.forEach((name, value) -> {
            if (!name.equals("grapplingHooks") || ModList.get().isLoaded("tide")) builder.option(toggle(name, value));
        });
        return builder.build();
    }

    private static ConfigCategory ponders(SpicedCiderConfig.Client client) {
        ConfigCategory.Builder builder = ConfigCategory.createBuilder()
                .name(Component.translatable("category.spicedcider.ponders"))
                .tooltip(Component.translatable("category.spicedcider.ponders.tooltip"));
        client.ponders.forEach((ponder, value) -> {
            Consumer<Boolean> setter = value::set;
            builder.option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("spicedcider.ponder." + SpicedCiderConfig.Client.ponderTitle(ponder) + ".header"))
                    .description(OptionDescription.of(Component.translatable("category.spicedcider.ponders.option")))
                    .binding(true, value, setter)
                    .controller(TickBoxControllerBuilder::create)
                    .build());
        });
        return builder.build();
    }

    private static ConfigCategory windfx(WindFxConfig windfx) {
        return ConfigCategory.createBuilder()
                .name(Component.translatable("category.spicedcider.windfx"))
                .tooltip(Component.translatable("category.spicedcider.windfx.tooltip"))
                .option(toggle("foliageWind", windfx.foliageWind))
                .option(toggle("foliageWindOnSodium", windfx.foliageWindOnSodium))
                .option(toggle("foliageMotion", windfx.foliageMotion))
                .option(toggle("foliagePlantMotion", windfx.foliagePlantMotion))
                .option(toggle("foliageLeafMotion", windfx.foliageLeafMotion))
                .option(doubleSlider("foliageMotionScale", windfx.foliageMotionScale, 0.0, 3.0, 0.05))
                .option(doubleSlider("foliageCalmMotion", windfx.foliageCalmMotion, 0.0, 5.0, 0.05))
                .option(doubleSlider("foliageRainMotion", windfx.foliageRainMotion, 0.0, 5.0, 0.05))
                .option(doubleSlider("foliageStormMotion", windfx.foliageStormMotion, 0.0, 5.0, 0.05))
                .option(doubleSlider("foliageBendStart", windfx.foliageBendStart, 0.0, 1.0, 0.05))
                .option(toggle("foliageSteppedAnimation", windfx.foliageSteppedAnimation))
                .option(doubleSlider("foliageStepsPerSecond", windfx.foliageStepsPerSecond, 2.0, 30.0, 0.05))
                .option(toggle("foliageShimmer", windfx.foliageShimmer))
                .option(doubleSlider("foliageShimmerScale", windfx.foliageShimmerScale, 0.0, 3.0, 0.05))
                .option(doubleSlider("foliageCalmShimmer", windfx.foliageCalmShimmer, 0.0, 5.0, 0.05))
                .option(doubleSlider("foliageRainShimmer", windfx.foliageRainShimmer, 0.0, 5.0, 0.05))
                .option(doubleSlider("foliageStormShimmer", windfx.foliageStormShimmer, 0.0, 5.0, 0.05))
                .option(toggle("foliageTint", windfx.foliageTint))
                .option(doubleSlider("foliageTintScale", windfx.foliageTintScale, 0.0, 1.0, 0.05))
                .option(toggle("foliagePush", windfx.foliagePush))
                .option(doubleSlider("foliagePushScale", windfx.foliagePushScale, 0.0, 3.0, 0.05))
                .option(toggle("lanternSwing", windfx.lanternSwing))
                .option(doubleSlider("lanternSwingScale", windfx.lanternSwingScale, 0.0, 3.0, 0.05))
                .option(toggle("bannerFlapping", windfx.bannerFlapping))
                .option(intSlider("bannerFlapRange", windfx.bannerFlapRange, 8, 256, 1))
                .option(doubleSlider("bannerFlapScale", windfx.bannerFlapScale, 0.0, 3.0, 0.05))
                .option(doubleSlider("bannerGustScale", windfx.bannerGustScale, 0.0, 3.0, 0.05))
                .option(doubleSlider("bannerRippleScale", windfx.bannerRippleScale, 0.0, 3.0, 0.05))
                .option(doubleSlider("bannerDroopScale", windfx.bannerDroopScale, 0.0, 3.0, 0.05))
                .option(doubleSlider("bannerChurnScale", windfx.bannerChurnScale, 0.0, 3.0, 0.05))
                .option(toggle("airStreaks", windfx.airStreaks))
                .option(doubleSlider("airStreakAmount", windfx.airStreakAmount, 0.0, 4.0, 0.05))
                .option(doubleSlider("airStreakDensity", windfx.airStreakDensity, 0.0, 4.0, 0.05))
                .option(doubleSlider("airStreakOpacity", windfx.airStreakOpacity, 0.0, 1.0, 0.05))
                .option(doubleSlider("airStreakWidth", windfx.airStreakWidth, 1.0, 4.0, 0.05))
                .option(toggle("windShelter", windfx.windShelter))
                .option(intSlider("windShelterRange", windfx.windShelterRange, 2, 8, 1))
                .option(toggle("windBiomeVariation", windfx.windBiomeVariation))
                .option(doubleSlider("windHeightBoost", windfx.windHeightBoost, 0.0, 2.0, 0.05))
                .option(doubleSlider("windGustiness", windfx.windGustiness, 0.0, 3.0, 0.05))
                .option(toggle("windWeatherGustiness", windfx.windWeatherGustiness))
                .option(doubleSlider("windFallbackStrength", windfx.windFallbackStrength, 0.0, 3.0, 0.05))
                .option(doubleSlider("windFallbackCalm", windfx.windFallbackCalm, 0.0, 5.0, 0.05))
                .option(doubleSlider("windFallbackRain", windfx.windFallbackRain, 0.0, 5.0, 0.05))
                .option(doubleSlider("windFallbackStorm", windfx.windFallbackStorm, 0.0, 5.0, 0.05))
                .build();
    }

    private static Option<Boolean> toggle(String key, ModConfigSpec.BooleanValue value) {
        Consumer<Boolean> setter = value::set;

        return Option.<Boolean>createBuilder()
                .name(Component.translatable("option.spicedcider." + key))
                .description(OptionDescription.of(Component.translatable("option.spicedcider." + key + ".tooltip")))
                .binding(value.getDefault(), value, setter)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<FogQuality> volumetricFog(ModConfigSpec.EnumValue<FogQuality> value) {
        Consumer<FogQuality> setter = value::set;

        return Option.<FogQuality>createBuilder()
                .name(Component.translatable("option.spicedcider.volumetricFog"))
                .description(OptionDescription.of(Component.translatable("option.spicedcider.volumetricFog.tooltip")))
                .binding(value.getDefault(), value, setter)
                .controller(option -> EnumControllerBuilder.create(option)
                        .enumClass(FogQuality.class)
                        .formatValue(quality -> Component.translatable("option.spicedcider.volumetricFog." + quality.name().toLowerCase(Locale.ROOT))))
                .build();
    }

    private static Option<String> stringField(String key, ModConfigSpec.ConfigValue<String> value) {
        return Option.<String>createBuilder()
                .name(Component.translatable("option.spicedcider." + key))
                .description(OptionDescription.of(Component.translatable("option.spicedcider." + key + ".tooltip")))
                .binding(value.getDefault(), value, value::set)
                .controller(StringControllerBuilder::create)
                .build();
    }

    private static Option<Integer> intSlider(String key, ModConfigSpec.IntValue value, int min, int max, int step) {
        return Option.<Integer>createBuilder()
                .name(Component.translatable("option.spicedcider." + key))
                .description(OptionDescription.of(Component.translatable("option.spicedcider." + key + ".tooltip")))
                .binding(value.getDefault(), value, value::set)
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(min, max).step(step))
                .build();
    }

    private static Option<Integer> percentSlider(String key, ModConfigSpec.IntValue value, int min) {
        return Option.<Integer>createBuilder()
                .name(Component.translatable("option.spicedcider." + key))
                .description(OptionDescription.of(Component.translatable("option.spicedcider." + key + ".tooltip")))
                .binding(value.getDefault(), value, value::set)
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(min, 100).step(1)
                        .formatValue(v -> Component.literal(v + "%")))
                .build();
    }

    private static Option<Double> doubleSlider(String key, ModConfigSpec.DoubleValue value, double min, double max, double step) {
        return Option.<Double>createBuilder()
                .name(Component.translatable("option.spicedcider." + key))
                .description(OptionDescription.of(Component.translatable("option.spicedcider." + key + ".tooltip")))
                .binding(value.getDefault(), value, value::set)
                .controller(opt -> DoubleSliderControllerBuilder.create(opt).range(min, max).step(step))
                .build();
    }
}
