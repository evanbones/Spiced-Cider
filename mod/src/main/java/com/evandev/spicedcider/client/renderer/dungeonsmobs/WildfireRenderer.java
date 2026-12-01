package com.evandev.spicedcider.client.renderer.dungeonsmobs;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.models.dungeonsmobs.WildfireModel;
import com.evandev.spicedcider.entities.dungeonsmobs.Wildfire;
import com.evandev.spicedcider.registry.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WildfireRenderer extends MobRenderer<Wildfire, WildfireModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/wildfire/wildfire.png");
    private static final float SCALE = 1.25F;

    public WildfireRenderer(EntityRendererProvider.Context context) {
        super(context, new WildfireModel(context.bakeLayer(ModModelLayers.WILDFIRE)), 0.7F);
        this.addLayer(new PulsingGlowLayer<>(this, TEXTURE, 0.1F, 1.0F, 0.25F));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(Wildfire entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(Wildfire entity, BlockPos pos) {
        return 15;
    }

    @Override
    protected void scale(Wildfire entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected @Nullable RenderType getRenderType(Wildfire entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(TEXTURE) : null;
        }
        return RenderType.entityTranslucent(TEXTURE);
    }
}
