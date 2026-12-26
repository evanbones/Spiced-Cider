package com.evandev.spicedcider.compat.amendments;

import net.mehvahdjukaar.amendments.common.entity.FireballExplosion;
import net.mehvahdjukaar.amendments.common.entity.MediumFireball;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class HandcannonCharge extends MediumFireball {
    private static final float RADIUS = 2.0F;
    private static final float MAX_DAMAGE = 18.0F;
    private static final float KNOCKBACK = 1.2F;
    private static final ExplosionDamageCalculator CALCULATOR = new ExplosionDamageCalculator() {
        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return KNOCKBACK;
        }
    };

    public HandcannonCharge(Level level, LivingEntity shooter) {
        super(level, shooter);
    }

    @Override
    protected void onHit(HitResult result) {
        if (level().isClientSide) return;
        if (result instanceof EntityHitResult entityHit) onHitEntity(entityHit);
        if (!amendments$isExtinguished()) explode();
        discard();
    }

    private void explode() {
        FireballExplosion.ExtraSettings settings = new FireballExplosion.ExtraSettings();
        settings.hasKnockback = true;
        settings.maxDamage = MAX_DAMAGE;
        settings.soundVolume = 2.0F;
        Entity owner = getOwner();
        boolean breaks = !(owner instanceof Player player) || player.mayBuild();
        FireballExplosion explosion = FireballExplosion.explodeServer(level(), this, null, CALCULATOR, getX(), getY(), getZ(), RADIUS, false,
                breaks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE, settings);
        if (owner instanceof ServerPlayer player && explosion.getHitPlayers().containsKey(player)) player.setIgnoreFallDamageFromCurrentImpulse(true);
    }
}
