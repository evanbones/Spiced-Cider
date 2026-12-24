package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.horse.HorseGait;
import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.evandev.spicedcider.entities.horse.HorseMotionHolder;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleHitch;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public class AbstractHorseRidingMixin implements HorseMotionHolder {
    @Shadow
    protected boolean getFlag(int flag) {
        throw new AssertionError();
    }

    @Unique
    private final HorseMotion spicedcider$motion = new HorseMotion();
    @Unique
    private final HorseGait spicedcider$gait = new HorseGait();

    @Override
    public HorseMotion spicedcider$motion() {
        return spicedcider$motion;
    }

    @Override
    public HorseGait spicedcider$gait() {
        return spicedcider$gait;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void spicedcider$tickGait(CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!horse.level().isClientSide || horse.isControlledByLocalInstance()) spicedcider$tickRear(horse);
        if (horse.level().isClientSide) spicedcider$gait.tick(horse);
    }

    @Unique
    private void spicedcider$tickRear(AbstractHorse horse) {
        boolean before = spicedcider$motion.isRearing();
        Player rider = HorseMotion.isRealistic(horse) && horse.getControllingPassenger() instanceof Player player ? player : null;
        spicedcider$motion.tickRear(horse, rider);
        boolean rearing = spicedcider$motion.isRearing();
        if (rearing == before || horse.level().isClientSide) return;
        horse.setStanding(rearing);
        SoundEvent sound = horse.getAmbientStandSound();
        if (rearing && sound != null) horse.playSound(sound);
    }

    @ModifyReturnValue(method = "isStanding", at = @At("RETURN"))
    private boolean spicedcider$rearOnlyWhenAsked(boolean standing) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.isRealistic(horse) || !(horse.getControllingPassenger() instanceof Player rider)) return standing;
        return horse.level().isClientSide && !rider.isLocalPlayer() ? getFlag(32) : spicedcider$motion.isRearing();
    }

    @WrapMethod(method = "standIfPossible")
    private void spicedcider$jumpWithoutRearing(Operation<Void> original) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.isRealistic(horse) || !(horse.getControllingPassenger() instanceof Player)) original.call();
    }

    @WrapOperation(method = "getPassengerAttachmentPoint", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 spicedcider$keepSeatOnBack(Vec3 seat, Vec3 shift, Operation<Vec3> original) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.isRealistic(horse)) return original.call(seat, shift);
        return original.call(seat, HorseMotion.rearedSeatShift(seat.y, horse.getStandAnim(1.0F)).yRot(-horse.getYRot() * Mth.DEG_TO_RAD));
    }

    @WrapOperation(method = "tickRidden", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;getRiddenRotation(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/phys/Vec2;"))
    private Vec2 spicedcider$turnGradually(AbstractHorse horse, LivingEntity rider, Operation<Vec2> original) {
        Vec2 wanted = original.call(horse, rider);
        if (!HorseMotion.isRealistic(horse)) return wanted;
        if (!horse.isControlledByLocalInstance()) return new Vec2(0.0F, horse.getYRot());
        return new Vec2(0.0F, spicedcider$motion.steer(horse.getYRot(), rider.xxa, rider.zza, rider.isSprinting()));
    }

    @ModifyReturnValue(method = "getRiddenInput", at = @At("RETURN"))
    private Vec3 spicedcider$moveWhereFacing(Vec3 input, Player rider) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (input.equals(Vec3.ZERO) || !HorseMotion.isRealistic(horse)) return input;
        return new Vec3(0.0, 0.0, HorseMotion.thrust(rider.zza));
    }

    @ModifyReturnValue(method = "getRiddenSpeed", at = @At("RETURN"))
    private float spicedcider$pace(float speed) {
        return HorseMotion.isRealistic((AbstractHorse) (Object) this) ? speed * spicedcider$motion.pace() : speed;
    }

    @WrapMethod(method = "doPlayerRide")
    private void spicedcider$faceForwardWhenMounted(Player player, Operation<Void> original) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (HorseMotion.isRealistic(horse)) {
            spicedcider$motion.stop();
            player.setYRot(horse.getYRot());
        }
        original.call(player);
    }

    @Inject(method = "positionRider", at = @At("TAIL"))
    private void spicedcider$carryRiderView(Entity passenger, Entity.MoveFunction callback, CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.isRealistic(horse)) return;
        float turned = passenger == horse.getControllingPassenger() ? spicedcider$motion.takeCarriedTurn() : 0.0F;
        HorseMotion.carryView(passenger, turned, horse.yBodyRot);
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;isVehicle()Z"))
    private boolean spicedcider$drivenHorsesDoNotGraze(boolean ridden) {
        if (ridden) return true;
        HitchedVehicle vehicle = VehicleHitch.vehicleOf((AbstractHorse) (Object) this);
        return vehicle != null && vehicle.hasDriver();
    }

    @ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;isVehicle()Z"))
    private boolean spicedcider$gallopSoundOnlyAtGallop(boolean ridden) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!ridden || !HorseMotion.isRealistic(horse)) return ridden;
        return horse.getControllingPassenger() instanceof Player rider && rider.isSprinting();
    }
}
