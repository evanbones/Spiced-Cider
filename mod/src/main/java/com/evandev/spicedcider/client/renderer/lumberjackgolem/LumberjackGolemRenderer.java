package com.evandev.spicedcider.client.renderer.lumberjackgolem;

import com.evandev.spicedcider.client.models.lumberjackgolem.LumberjackGolemModel;
import com.evandev.spicedcider.entities.lumberjackgolem.LumberjackGolem;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public class LumberjackGolemRenderer extends MobRenderer<LumberjackGolem, LumberjackGolemModel> {

    public LumberjackGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new LumberjackGolemModel(), 0.5F);
        this.addLayer(new LumberjackGolemAxeLayer(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(LumberjackGolem golem) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
