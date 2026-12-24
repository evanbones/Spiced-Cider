package com.evandev.spicedcider.entities.horse;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;

public class HorseTilt {
    private static final float MAX_LEAN = 6.0F;
    private static final float REAR_ANGLE = 45.0F;
    private static final float RIDER_CROUCH = 12.0F;
    private static final double BALANCE_HEIGHT = 0.7;

    public static void tiltHorse(PoseStack poseStack, AbstractHorse horse, float partialTick) {
        HorseGait.Pose pose = HorseGait.of(horse).pose(partialTick);
        if (pose.lean() != 0.0F) poseStack.mulPose(Axis.ZP.rotationDegrees(-pose.lean() * MAX_LEAN));
        if (Math.abs(pose.tilt()) < 0.01F) return;
        double balance = horse.getBbHeight() * BALANCE_HEIGHT;
        poseStack.translate(0.0, balance, 0.0);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tilt()));
        poseStack.translate(0.0, -balance, 0.0);
    }

    public static void tiltSeated(PoseStack poseStack, LivingEntity rider, HitchedVehicle vehicle, float partialTick) {
        float tilt = Mth.lerp(partialTick, vehicle.tiltO, vehicle.tilt);
        if (Math.abs(tilt) > 0.01F) tiltAtSeat(poseStack, rider, 180.0F - Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot()), tilt);
    }

    private static void tiltAtSeat(PoseStack poseStack, LivingEntity rider, float facing, float tilt) {
        double seat = rider.getAttachments().get(EntityAttachment.VEHICLE, 0, 0.0F).y;
        poseStack.translate(0.0, seat, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(facing));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt));
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(0.0, -seat, 0.0);
    }

    public static void tiltRider(PoseStack poseStack, LivingEntity rider, AbstractHorse horse, float partialTick) {
        HorseGait.Pose pose = HorseGait.of(horse).pose(partialTick);
        float rear = horse.getStandAnim(partialTick);
        Vec3 offset = horse.getPosition(partialTick).subtract(rider.getPosition(partialTick));
        float facing = 180.0F - Mth.rotLerp(partialTick, horse.yBodyRotO, horse.yBodyRot);

        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(facing));
        tiltHorse(poseStack, horse, partialTick);
        poseStack.translate(0.0, pose.bodyLift() * (1.0F - rear) * horse.getScale() / 16.0F, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-offset.x, -offset.y, -offset.z);

        if (rear > 0.0F) tiltAtSeat(poseStack, rider, facing, rear * (REAR_ANGLE - RIDER_CROUCH));
    }
}
