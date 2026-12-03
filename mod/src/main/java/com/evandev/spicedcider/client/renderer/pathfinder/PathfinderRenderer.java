package com.evandev.spicedcider.client.renderer.pathfinder;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.models.pathfinder.PathfinderModel;
import com.evandev.spicedcider.entities.pathfinder.PathfinderEntity;
import com.evandev.spicedcider.registry.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class PathfinderRenderer extends MobRenderer<PathfinderEntity, PathfinderModel> {
    private static final ResourceLocation TEXTURE = texture("pathfinder");
    private static final RenderType EYES_OPEN = RenderType.eyes(texture("pathfinder_eyes"));
    private static final RenderType EYES_HALF = RenderType.eyes(texture("pathfinder_eyes_half"));
    private static final RenderType EYES_CLOSED = RenderType.eyes(texture("pathfinder_eyes_closed"));
    private static final int MIN_BLINK_INTERVAL = 60;
    private static final int BLINK_INTERVAL_SPREAD = 80;

    public PathfinderRenderer(EntityRendererProvider.Context context) {
        super(context, new PathfinderModel(context.bakeLayer(ModModelLayers.PATHFINDER)), 0.5F);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, PathfinderEntity entity,
                               float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                this.getParentModel().renderToBuffer(poseStack, buffer.getBuffer(eyes(entity, ageInTicks)), 0xF00000, OverlayTexture.NO_OVERLAY);
            }
        });
    }

    private static RenderType eyes(PathfinderEntity entity, float ageInTicks) {
        int seed = entity.getUUID().hashCode() & Integer.MAX_VALUE;
        int interval = MIN_BLINK_INTERVAL + seed % BLINK_INTERVAL_SPREAD;
        int phase = ((int) ageInTicks + seed) % interval;
        if (phase == 0 || phase == 3) return EYES_HALF;
        if (phase < 3) return EYES_CLOSED;
        return EYES_OPEN;
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/pathfinder/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(PathfinderEntity entity) {
        return TEXTURE;
    }
}
