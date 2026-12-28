package com.evandev.spicedcider;

import com.evandev.spicedcider.entities.vehicle.VehicleWoods;
import com.evandev.spicedcider.client.camp.CampRespawnClient;
import com.evandev.spicedcider.client.hunger.HungerHud;
import com.evandev.spicedcider.client.windfx.WindFxClient;
import com.evandev.spicedcider.compat.beams.BeamContraptions;
import com.evandev.spicedcider.compat.chimes.RedBambooChimes;
import com.evandev.spicedcider.compat.create.MouldSpouting;
import com.evandev.spicedcider.compat.create.rollerdoor.RollerDoorClientState;
import com.evandev.spicedcider.compat.create.rollerdoor.RollerDoorContraptions;
import com.evandev.spicedcider.compat.spelunkery.SpringWaterAsWater;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouchRegistration;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouches;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouchVisibility;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouchLayer;
import com.evandev.spicedcider.networking.AmmoPouchShownPayload;
import com.evandev.spicedcider.compat.supplementaries.JarFluidHandler;
import com.evandev.spicedcider.compat.supplementaries.KeyLocks;
import com.evandev.spicedcider.compat.upgradeaquatic.client.ThrasherStruggleHud;
import com.evandev.spicedcider.content.block.lead.LeadWeightItem;
import com.evandev.spicedcider.content.camp.CampRespawn;
import com.evandev.spicedcider.content.casting.MouldShape;
import com.evandev.spicedcider.content.casting.CastingCapabilities;
import com.evandev.spicedcider.compat.beams.BeamsCompat;
import com.evandev.spicedcider.compat.bountifulfares.BountifulFaresCompat;
import com.evandev.spicedcider.compat.bountifulfares.PieSlices;
import com.evandev.spicedcider.compat.nirvana.BurlapCarpets;
import com.evandev.spicedcider.compat.beams.BeamsContent;
import com.evandev.spicedcider.compat.continuity.ContinuityLazyModelWrapping;
import com.evandev.spicedcider.compat.dynamiccrosshair.DynamicCrosshairCompat;
import com.evandev.spicedcider.content.charm.DoubleJump;
import com.evandev.spicedcider.content.drawer.DrawerEvents;
import com.evandev.spicedcider.content.item.MiningHelmetItem;
import com.evandev.spicedcider.content.stonegen.StoneGeneration;
import com.evandev.spicedcider.content.stuckarrows.StuckArrows;
import com.evandev.spicedcider.client.stuckarrows.StuckArrowsClient;
import com.evandev.spicedcider.client.crudebow.CrudeBowClient;
import com.evandev.spicedcider.networking.CampSpawnPayload;
import com.evandev.spicedcider.networking.CrudeArrowPayload;
import com.evandev.spicedcider.networking.DoubleJumpPayload;
import com.evandev.spicedcider.networking.HungerPayload;
import com.evandev.spicedcider.networking.PullStuckArrowPayload;
import com.evandev.spicedcider.networking.QuarkRestockPayload;
import com.evandev.spicedcider.compat.valhelsia.BundledPostShapes;
import com.evandev.spicedcider.compat.valhelsia.CherryPosts;
import com.evandev.spicedcider.compat.vanillabackport.CreakingHeartStripping;
import com.evandev.spicedcider.compat.vanillabackport.VanillaBackportCompat;
import com.evandev.spicedcider.compat.quark.QuarkRestock;
import com.evandev.spicedcider.networking.RespawnChoicePayload;
import com.evandev.spicedcider.networking.RollerDoorPayload;
import com.evandev.spicedcider.networking.StuckArrowsPayload;
import com.evandev.spicedcider.client.ResourcePackDownloader;
import com.evandev.spicedcider.client.mixing.BasinStirClient;
import com.evandev.spicedcider.compat.voxy.VoxyFog;
import com.evandev.spicedcider.compat.modernfix.ChannelFluidLazyModelWrapping;
import com.evandev.spicedcider.compat.modernfix.CrucibleCampfireLazyModelWrapping;
import com.evandev.spicedcider.compat.modernfix.FlowerClusterLazyModelWrapping;
import com.evandev.spicedcider.compat.modernfix.ToolTrimLazyModelWrapping;
import com.evandev.spicedcider.compat.modernfix.HangingFruitLazyModelWrapping;
import com.evandev.spicedcider.compat.everycompat.BlockBoxEveryCompatAliases;
import com.evandev.spicedcider.compat.infernalexp.InfernalExpansionCompat;
import com.evandev.spicedcider.compat.embersandicicles.IceCubes;
import com.evandev.spicedcider.compat.iteminteractions.ItemInteractionsCompat;
import com.evandev.spicedcider.compat.tide.TideCompat;
import com.evandev.spicedcider.compat.yacl.ConfigScreenLoader;
import com.evandev.spicedcider.config.LogReconfiguration;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.compat.nomansland.NoMansLandCreate;
import com.evandev.spicedcider.compat.nomansland.GooseTemptation;
import com.evandev.spicedcider.compat.incubation.GooseNests;
import com.evandev.spicedcider.compat.create.BasinStirring;
import com.evandev.spicedcider.compat.slimetime.SummonedSlimeColor;
import com.evandev.spicedcider.compat.create.VaultInterface;
import com.evandev.spicedcider.content.handler.BucketCapabilities;
import com.evandev.spicedcider.compat.treeliable.ChopStamina;
import com.evandev.spicedcider.compat.getoverit.LedgeClimbStamina;
import com.evandev.spicedcider.networking.LedgeClimbPayload;
import com.evandev.spicedcider.compat.everycompat.ChestCapabilities;
import com.evandev.spicedcider.compat.everycompat.TrimmedPlankShapesModule;
import com.evandev.spicedcider.compat.everycompat.VehiclesModule;
import com.evandev.spicedcider.content.item.VehicleItem;
import com.evandev.spicedcider.compat.nomansland.TrimmedPlankShapes;
import com.evandev.spicedcider.compat.supplementaries.FireflyJar;
import com.evandev.spicedcider.content.wallpaper.Wallpapers;
import com.evandev.spicedcider.content.item.BalloonItem;
import com.evandev.spicedcider.content.handler.SpawnControlEvents;
import com.evandev.spicedcider.content.handler.DungeonsMobsEvents;
import com.evandev.spicedcider.content.handler.SputterEvents;
import com.evandev.spicedcider.content.handler.LumberjackDwarfEvents;
import com.evandev.spicedcider.content.handler.StrawGolemEvents;
import com.evandev.spicedcider.namingunconvention.RandomNameGenerator;
import com.evandev.spicedcider.networking.BasinStirPayload;
import com.evandev.spicedcider.networking.CloudCoverPayload;
import com.evandev.spicedcider.networking.FogWeatherPayload;
import com.evandev.spicedcider.networking.LootDisplayPayload;
import com.evandev.spicedcider.networking.PathfinderQuillsPayload;
import com.evandev.spicedcider.entities.pathfinder.PathfinderQuillSync;
import com.evandev.spicedcider.content.loot.LootDisplays;
import com.evandev.spicedcider.networking.GenerationEdgePayload;
import com.evandev.spicedcider.networking.GravePositionsPayload;
import com.evandev.spicedcider.networking.ToolboxPositionsPayload;
import com.evandev.spicedcider.networking.PetPositionsPayload;
import com.evandev.spicedcider.client.pets.ClientPets;
import com.evandev.spicedcider.client.gravestone.ClientGraves;
import com.evandev.spicedcider.client.toolbox.ClientToolboxes;
import com.evandev.spicedcider.networking.LodAckPayload;
import com.evandev.spicedcider.networking.LodChunkPayload;
import com.evandev.spicedcider.networking.LodHelloPayload;
import com.evandev.spicedcider.lodgen.LodGen;
import com.evandev.spicedcider.lodgen.client.LodClient;
import com.evandev.spicedcider.networking.ThrasherStrugglePayload;
import com.evandev.spicedcider.networking.ToggleHelmetLightPayload;
import com.evandev.spicedcider.networking.VoidTrailPayload;
import com.evandev.spicedcider.networking.WindPayload;
import com.evandev.spicedcider.wind.client.ClientWind;
import com.evandev.spicedcider.compat.firevariants.FirePitBlocks;
import com.evandev.spicedcider.compat.firevariants.FireVariantCompat;
import com.evandev.spicedcider.compat.slimebiome.ColoredOozes;
import com.evandev.spicedcider.compat.nomansland.ExtinguishedTorches;
import com.evandev.spicedcider.content.roe.FishRoes;
import com.evandev.spicedcider.registry.*;
import com.evandev.spicedcider.util.ItemAbilityItemsCache;
import com.evandev.spicedcider.util.MixinClassNodeWarmup;
import com.evandev.spicedcider.voidwater.client.ClientVoidTrails;
import com.evandev.spicedcider.weather.client.CloudCoverClient;
import com.evandev.spicedcider.weather.client.GroundFog;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Mod(SpicedCider.MOD_ID)
@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SpicedCider {
    public static final String MOD_ID = "spicedcider";
    public static final Logger LOGGER = LogManager.getLogger("Spiced Cider");
    public static final RandomNameGenerator RANDOM_NAME_GENERATOR = new RandomNameGenerator();
    private static final List<DyeColor> BALLOON_ORDER = List.of(
            DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK, DyeColor.BROWN, DyeColor.RED,
            DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE,
            DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);

    public SpicedCider(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.STARTUP, SpicedCiderConfig.STARTUP_SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, SpicedCiderConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, SpicedCiderConfig.CLIENT_SPEC);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ResourcePackDownloader.run(modContainer.getModInfo().getVersion().toString());
            ConfigScreenLoader.register(modContainer);
            if (ModList.get().isLoaded("continuity") && ModList.get().isLoaded("modernfix")) {
                ContinuityLazyModelWrapping.register();
            }
            if (ModList.get().isLoaded("modernfix")) {
                HangingFruitLazyModelWrapping.register();
                CrucibleCampfireLazyModelWrapping.register();
                ChannelFluidLazyModelWrapping.register();
                FlowerClusterLazyModelWrapping.register();
                ToolTrimLazyModelWrapping.register();
            }
            if (ModList.get().isLoaded("dynamiccrosshair")) {
                DynamicCrosshairCompat.register(modEventBus);
            }
            StuckArrowsClient.register();
            WindFxClient.init(modEventBus);
            ModDecoBlocks.registerClient(modEventBus);
        }

        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        ModEntityTypes.ITEMS.register(modEventBus);
        if (ModList.get().isLoaded("slimebiome") && ModList.get().isLoaded("slime_time")) ColoredOozes.register();
        ModBuildingBlocks.register();
        ModPaleGardenBlocks.register();
        ModLeadedGlassBlocks.register();
        ModLeadBlocks.register();
        ModDecoBlocks.register();
        BurlapCarpets.register();
        BundledLogs.register();
        if (ModList.get().isLoaded("valhelsia_structures")) {
            CherryPosts.register();
            modEventBus.addListener(BundledPostShapes::register);
            modEventBus.addListener(BundledPostShapes::addPacks);
        }
        Wallpapers.register();
        if (ModList.get().isLoaded("supplementaries")) FireflyJar.register();
        if (ModList.get().isLoaded("nomansland")) {
            TrimmedPlankShapes.register();
            if (ModList.get().isLoaded("everycomp")) TrimmedPlankShapesModule.register();
        }
        if (ModList.get().isLoaded("everycomp")) VehiclesModule.register();
        FishRoes.register();
        ModDecoBlocks.registerEvents(modEventBus);
        ModFireBlocks.register();
        ModMoltenMetals.register();
        if (ModList.get().isLoaded("incubation") && ModItems.GOOSE_EGG != null) GooseNests.register(ModBlocks.BLOCKS);
        ModBlocks.BLOCKS.register(modEventBus);
        if (ModList.get().isLoaded("nomansland")) GooseTemptation.SENSOR_TYPES.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModTreeFeatures.TRUNK_PLACERS.register(modEventBus);
        ModTreeFeatures.TREE_DECORATORS.register(modEventBus);
        ModTreeFeatures.FEATURES.register(modEventBus);
        ModTreeFeatures.PLACEMENT_MODIFIERS.register(modEventBus);
        ModTreeFeatures.STRUCTURE_PIECES.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModAttributes.ATTRIBUTES.register(modEventBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModDrinkware.register(modEventBus);
        ModFoods.register(modEventBus);
        if (BountifulFaresCompat.isLoaded()) PieSlices.register(modEventBus);
        ModTierItems.register(modEventBus);
        ModRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        ModRecipeSerializers.RECIPE_TYPES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModMobEffects.MOB_EFFECTS.register(modEventBus);
        ModPotions.POTIONS.register(modEventBus);
        ModParticleTypes.PARTICLE_TYPES.register(modEventBus);
        ModMapDecorationTypes.MAP_DECORATION_TYPES.register(modEventBus);
        ModLootModifiers.LOOT_MODIFIER_SERIALIZERS.register(modEventBus);
        ModLootConditions.LOOT_CONDITION_TYPES.register(modEventBus);
        ModLootFunctions.LOOT_FUNCTION_TYPES.register(modEventBus);
        ModCriteria.TRIGGERS.register(modEventBus);
        ModConditions.CONDITION_CODECS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        if (ModList.get().isLoaded("iteminteractions")) ItemInteractionsCompat.register(modEventBus);
        if (ModList.get().isLoaded("nomansland")) ExtinguishedTorches.register(modEventBus);
        if (ModList.get().isLoaded("create")) BasinStirring.register();
        if (ModList.get().isLoaded("slime_time")) SummonedSlimeColor.register();
        if (ModList.get().isLoaded("create")) VaultInterface.register();
        if (ModList.get().isLoaded("supplementaries")) KeyLocks.register();
        if (VanillaBackportCompat.isLoaded()) NeoForge.EVENT_BUS.addListener(CreakingHeartStripping::onToolModification);
        if (ModList.get().isLoaded("treeliable") && ModList.get().isLoaded("modest_meals")) ChopStamina.register();
        modEventBus.addListener((FMLLoadCompleteEvent event) -> MixinClassNodeWarmup.finish());
        modEventBus.addListener(EventPriority.HIGHEST, ChestCapabilities::register);
        modEventBus.addListener(EventPriority.LOWEST, BucketCapabilities::register);
        modEventBus.addListener(CastingCapabilities::register);
        if (ModList.get().isLoaded("supplementaries")) modEventBus.addListener(JarFluidHandler::register);
        if (ModList.get().isLoaded("supplementaries")) {
            AmmoPouchRegistration.register(modEventBus);
            AmmoPouches.register();
            AmmoPouchVisibility.register();
        }
        modEventBus.addListener(DrawerEvents::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(DrawerEvents::onLeftClickBlock);
        ModFluidTypes.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
        modEventBus.addListener(SpicedCider::addSignBlocks);
        modEventBus.addListener(SpicedCider::commonSetup);
        modEventBus.addListener(SpawnControlEvents::registerSpawnPlacements);
        modEventBus.addListener(DungeonsMobsEvents::registerAttributes);
        modEventBus.addListener(DungeonsMobsEvents::registerSpawnPlacements);
        modEventBus.addListener(DungeonsMobsEvents::addToCreativeTab);
        modEventBus.addListener(SputterEvents::registerAttributes);
        modEventBus.addListener(SputterEvents::addToCreativeTab);
        modEventBus.addListener(StrawGolemEvents::registerAttributes);
        modEventBus.addListener(StrawGolemEvents::addToCreativeTab);
        modEventBus.addListener(LumberjackDwarfEvents::registerAttributes);
        modEventBus.addListener(LumberjackDwarfEvents::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener(this::onTagsUpdated);

        LogReconfiguration.run();
    }

    private static void addSignBlocks(BlockEntityTypeAddBlocksEvent event) {
        event.modify(BlockEntityType.CAMPFIRE, ModFireBlocks.SULFUR_CAMPFIRE.get());
        if (FireVariantCompat.firePits) FirePitBlocks.addToBlockEntity(event);
        if (ModList.get().isLoaded("chimes")) RedBambooChimes.addToBlockEntity(event);
        if (ModBlocks.TWISTED_SIGN == null) return;
        event.modify(BlockEntityType.SIGN, ModBlocks.TWISTED_SIGN.get(), ModBlocks.TWISTED_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, ModBlocks.TWISTED_HANGING_SIGN.get(), ModBlocks.TWISTED_WALL_HANGING_SIGN.get());
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TideCompat::registerFishingMediums);
        event.enqueueWork(BlockBoxEveryCompatAliases::register);
        event.enqueueWork(IceCubes::registerDispenserBehavior);
        event.enqueueWork(() -> DispenserBlock.registerBehavior(ModLeadBlocks.LEAD_WEIGHT_ITEM.get(), new LeadWeightItem.DispenseBehavior()));
        event.enqueueWork(ModDecoBlocks::commonSetup);
        event.enqueueWork(BurlapCarpets::commonSetup);
        event.enqueueWork(ModBuildingBlocks::commonSetup);
        event.enqueueWork(BundledLogs::commonSetup);
        event.enqueueWork(BundledLogShapes::commonSetup);
        if (ModList.get().isLoaded("valhelsia_structures")) event.enqueueWork(CherryPosts::commonSetup);
        if (ModList.get().isLoaded("nomansland")) event.enqueueWork(TrimmedPlankShapes::commonSetup);
        event.enqueueWork(ModMoltenMetals::registerInteractions);
        event.enqueueWork(StoneGeneration::registerInteractions);
        event.enqueueWork(SpringWaterAsWater::registerInteractions);
        if (ModList.get().isLoaded("nomansland") && ModList.get().isLoaded("create")) {
            event.enqueueWork(NoMansLandCreate::registerOpenPipeEffects);
        }
        if (ModList.get().isLoaded("create")) {
            event.enqueueWork(MouldSpouting::register);
        }
        if (ModList.get().isLoaded("create") && ModList.get().isLoaded("caverns_and_chasms")) {
            event.enqueueWork(RollerDoorContraptions::register);
        }
        if (ModList.get().isLoaded("create") && BeamsCompat.isLoaded()) {
            event.enqueueWork(BeamContraptions::register);
        }
        if (ModItems.CAST_IRON_BEAM != null) {
            event.enqueueWork(() -> {
                BeamsContent.registerCastIron(ModItems.CAST_IRON_BEAM);
                ModItems.STONE_BEAMS.forEach(BeamsContent::registerStone);
            });
        }
        event.enqueueWork(() -> ModItems.BALLOONS.values().forEach(balloon -> DispenserBlock.registerBehavior(balloon.get(), new BalloonItem.DispenseBehavior())));
        if (ModItems.GOOSE_EGG != null) event.enqueueWork(() -> DispenserBlock.registerProjectileBehavior(ModItems.GOOSE_EGG.get()));
        event.enqueueWork(() -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.GLOAMWOOD_SAPLING.getId(), ModBlocks.POTTED_GLOAMWOOD_SAPLING));
        event.enqueueWork(() -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.CACAO_SAPLING.getId(), ModBlocks.POTTED_CACAO_SAPLING));
        event.enqueueWork(() -> ModPaleGardenBlocks.POTS.forEach(pot -> ((FlowerPotBlock) Blocks.FLOWER_POT)
                .addPlant(BuiltInRegistries.BLOCK.getKey(pot.get().getPotted()), pot)));
        event.enqueueWork(() -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.PEAR_SAPLING.getId(), ModBlocks.POTTED_PEAR_SAPLING));
        event.enqueueWork(() -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.BANANA_SAPLING.getId(), ModBlocks.POTTED_BANANA_SAPLING));
        if (ModItems.TWISTED_BOAT == null) return;
        event.enqueueWork(() -> {
            Boat.Type twisted = ModBoatTypes.TWISTED.getValue();
            DispenserBlock.registerBehavior(ModItems.TWISTED_BOAT.get(), new BoatDispenseItemBehavior(twisted));
            DispenserBlock.registerBehavior(ModItems.TWISTED_CHEST_BOAT.get(), new BoatDispenseItemBehavior(twisted, true));
        });
    }

    @SubscribeEvent
    public static void modifyVanillaAttributes(EntityAttributeModificationEvent event) {
        if (!SpicedCiderConfig.STARTUP.skeletonHealthNerf.get()) return;

        event.add(EntityType.SKELETON, Attributes.MAX_HEALTH, 10.0D);
        event.add(EntityType.STRAY, Attributes.MAX_HEALTH, 10.0D);
    }

    private static void addVehicles(BuildCreativeModeTabContentsEvent event) {
        for (var vehicle : List.of(ModItems.CART, ModItems.WAGON, ModItems.PLOW)) {
            for (VehicleItem item : VehicleWoods.items(vehicle.get().kind)) {
                event.accept(item.getDefaultInstance(), item == vehicle.get() ? CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS : CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            }
        }
    }

    @SubscribeEvent
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        CreativeModeTab.TabVisibility vis = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            if (TideCompat.isLoaded()) {
                event.insertAfter(new ItemStack(Items.FISHING_ROD), new ItemStack(ModItems.GRAPPLING_HOOK.get()), vis);
                event.insertAfter(new ItemStack(ModItems.GRAPPLING_HOOK.get()), new ItemStack(ModItems.STICKY_GRAPPLING_HOOK.get()), vis);
            }
            event.insertAfter(new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(ModItems.FIRE_STRIKER.get()), vis);
            event.insertAfter(new ItemStack(ModItems.FIRE_STRIKER.get()), new ItemStack(ModItems.METEOR_WAND.get()), vis);
            event.insertAfter(new ItemStack(Items.LEAD), new ItemStack(ModItems.RUBBER_CABLE.get()), vis);
            addVehicles(event);
            ItemStack previous = new ItemStack(ModItems.RUBBER_CABLE.get());
            for (DyeColor color : BALLOON_ORDER) {
                ItemStack balloon = new ItemStack(ModItems.BALLOONS.get(color).get());
                event.insertAfter(previous, balloon, vis);
                previous = balloon;
            }
            ItemStack jukebox = new ItemStack(ModItems.POCKET_JUKEBOX.get());
            event.insertBefore(new ItemStack(Items.MUSIC_DISC_13), jukebox, vis);
            for (DyeColor color : BALLOON_ORDER) {
                ItemStack dyed = new ItemStack(ModItems.POCKET_JUKEBOXES.get(color).get());
                event.insertBefore(new ItemStack(Items.MUSIC_DISC_13), dyed, vis);
            }
            event.insertAfter(new ItemStack(Items.MUSIC_DISC_PIGSTEP), new ItemStack(ModItems.MUSIC_DISC_JYNWEYTHEK.get()), vis);
            if (ModItems.TWISTED_BOAT != null) {
                event.insertAfter(new ItemStack(Items.BAMBOO_CHEST_RAFT), new ItemStack(ModItems.TWISTED_BOAT.get()), vis);
                event.insertAfter(new ItemStack(ModItems.TWISTED_BOAT.get()), new ItemStack(ModItems.TWISTED_CHEST_BOAT.get()), vis);
                ItemStack twistedAnchor = new ItemStack(ModItems.TWISTED_CHEST_BOAT.get());
                for (var boat : ModItems.TWISTED_BOATLOAD_BOATS) {
                    ItemStack stack = new ItemStack(boat.get());
                    event.insertAfter(twistedAnchor, stack, vis);
                    twistedAnchor = stack;
                }
            }
            ItemStack warpedAnchor = BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("boatload", "large_warped_boat")).map(ItemStack::new).orElse(ItemStack.EMPTY);
            if (!warpedAnchor.isEmpty() && event.getParentEntries().stream().anyMatch(stack -> ItemStack.isSameItem(stack, warpedAnchor))) {
                ItemStack luminousAnchor = warpedAnchor;
                for (var boat : ModItems.LUMINOUS_BOATS) {
                    ItemStack stack = new ItemStack(boat.get());
                    event.insertAfter(luminousAnchor, stack, vis);
                    luminousAnchor = stack;
                }
                for (var boat : ModItems.POWDERY_BOATS) {
                    ItemStack stack = new ItemStack(boat.get());
                    event.insertAfter(luminousAnchor, stack, vis);
                    luminousAnchor = stack;
                }
            }
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.WORM.get(), vis);
            event.accept(ModItems.GRUB.get(), vis);
            event.accept(ModItems.MINNOW.get(), vis);
            event.accept(ModItems.FIREFLY.get(), vis);
            if (ModItems.MINT_SEEDS != null) event.accept(ModItems.MINT_SEEDS.get(), vis);
            event.accept(ModItems.GOLDEN_WORM.get(), vis);
            event.accept(ModItems.TIN_CAN.get(), vis);
            event.accept(ModItems.GEODE.get(), vis);
            event.accept(ModItems.DEEPSLATE_GEODE.get(), vis);
            event.accept(ModItems.BLACKSTONE_GEODE.get(), vis);
            event.accept(ModItems.LATEX_BOTTLE.get(), vis);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.insertAfter(new ItemStack(Items.MAP), new ItemStack(ModItems.MAP_IN_A_BOTTLE.get()), vis);
            event.insertAfter(new ItemStack(Items.SPYGLASS), new ItemStack(ModItems.HAND_LANTERN.get()), vis);
            event.insertAfter(new ItemStack(ModItems.HAND_LANTERN.get()), new ItemStack(ModItems.MINING_HELMET.get()), vis);
            event.insertAfter(new ItemStack(Items.BRUSH), new ItemStack(ModItems.PAN.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MAP_IN_A_BOTTLE.get()), new ItemStack(ModItems.RUINED_PAGE.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MAP_IN_A_BOTTLE.get()), new ItemStack(ModItems.SEED_POUCH.get()), vis);
            event.insertAfter(new ItemStack(ModItems.SEED_POUCH.get()), new ItemStack(ModItems.TRAVELERS_POUCH.get()), vis);
            event.insertAfter(new ItemStack(ModItems.TRAVELERS_POUCH.get()), new ItemStack(ModItems.WITCHS_POUCH.get()), vis);
            event.insertAfter(new ItemStack(ModItems.WITCHS_POUCH.get()), new ItemStack(ModItems.BAIT_CAN.get()), vis);
            event.insertAfter(new ItemStack(Items.MILK_BUCKET), new ItemStack(ModItems.LATEX_BUCKET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.LATEX_BUCKET.get()), new ItemStack(ModItems.RESIN_BUCKET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.RESIN_BUCKET.get()), new ItemStack(ModItems.MAPLE_SYRUP_BUCKET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MAPLE_SYRUP_BUCKET.get()), new ItemStack(ModItems.RESIN_OIL_BUCKET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.RESIN_OIL_BUCKET.get()), new ItemStack(ModItems.WAX_BUCKET.get()), vis);
            event.insertAfter(new ItemStack(Items.WATER_BUCKET), new ItemStack(ModItems.SOAPY_WATER_BUCKET.get()), vis);
            ItemStack previous = new ItemStack(Items.LAVA_BUCKET);
            for (ModMoltenMetals.Entry entry : ModMoltenMetals.ENTRIES.values()) {
                ItemStack bucket = new ItemStack(entry.bucket().get());
                event.insertAfter(previous, bucket, vis);
                previous = bucket;
            }
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.insertAfter(new ItemStack(Items.ROOTED_DIRT), new ItemStack(ModItems.WORMY_DIRT.get()), vis);
            event.insertAfter(new ItemStack(Items.DEAD_BUSH), new ItemStack(ModItems.DEAD_WOOD_BRANCH.get()), vis);
            event.insertAfter(new ItemStack(Items.FLOWERING_AZALEA), new ItemStack(ModItems.GLOAMWOOD_SAPLING.get()), vis);
            event.insertAfter(new ItemStack(Items.HONEYCOMB_BLOCK), new ItemStack(ModItems.TALLOW_BLOCK.get()), vis);
            event.accept(ModItems.DEPOSIT.get(), vis);
            event.accept(ModItems.DEEPSLATE_DEPOSIT.get(), vis);
            event.accept(ModItems.BLACKSTONE_DEPOSIT.get(), vis);
            event.accept(ModItems.WORM_CRATE.get(), vis);
            event.accept(ModItems.GOLDEN_WORM_CRATE.get(), vis);
            Stream.of(ModItems.ORANGE_CRATE, ModItems.PLUM_CRATE, ModItems.HOARY_APPLE_CRATE, ModItems.ELDERBERRY_CRATE, ModItems.PASSION_FRUIT_CRATE, ModItems.TURNIP_CRATE, ModItems.GOOSE_EGG_CRATE, ModItems.PUFFBALL_MUSHROOM_CRATE, ModItems.WALNUT_SACK, ModItems.PINE_NUT_SACK, ModItems.BONE_MEAL_SACK).filter(Objects::nonNull).forEach(item -> event.accept(item.get(), vis));
            Stream.of(ModItems.CACAO_LOG, ModItems.CACAO_WOOD, ModItems.STRIPPED_CACAO_LOG, ModItems.STRIPPED_CACAO_WOOD).forEach(item -> event.accept(item.get(), vis));
            event.accept(ModItems.CACAO_LEAVES.get(), vis);
            event.accept(ModItems.FLOWERING_CACAO_LEAVES.get(), vis);
            event.accept(ModItems.CACAO_SAPLING.get(), vis);
            event.accept(ModItems.CACAO_POD.get(), vis);
        }
        FireVariantCompat.addToTabs(event, vis);
        if (ModList.get().isLoaded("slimebiome") && ModList.get().isLoaded("slime_time")) ColoredOozes.addToTabs(event, vis);
        if (ModList.get().isLoaded("chimes")) RedBambooChimes.addToTabs(event, vis);
        ModDecoBlocks.addToTabs(event, vis);
        BurlapCarpets.addToTabs(event, vis);
        BundledLogs.addToTabs(event, vis);
        if (ModList.get().isLoaded("valhelsia_structures")) {
            CherryPosts.addToTabs(event, vis);
            BundledPostShapes.addToTabs(event, vis);
        }
        if (ModList.get().isLoaded("nomansland")) TrimmedPlankShapes.addToTabs(event, vis);
        if (ModList.get().isLoaded("supplementaries")) FireflyJar.addToTabs(event, vis);
        Wallpapers.addToTabs(event, vis);
        FishRoes.addToTabs(event, vis);
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            ItemStack previous = new ItemStack(Items.PINK_STAINED_GLASS_PANE);
            for (var glass : ModLeadedGlassBlocks.ITEMS) {
                ItemStack stack = new ItemStack(glass.get());
                event.insertAfter(previous, stack, vis);
                previous = stack;
            }
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.insertAfter(new ItemStack(Items.SOUL_TORCH), new ItemStack(ModFireBlocks.SULFUR_TORCH_ITEM.get()), vis);
            event.insertAfter(new ItemStack(Items.LANTERN), new ItemStack(ModItems.TIN_LANTERN.get()), vis);
            event.insertAfter(new ItemStack(Items.LADDER), new ItemStack(ModItems.BRONZE_LADDER.get()), vis);
            event.insertAfter(new ItemStack(Items.SOUL_LANTERN), new ItemStack(ModFireBlocks.SULFUR_LANTERN_ITEM.get()), vis);
            event.insertAfter(new ItemStack(Items.SOUL_CAMPFIRE), new ItemStack(ModFireBlocks.SULFUR_CAMPFIRE_ITEM.get()), vis);
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.insertAfter(new ItemStack(Items.JACK_O_LANTERN), new ItemStack(ModPaleGardenBlocks.PALE_PUMPKIN_ITEM.get()), vis);
            event.insertAfter(new ItemStack(ModPaleGardenBlocks.PALE_PUMPKIN_ITEM.get()), new ItemStack(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN_ITEM.get()), vis);
            ItemStack previous = new ItemStack(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN_ITEM.get());
            for (var jack : ModPaleGardenBlocks.JACK_O_LANTERN_ITEMS) {
                ItemStack stack = new ItemStack(jack.get());
                event.insertAfter(previous, stack, vis);
                previous = stack;
            }
            event.insertAfter(new ItemStack(Items.WITHER_ROSE), new ItemStack(ModPaleGardenBlocks.PALE_ROSE_ITEM.get()), vis);
            event.insertAfter(new ItemStack(Items.DEAD_BUSH), new ItemStack(ModPaleGardenBlocks.PALE_BUSH_ITEM.get()), vis);
            event.insertAfter(new ItemStack(ModPaleGardenBlocks.PALE_BUSH_ITEM.get()), new ItemStack(ModPaleGardenBlocks.TALL_PALE_BUSH_ITEM.get()), vis);
            Stream.of(ModItems.PEAR_LOG, ModItems.PEAR_WOOD, ModItems.STRIPPED_PEAR_LOG, ModItems.STRIPPED_PEAR_WOOD, ModItems.PEAR_LEAVES,
                    ModItems.FLOWERING_PEAR_LEAVES, ModItems.PEAR_SAPLING).forEach(item -> event.accept(item.get(), vis));
            Stream.of(ModItems.AVOCADO_LOG, ModItems.AVOCADO_WOOD, ModItems.STRIPPED_AVOCADO_LOG, ModItems.STRIPPED_AVOCADO_WOOD,
                    ModItems.FLOWERING_AVOCADO_LEAVES).forEach(item -> event.accept(item.get(), vis));
            if (ModList.get().isLoaded("neapolitan")) {
                Stream.of(ModItems.BANANA_LOG, ModItems.BANANA_WOOD, ModItems.STRIPPED_BANANA_LOG, ModItems.STRIPPED_BANANA_WOOD, ModItems.BANANA_CROWN,
                        ModItems.BANANA_FROND, ModItems.BANANA_SAPLING).forEach(item -> event.accept(item.get(), vis));
            }
            Stream.of(ModItems.DEEPSILT, ModItems.ALGAE, ModItems.ALGAL_SAND, ModItems.ALGAL_GRAVEL, ModItems.CHROMARINE, ModItems.ACHROMARINE, ModItems.SULFIDE,
                    ModItems.SULFIDE_VENT, ModItems.CALCITE_VENT, ModItems.THERMAL_CALCITE, ModItems.SMOLDERING_BASALT, ModItems.TUBEWORM, ModItems.BUDDING_PRISMARINE, ModItems.SMALL_PRISMARINE_BUD,
                    ModItems.MEDIUM_PRISMARINE_BUD, ModItems.LARGE_PRISMARINE_BUD, ModItems.PRISMARINE_CLUSTER, ModItems.CHROMATIC_BRAMBLE,
                    ModItems.TALL_CHROMATIC_BRAMBLE, ModItems.ACHROMATIC_BRAMBLE, ModItems.TALL_ACHROMATIC_BRAMBLE).forEach(item -> event.accept(item.get(), vis));
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.insertAfter(new ItemStack(Items.LOOM), new ItemStack(ModItems.TANNING_RACK.get()), vis);
            event.accept(ModItems.FISH_TRAP.get(), vis);
            event.accept(ModItems.ITEM_DRAWER.get(), vis);
            event.accept(ModItems.ITEM_DRAWER_DISTRIBUTOR.get(), vis);
            event.insertAfter(new ItemStack(Items.LODESTONE), new ItemStack(ModItems.GRAVESTONE.get()), vis);
            event.accept(ModItems.CRUCIBLE.get(), vis);
            event.accept(ModItems.SMELTERY.get(), vis);
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS && ModItems.TWISTED_SIGN != null) {
            event.insertAfter(new ItemStack(Items.WARPED_HANGING_SIGN), new ItemStack(ModItems.TWISTED_SIGN.get()), vis);
            event.insertAfter(new ItemStack(ModItems.TWISTED_SIGN.get()), new ItemStack(ModItems.TWISTED_HANGING_SIGN.get()), vis);
        }
        if (ModItems.STRIPPED_CREAKING_HEART != null && event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.STRIPPED_CREAKING_HEART.get(), vis);
        }
        if (ModItems.CAST_IRON_BEAM != null && event.getTabKey().location().equals(BeamsCompat.BEAMS_TAB)) {
            event.accept(ModItems.CAST_IRON_BEAM.get(), vis);
            ModItems.STONE_BEAMS.values().forEach(beam -> event.accept(beam.get(), vis));
        }
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModLeadBlocks.LEAD_BULB_ITEM.get(), vis);
            event.accept(ModLeadBlocks.LEAD_WEIGHT_ITEM.get(), vis);
            event.accept(ModItems.MINING_CHARGE.get(), vis);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModLeadBlocks.LEAD_WEIGHT_ITEM.get(), vis);
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.insertAfter(new ItemStack(Items.IRON_BLOCK), new ItemStack(ModItems.CAST_IRON_BLOCK.get()), vis);
            Stream.of(ModItems.DRIED_DEEPSILT, ModItems.CUT_DRIED_DEEPSILT, ModItems.POLISHED_DRIED_DEEPSILT, ModItems.CHISELED_DRIED_DEEPSILT).forEach(item -> event.accept(item.get(), vis));
            ModBuildingBlocks.ITEMS.values().forEach(item -> event.accept(item.get(), vis));
            Stream.of(ModLeadBlocks.LEAD_GRATE_ITEM, ModLeadBlocks.LEAD_BARS_ITEM,
                    ModLeadBlocks.LEAD_CHAIN_ITEM).forEach(item -> event.accept(item.get(), vis));
            event.accept(ModItems.GLOWSTONE_BRICKS.get(), vis);
            event.accept(ModItems.GLOWSTONE_BRICK_STAIRS.get(), vis);
            event.accept(ModItems.GLOWSTONE_BRICK_SLAB.get(), vis);
            event.accept(ModItems.GLOWSTONE_BRICK_WALL.get(), vis);
            event.accept(ModItems.CHISELED_GLOWSTONE_BRICKS.get(), vis);
            event.accept(ModItems.POLISHED_GLOWSTONE_PILLAR.get(), vis);
            if (ModItems.BONDED_HIDE != null) event.accept(ModItems.BONDED_HIDE.get(), vis);
            if (ModItems.BONDED_HOGLIN_HIDE != null) event.accept(ModItems.BONDED_HOGLIN_HIDE.get(), vis);
            if (ModItems.FINE_WOOD_PALISADE != null) {
                event.accept(ModItems.FINE_WOOD_PALISADE.get(), vis);
                event.accept(ModItems.SPIKED_FINE_WOOD_PALISADE.get(), vis);
            }
        }
        if (ModItems.POLISHED_GLOWSTONE_STAIRS != null && event.getTabKey().location().equals(InfernalExpansionCompat.TAB)) {
            ItemStack stairs = new ItemStack(ModItems.POLISHED_GLOWSTONE_STAIRS.get());
            ItemStack slab = new ItemStack(ModItems.POLISHED_GLOWSTONE_SLAB.get());
            event.insertAfter(new ItemStack(InfernalExpansionCompat.polishedGlowstone()), stairs, vis);
            event.insertAfter(stairs, slab, vis);
            event.insertAfter(slab, new ItemStack(ModItems.POLISHED_GLOWSTONE_WALL.get()), vis);
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.insertAfter(new ItemStack(Items.GOLD_NUGGET), new ItemStack(ModItems.CAST_IRON_NUGGET.get()), vis);
            if (ModItems.GOOSE_EGG != null) event.insertAfter(new ItemStack(Items.EGG), new ItemStack(ModItems.GOOSE_EGG.get()), vis);
            event.insertAfter(new ItemStack(Items.IRON_INGOT), new ItemStack(ModItems.CAST_IRON_INGOT.get()), vis);
            event.insertAfter(new ItemStack(ModItems.CAST_IRON_INGOT.get()), new ItemStack(ModItems.CAST_IRON_SHEET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.CAST_IRON_SHEET.get()), new ItemStack(ModItems.BLAST_PROOF_PLATING.get()), vis);
            for (MouldShape shape : MouldShape.values()) {
                event.accept(ModItems.UNFIRED_MOULDS.get(shape).get(), vis);
                event.accept(ModItems.MOULDS.get(shape).get(), vis);
            }
            ModItems.METAL_SHEETS.values().forEach(sheet -> event.accept(sheet.get(), vis));
            if (ModItems.INCOMPLETE_DIAMOND_PLATING != null) event.accept(ModItems.INCOMPLETE_DIAMOND_PLATING.get(), vis);
            event.accept(ModItems.DIAMOND_PLATING.get(), vis);
            event.insertAfter(new ItemStack(Items.HONEYCOMB), new ItemStack(ModItems.TALLOW.get()), vis);
            event.insertAfter(new ItemStack(Items.RABBIT_HIDE), new ItemStack(ModItems.HIDE.get()), vis);
            if (ModItems.MOURNFUL_CLAY_STATUE != null) {
                event.accept(ModItems.MOURNFUL_CLAY_STATUE.get(), vis);
                event.accept(ModItems.CHEERFUL_CLAY_STATUE.get(), vis);
            }
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.insertBefore(new ItemStack(Items.BOW), new ItemStack(ModItems.CRUDE_BOW.get()), vis);
            event.insertAfter(new ItemStack(Items.CROSSBOW), new ItemStack(ModItems.MUSKET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MUSKET.get()), new ItemStack(ModItems.LEAD_CARTRIDGE.get()), vis);
            event.insertAfter(new ItemStack(ModItems.LEAD_CARTRIDGE.get()), new ItemStack(ModItems.SILVER_CARTRIDGE.get()), vis);
            event.insertAfter(new ItemStack(ModItems.SILVER_CARTRIDGE.get()), new ItemStack(ModItems.RUBBER_CARTRIDGE.get()), vis);
            if (ModItems.AMMO_POUCH != null) event.insertAfter(new ItemStack(ModItems.RUBBER_CARTRIDGE.get()), new ItemStack(ModItems.AMMO_POUCH.get()), vis);
            event.accept(ModItems.SKYWARD_FLASK.get(), vis);
            event.accept(ModItems.LUCKY_HORSESHOE.get(), vis);
            event.accept(ModItems.SWIFTFOOT_ANKLET.get(), vis);
            event.accept(ModItems.LIFE_CHARM.get(), vis);
            event.accept(ModItems.THORN_RING.get(), vis);
            event.accept(ModItems.STICKY_HAND.get(), vis);
            event.accept(ModItems.DESTINY_KNOT.get(), vis);
            if (ModItems.ENERGY_DRINK != null) event.accept(ModItems.ENERGY_DRINK.get(), vis);
            if (ModItems.HANDCANNON != null) event.insertAfter(new ItemStack(ModItems.MUSKET.get()), new ItemStack(ModItems.HANDCANNON.get()), vis);
            if (ModItems.UNFINISHED_BOW != null) event.insertBefore(new ItemStack(Items.BOW), new ItemStack(ModItems.UNFINISHED_BOW.get()), vis);
            event.insertAfter(new ItemStack(Items.NETHERITE_AXE), new ItemStack(ModItems.INFERNITE_CLEAVER.get()), vis);
            event.insertAfter(new ItemStack(Items.GOLDEN_SWORD), new ItemStack(ModItems.PIGLIN_BROADSWORD.get()), vis);
            event.insertAfter(new ItemStack(Items.GOLDEN_AXE), new ItemStack(ModItems.PIGLIN_BATTLEAXE.get()), vis);
            event.insertAfter(new ItemStack(Items.IRON_BOOTS), new ItemStack(ModItems.MISCHIEF_HELMET.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MISCHIEF_HELMET.get()), new ItemStack(ModItems.MISCHIEF_CHESTPLATE.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MISCHIEF_CHESTPLATE.get()), new ItemStack(ModItems.MISCHIEF_LEGGINGS.get()), vis);
            event.insertAfter(new ItemStack(ModItems.MISCHIEF_LEGGINGS.get()), new ItemStack(ModItems.MISCHIEF_BOOTS.get()), vis);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MOD_ID);

        registrar.playToClient(
                RollerDoorPayload.TYPE,
                RollerDoorPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> RollerDoorClientState.receive(payload))
        );
        registrar.playToClient(
                VoidTrailPayload.TYPE,
                VoidTrailPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientVoidTrails.receive(payload))
        );
        registrar.playToClient(
                BasinStirPayload.TYPE,
                BasinStirPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> BasinStirClient.receive(payload))
        );
        registrar.playToClient(
                ThrasherStrugglePayload.TYPE,
                ThrasherStrugglePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ThrasherStruggleHud.receive(payload))
        );
        registrar.playToClient(
                HungerPayload.TYPE,
                HungerPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> HungerHud.receive(payload))
        );
        registrar.playToClient(
                CloudCoverPayload.TYPE,
                CloudCoverPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> CloudCoverClient.receive(payload.cover(), payload.fast()))
        );
        registrar.playToClient(
                FogWeatherPayload.TYPE,
                FogWeatherPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> GroundFog.receive(payload))
        );
        registrar.playToClient(
                WindPayload.TYPE,
                WindPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientWind.receive(payload))
        );
        registrar.playToClient(
                LootDisplayPayload.TYPE,
                LootDisplayPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> LootDisplays.receive(payload))
        );
        registrar.playToClient(
                PathfinderQuillsPayload.TYPE,
                PathfinderQuillsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> PathfinderQuillSync.receive(payload))
        );
        registrar.playToClient(
                GenerationEdgePayload.TYPE,
                GenerationEdgePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> VoxyFog.receiveEdge(payload.east(), payload.west(), payload.south(), payload.north()))
        );
        PayloadRegistrar network = registrar.executesOn(HandlerThread.NETWORK);
        network.playToClient(
                LodChunkPayload.TYPE,
                LodChunkPayload.CODEC,
                (payload, context) -> {
                    LodClient.acknowledge(context);
                    context.enqueueWork(() -> LodClient.receive(payload));
                }
        );
        registrar.playToClient(
                GravePositionsPayload.TYPE,
                GravePositionsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientGraves.receive(payload.positions()))
        );
        registrar.playToClient(
                ToolboxPositionsPayload.TYPE,
                ToolboxPositionsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientToolboxes.receive(payload.positions()))
        );
        registrar.playToClient(
                PetPositionsPayload.TYPE,
                PetPositionsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientPets.receive(payload.positions()))
        );
        registrar.playToClient(
                AmmoPouchShownPayload.TYPE,
                AmmoPouchShownPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> AmmoPouchLayer.receive(payload))
        );
        registrar.playToClient(
                StuckArrowsPayload.TYPE,
                StuckArrowsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> StuckArrowsClient.receive(payload))
        );
        registrar.playToClient(
                CrudeArrowPayload.TYPE,
                CrudeArrowPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> CrudeBowClient.receive(payload))
        );
        registrar.playToServer(
                PullStuckArrowPayload.TYPE,
                PullStuckArrowPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> StuckArrows.pull((ServerPlayer) context.player(), payload.entityId(), payload.slot(), payload.part()))
        );
        registrar.playToServer(
                RespawnChoicePayload.TYPE,
                RespawnChoicePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> CampRespawn.choose((ServerPlayer) context.player(), payload.camp()))
        );
        registrar.playToClient(
                CampSpawnPayload.TYPE,
                CampSpawnPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> CampRespawnClient.receive(payload))
        );
        registrar.playToServer(
                DoubleJumpPayload.TYPE,
                DoubleJumpPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> DoubleJump.onServer((ServerPlayer) context.player()))
        );
        registrar.playToServer(
                QuarkRestockPayload.TYPE,
                QuarkRestockPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> QuarkRestock.set(context.player(), payload.enabled()))
        );
        registrar.playToServer(
                ToggleHelmetLightPayload.TYPE,
                ToggleHelmetLightPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> MiningHelmetItem.toggleWorn(context.player()))
        );
        registrar.playToServer(
                LedgeClimbPayload.TYPE,
                LedgeClimbPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (ModList.get().isLoaded("modest_meals")) LedgeClimbStamina.spend((ServerPlayer) context.player());
                })
        );
        network.playToServer(
                LodAckPayload.TYPE,
                LodAckPayload.CODEC,
                (payload, context) -> LodGen.ack((ServerPlayer) context.player())
        );
        registrar.playToServer(
                LodHelloPayload.TYPE,
                LodHelloPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> LodGen.hello((ServerPlayer) context.player(), payload.radius(), payload.store().orElse(null)))
        );
    }

    private void onTagsUpdated(TagsUpdatedEvent event) {
        ItemAbilityItemsCache.clear();
    }
}