package com.evandev.spicedcider.client.windfx.model;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.compat.FoliageLazyModelWrapping;
import com.evandev.spicedcider.client.windfx.compat.SnowEffectiveState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public final class FoliageModelFeature {
    public static void register(IEventBus modBus) {
        modBus.addListener(EventPriority.LOWEST, FoliageModels::onModifyBakingResult);
        if (ModList.get().isLoaded("modernfix")) FoliageLazyModelWrapping.register();
        if (ModList.get().isLoaded("snowrealmagic")) SnowEffectiveState.install();
        WindFx.onReset(FoliageQuads::clear);
    }
}
