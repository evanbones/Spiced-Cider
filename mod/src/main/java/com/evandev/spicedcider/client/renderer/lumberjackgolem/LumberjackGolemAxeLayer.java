package com.evandev.spicedcider.client.renderer.lumberjackgolem;

import com.evandev.spicedcider.client.models.lumberjackgolem.LumberjackGolemModel;
import com.evandev.spicedcider.entities.lumberjackgolem.LumberjackGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LumberjackGolemAxeLayer extends RenderLayer<LumberjackGolem, LumberjackGolemModel> {
    private final ItemInHandRenderer itemRenderer;

    public LumberjackGolemAxeLayer(RenderLayerParent<LumberjackGolem, LumberjackGolemModel> parent, ItemInHandRenderer itemRenderer) {
        super(parent);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LumberjackGolem golem, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack = golem.getMainHandItem();
        if (stack.isEmpty()) return;
        poseStack.pushPose();
        getParentModel().translateToHand(poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, 0.125F, -0.4375F);
        itemRenderer.renderItem(golem, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
