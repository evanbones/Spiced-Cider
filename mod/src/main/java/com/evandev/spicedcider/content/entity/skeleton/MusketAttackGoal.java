package com.evandev.spicedcider.content.entity.skeleton;

import com.evandev.spicedcider.content.item.musket.MusketItem;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class MusketAttackGoal extends Goal {
    private static final float DAMAGE_SCALE = 0.5F;
    private static final double RANGE_SQR = 24.0 * 24.0;
    private static final double APPROACH_SQR = 12.0 * 12.0;
    private static final int AIM_TICKS = 20;
    private static final int COOLDOWN_TICKS = 20;
    private final Mob mob;
    private int aimTicks;
    private int cooldown;

    public MusketAttackGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean holdingMusket() {
        return this.mob.getMainHandItem().getItem() instanceof MusketItem;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && holdingMusket();
    }

    @Override
    public void start() {
        this.mob.setAggressive(true);
        this.aimTicks = 0;
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.aimTicks = 0;
        if (this.mob.isUsingItem()) this.mob.stopUsingItem();
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;
        ItemStack gun = this.mob.getMainHandItem();
        double distance = this.mob.distanceToSqr(target);
        boolean canSee = this.mob.getSensing().hasLineOfSight(target);
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.cooldown > 0) this.cooldown--;

        if (!MusketItem.isLoaded(gun)) {
            this.aimTicks = 0;
            move(target, distance > APPROACH_SQR || !canSee);
            if (this.cooldown > 0 || !MusketItem.canUse(this.mob)) return;
            if (!this.mob.isUsingItem()) {
                MusketItem.setLoadingStage(gun, 1);
                this.mob.startUsingItem(InteractionHand.MAIN_HAND);
            }
            return;
        }
        if (this.mob.isUsingItem()) this.mob.releaseUsingItem();

        if (!canSee || distance > RANGE_SQR) {
            this.aimTicks = 0;
            move(target, true);
            return;
        }
        move(target, false);
        if (++this.aimTicks < AIM_TICKS || !MusketItem.canUse(this.mob)) return;
        shoot(target, gun);
    }

    private void move(LivingEntity target, boolean approach) {
        if (approach) this.mob.getNavigation().moveTo(target, 1.0);
        else this.mob.getNavigation().stop();
    }

    private void shoot(LivingEntity target, ItemStack gun) {
        if (!(this.mob.level() instanceof ServerLevel level)) return;
        Vec3 from = new Vec3(this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
        Vec3 direction = new Vec3(target.getX(), target.getY(0.6), target.getZ()).subtract(from).normalize();
        float spread = 4.0F - level.getDifficulty().getId();
        MusketItem.fire(level, this.mob, gun, direction, spread, DAMAGE_SCALE);
        level.playSound(null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), ModSounds.MUSKET_FIRE.get(), this.mob.getSoundSource(), 3.5F, 1.0F);
        gun.remove(ModDataComponents.MUSKET_AMMO.get());
        this.aimTicks = 0;
        this.cooldown = COOLDOWN_TICKS;
    }
}
