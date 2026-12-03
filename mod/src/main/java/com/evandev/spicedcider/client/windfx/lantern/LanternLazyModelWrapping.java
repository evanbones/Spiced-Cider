package com.evandev.spicedcider.client.windfx.lantern;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import org.embeddedt.modernfix.ModernFixClient;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;
import org.embeddedt.modernfix.duck.IExtendedModelBakery;

import java.util.Map;

public final class LanternLazyModelWrapping implements ModernFixClientIntegration {
    private Map<ModelResourceLocation, LanternBlocks.Kind> locations;

    public static void register() {
        ModernFixClient.CLIENT_INTEGRATIONS.add(new LanternLazyModelWrapping());
    }

    public static boolean bakesLazily(ModelBakery bakery) {
        return bakery instanceof IExtendedModelBakery;
    }

    @Override
    public BakedModel onBakedModelLoad(ModelResourceLocation location, UnbakedModel unbaked, BakedModel baked, ModelState state, ModelBakery bakery, ModelBakery.TextureGetter textures) {
        if (baked == null || baked instanceof LanternModel || !bakesLazily(bakery)) return baked;
        if (locations == null) locations = LanternBlocks.modelLocations();
        LanternBlocks.Kind kind = locations.get(location);
        return kind == null ? baked : new LanternModel(baked, kind);
    }
}
