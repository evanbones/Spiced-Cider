package com.evandev.spicedcider.client.windfx.compat;

import com.evandev.spicedcider.client.windfx.model.FoliageModels;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import org.embeddedt.modernfix.ModernFixClient;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;
import org.embeddedt.modernfix.duck.IExtendedModelBakery;

public final class FoliageLazyModelWrapping implements ModernFixClientIntegration {
    public static void register() {
        ModernFixClient.CLIENT_INTEGRATIONS.add(new FoliageLazyModelWrapping());
    }

    public static boolean bakesLazily(ModelBakery bakery) {
        return bakery instanceof IExtendedModelBakery;
    }

    @Override
    public BakedModel onBakedModelLoad(ModelResourceLocation location, UnbakedModel unbaked, BakedModel baked, ModelState state, ModelBakery bakery, ModelBakery.TextureGetter textures) {
        if (baked == null || !bakesLazily(bakery)) return baked;
        return FoliageModels.wrapLocation(location, baked);
    }
}
