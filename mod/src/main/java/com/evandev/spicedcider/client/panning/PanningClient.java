package com.evandev.spicedcider.client.panning;

import com.evandev.spicedcider.content.item.PanItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public final class PanningClient {
    public static final EnumProxy<HumanoidModel.ArmPose> PANNING_POSE = new EnumProxy<>(
            HumanoidModel.ArmPose.class, true, (IArmPoseTransformer) PanningClient::poseArms);
    private static final float SWISH = 22.0F;
    private static final float BOB = 0.04F;
    private static final double CYCLES = 3.0;
    private static final float ARM_PITCH = -0.75F;
    private static final float ARM_INWARD = 0.25F;
    private static final float ARM_SWAY = 0.1F;
    private static final float HAND_REACH = 6.6F / 16.0F;

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public boolean applyForgeHandTransform(@NotNull PoseStack pose, @NotNull LocalPlayer player, @NotNull HumanoidArm arm, @NotNull ItemStack stack,
                                               float partialTick, float equipProgress, float swingProgress) {
            if (!isPanning(player, stack)) return false;
            float wave = wave(progress(PanItem.USE_DURATION - player.getUseItemRemainingTicks() + partialTick));
            pose.translate(0.0F, -0.5F, -1.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
            pose.mulPose(Axis.XP.rotationDegrees(30.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(20.0F));
            pose.mulPose(Axis.YP.rotationDegrees(wave * SWISH));
            pose.translate(0.0F, Math.abs(wave) * BOB, 0.0F);
            pose.scale(1.35F, 1.35F, 1.35F);
            return true;
        }

        @Override
        public HumanoidModel.ArmPose getArmPose(@NotNull LivingEntity entity, @NotNull InteractionHand hand, @NotNull ItemStack stack) {
            return isPanning(entity, stack) ? PANNING_POSE.getValue() : HumanoidModel.ArmPose.ITEM;
        }
    };

    private PanningClient() {
    }

    public static boolean isPanning(LivingEntity entity, ItemStack stack) {
        return entity.isUsingItem() && stack.getItem() instanceof PanItem && entity.getItemInHand(entity.getUsedItemHand()) == stack;
    }

    private static float progress(float elapsed) {
        return elapsed / PanItem.USE_DURATION;
    }

    private static float progress(LivingEntity entity) {
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        return progress(PanItem.USE_DURATION - entity.getUseItemRemainingTicks() + partialTick);
    }

    private static float wave(float progress) {
        return (float) Math.sin(progress * Math.PI * 2.0 * CYCLES);
    }

    private static void poseArms(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        float sway = wave(progress(entity)) * ARM_SWAY;
        model.rightArm.xRot = ARM_PITCH;
        model.rightArm.yRot = -ARM_INWARD + sway;
        model.rightArm.zRot = 0.0F;
        model.leftArm.xRot = ARM_PITCH;
        model.leftArm.yRot = ARM_INWARD + sway;
        model.leftArm.zRot = 0.0F;
    }

    public static void transformHeldPan(PoseStack pose, LivingEntity entity) {
        float wave = wave(progress(entity));
        pose.translate(-HAND_REACH * ARM_SWAY * wave, 9.3F / 16.0F, -7.0F / 16.0F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.mulPose(Axis.YP.rotationDegrees(wave * SWISH));
        pose.translate(0.0F, Math.abs(wave) * BOB, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(-75.0F));
        pose.scale(0.5F, 0.5F, 0.5F);
    }
}
