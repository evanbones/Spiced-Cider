package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.horse.HorseGait;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HorseModel.class)
public class HorseModelGaitMixin {
    @Shadow
    @Final
    protected ModelPart body;
    @Shadow
    @Final
    protected ModelPart headParts;
    @Shadow
    @Final
    private ModelPart rightHindLeg;
    @Shadow
    @Final
    private ModelPart leftHindLeg;
    @Shadow
    @Final
    private ModelPart rightFrontLeg;
    @Shadow
    @Final
    private ModelPart leftFrontLeg;
    @Shadow
    @Final
    private ModelPart rightHindBabyLeg;
    @Shadow
    @Final
    private ModelPart leftHindBabyLeg;
    @Shadow
    @Final
    private ModelPart rightFrontBabyLeg;
    @Shadow
    @Final
    private ModelPart leftFrontBabyLeg;
    @Shadow
    @Final
    private ModelPart tail;
    @Unique
    private float spicedcider$bodyLift;
    @Unique
    private float spicedcider$hindLegY;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$rememberHindLegs(ModelPart root, CallbackInfo ci) {
        spicedcider$hindLegY = leftHindLeg.y;
    }

    @ModifyVariable(method = "prepareMobModel(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;FFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float spicedcider$dropVanillaSwing(float limbSwingAmount, AbstractHorse horse) {
        return HorseGait.isEnabled(horse) ? 0.0F : limbSwingAmount;
    }

    @Inject(method = "prepareMobModel(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;FFF)V", at = @At("TAIL"))
    private void spicedcider$poseGait(AbstractHorse horse, float limbSwing, float limbSwingAmount, float partialTick, CallbackInfo ci) {
        boolean enabled = HorseGait.isEnabled(horse) && horse.isAlive();
        HorseGait.Pose pose = enabled ? HorseGait.of(horse).pose(partialTick) : null;
        float weight = enabled ? 1.0F - horse.getStandAnim(partialTick) : 0.0F;
        float lift = enabled ? pose.bodyLift() * weight : 0.0F;
        float pitch = enabled ? pose.bodyPitch() * weight : 0.0F;
        float frontLift = lift - Math.min(0.0F, 15.0F * pitch);

        leftHindLeg.y = spicedcider$hindLegY;
        rightHindLeg.y = spicedcider$hindLegY;
        leftHindBabyLeg.y = spicedcider$hindLegY;
        rightHindBabyLeg.y = spicedcider$hindLegY;
        spicedcider$poseLeg(leftHindLeg, leftHindBabyLeg, pose, HorseGait.LEFT_HIND, weight, lift);
        spicedcider$poseLeg(rightHindLeg, rightHindBabyLeg, pose, HorseGait.RIGHT_HIND, weight, lift);
        spicedcider$poseLeg(leftFrontLeg, leftFrontBabyLeg, pose, HorseGait.LEFT_FRONT, weight, frontLift);
        spicedcider$poseLeg(rightFrontLeg, rightFrontBabyLeg, pose, HorseGait.RIGHT_FRONT, weight, frontLift);
        spicedcider$bodyLift = lift;
        if (!enabled) return;

        float neck = weight * (1.0F - horse.getEatAnim(partialTick));
        body.xRot += pitch;
        headParts.y += 17.0F * pitch - lift;
        headParts.xRot += pose.neckPitch() * neck;
        headParts.yRot += pose.neckYaw() * neck;
        float stream = pose.tailStream();
        tail.xRot += stream * 0.75F;
        tail.y += stream;
        tail.z += stream * 2.0F;
        tail.yRot += pose.tailSway();
    }

    @Unique
    private static void spicedcider$poseLeg(ModelPart leg, ModelPart babyLeg, HorseGait.Pose pose, int index, float weight, float lift) {
        leg.zRot = pose == null ? 0.0F : pose.legSpread(index) * weight;
        babyLeg.zRot = leg.zRot;
        if (pose == null) return;
        leg.xRot += pose.legSwing(index) * weight;
        leg.y -= pose.legLift(index) * weight + lift;
        babyLeg.xRot = leg.xRot;
        babyLeg.y = leg.y;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;FFFFF)V", at = @At("TAIL"))
    private void spicedcider$liftBody(AbstractHorse horse, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, CallbackInfo ci) {
        body.y -= spicedcider$bodyLift;
    }
}
