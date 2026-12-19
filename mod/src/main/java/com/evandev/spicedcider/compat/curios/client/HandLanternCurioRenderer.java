package com.evandev.spicedcider.compat.curios.client;

import com.evandev.spicedcider.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class HandLanternCurioRenderer implements ICurioRenderer {
    private static final float SCALE = 0.5F;

    public static void register() {
        CuriosRendererRegistry.register(ModItems.HAND_LANTERN.get(), HandLanternCurioRenderer::new);
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack,
                                                                         RenderLayerParent<T, M> parent, MultiBufferSource buffer, int light,
                                                                         float limbSwing, float limbSwingAmount, float partialTicks,
                                                                         float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(parent.getModel() instanceof HumanoidModel<?> model)) return;
        LivingEntity entity = slotContext.entity();
        if (entity.isInvisible()) return;
        float side = entity.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        float swing = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount * 0.35F;

        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);
        poseStack.translate(side * 0.3F, 0.72F, -0.06F);
        poseStack.mulPose(Axis.XP.rotation(swing));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0F, -0.25F, 0.0F);
        Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.NONE, false,
                poseStack, buffer, entity.level(), light, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
