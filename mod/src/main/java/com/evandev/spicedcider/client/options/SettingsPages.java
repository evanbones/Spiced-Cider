package com.evandev.spicedcider.client.options;

import com.evandev.spicedcider.client.options.entry.ButtonEntry;
import com.evandev.spicedcider.compat.quark.client.QuarkRestockClient;
import com.evandev.spicedcider.compat.voxy.VoxyGpuSupport;
import com.evandev.spicedcider.config.FogQuality;
import com.evandev.spicedcider.config.LocatorBarStyle;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.client.options.entry.CategoryEntry;
import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.KeyEntry;
import com.evandev.spicedcider.client.options.entry.LanguageEntry;
import com.evandev.spicedcider.client.options.entry.PackEntry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.entry.TextEntry;
import com.evandev.spicedcider.client.render.RenderScaleSetting;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import com.evandev.spicedcider.client.options.setting.GuiScaleSetting;
import com.evandev.spicedcider.client.options.setting.Impact;
import com.evandev.spicedcider.client.options.setting.Setting;
import com.evandev.spicedcider.client.options.setting.VanillaSetting;
import com.evandev.spicedcider.compat.bettercloudshadows.CloudShadowSettings;
import com.evandev.spicedcider.weather.client.CloudHeightSetting;
import com.evandev.spicedcider.compat.cirrus.CirrusSettings;
import com.evandev.spicedcider.compat.controlify.ControlifySettings;
import com.evandev.spicedcider.compat.lambdynlights.DynamicLightsSetting;
import com.evandev.spicedcider.compat.emi.EmiSidebarSettings;
import com.evandev.spicedcider.compat.itemdescriptions.ItemDescriptionsSettings;
import com.evandev.spicedcider.compat.mapatlases.MinimapSettings;
import com.evandev.spicedcider.compat.musictweaks.MusicTweaksSettings;
import com.evandev.spicedcider.compat.nomansland.NoMansLandSettings;
import com.evandev.spicedcider.compat.particular.ParticularSettings;
import com.evandev.spicedcider.compat.modulation.ImprovedFogSettings;
import com.evandev.spicedcider.compat.personality.PersonalitySettings;
import com.evandev.spicedcider.compat.polytone.GodraysSettings;
import com.evandev.spicedcider.compat.treeliable.TreeliableSettings;
import com.evandev.spicedcider.compat.presencefootsteps.FootstepsVolumeSetting;
import com.evandev.spicedcider.client.windfx.WindFxSettings;
import com.evandev.spicedcider.compat.sodium.SodiumSetting;
import com.evandev.spicedcider.client.nether.NetherSettings;
import com.evandev.spicedcider.compat.voxy.VoxyFogSettings;
import com.evandev.spicedcider.compat.voxy.VoxyIngest;
import com.evandev.spicedcider.lodgen.client.LodSettings;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class SettingsPages {

    private static final Minecraft MC = Minecraft.getInstance();

    public static List<SettingsPage> create() {
        return List.of(
                new SettingsPage("general", icon(Items.GRASS_BLOCK), true, SettingsPages::general),
                new SettingsPage("player", icon(Items.PLAYER_HEAD), true, SettingsPages::player),
                new SettingsPage("audio", icon(Items.MUSIC_DISC_CAT), true, SettingsPages::audio),
                new SettingsPage("video", icon(Items.SPYGLASS), true, SettingsPages::video),
                new SettingsPage("controls", icon(Items.OAK_BOAT), true, SettingsPages::controls),
                new SettingsPage("accessibility", icon(Items.LANTERN), true, SettingsPages::accessibility),
                new SettingsPage("resource_packs", icon(Items.PAINTING), false, SettingsPages::resourcePacks),
                new SettingsPage("language", icon(Items.WRITABLE_BOOK), false, SettingsPages::language),
                new SettingsPage("search", icon(Items.GLASS), false, screen -> List.of())
        );
    }

    private static ItemStack icon(ItemLike item) {
        return new ItemStack(item);
    }

    private static Options options() {
        return MC.options;
    }

    private static List<Entry> general(SettingsScreen screen) {
        Options o = options();
        List<Entry> entries = new ArrayList<>();
        add(entries, category(screen, "gameplay",
                vanilla(o.fov()),
                difficulty(),
                lockDifficulty(screen),
                ModList.get().isLoaded("quark") ? autoRestock() : null));
        add(entries, category(screen, "interface",
                setting(new GuiScaleSetting()),
                sodium("sodium:general.attack_indicator", o.attackIndicator()),
                sodium("sodium:general.autosave_indicator", o.showAutosaveIndicator()),
                vanilla(o.notificationDisplayTime()),
                configToggle("lowDurabilityWarning", SpicedCiderConfig.CLIENT.lowDurabilityWarning),
                ModList.get().isLoaded("item_descriptions") ? ItemDescriptionsSettings.mode() : null,
                ModList.get().isLoaded("vanillabackport") ? locatorBarStyle() : null));
        if (ModList.get().isLoaded("map_atlases")) {
            add(entries, category(screen, "minimap", MinimapSettings.position(), MinimapSettings.scale(), MinimapSettings.rotation()));
        }
        if (ModList.get().isLoaded("emi")) {
            add(entries, category(screen, "recipe_viewer", EmiSidebarSettings.left(), EmiSidebarSettings.right()));
        }
        add(entries, category(screen, "chat",
                vanilla(o.chatVisibility()),
                vanilla(o.chatColors()),
                vanilla(o.chatLinks()),
                vanilla(o.chatLinksPrompt()),
                vanilla(o.autoSuggestions()),
                vanilla(o.chatOpacity()),
                vanilla(o.textBackgroundOpacity()),
                vanilla(o.backgroundForChatOnly()),
                vanilla(o.chatScale()),
                vanilla(o.chatWidth()),
                vanilla(o.chatHeightFocused()),
                vanilla(o.chatHeightUnfocused()),
                vanilla(o.chatLineSpacing()),
                vanilla(o.chatDelay())));
        add(entries, category(screen, "folders",
                new ButtonEntry(Component.translatable("spicedcider.options.open_screenshots"), () -> openFolder(new File(MC.gameDirectory, "screenshots"))),
                new ButtonEntry(Component.translatable("spicedcider.options.open_saves"), () -> openFolder(MC.getLevelSource().getBaseDir().toFile()))));
        return entries;
    }

    private static List<Entry> player(SettingsScreen screen) {
        Options o = options();
        List<Entry> parts = new ArrayList<>();
        for (PlayerModelPart part : PlayerModelPart.values()) {
            parts.add(setting(CycleSetting.toggle(part.getName(), () -> o.isModelPartEnabled(part), value -> o.toggleModelPart(part, value)).defaultValue(PackDefaults.raw("modelPart_" + part.getId()).map(Boolean::parseBoolean).orElse(true))));
        }
        List<Entry> entries = new ArrayList<>();
        add(entries, category(screen, "skin", parts.toArray(Entry[]::new)));
        add(entries, category(screen, "hands", vanilla(o.mainHand())));
        return entries;
    }

    private static List<Entry> audio(SettingsScreen screen) {
        Options o = options();
        List<Entry> volumes = new ArrayList<>();
        for (SoundSource source : SoundSource.values()) {
            volumes.add(vanilla(o.getSoundSourceOptionInstance(source)));
        }
        if (ModList.get().isLoaded("presencefootsteps")) {
            volumes.add(FootstepsVolumeSetting.create());
        }
        List<Entry> entries = new ArrayList<>();
        add(entries, category(screen, "volume", volumes.toArray(Entry[]::new)));
        if (ModList.get().isLoaded("music_tweaks")) {
            entries.add(MusicTweaksSettings.category(screen));
        }
        add(entries, category(screen, "sound",
                vanilla(o.showSubtitles()),
                vanilla(o.directionalAudio()),
                vanilla(o.soundDevice())));
        return entries;
    }

    private static List<Entry> video(SettingsScreen screen) {
        Options o = options();
        List<Entry> entries = new ArrayList<>();
        boolean cirrus = ModList.get().isLoaded("cirrus");
        add(entries, category(screen, "display",
                new SettingEntry(new PresetSetting(screen)),
                fullscreen(o),
                sodium("sodium:general.fullscreen_resolution", null),
                sodium("sodium:general.vsync", o.enableVsync()),
                sodium("sodium:general.framerate_limit", o.framerateLimit()),
                sodium("sodium:general.gamma", o.gamma()),
                sodium("sodium:general.render_distance", o.renderDistance()),
                sodium("sodium:general.simulation_distance", o.simulationDistance()),
                sodium("sodium:quality.entity_distance", o.entityDistanceScaling()),
                preset(impact(RenderScaleSetting.entry(), Impact.HIGH), "render_scale"),
                preset(impact(named(lodTerrain(), "spicedcider.options.lod_terrain"), Impact.HIGH), "voxy:enabled"),
                preset(impact(named(sodiumOnly("voxy:render_distance", GraphicsPresets.LOD_DISTANCE), "spicedcider.options.lod_distance"), Impact.HIGH), "voxy:render_distance"),
                ModList.get().isLoaded("roxy") ? impact(VoxyFogSettings.start(), Impact.LOW) : null,
                ModList.get().isLoaded("roxy") ? impact(VoxyFogSettings.end(), Impact.LOW) : null));
        add(entries, graphicsCategory(screen, "visuals",
                sodium("sodium:quality.graphics", o.graphicsMode()),
                sodium("sodium:quality.ao", o.ambientOcclusion()),
                sodium("sodium:quality.clouds", o.cloudStatus()),
                impact(CloudHeightSetting.entry(), Impact.LOW),
                ModList.get().isLoaded("better_cloud_shadows") ? preset(impact(CloudShadowSettings.enabled(), Impact.MEDIUM), "cloud_shadows") : null,
                ModList.get().isLoaded("better_cloud_shadows") ? impact(CloudShadowSettings.strength(), Impact.LOW) : null,
                sodium("sodium:quality.weather", null),
                sodium("sodium:quality.leaves", null),
                sodium("sodium:quality.particles", o.particles()),
                ModList.get().isLoaded("betterbiomeblend")
                        ? named(sodiumOnly("betterbiomeblend:biome_blend_radius", PackDefaults.raw("betterBiomeBlendRadius").map(Integer::valueOf).orElse(null)), "options.biomeBlendRadius")
                        : sodium("sodium:quality.biome_blend", o.biomeBlendRadius()),
                sodium("sodium:quality.entity_shadows", o.entityShadows()),
                ModList.get().isLoaded("lambdynlights") ? preset(impact(optional(DynamicLightsSetting.create()), Impact.HIGH), "dynamic_lights") : null,
                sodium("sodium:quality.mipmap_levels", o.mipmapLevels()),
                cirrus ? impact(CirrusSettings.customStars(), Impact.LOW) : null,
                cirrus ? impact(CirrusSettings.shootingStars(), Impact.LOW) : null,
                cirrus ? impact(CirrusSettings.aurora(), Impact.LOW) : null,
                ModList.get().isLoaded("nomansland") ? impact(NoMansLandSettings.sunDogs(), Impact.LOW) : null,
                preset(impact(WindFxSettings.foliageSway(), Impact.MEDIUM), "foliage_sway"),
                ModList.get().isLoaded("modulation") ? preset(impact(ImprovedFogSettings.improvedFog(), Impact.MEDIUM), "improved_fog") : null,
                preset(impact(volumetricFog(), Impact.HIGH), "volumetric_fog"),
                impact(NetherSettings.mist(), Impact.LOW),
                ModList.get().isLoaded("sodium") ? preset(impact(configToggle("waterCaustics", SpicedCiderConfig.CLIENT.waterCaustics), Impact.LOW), "water_caustics") : null,
                configToggle("smoothStepUp", SpicedCiderConfig.CLIENT.smoothStepUp)));
        if (ModList.get().isLoaded("particular")) {
            add(entries, graphicsCategory(screen, "particles", ParticularSettings.particles().stream().map(entry -> impact(entry, Impact.LOW)).toArray(Entry[]::new)));
        }
        add(entries, graphicsCategory(screen, "post_processing",
                ModList.get().isLoaded("polytone") ? preset(impact(GodraysSettings.godrays(), Impact.MEDIUM), "godrays") : null,
                preset(impact(NetherSettings.heatHaze(), Impact.MEDIUM), "heat_haze"),
                impact(NetherSettings.ambientTint(), Impact.LOW),
                sodium("sodium:quality.vignette", null)));
        add(entries, category(screen, "performance",
                VoxyIngest.available() ? impact(LodSettings.generate(), Impact.HIGH) : null,
                VoxyIngest.available() ? impact(LodSettings.threads(), Impact.VARIES) : null,
                optional(sodiumOnly("sodium:performance.chunk_update_threads")),
                optional(sodiumOnly("sodium:performance.always_defer_chunk_updates")),
                optional(sodiumOnly("sodium:performance.animate_only_visible_textures")),
                optional(sodiumOnly("sodium:performance.use_entity_culling")),
                optional(sodiumOnly("sodium:performance.use_fog_occlusion")),
                optional(sodiumOnly("sodium:performance.use_block_face_culling"))));
        Map<String, GraphicsPresets.Knob> knobs = GraphicsPresets.byId();
        for (Entry entry : entries) {
            if (!(entry instanceof CategoryEntry category)) continue;
            for (Entry child : category.children()) {
                if (child instanceof SettingEntry setting) setting.bindPreset(knobs);
            }
        }
        return entries;
    }

    private static List<Entry> controls(SettingsScreen screen) {
        Options o = options();
        List<Entry> entries = new ArrayList<>();
        add(entries, category(screen, "mouse",
                vanilla(o.sensitivity()),
                vanilla(o.invertYMouse()),
                vanilla(o.mouseWheelSensitivity()),
                vanilla(o.discreteMouseScroll()),
                vanilla(o.rawMouseInput()),
                SpicedCiderConfig.CLIENT.inventoryModelRotation.get() ? configToggle("invertInventoryModelRotation", SpicedCiderConfig.CLIENT.invertInventoryModelRotation) : null));
        add(entries, category(screen, "movement_options",
                vanilla(o.toggleCrouch()),
                vanilla(o.toggleSprint()),
                ModList.get().isLoaded("personality") ? PersonalitySettings.toggleCrawl() : null,
                SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.stepUp, false) ? vanilla(StepUpOption.get()) : vanilla(o.autoJump()),
                SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.stepUp, false) ? configToggle("stepUpSprintOnly", SpicedCiderConfig.CLIENT.stepUpSprintOnly) : null,
                ModList.get().isLoaded("getoverit") ? configToggle("ledgeClimbing", SpicedCiderConfig.CLIENT.ledgeClimbing) : null,
                ModList.get().isLoaded("treeliable") ? TreeliableSettings.fellOnlyWhileSneaking() : null));
        if (ModList.get().isLoaded("controlify")) {
            entries.add(ControlifySettings.settingsCategory(screen, configToggle("controllerSupport", SpicedCiderConfig.CLIENT.controllerSupport)));
        }

        Map<String, List<KeyMapping>> groups = new LinkedHashMap<>();
        for (String group : KeyLayout.GROUPS) groups.put(group, new ArrayList<>());
        for (KeyMapping mapping : o.keyMappings) {
            String group = KeyLayout.groupOf(mapping.getName());
            if (group != null) groups.get(group).add(mapping);
        }
        for (Map.Entry<String, List<KeyMapping>> group : groups.entrySet()) {
            List<KeyMapping> mappings = group.getValue();
            mappings.sort(Comparator.comparingInt(mapping -> KeyLayout.order(mapping.getName())));
            add(entries, category(screen, "keys." + group.getKey(), mappings.stream().map(mapping -> (Entry) new KeyEntry(screen, mapping)).toArray(Entry[]::new)));
        }
        entries.add(new ButtonEntry(Component.translatable("controls.resetAll"), () -> {
            for (KeyMapping mapping : o.keyMappings) {
                PackDefaults.resetKey(mapping);
            }
            KeyMapping.resetMapping();
        }));
        if (ModList.get().isLoaded("controlify")) {
            entries.addAll(ControlifySettings.bindingCategories(screen));
        }
        return entries;
    }

    private static List<Entry> accessibility(SettingsScreen screen) {
        Options o = options();
        List<Entry> entries = new ArrayList<>();
        add(entries, category(screen, "accessibility",
                vanilla(o.narrator()),
                vanilla(o.narratorHotkey()),
                vanilla(o.showSubtitles()),
                vanilla(o.highContrast()),
                vanilla(o.textBackgroundOpacity()),
                vanilla(o.notificationDisplayTime())));
        add(entries, category(screen, "motion",
                sodium("sodium:general.view_bobbing", o.bobView()),
                vanilla(o.screenEffectScale()),
                ModList.get().isLoaded("nomansland") ? NoMansLandSettings.invertedBellBlur() : null,
                ModList.get().isLoaded("particular") ? ParticularSettings.screenShake() : null,
                vanilla(o.fovEffectScale()),
                vanilla(o.darknessEffectScale()),
                vanilla(o.damageTiltStrength()),
                vanilla(o.hideLightningFlash()),
                vanilla(o.glintSpeed()),
                vanilla(o.glintStrength())));
        return entries;
    }

    private static List<Entry> resourcePacks(SettingsScreen screen) {
        PackSelectionModel model = screen.packModel();
        List<Entry> entries = new ArrayList<>();
        entries.add(new ButtonEntry(Component.translatable("pack.openFolder"), () -> openFolder(MC.getResourcePackDirectory().toFile())));
        List<Entry> selected = model.getSelected().filter(pack -> screen.isPackVisible(pack.getId())).map(pack -> (Entry) new PackEntry(pack)).toList();
        List<Entry> available = model.getUnselected().filter(pack -> screen.isPackVisible(pack.getId())).map(pack -> (Entry) new PackEntry(pack)).toList();
        entries.add(new CategoryEntry(Component.translatable("pack.selected.title"), new ArrayList<>(selected.isEmpty() ? List.of(new TextEntry(Component.translatable("spicedcider.options.packs.none"))) : selected), screen.collapsed()));
        entries.add(new CategoryEntry(Component.translatable("pack.available.title"), new ArrayList<>(available.isEmpty() ? List.of(new TextEntry(Component.translatable("spicedcider.options.packs.none"))) : available), screen.collapsed()));
        return entries;
    }

    private static List<Entry> language(SettingsScreen screen) {
        List<Entry> entries = new ArrayList<>();
        add(entries, category(screen, "text", vanilla(options().forceUnicodeFont())));
        List<Entry> languages = new ArrayList<>();
        MC.getLanguageManager().getLanguages().forEach((code, info) -> languages.add(new LanguageEntry(code, info, screen::selectedLanguage, screen::selectLanguage)));
        entries.add(new CategoryEntry(Component.translatable("spicedcider.options.category.languages"), languages, screen.collapsed()));
        return entries;
    }

    @Nullable
    private static Entry difficulty() {
        if (MC.level == null || !MC.hasSingleplayerServer()) return null;
        return setting(new CycleSetting<>(
                Component.translatable("options.difficulty"),
                () -> Arrays.asList(Difficulty.values()),
                () -> MC.level.getDifficulty(),
                value -> MC.getConnection().send(new ServerboundChangeDifficultyPacket(value)),
                Difficulty::getDisplayName
        ).tooltip(difficultyTooltip()).active(() -> MC.level != null && !MC.level.getLevelData().isHardcore() && !MC.level.getLevelData().isDifficultyLocked()));
    }

    private static Component difficultyTooltip() {
        MutableComponent tooltip = Component.empty();
        for (Difficulty difficulty : Difficulty.values()) {
            if (difficulty.ordinal() > 0) tooltip.append("\n\n");
            tooltip.append(difficulty.getDisplayName().copy().withStyle(ChatFormatting.YELLOW)).append(": ").append(difficulty.getInfo());
        }
        return tooltip;
    }

    @Nullable
    private static Entry lockDifficulty(SettingsScreen screen) {
        if (MC.level == null || !MC.hasSingleplayerServer() || MC.level.getLevelData().isHardcore()) return null;
        return new ButtonEntry(Component.translatable("spicedcider.options.lock_difficulty"), () -> MC.setScreen(new ConfirmScreen(
                confirmed -> {
                    if (confirmed && MC.getConnection() != null) {
                        MC.getConnection().send(new ServerboundLockDifficultyPacket(true));
                    }
                    MC.setScreen(screen);
                },
                Component.translatable("difficulty.lock.title"),
                Component.translatable("difficulty.lock.question", MC.level.getLevelData().getDifficulty().getDisplayName())
        )), () -> MC.level != null && !MC.level.getLevelData().isDifficultyLocked());
    }

    private static void openFolder(File folder) {
        folder.mkdirs();
        Util.getPlatform().openFile(folder);
    }

    @Nullable
    private static CategoryEntry category(SettingsScreen screen, String key, @Nullable Entry... children) {
        List<Entry> list = new ArrayList<>(Arrays.stream(children).filter(Objects::nonNull).toList());
        if (list.isEmpty()) return null;
        return new CategoryEntry(Component.translatable("spicedcider.options.category." + key), list, screen.collapsed());
    }

    @Nullable
    private static CategoryEntry graphicsCategory(SettingsScreen screen, String key, @Nullable Entry... children) {
        for (Entry child : children) {
            if (child instanceof SettingEntry setting) setting.qualityColors();
        }
        return category(screen, key, children);
    }

    @Nullable
    private static Entry impact(@Nullable Entry entry, Impact impact) {
        return entry instanceof SettingEntry setting ? setting.impact(impact) : entry;
    }

    @Nullable
    private static Entry preset(@Nullable Entry entry, String id) {
        return entry instanceof SettingEntry setting ? setting.preset(id) : entry;
    }

    private static void add(List<Entry> entries, @Nullable Entry entry) {
        if (entry != null) entries.add(entry);
    }

    private static Entry configToggle(String key, ModConfigSpec.BooleanValue value) {
        return setting(CycleSetting.toggle(Component.translatable("option.spicedcider." + key), value::get, enabled -> {
            value.set(enabled);
            value.save();
        }).defaultValue(value.getDefault()).tooltip(Component.translatable("option.spicedcider." + key + ".tooltip")));
    }

    private static Entry autoRestock() {
        ModConfigSpec.BooleanValue value = SpicedCiderConfig.CLIENT.quarkAutoRestock;
        return setting(CycleSetting.toggle(Component.translatable("option.spicedcider.quarkAutoRestock"), value::get, enabled -> {
            value.set(enabled);
            value.save();
            QuarkRestockClient.sync();
        }).defaultValue(value.getDefault()).tooltip(Component.translatable("option.spicedcider.quarkAutoRestock.tooltip")));
    }

    private static Entry volumetricFog() {
        ModConfigSpec.EnumValue<FogQuality> value = SpicedCiderConfig.CLIENT.volumetricFog;
        return setting(new CycleSetting<>(
                Component.translatable("option.spicedcider.volumetricFog"),
                () -> List.of(FogQuality.values()),
                value::get,
                quality -> {
                    value.set(quality);
                    value.save();
                },
                quality -> Component.translatable("option.spicedcider.volumetricFog." + quality.name().toLowerCase(Locale.ROOT))
        ).defaultValue(value.getDefault()).tooltip(Component.translatable("option.spicedcider.volumetricFog.tooltip")));
    }

    private static Entry locatorBarStyle() {
        ModConfigSpec.EnumValue<LocatorBarStyle> value = SpicedCiderConfig.CLIENT.locatorBarStyle;
        return setting(new CycleSetting<>(
                Component.translatable("option.spicedcider.locatorBarStyle"),
                () -> List.of(LocatorBarStyle.values()),
                value::get,
                style -> {
                    value.set(style);
                    value.save();
                },
                style -> Component.translatable("option.spicedcider.locatorBarStyle." + style.name().toLowerCase(Locale.ROOT))
        ).defaultValue(value.getDefault()).tooltip(Component.translatable("option.spicedcider.locatorBarStyle.tooltip")));
    }

    private static Entry setting(Setting setting) {
        return new SettingEntry(setting);
    }

    @Nullable
    private static Entry optional(@Nullable Setting setting) {
        return setting == null ? null : new SettingEntry(setting);
    }

    private static Entry vanilla(OptionInstance<?> option) {
        return new SettingEntry(new VanillaSetting<>(option));
    }

    @Nullable
    private static Entry sodium(String id, @Nullable OptionInstance<?> fallback) {
        if (SettingsScreen.useSodium()) {
            Setting setting = SodiumSetting.of(id, fallback == null ? null : PackDefaults.value(fallback).orElse(null));
            if (setting != null) return new SettingEntry(setting).preset(id);
        }
        return fallback == null ? null : preset(vanilla(fallback), id);
    }

    @Nullable
    private static Entry fullscreen(Options o) {
        Entry borderless = sodium("cwb:general.fullscreen", null);
        return borderless != null ? borderless : sodium("sodium:general.fullscreen", o.fullscreen());
    }

    @Nullable
    private static Setting lodTerrain() {
        Setting setting = sodiumOnly("voxy:enabled");
        if (setting == null || !VoxyGpuSupport.unsupported()) return setting;
        return setting.unavailable(Component.translatable("spicedcider.options.lod_terrain.unsupported"));
    }

    @Nullable
    private static Setting sodiumOnly(String id) {
        return sodiumOnly(id, null);
    }

    @Nullable
    private static Setting sodiumOnly(String id, @Nullable Object packDefault) {
        return SettingsScreen.useSodium() ? SodiumSetting.of(id, packDefault) : null;
    }

    @Nullable
    private static Entry named(@Nullable Setting setting, String key) {
        return setting == null ? null : new SettingEntry(setting.named(Component.translatable(key)));
    }
}
