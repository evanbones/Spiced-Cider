package com.evandev.spicedcider.client.windfx;

import com.evandev.spicedcider.client.windfx.banner.BannerWind;
import com.evandev.spicedcider.client.windfx.foliage.FoliageColumns;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.lantern.LanternFeature;
import com.evandev.spicedcider.client.windfx.model.FoliageModelFeature;
import com.evandev.spicedcider.client.windfx.shader.FoliageShaderEvents;
import com.evandev.spicedcider.client.windfx.state.WindFxExposure;
import com.evandev.spicedcider.client.windfx.state.WindProfiles;
import com.evandev.spicedcider.client.windfx.streak.WindStreakRenderer;
import com.evandev.spicedcider.client.windfx.streak.WindStreaks;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

public final class WindFxClient {
    private static Boolean dynamicWind;

    public static void init(IEventBus modBus) {
        modBus.addListener(WindFxClient::registerReloadListeners);
        modBus.addListener(WindFxClient::onConfigReload);
        NeoForge.EVENT_BUS.addListener(WindFxClient::onTagsUpdated);
        NeoForge.EVENT_BUS.register(WindFxGameEvents.class);
        registerFeatures(modBus);
    }

    private static void registerFeatures(IEventBus modBus) {
        modBus.addListener(WindStreakRenderer::registerShader);
        NeoForge.EVENT_BUS.register(WindStreaks.class);
        NeoForge.EVENT_BUS.register(WindStreakRenderer.class);
        WindFx.onReset(WindStreaks::clear);
        FoliageShaderEvents.register(modBus);
        LanternFeature.register(modBus);
        BannerWind.register();
        FoliageModelFeature.register(modBus);
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(FoliageProfiles.reloadListener());
        event.registerReloadListener(WindProfiles.reloadListener());
        event.registerReloadListener((ResourceManagerReloadListener) manager -> WindFx.reset());
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != SpicedCiderConfig.CLIENT_SPEC) return;
        WindFxExposure.clear();
        WindProfiles.clearCache();
        boolean current = WindFx.config().windWeatherGustiness();
        if (dynamicWind != null && dynamicWind != current) WindFx.reset();
        dynamicWind = current;
    }

    private static void onTagsUpdated(TagsUpdatedEvent event) {
        FoliageProfiles.clearCache();
        FoliageColumns.clear();
        WindProfiles.clearCache();
        WindFxExposure.clear();
    }
}
