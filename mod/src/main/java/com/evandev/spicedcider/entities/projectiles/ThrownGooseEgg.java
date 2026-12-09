package com.evandev.spicedcider.entities.projectiles;

import com.evandev.spicedcider.compat.nomansland.Geese;
import com.evandev.spicedcider.registry.ModEntityTypes;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownGooseEgg extends ThrowableItemProjectile {
    private static final EntityDimensions ZERO_SIZED_DIMENSIONS = EntityDimensions.fixed(0.0F, 0.0F);

    public ThrownGooseEgg(EntityType<? extends ThrownGooseEgg> type, Level level) {
        super(type, level);
    }

    public ThrownGooseEgg(Level level, LivingEntity shooter) {
        super(ModEntityTypes.GOOSE_EGG.get(), shooter, level);
    }

    public ThrownGooseEgg(Level level, double x, double y, double z) {
        super(ModEntityTypes.GOOSE_EGG.get(), x, y, z, level);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 3) return;
        for (int i = 0; i < 8; i++) {
            level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, getItem()), getX(), getY(), getZ(),
                    (random.nextFloat() - 0.5) * 0.08, (random.nextFloat() - 0.5) * 0.08, (random.nextFloat() - 0.5) * 0.08);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(damageSources().thrown(this, getOwner()), 0.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;
        EntityType<?> goose = Geese.type();
        if (goose != null && random.nextInt(8) == 0) {
            int count = random.nextInt(32) == 0 ? 4 : 1;
            for (int i = 0; i < count; i++) {
                Entity baby = goose.create(level());
                if (baby == null) break;
                if (baby instanceof AgeableMob ageable) ageable.setAge(-24000);
                baby.moveTo(getX(), getY(), getZ(), getYRot(), 0.0F);
                if (!baby.fudgePositionAfterSizeChange(ZERO_SIZED_DIMENSIONS)) break;
                level().addFreshEntity(baby);
            }
        }
        level().broadcastEntityEvent(this, (byte) 3);
        discard();
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.GOOSE_EGG.get();
    }
}
