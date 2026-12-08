package com.evandev.spicedcider.client.meteor;

import com.evandev.spicedcider.content.entity.MeteorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    private final BlockRenderDispatcher blocks;

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(MeteorEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        BlockState rock = BuiltInRegistries.BLOCK.getOptional(MeteorEntity.METEORITE).orElse(Blocks.MAGMA_BLOCK).defaultBlockState();
        float spin = entity.tickCount + partialTick;
        pose.pushPose();
        pose.translate(0.0, 1.0, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(spin * 9.0F));
        pose.mulPose(Axis.XP.rotationDegrees(spin * 6.0F));
        pose.pushPose();
        pose.scale(1.6F, 1.6F, 1.6F);
        pose.translate(-0.5, -0.5, -0.5);
        blocks.renderSingleBlock(rock, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
        pose.mulPose(Axis.ZP.rotationDegrees(45.0F));
        pose.scale(1.45F, 1.45F, 1.45F);
        pose.translate(-0.5, -0.5, -0.5);
        blocks.renderSingleBlock(Blocks.MAGMA_BLOCK.defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MeteorEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
