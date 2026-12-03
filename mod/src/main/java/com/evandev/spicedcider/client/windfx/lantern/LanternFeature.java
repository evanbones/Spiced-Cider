package com.evandev.spicedcider.client.windfx.lantern;

import com.evandev.spicedcider.client.windfx.WindFx;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Map;

public final class LanternFeature {
    public static void register(IEventBus modBus) {
        modBus.addListener(LanternFeature::onModifyBakingResult);
        NeoForge.EVENT_BUS.addListener(LanternAssemblies::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(LanternAssemblies::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(LanternRuns::onChunkLoad);
        WindFx.onReset(LanternAssemblies::onWindReset);
        if (ModList.get().isLoaded("modernfix")) LanternLazyModelWrapping.register();
    }

    private static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (ModList.get().isLoaded("modernfix") && LanternLazyModelWrapping.bakesLazily(event.getModelBakery())) return;
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (Map.Entry<ModelResourceLocation, LanternBlocks.Kind> entry : LanternBlocks.modelLocations().entrySet()) {
            BakedModel model = models.get(entry.getKey());
            if (model != null && !(model instanceof LanternModel)) models.put(entry.getKey(), new LanternModel(model, entry.getValue()));
        }
    }
}
