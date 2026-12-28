package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.client.slime.DyedSplatTextures;
import com.evandev.spicedcider.client.renderer.vehicle.VehicleModels;
import com.evandev.spicedcider.client.renderer.vehicle.VehicleRenderer;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.client.FirePitColors;
import com.evandev.spicedcider.client.block.DryingRackClientExtensions;
import com.evandev.spicedcider.client.fog.VolumetricFog;
import com.evandev.spicedcider.client.meteor.MeteorRenderer;
import com.evandev.spicedcider.client.models.dungeonsmobs.WildfireModel;
import com.evandev.spicedcider.client.models.dungeonsmobs.WraithModel;
import com.evandev.spicedcider.client.models.pathfinder.PathfinderModel;
import com.evandev.spicedcider.client.musket.MusketBallRenderer;
import com.evandev.spicedcider.client.musket.MusketClient;
import com.evandev.spicedcider.client.panning.PanningClient;
import com.evandev.spicedcider.client.particle.EruptionPlumeParticle;
import com.evandev.spicedcider.client.particle.LavaSprayParticle;
import com.evandev.spicedcider.client.particle.ThermalSteamParticle;
import com.evandev.spicedcider.client.render.LateFluidRenderType;
import com.evandev.spicedcider.client.renderer.ItemDrawerRenderer;
import com.evandev.spicedcider.client.renderer.dungeonsmobs.WildfireRenderer;
import com.evandev.spicedcider.client.renderer.dungeonsmobs.WraithFireballRenderers;
import com.evandev.spicedcider.client.renderer.dungeonsmobs.WraithRenderer;
import com.evandev.spicedcider.client.renderer.lumberjackdwarf.LogSprites;
import com.evandev.spicedcider.client.renderer.lumberjackdwarf.LumberjackDwarfRenderer;
import com.evandev.spicedcider.client.renderer.pathfinder.PathfinderRenderer;
import com.evandev.spicedcider.client.screen.FishTrapScreen;
import com.evandev.spicedcider.client.screen.SmelteryScreen;
import com.evandev.spicedcider.client.screen.VaultScreen;
import com.evandev.spicedcider.compat.curios.client.HandLanternCurioRenderer;
import com.evandev.spicedcider.client.tooltip.RepairTooltip;
import com.evandev.spicedcider.client.tooltip.RepairTooltipRenderer;
import com.evandev.spicedcider.compat.firevariants.FireVariantCompat;
import com.evandev.spicedcider.compat.moonlight.client.MoonlightWind;
import com.evandev.spicedcider.compat.particular.SubmergedCascades;
import com.evandev.spicedcider.compat.quark.client.QuarkEmiSearchSync;
import com.evandev.spicedcider.compat.quark.client.QuiverUsageTicker;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouchClient;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouchLayer;
import com.evandev.spicedcider.compat.supplementaries.CanvasWaySignsClient;
import com.evandev.spicedcider.compat.supplementaries.SelectableContainerScrolling;
import com.evandev.spicedcider.compat.voxy.VoxyGpuSupport;
import com.evandev.spicedcider.content.item.HandLanternItem;
import com.evandev.spicedcider.content.item.MiningHelmetItem;
import com.evandev.spicedcider.client.crudebow.CrudeBowClient;
import com.evandev.spicedcider.client.renderer.TanningRackRenderer;
import com.evandev.spicedcider.client.renderer.CastingRenderers;
import com.evandev.spicedcider.client.renderer.CopperPatina;
import com.evandev.spicedcider.client.renderer.GraveRenderer;
import com.evandev.spicedcider.client.renderer.TapStreamRenderer;
import com.evandev.spicedcider.client.FireVariantClient;
import com.evandev.spicedcider.client.MapIconProperty;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.models.armor.BronzeArmor;
import com.evandev.spicedcider.client.models.armor.MischiefArmorModel;
import com.evandev.spicedcider.client.models.projectile.CobwebProjectileModel;
import com.evandev.spicedcider.client.nether.NetherFogBanks;
import com.evandev.spicedcider.client.nether.NetherHeatHaze;
import com.evandev.spicedcider.client.particle.CleaverSweepParticle;
import com.evandev.spicedcider.client.particle.GoldenDandelionParticle;
import com.evandev.spicedcider.client.particle.VentSmokeParticle;
import com.evandev.spicedcider.client.particle.PanningSparkleParticle;
import com.evandev.spicedcider.client.particle.WindMoteParticle;
import com.evandev.spicedcider.client.resource.BrokenTextureReloadListener;
import com.evandev.spicedcider.client.music.PocketJukeboxClient;
import com.evandev.spicedcider.client.renderer.PocketJukeboxTooltipRenderer;
import com.evandev.spicedcider.client.renderer.balloon.BalloonRenderer;
import com.evandev.spicedcider.compat.picturemode.PictureModeClouds;
import com.evandev.spicedcider.compat.vanillabackport.GraveWaypointProvider;
import com.evandev.spicedcider.client.models.sputter.SputterArrowfulModel;
import com.evandev.spicedcider.client.models.sputter.SputterModel;
import com.evandev.spicedcider.client.models.strawgolem.StrawGolemModel;
import com.evandev.spicedcider.client.renderer.sputter.SputterRenderer;
import com.evandev.spicedcider.client.renderer.strawgolem.StrawGolemRenderer;
import com.evandev.spicedcider.content.block.FruitLogBlock;
import com.evandev.spicedcider.content.item.PocketJukeboxTooltip;
import com.evandev.spicedcider.client.renderer.projectiles.CobwebProjectileRenderer;
import com.evandev.spicedcider.client.renderer.projectiles.GrapplingHookRenderer;
import com.evandev.spicedcider.compat.ponder.PonderCompat;
import com.evandev.spicedcider.compat.tide.TideCompat;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.block.TubewormBlock;
import com.evandev.spicedcider.registry.*;
import com.evandev.spicedcider.resource.ResourceBaker;
import com.evandev.spicedcider.weather.client.CloudCoverClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraft.client.particle.AshParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.SuspendedParticle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import com.evandev.spicedcider.compat.controlify.AdvancementsScreenProcessor;
import com.evandev.spicedcider.compat.controlify.CarvingWheelScreenProcessor;
import com.evandev.spicedcider.compat.controlify.ControlifySettings;
import com.evandev.spicedcider.compat.f3backport.LodDebugEntry;
import com.evandev.spicedcider.registry.ModFluids;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import java.io.IOException;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {
    private static final ResourceLocation PLAYING = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "playing");
    private static final ResourceLocation MAP_ICON = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "map_icon");

    @SubscribeEvent
    public static void registerRenderBuffers(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(LateFluidRenderType.TYPE);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.SMELTERY.get(), SmelteryScreen::new);
        event.register(ModMenuTypes.FISH_TRAP.get(), FishTrapScreen::new);
        event.register(ModMenuTypes.ITEM_VAULT.get(), VaultScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.COBWEB_PROJECTILE.get(), CobwebProjectileRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.BALLOON.get(), BalloonRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.LEAD_WEIGHT.get(), FallingBlockRenderer::new);
        for (VehicleKind kind : VehicleKind.values()) {
            event.registerEntityRenderer(ModEntityTypes.vehicle(kind), context -> new VehicleRenderer(context, kind));
        }
        event.registerEntityRenderer(ModEntityTypes.PANNING_SPOT.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.METEOR.get(), MeteorRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.MUSKET_BALL.get(), MusketBallRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SPUTTER.get(), SputterRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.STRAW_GOLEM.get(), StrawGolemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.LUMBERJACK_DWARF.get(), LumberjackDwarfRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PATHFINDER.get(), PathfinderRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WRAITH.get(), WraithRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WRAITH_FIREBALL.get(), WraithFireballRenderers::create);
        event.registerEntityRenderer(ModEntityTypes.WILDFIRE.get(), WildfireRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GRAVE.get(), GraveRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TANNING_RACK.get(), TanningRackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ITEM_DRAWER.get(), ItemDrawerRenderer::new);
        CastingRenderers.register(event);
        if (TideCompat.isLoaded()) {
            event.registerEntityRenderer(ModEntityTypes.GRAPPLING_HOOK.get(), GrapplingHookRenderer::new);
        }
        if (ModEntityTypes.GOOSE_EGG != null) {
            event.registerEntityRenderer(ModEntityTypes.GOOSE_EGG.get(), ThrownItemRenderer::new);
        }
        if (ModList.get().isLoaded("nomansland") && ModList.get().isLoaded("supplementaries")) {
            TapStreamRenderer.register(event);
        }
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        if (ModList.get().isLoaded("supplementaries") && ModList.get().isLoaded("farmersdelight")) {
            CanvasWaySignsClient.registerModels(event);
        }
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.COBWEB_PROJECTILE, CobwebProjectileModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BALLOON, BalloonRenderer::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SPUTTER, SputterModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SPUTTER_ARROWFUL, SputterArrowfulModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.STRAW_GOLEM, StrawGolemModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.PATHFINDER, PathfinderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.WRAITH, WraithModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.WILDFIRE, WildfireModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.vehicle(VehicleKind.CART), VehicleModels::cart);
        event.registerLayerDefinition(ModModelLayers.vehicle(VehicleKind.WAGON), VehicleModels::wagon);
        event.registerLayerDefinition(ModModelLayers.vehicle(VehicleKind.PLOW), VehicleModels::plow);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticleTypes.CLEAVER_SWEEP.get(), CleaverSweepParticle.Factory::new);
        event.registerSpriteSet(ModParticleTypes.WHITE_VENT_SMOKE.get(), sprites -> new VentSmokeParticle.Provider(sprites, 0.92F));
        event.registerSpriteSet(ModParticleTypes.BLACK_VENT_SMOKE.get(), sprites -> new VentSmokeParticle.Provider(sprites, 0.1F));
        event.registerSpriteSet(ModParticleTypes.THERMAL_STEAM.get(), sprites -> new ThermalSteamParticle.Provider(sprites, 0.84F, 0.92F, 1.0F));
        event.registerSpriteSet(ModParticleTypes.ERUPTION_SMOKE.get(), sprites -> new EruptionPlumeParticle.Provider(sprites, 0.14F, 50));
        event.registerSpriteSet(ModParticleTypes.ERUPTION_SOOT.get(), sprites -> new EruptionPlumeParticle.Provider(sprites, 0.08F, 110));
        event.registerSpriteSet(ModParticleTypes.ERUPTION_ASH.get(), sprites -> new EruptionPlumeParticle.Provider(sprites, 0.42F, 110));
        event.registerSpriteSet(ModParticleTypes.LAVA_SPRAY.get(), LavaSprayParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.GOLDEN_DANDELION.get(), GoldenDandelionParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.SULFUR_FIRE_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.SMALL_SULFUR_FIRE_FLAME.get(), FlameParticle.SmallFlameProvider::new);
        event.registerSpriteSet(ModParticleTypes.SKULL_PIKE_ASH.get(), AshParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.WIND_MOTE.get(), WindMoteParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.PANNING_SPARKLE.get(), PanningSparkleParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.SKULL_PIKE_SPORE.get(), SuspendedParticle.WarpedSporeProvider::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(PanningClient.EXTENSIONS, ModItems.PAN.get());
        event.registerBlock(new DryingRackClientExtensions(), ModBlocks.TANNING_RACK.get());
        event.registerItem(MusketClient.EXTENSIONS, ModItems.MUSKET.get());
        if (ModItems.HANDCANNON != null) event.registerItem(MusketClient.EXTENSIONS, ModItems.HANDCANNON.get());
        BronzeArmor.register(event);
        IClientItemExtensions mischiefArmorExtensions = new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity,
                    ItemStack itemStack,
                    EquipmentSlot equipmentSlot,
                    HumanoidModel<?> original
            ) {
                return MischiefArmorModel.getModel(equipmentSlot, livingEntity);
            }
        };
        event.registerItem(mischiefArmorExtensions,
                ModItems.MISCHIEF_HELMET.get(),
                ModItems.MISCHIEF_CHESTPLATE.get(),
                ModItems.MISCHIEF_LEGGINGS.get(),
                ModItems.MISCHIEF_BOOTS.get());
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? tubewormColor(state.getValue(TubewormBlock.COLOR)) : -1, ModBlocks.TUBEWORM.get());
        event.register((state, level, pos, tintIndex) -> level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor(),
                ModBlocks.CACAO_LEAVES.get(), ModBlocks.FLOWERING_CACAO_LEAVES.get(), ModBlocks.PEAR_LEAVES.get(), ModBlocks.FLOWERING_PEAR_LEAVES.get());
        event.register((state, level, pos, tintIndex) -> !state.getValue(FruitLogBlock.LEAFY) ? -1
                        : level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor(),
                ModBlocks.CACAO_LOG.get(), ModBlocks.CACAO_WOOD.get(), ModBlocks.STRIPPED_CACAO_LOG.get(), ModBlocks.STRIPPED_CACAO_WOOD.get(),
                ModBlocks.PEAR_LOG.get(), ModBlocks.PEAR_WOOD.get(), ModBlocks.STRIPPED_PEAR_LOG.get(), ModBlocks.STRIPPED_PEAR_WOOD.get());
        event.register((state, level, pos, tintIndex) -> level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.getDefaultColor(), grassThatchBlocks());
        if (FireVariantCompat.firePits) FirePitColors.register(event);
        for (String id : new String[]{"wooden_channel", "stone_channel", "wooden_sluice", "stone_sluice"}) {
            Block channel = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("spelunkery", id));
            if (channel == Blocks.AIR) continue;
            event.register((state, level, pos, tintIndex) -> tintIndex != 0 ? -1 : level != null && pos != null ? BiomeColors.getAverageWaterColor(level, pos) : 0x3F76E4, channel);
        }
    }

    private static Block[] grassThatchBlocks() {
        Stream<Block> own = Stream.of("grass_thatch", "grass_thatch_stairs", "grass_thatch_slab")
                .map(path -> ModBuildingBlocks.BLOCKS.get(SpicedCider.MOD_ID + ":" + path).get());
        Stream<Block> shapes = Stream.of("spicedcider/grass_thatch_step", "spicedcider/vertical_grass_thatch_slab")
                .map(path -> BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("clutternomore", path)))
                .filter(block -> block != Blocks.AIR);
        return Stream.concat(own, shapes).toArray(Block[]::new);
    }

    private static int tubewormColor(DyeColor color) {
        return switch (color) {
            case BLACK -> 0x2f2332;
            case GRAY -> 0x62636e;
            case LIGHT_GRAY -> 0x9fb2b1;
            case WHITE -> 0xe1e5e5;
            case PINK -> 0xff87c5;
            case MAGENTA -> 0xee61e6;
            case PURPLE -> 0x8d4ad0;
            case BLUE -> 0x5163ee;
            case LIGHT_BLUE -> 0x6aadff;
            case CYAN -> 0x4ad3e3;
            case GREEN -> 0x409f42;
            case LIME -> 0x50ff52;
            case YELLOW -> 0xfbd734;
            case ORANGE -> 0xff930b;
            case RED -> 0xb82f35;
            case BROWN -> 0x9c5b39;
        };
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        Item livingBubbleEgg = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("sulfur_cube_spawn_egg"));
        if (livingBubbleEgg != Items.AIR) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? 0xFFEFCFF2 : 0xFFC09FC3, livingBubbleEgg);
        }
        event.register((stack, tintIndex) -> tintIndex == 0 ? FoliageColor.getDefaultColor() : -1, ModItems.CACAO_LEAVES.get(), ModItems.FLOWERING_CACAO_LEAVES.get(),
                ModItems.PEAR_LEAVES.get(), ModItems.FLOWERING_PEAR_LEAVES.get());
        if (TideCompat.isLoaded() && SpicedCiderConfig.startupOr(SpicedCiderConfig.STARTUP.tideSpawnEggs, false)) {
            registerTideSpawnEggColors(event);
        }
        event.register((stack, tintIndex) -> 0xFF000000 | GrassColor.getDefaultColor(), grassThatchBlocks());
        RuneClientEvents.registerColors(event);
        Item smallLilyPad = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("abundant_atmosphere", "small_lily_pad"));
        if (smallLilyPad != Items.AIR) {
            event.register((stack, tintIndex) -> 0xFF8AD34A, smallLilyPad, Items.LILY_PAD);
        }
        Item fishingLine = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tide", "fishing_line"));
        if (fishingLine != Items.AIR) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? DyedItemColor.getOrDefault(stack, -1) : -1, fishingLine);
        }
        Item explorersTent = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("valhelsia_structures", "explorers_tent"));
        if (explorersTent != Items.AIR) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? DyedItemColor.getOrDefault(stack, 0xFFA06540) : -1, explorersTent);
        }
    }

    private static void registerTideSpawnEggColors(RegisterColorHandlersEvent.Item event) {
        try (InputStream in = ClientModEvents.class.getResourceAsStream("/assets/spicedcider/tide_spawn_egg_colors.json")) {
            if (in == null) return;
            JsonObject colors = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : colors.entrySet()) {
                Item egg = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.getKey()));
                if (egg == Items.AIR) continue;
                JsonArray pair = entry.getValue().getAsJsonArray();
                int base = 0xFF000000 | Integer.parseInt(pair.get(0).getAsString().substring(1), 16);
                int spots = 0xFF000000 | Integer.parseInt(pair.get(1).getAsString().substring(1), 16);
                event.register((stack, tintIndex) -> tintIndex == 0 ? base : spots, egg);
            }
        } catch (IOException e) {
            SpicedCider.LOGGER.error("Failed to read Tide spawn egg colors", e);
        }
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        NetherFogBanks.registerShader(event);
        PictureModeClouds.registerShader(event);
        VolumetricFog.registerShader(event);
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(SpicedCider.RANDOM_NAME_GENERATOR);
        event.registerReloadListener(new BrokenTextureReloadListener());
        event.registerReloadListener(new DyedSplatTextures());
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> CopperPatina.clearCache());
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> LogSprites.clear());
        CloudCoverClient.registerReloadListener(event);
        NetherHeatHaze.registerReloadListener(event);
        PaleGardenPost.registerReloadListener(event);
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(PocketJukeboxTooltip.class, PocketJukeboxTooltipRenderer::new);
        event.register(RepairTooltip.class, RepairTooltipRenderer::new);
        if (ModList.get().isLoaded("supplementaries")) AmmoPouchClient.registerTooltip(event);
    }

    @SubscribeEvent
    public static void addPlayerLayers(EntityRenderersEvent.AddLayers event) {
        if (ModList.get().isLoaded("supplementaries")) AmmoPouchLayer.addLayers(event);
    }

    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        if (ModList.get().isLoaded("supplementaries")) AmmoPouchClient.registerDecorations(event);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("controlify")) {
            ControlifySettings.register();
            if (ModList.get().isLoaded("nomansland")) CarvingWheelScreenProcessor.register();
            if (ModList.get().isLoaded("reliable_advancements")) AdvancementsScreenProcessor.register();
        }
        if (ModList.get().isLoaded("f3backport")) {
            LodDebugEntry.register();
        }
        PonderCompat.register();
        if (ModList.get().isLoaded("curios")) event.enqueueWork(HandLanternCurioRenderer::register);
        if (ModList.get().isLoaded("voxy")) event.enqueueWork(VoxyGpuSupport::check);
        if (ModList.get().isLoaded("moonlight")) MoonlightWind.register();
        if (ModList.get().isLoaded("supplementaries")) {
            SelectableContainerScrolling.register();
            AmmoPouchClient.register();
            AmmoPouchLayer.registerClient();
        }
        if (ModList.get().isLoaded("quark") && ModList.get().isLoaded("supplementaries")) {
            QuiverUsageTicker.register();
        }
        if (ModList.get().isLoaded("quark") && ModList.get().isLoaded("emi")) {
            QuarkEmiSearchSync.register();
        }
        if (ModList.get().isLoaded("vanillabackport")) {
            GraveWaypointProvider.register();
        }
        if (ModList.get().isLoaded("particular")) {
            SubmergedCascades.register();
        }
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TEMPORARY_COBWEB.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.SOAPY_WATER.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_SOAPY_WATER.get(), RenderType.translucent());
            Stream.of(ModBlocks.CACAO_SAPLING, ModBlocks.POTTED_CACAO_SAPLING, ModBlocks.CACAO_POD, ModBlocks.PEAR_SAPLING, ModBlocks.POTTED_PEAR_SAPLING,
                    ModBlocks.HANGING_PEAR, ModBlocks.HANGING_AVOCADO, ModBlocks.BANANA_SAPLING, ModBlocks.POTTED_BANANA_SAPLING, ModBlocks.HANGING_BANANA, ModBlocks.BANANA_FROND, ModBlocks.WALL_BANANA_FROND).forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            Stream.of(ModPaleGardenBlocks.PALE_ROSE, ModPaleGardenBlocks.PALE_BUSH, ModPaleGardenBlocks.TALL_PALE_BUSH)
                    .forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            ModPaleGardenBlocks.POTS.forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            Stream.of(ModFireBlocks.SULFUR_FIRE, ModFireBlocks.SULFUR_TORCH, ModFireBlocks.SULFUR_WALL_TORCH, ModFireBlocks.SULFUR_LANTERN, ModFireBlocks.SULFUR_CAMPFIRE, ModBlocks.TIN_LANTERN)
                    .forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            FireVariantClient.setup();
            Stream.of(ModBlocks.CACAO_LEAVES, ModBlocks.FLOWERING_CACAO_LEAVES, ModBlocks.CACAO_LOG, ModBlocks.CACAO_WOOD, ModBlocks.STRIPPED_CACAO_LOG,
                            ModBlocks.STRIPPED_CACAO_WOOD, ModBlocks.PEAR_LEAVES, ModBlocks.FLOWERING_PEAR_LEAVES, ModBlocks.PEAR_LOG, ModBlocks.PEAR_WOOD,
                            ModBlocks.STRIPPED_PEAR_LOG, ModBlocks.STRIPPED_PEAR_WOOD, ModBlocks.FLOWERING_AVOCADO_LEAVES, ModBlocks.AVOCADO_LOG,
                            ModBlocks.AVOCADO_WOOD, ModBlocks.STRIPPED_AVOCADO_LOG, ModBlocks.STRIPPED_AVOCADO_WOOD, ModBlocks.BANANA_LOG, ModBlocks.BANANA_WOOD, ModBlocks.STRIPPED_BANANA_LOG, ModBlocks.STRIPPED_BANANA_WOOD)
                    .forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutoutMipped()));
            Stream.of(ModBlocks.SMALL_PRISMARINE_BUD, ModBlocks.MEDIUM_PRISMARINE_BUD, ModBlocks.LARGE_PRISMARINE_BUD, ModBlocks.PRISMARINE_CLUSTER,
                    ModBlocks.SULFIDE_VENT, ModBlocks.CALCITE_VENT, ModBlocks.TUBEWORM, ModBlocks.CHROMATIC_BRAMBLE, ModBlocks.TALL_CHROMATIC_BRAMBLE,
                    ModBlocks.ACHROMATIC_BRAMBLE, ModBlocks.TALL_ACHROMATIC_BRAMBLE).forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutout()));
            if (ModBlocks.TWISTED_SIGN != null) {
                Sheets.addWoodType(ModWoodTypes.TWISTED);
            }
            ItemProperties.register(ModItems.POCKET_JUKEBOX.get(), PLAYING, PocketJukeboxClient::playingProperty);
            ModItems.POCKET_JUKEBOXES.values().forEach(item -> ItemProperties.register(item.get(), PLAYING, PocketJukeboxClient::playingProperty));
            ItemProperties.register(Items.FILLED_MAP, MAP_ICON, MapIconProperty::get);
            CrudeBowClient.registerItemProperties();
            MusketClient.registerItemProperties();
            ItemProperties.register(ModItems.HAND_LANTERN.get(), ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "lit"),
                    (stack, level, entity, seed) -> HandLanternItem.isLit(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.MINING_HELMET.get(), ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "lit"),
                    (stack, level, entity, seed) -> MiningHelmetItem.isLit(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.PAN.get(), ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "panning"),
                    (stack, level, entity, seed) -> entity != null && PanningClient.isPanning(entity, stack) ? 1.0F : 0.0F);
            Item fishingLine = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tide", "fishing_line"));
            if (fishingLine != Items.AIR) {
                ItemProperties.register(fishingLine, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "dyed"),
                        (stack, level, entity, seed) -> stack.has(DataComponents.DYED_COLOR) ? 1.0F : 0.0F);
            }
            if (ModItems.ADAMANTITE_FISHING_ROD != null) {
                ItemProperties.register(ModItems.ADAMANTITE_FISHING_ROD.get(), ResourceLocation.withDefaultNamespace("cast"), (stack, level, entity, seed) -> {
                    if (!(entity instanceof Player player) || player.fishing == null) return 0.0F;
                    boolean mainHand = player.getMainHandItem() == stack;
                    boolean offHand = player.getOffhandItem() == stack && !(player.getMainHandItem().getItem() instanceof FishingRodItem);
                    return mainHand || offHand ? 1.0F : 0.0F;
                });
            }
        });
    }

    private static void addTideSpawnEggPack(AddPackFindersEvent event) {
        Path root = ModList.get().getModFileById(SpicedCider.MOD_ID).getFile().findResource("resourcepacks", "tide_spawn_eggs");
        PackLocationInfo info = new PackLocationInfo(
                "spicedcider_tide_spawn_eggs",
                Component.literal("Spiced Cider Tide Spawn Eggs"),
                PackSource.BUILT_IN,
                Optional.empty()
        );
        Pack pack = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(root), PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;

        if (TideCompat.isLoaded() && SpicedCiderConfig.startupOr(SpicedCiderConfig.STARTUP.tideSpawnEggs, false)) {
            addTideSpawnEggPack(event);
        }

        Path gameDir = FMLPaths.GAMEDIR.get();
        Path cacheDir = gameDir.resolve(".spicedcider_cache");
        Path manifestPath = FMLPaths.CONFIGDIR.get().resolve("spicedcider/spicedcider_manifest.json");
        Path resourcePacksDir = gameDir.resolve("resourcepacks");

        ResourceBaker.bakeFromManifest(cacheDir, manifestPath, resourcePacksDir);

        Path globalJitPath = cacheDir.resolve("spicedcider_global_jit.zip");
        if (!Files.exists(globalJitPath)) return;

        try {
            String packId = "spicedcider_global_jit";

            PackLocationInfo info = new PackLocationInfo(
                    packId,
                    Component.literal("Spiced Cider Global JIT"),
                    PackSource.BUILT_IN,
                    Optional.empty()
            );

            PackSelectionConfig selectionConfig = new PackSelectionConfig(false, Pack.Position.TOP, false);

            Pack pack = Pack.readMetaAndCreate(
                    info,
                    new FilePackResources.FileResourcesSupplier(globalJitPath),
                    PackType.CLIENT_RESOURCES,
                    selectionConfig
            );

            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        } catch (Exception e) {
            SpicedCider.LOGGER.error("Failed to inject Spiced Cider Global JIT pack", e);
        }
    }
}
