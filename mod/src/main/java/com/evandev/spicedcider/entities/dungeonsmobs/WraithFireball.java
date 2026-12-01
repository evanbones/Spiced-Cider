package com.evandev.spicedcider.entities.dungeonsmobs;

import com.evandev.spicedcider.compat.dyedflames.DyedFlamesCompat;
import com.evandev.spicedcider.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public class WraithFireball extends AbstractHurtingProjectile {
    private static final float DAMAGE = 10.0F;
    private static final float BURN_SECONDS = 5.0F;

    public WraithFireball(EntityType<? extends WraithFireball> type, Level level) {
        super(type, level);
    }

    public WraithFireball(Level level, LivingEntity shooter, Vec3 movement) {
        super(ModEntityTypes.WRAITH_FIREBALL.get(), shooter, movement, level);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }
        Entity target = result.getEntity();
        if (target.fireImmune() && !(target instanceof Wraith)) {
            return;
        }
        Entity owner = this.getOwner();
        int fireTicks = target.getRemainingFireTicks();
        target.igniteForSeconds(BURN_SECONDS);
        DamageSource source = this.damageSources().source(DamageTypes.FIREBALL, this, owner == null ? this : owner);
        if (!target.hurt(source, DAMAGE)) {
            target.setRemainingFireTicks(fireTicks);
            return;
        }
        DyedFlamesCompat.setFireSource(target, Blocks.SOUL_FIRE);
        if (owner instanceof LivingEntity && this.level() instanceof ServerLevel level) {
            EnchantmentHelper.doPostAttackEffects(level, target, source);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide || !EventHooks.canEntityGrief(this.level(), this.getOwner() == null ? this : this.getOwner())) {
            return;
        }
        BlockPos pos = result.getBlockPos().relative(result.getDirection());
        if (this.level().isEmptyBlock(pos)) {
            BlockState fire = BaseFireBlock.getState(this.level(), pos);
            if (fire.is(Blocks.SOUL_FIRE)) {
                this.level().setBlockAndUpdate(pos, fire);
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SOUL_FIRE_FLAME;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }
}
