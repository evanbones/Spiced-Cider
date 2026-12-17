package com.evandev.spicedcider.client.renderer.lumberjackdwarf;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.models.lumberjackdwarf.LumberjackDwarfModel;
import com.evandev.spicedcider.entities.lumberjackdwarf.LumberjackDwarf;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class LumberjackDwarfEyesLayer extends RenderLayer<LumberjackDwarf, LumberjackDwarfModel> {
    private static final RenderType EYES = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/lumberjack_dwarf/eyes.png"));

    public LumberjackDwarfEyesLayer(RenderLayerParent<LumberjackDwarf, LumberjackDwarfModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LumberjackDwarf golem, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!golem.isInvisible()) {
            getParentModel().renderEyes(poseStack, buffer.getBuffer(EYES));
        }
    }
}
