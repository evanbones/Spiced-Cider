package com.evandev.spicedcider.compat.modernfix;

import com.evandev.spicedcider.client.flowers.FlowerClusterModels;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import org.embeddedt.modernfix.ModernFixClient;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;

public final class FlowerClusterLazyModelWrapping implements ModernFixClientIntegration {
    public static void register() {
        ModernFixClient.CLIENT_INTEGRATIONS.add(new FlowerClusterLazyModelWrapping());
    }

    @Override
    public BakedModel onBakedModelLoad(ModelResourceLocation location, UnbakedModel unbaked, BakedModel baked, ModelState state, ModelBakery bakery, ModelBakery.TextureGetter textures) {
        if (baked == null || !HangingFruitLazyModelWrapping.bakesLazily(bakery)) return baked;
        return FlowerClusterModels.wrap(location, baked);
    }
}
