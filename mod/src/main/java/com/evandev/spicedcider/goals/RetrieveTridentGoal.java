package com.evandev.spicedcider.goals;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.projectile.ThrownTrident;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

public class RetrieveTridentGoal extends Goal {

    private static final double SEARCH_RANGE = 32.0;

    private final Mob mob;
    private final double speedModifier;
    @Nullable
    private ThrownTrident trident;
    private int searchCooldown;
    private int pathCooldown;

    public RetrieveTridentGoal(Mob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.drownedRetrieveTridents, false);
    }

    @Override
    public boolean canUse() {
        if (!enabled() || !mob.getMainHandItem().isEmpty()) return false;
        if (searchCooldown-- > 0) return false;
        searchCooldown = 10;
        trident = findTrident();
        return trident != null;
    }

    @Override
    public boolean canContinueToUse() {
        return trident != null && trident.isAlive() && trident.getOwner() == mob
                && mob.getMainHandItem().isEmpty()
                && mob.distanceToSqr(trident) < SEARCH_RANGE * SEARCH_RANGE * 2.25;
    }

    @Override
    public void start() {
        pathCooldown = 0;
    }

    @Override
    public void stop() {
        trident = null;
        if (mob instanceof Drowned drowned) drowned.setSearchingForLand(false);
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (trident == null) return;
        mob.getLookControl().setLookAt(trident, 30.0F, 30.0F);
        if (mob instanceof Drowned drowned) drowned.setSearchingForLand(mob.isInWater() && (!trident.isInWater() || trident.getY() > mob.getY() + 1.0));
        if (trident.tickCount > 5 && mob.getBoundingBox().inflate(1.0, 0.5, 1.0).intersects(trident.getBoundingBox())) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, trident.getPickupItemStackOrigin().copy());
            mob.take(trident, 1);
            mob.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.0F);
            trident.discard();
            trident = null;
            return;
        }
        if (--pathCooldown <= 0) {
            pathCooldown = 10;
            mob.getNavigation().moveTo(trident.getX(), trident.getY(), trident.getZ(), speedModifier);
        }
    }

    @Nullable
    private ThrownTrident findTrident() {
        return mob.level().getEntitiesOfClass(ThrownTrident.class, mob.getBoundingBox().inflate(SEARCH_RANGE),
                        candidate -> candidate.isAlive() && candidate.getOwner() == mob)
                .stream()
                .min(Comparator.comparingDouble(mob::distanceToSqr))
                .orElse(null);
    }
}
