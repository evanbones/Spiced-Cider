package com.evandev.spicedcider.entities.dungeonsmobs;

import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class Wraith extends Monster {
    public static final byte TELEPORT_EVENT = 4;
    public static final byte FIREBALL_EVENT = 11;
    public static final int FIREBALL_LENGTH = 40;
    private static final int FIREBALL_ACTION_POINT = 20;
    public static final int TELEPORT_LENGTH = 40;
    private static final int TELEPORT_ACTION_POINT = 18;

    public int fireballAnimationTick;
    public int teleportAnimationTick;

    public Wraith(EntityType<? extends Wraith> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.FOLLOW_RANGE, 25.0)
                .add(Attributes.MAX_HEALTH, 14.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RestrictSunGoal(this));
        this.goalSelector.addGoal(2, new FleeSunGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TeleportGoal());
        this.goalSelector.addGoal(4, new FireballGoal());
        this.goalSelector.addGoal(5, new ApproachTargetGoal(this, 8, 1.2, true));
        this.goalSelector.addGoal(6, new LookAtTargetGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR).setUnseenMemoryTicks(300));
    }

    public boolean isSpellcasting() {
        return this.fireballAnimationTick > 0;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == TELEPORT_EVENT) {
            this.teleportAnimationTick = TELEPORT_LENGTH;
        } else if (id == FIREBALL_EVENT) {
            this.fireballAnimationTick = FIREBALL_LENGTH;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (super.isAlliedTo(entity)) {
            return true;
        }
        return entity instanceof LivingEntity living && living.getType().is(EntityTypeTags.UNDEAD)
                && this.getTeam() == null && entity.getTeam() == null;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (this.fireballAnimationTick > 0) {
            this.fireballAnimationTick--;
            if (this.level().isClientSide && this.tickCount % 2 == 0) {
                Vec3 forward = Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.7);
                Vec3 side = Vec3.directionFromRotation(0.0F, this.yBodyRot + 90.0F).scale(0.35);
                for (int hand = -1; hand <= 1; hand += 2) {
                    Vec3 pos = this.position().add(forward).add(side.scale(hand)).add(0.0, 1.4, 0.0);
                    this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y, pos.z,
                            this.random.nextGaussian() * 0.01, this.random.nextGaussian() * 0.01, this.random.nextGaussian() * 0.01);
                }
            }
        }
        if (this.teleportAnimationTick > 0) {
            this.teleportAnimationTick--;
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(1.0), this.getY(), this.getRandomZ(1.0),
                    this.random.nextGaussian() * 0.01, 0.1, this.random.nextGaussian() * 0.01);
        }
    }

    @Override
    public void aiStep() {
        if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.75, 1.0));
        }

        if (this.isAlive() && this.isSunBurnTick()) {
            ItemStack helmet = this.getItemBySlot(EquipmentSlot.HEAD);
            if (helmet.isEmpty()) {
                this.igniteForSeconds(8.0F);
            } else if (helmet.isDamageableItem()) {
                helmet.setDamageValue(helmet.getDamageValue() + this.random.nextInt(2));
                if (helmet.getDamageValue() >= helmet.getMaxDamage()) {
                    this.onEquippedItemBroken(helmet.getItem(), EquipmentSlot.HEAD);
                    this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                }
            }
        }

        super.aiStep();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WRAITH_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.WRAITH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WRAITH_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.WRAITH_FLY.get(), 0.5F, 1.0F);
    }

    private void shootFireballs(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.5) - this.getY(0.5);
        double dz = target.getZ() - this.getZ();
        double spread = Math.sqrt(Math.sqrt(this.distanceToSqr(target))) * 0.5;
        for (int i = 0; i < 3; i++) {
            Vec3 movement = new Vec3(dx + this.random.nextGaussian() * spread, dy, dz + this.random.nextGaussian() * spread);
            WraithFireball fireball = new WraithFireball(this.level(), this, movement.normalize());
            fireball.setPos(fireball.getX(), this.getY(0.5) + 0.5, fireball.getZ());
            this.level().addFreshEntity(fireball);
        }
        if (!this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, this.getSoundSource(), 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
        }
    }

    private boolean teleport(double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
        while (pos.getY() > this.level().getMinBuildHeight() && !this.level().getBlockState(pos).blocksMotion()) {
            pos.move(Direction.DOWN);
        }

        BlockState state = this.level().getBlockState(pos);
        if (!state.blocksMotion() || state.getFluidState().is(FluidTags.WATER)) {
            return false;
        }

        EntityTeleportEvent.EnderEntity event = EventHooks.onEnderTeleport(this, x, y, z);
        if (event.isCanceled()) {
            return false;
        }

        Vec3 from = this.position();
        boolean teleported = this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true);
        if (teleported) {
            this.level().gameEvent(GameEvent.TELEPORT, from, GameEvent.Context.of(this));
            if (!this.isSilent()) {
                this.level().playSound(null, this.xo, this.yo, this.zo, ModSounds.WRAITH_TELEPORT.get(), this.getSoundSource(), 1.0F, 1.0F);
                this.playSound(ModSounds.WRAITH_TELEPORT.get(), 1.0F, 1.0F);
            }
        }
        return teleported;
    }

    private class TeleportGoal extends Goal {
        private static final int TELEPORT_AWAY_RANGE = 20;
        private static final int TELEPORT_TO_RANGE = 10;
        private static final int TARGET_TOO_FAR = 16;
        private static final int TARGET_TOO_CLOSE = 4;
        @Nullable
        private LivingEntity target;

        TeleportGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            this.target = Wraith.this.getTarget();
            if (this.target == null || Wraith.this.teleportAnimationTick > 0) {
                return false;
            }
            float distance = Wraith.this.distanceTo(this.target);
            return (distance <= TARGET_TOO_CLOSE || distance >= TARGET_TOO_FAR) && Wraith.this.hasLineOfSight(this.target);
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && Wraith.this.teleportAnimationTick > 0;
        }

        @Override
        public void start() {
            Wraith.this.playSound(ModSounds.WRAITH_IDLE.get(), 1.0F, Wraith.this.getVoicePitch());
            Wraith.this.teleportAnimationTick = TELEPORT_LENGTH;
            Wraith.this.level().broadcastEntityEvent(Wraith.this, TELEPORT_EVENT);
        }

        @Override
        public void tick() {
            this.target = Wraith.this.getTarget();
            if (this.target == null) {
                return;
            }
            Wraith.this.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
            if (Wraith.this.teleportAnimationTick == TELEPORT_ACTION_POINT) {
                int range = Wraith.this.distanceTo(this.target) >= TARGET_TOO_FAR ? TELEPORT_TO_RANGE : TELEPORT_AWAY_RANGE;
                for (int i = 0; i < 10; i++) {
                    if (Wraith.this.teleport(
                            this.target.getX() - range + Wraith.this.random.nextInt(range * 2),
                            this.target.getY(),
                            this.target.getZ() - range + Wraith.this.random.nextInt(range * 2))) {
                        break;
                    }
                }
            }
        }
    }

    private class FireballGoal extends Goal {
        @Nullable
        private LivingEntity target;
        private int nextUseTime;

        FireballGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            this.target = Wraith.this.getTarget();
            return this.target != null && Wraith.this.tickCount >= this.nextUseTime && Wraith.this.fireballAnimationTick <= 0
                    && Wraith.this.distanceTo(this.target) <= 14 && Wraith.this.hasLineOfSight(this.target);
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && Wraith.this.fireballAnimationTick > 0;
        }

        @Override
        public void start() {
            Wraith.this.playSound(ModSounds.WRAITH_ATTACK.get(), 1.0F, Wraith.this.getVoicePitch());
            Wraith.this.fireballAnimationTick = FIREBALL_LENGTH;
            Wraith.this.level().broadcastEntityEvent(Wraith.this, FIREBALL_EVENT);
        }

        @Override
        public void tick() {
            this.target = Wraith.this.getTarget();
            Wraith.this.getNavigation().stop();
            if (this.target == null) {
                return;
            }
            Wraith.this.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
            if (Wraith.this.fireballAnimationTick == FIREBALL_ACTION_POINT) {
                Wraith.this.shootFireballs(this.target);
            }
        }

        @Override
        public void stop() {
            this.nextUseTime = Wraith.this.tickCount + 60 + Wraith.this.random.nextInt(60);
        }
    }
}
