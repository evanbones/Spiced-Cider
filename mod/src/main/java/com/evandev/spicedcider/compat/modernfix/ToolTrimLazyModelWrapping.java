package com.evandev.spicedcider.compat.modernfix;

import com.evandev.spicedcider.client.tooltrims.ToolTrimModels;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import org.embeddedt.modernfix.ModernFixClient;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;
import org.embeddedt.modernfix.duck.IExtendedModelBakery;

public final class ToolTrimLazyModelWrapping implements ModernFixClientIntegration {
    public static void register() {
        ModernFixClient.CLIENT_INTEGRATIONS.add(new ToolTrimLazyModelWrapping());
    }

    public static boolean bakesLazily(ModelBakery bakery) {
        return bakery instanceof IExtendedModelBakery;
    }

    @Override
    public BakedModel onBakedModelLoad(ModelResourceLocation location, UnbakedModel unbaked, BakedModel baked, ModelState state, ModelBakery bakery, ModelBakery.TextureGetter textures) {
        if (baked == null || !bakesLazily(bakery)) return baked;
        return ToolTrimModels.wrapLazily(location, baked);
    }
}
