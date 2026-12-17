package com.evandev.spicedcider.client.renderer.lumberjackdwarf;

import com.evandev.spicedcider.client.models.lumberjackdwarf.LumberjackDwarfModel;
import com.evandev.spicedcider.entities.lumberjackdwarf.LumberjackDwarf;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public class LumberjackDwarfRenderer extends MobRenderer<LumberjackDwarf, LumberjackDwarfModel> {

    public LumberjackDwarfRenderer(EntityRendererProvider.Context context) {
        super(context, new LumberjackDwarfModel(), 0.6F);
        this.addLayer(new LumberjackDwarfEyesLayer(this));
        this.addLayer(new LumberjackDwarfAxeLayer(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(LumberjackDwarf dwarf) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    protected void setupRotations(LumberjackDwarf dwarf, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        super.setupRotations(dwarf, poseStack, bob, yBodyRot, partialTick, scale);
        if (dwarf.walkAnimation.speed() >= 0.01F) {
            float step = dwarf.walkAnimation.position(partialTick) + 6.0F;
            float fade = Math.min(1.0F, dwarf.walkAnimation.speed(partialTick) * 5.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(fade * 6.5F * (Math.abs(step % 13.0F - 6.5F) - 3.25F) / 3.25F));
        }
    }
}
