package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.projectiles.GrapplingHookEntity;
import com.evandev.spicedcider.interfaces.IPlayerWithGrapplingHook;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin implements IPlayerWithGrapplingHook {
    @Unique
    private static final float FALL_DAMPING = 0.75F;
    @Unique
    private static final double MAX_LOWER_SQR = 256.0;
    @Unique
    private static final double LOWER_SPEED = 0.7;

    @Unique
    @Nullable
    private GrapplingHookEntity spicedcider$grapplingHook;

    @Inject(method = "travel", at = @At("HEAD"))
    private void onTravel(Vec3 travelVector, CallbackInfo ci) {
        Player player = (Player) (Object) this;

        GrapplingHookEntity hook = this.spicedcider$grapplingHook;
        if (hook != null && (hook.isAttached() || hook.getHookedIn() != null)) {
            Vec3 hookPos = hook.position().add(0, 0, 0);
            Vec3 playerPos = player.position();
            boolean hasHookedEntity = hook.getHookedIn() != null;
            if (hasHookedEntity) {
                playerPos = player.getEyePosition();
            }
            Vec3 rope = hookPos.subtract(playerPos);
            Vec3 ropeDirection = rope.normalize().reverse();
            double distanceSqr = rope.lengthSqr();

            if (!hasHookedEntity && player.onGround()) {
                return;
            }

            double travelVectorLengthSqr = travelVector.lengthSqr();
            if (travelVectorLengthSqr > 0.01 && !player.isCrouching() && hookPos.y > playerPos.y()) {
                Vec3 vec3 = travelVector.normalize();
                float yRotSin = Mth.sin(player.getYRot() * ((float) Math.PI / 180F));
                float yRotCos = Mth.cos(player.getYRot() * ((float) Math.PI / 180F));
                Vec3 travelDirectionVector = new Vec3(vec3.x * (double) yRotCos - vec3.z * (double) yRotSin, 0, vec3.z * (double) yRotCos + vec3.x * (double) yRotSin);

                double dot = travelDirectionVector.dot(new Vec3(ropeDirection.reverse().x, 0, ropeDirection.reverse().z));

                if (dot > 0) {
                    if (player.horizontalCollision) {
                        player.setDeltaMovement(new Vec3(player.getDeltaMovement().x, Math.max(player.getDeltaMovement().y, 0.2), player.getDeltaMovement().z));
                    }
                }
            }

            if (hookPos.y < playerPos.y() + 0.5) {
                return;
            }

            boolean swinging = !hasHookedEntity && !hook.isSticky();
            if (swinging) {
                if (player.isCrouching()) {
                    hook.setShouldPull(false);
                } else if (((LivingEntityJumpingAccessor) player).spicedcider$isJumping()) {
                    hook.setShouldPull(true);
                }
            }

            Vec3 velocity = player.getDeltaMovement();
            double targetLength = 1.5F;
            double maxPull = 0.15;
            double stiffness = 0.02D;

            if (hasHookedEntity) {
                Entity entity = hook.getHookedIn();
                targetLength = targetLength * GrapplingHookEntity.getSizeRatio(entity, player);
                maxPull = maxPull * GrapplingHookEntity.getPullingRatio(entity, player, true);
            }

            double targetLengthSqr = targetLength * targetLength;

            if (distanceSqr > targetLengthSqr) {
                // Negate any radial velocity away from the hook
                double elasticity = 1;
                double radialVelocity = Math.max(velocity.dot(ropeDirection), 0);
                Vec3 radialMovement = ropeDirection.scale(radialVelocity * elasticity);
                Vec3 tangentialMovement = velocity.subtract(radialMovement);

                player.setDeltaMovement(tangentialMovement);

                if (swinging && player.isCrouching() && distanceSqr < MAX_LOWER_SQR) {
                    player.setDeltaMovement(player.getDeltaMovement().add(radialMovement.scale(LOWER_SPEED)));
                }
                if (swinging && !hook.shouldPull() && !player.horizontalCollision) {
                    player.setDeltaMovement(player.getDeltaMovement().multiply(1.08, 1.01, 1.08));
                }
                if (!swinging || hook.shouldPull()) {
                    double pullDistance = Math.max(distanceSqr - targetLengthSqr, 0);
                    double pull = Math.min(pullDistance * stiffness, maxPull);
                    player.setDeltaMovement(player.getDeltaMovement().add(ropeDirection.reverse().scale(pull)));
                }

                player.hasImpulse = true;
                if (!hasHookedEntity && !player.level().isClientSide) {
                    player.fallDistance *= FALL_DAMPING;
                }
            }

            if (!player.level().isClientSide && !player.onGround()) {
                player.hurtMarked = false;
            }
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void spicedcider$dropNonFiniteMotion(CompoundTag tag, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (!GrapplingHookEntity.isFinite(player.getDeltaMovement())) {
            player.setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    public @Nullable GrapplingHookEntity spicedcider$getHook() {
        return this.spicedcider$grapplingHook;
    }

    @Override
    public void spicedcider$setHook(@Nullable GrapplingHookEntity hookEntity) {
        this.spicedcider$grapplingHook = hookEntity;
    }
}
