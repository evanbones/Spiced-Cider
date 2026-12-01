package com.evandev.spicedcider.entities.dungeonsmobs;

import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class Wildfire extends Monster {
    private static final EntityDataAccessor<Integer> SHIELDS = SynchedEntityData.defineId(Wildfire.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SHIELD_HEALTH = SynchedEntityData.defineId(Wildfire.class, EntityDataSerializers.FLOAT);
    private static final Predicate<Entity> NOT_BLAZE = entity -> entity.isAlive() && !(entity instanceof Blaze) && !(entity instanceof Wildfire);

    public static final byte SHOOT_EVENT = 4;
    public static final byte SUMMON_EVENT = 9;
    public static final byte SHOCKWAVE_EVENT = 11;
    public static final int MAX_SHIELDS = 4;
    public static final int SHOOT_LENGTH = 12;
    private static final int SHOOT_ACTION_POINT = 5;
    public static final int SHOCKWAVE_LENGTH = 27;
    private static final int SHOCKWAVE_ACTION_POINT = 9;
    public static final int SUMMON_LENGTH = 47;
    private static final int SUMMON_ACTION_POINT = 15;
    private static final int SHIELD_REGENERATE_TIME = 150;
    private static final float SHIELD_HEALTH_EACH = 15.0F;
    private static final int MAX_SUMMONED_BLAZES = 3;

    public int shootAnimationTick;
    public int shockwaveAnimationTick;
    public int summonAnimationTick;
    private int soundLoopTick;
    private int regenerateShieldTick;
    private final List<Blaze> summonedBlazes = new ArrayList<>();

    public Wildfire(EntityType<? extends Wildfire> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MAX_HEALTH, 65.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ShockwaveGoal());
        this.goalSelector.addGoal(2, new SummonBlazesGoal());
        this.goalSelector.addGoal(3, new ShootGoal());
        this.goalSelector.addGoal(4, new ApproachTargetGoal(this, 10, 1.2, true));
        this.goalSelector.addGoal(5, new LookAtTargetGoal(this));
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(600));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELDS, MAX_SHIELDS);
        builder.define(SHIELD_HEALTH, SHIELD_HEALTH_EACH * MAX_SHIELDS);
    }

    public int getShields() {
        return Mth.clamp(this.entityData.get(SHIELDS), 0, MAX_SHIELDS);
    }

    private void setShields(int shields) {
        this.entityData.set(SHIELDS, shields);
    }

    private float getShieldHealth() {
        return this.entityData.get(SHIELD_HEALTH);
    }

    private void setShieldHealth(float health) {
        this.entityData.set(SHIELD_HEALTH, health);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Shields", this.getShields());
        tag.putFloat("ShieldHealth", this.getShieldHealth());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Shields")) {
            this.setShields(tag.getInt("Shields"));
            this.setShieldHealth(tag.getFloat("ShieldHealth"));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WILDFIRE_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.getShields() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? SoundEvents.BLAZE_HURT : ModSounds.WILDFIRE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WILDFIRE_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.WILDFIRE_MOVE.get(), 0.15F, 1.0F);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SHOOT_EVENT) {
            this.shootAnimationTick = SHOOT_LENGTH;
        } else if (id == SHOCKWAVE_EVENT) {
            this.shockwaveAnimationTick = SHOCKWAVE_LENGTH;
        } else if (id == SUMMON_EVENT) {
            this.summonAnimationTick = SUMMON_LENGTH;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getShields() <= 0 || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || this.isInvulnerableTo(source)) {
            return super.hurt(source, amount);
        }
        if (this.level().isClientSide) {
            return false;
        }

        if (source.getEntity() instanceof LivingEntity attacker) {
            this.setLastHurtByMob(attacker);
        }

        this.setShieldHealth(this.getShieldHealth() - amount);
        int shields = this.getShields();
        if (this.getShieldHealth() < SHIELD_HEALTH_EACH * (shields - 1) || this.getShieldHealth() <= 0.0F) {
            this.breakShield();
        } else {
            this.playHurtSound(source);
        }
        return false;
    }

    private boolean steepDropBelow() {
        for (int i = 0; i < 8; i++) {
            if (!this.level().getBlockState(this.blockPosition().below(i)).isAir()) {
                return false;
            }
        }
        return !this.level().isClientSide;
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (this.shootAnimationTick > 0) {
            this.shootAnimationTick--;
        }
        if (this.shockwaveAnimationTick > 0) {
            this.shockwaveAnimationTick--;
        }
        if (this.summonAnimationTick > 0) {
            this.summonAnimationTick--;
        }

        if (this.level().isClientSide) {
            return;
        }

        if (this.getShields() < MAX_SHIELDS && this.regenerateShieldTick > 0 && --this.regenerateShieldTick == 0) {
            this.regenerateShield();
        }

        if (this.getShields() > 0 && this.getShieldHealth() <= 0.0F) {
            this.breakShield();
        }

        LivingEntity target = this.getTarget();
        if (target != null && ((!this.onGround() && this.steepDropBelow()) || this.getY() < target.getY() || this.distanceTo(target) > 15)) {
            this.setDeltaMovement(0.0, this.getY() < target.getY() + 5 ? 0.04 : -0.01, 0.0);
            Vec3 toTarget = new Vec3(target.getX() - this.getX(), target.getY() - this.getY(), target.getZ() - this.getZ());
            double length = toTarget.length();
            if (length > 1.0E-4) {
                this.setDeltaMovement(this.getDeltaMovement().add(toTarget.scale(0.2 / length)).scale(0.4));
            }
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), target.getEyeY(), target.getZ()));
        }

        if (++this.soundLoopTick % 100 == 0) {
            this.playSound(ModSounds.WILDFIRE_IDLE_LOOP.get(), 0.5F, 1.0F);
        }
    }

    @Override
    public void aiStep() {
        if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.3, 1.0));
        }

        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
            }
        }

        super.aiStep();
    }

    private void breakShield() {
        this.regenerateShieldTick = SHIELD_REGENERATE_TIME;
        this.setShields(this.getShields() - 1);
        this.playSound(ModSounds.WILDFIRE_SHIELD_BREAK.get(), 1.0F, 1.0F);
    }

    private void regenerateShield() {
        this.setShields(this.getShields() + 1);
        this.setShieldHealth(this.getShieldHealth() + SHIELD_HEALTH_EACH);
        this.playSound(ModSounds.WILDFIRE_SHOOT.get(), 1.0F, 1.0F);
        this.regenerateShieldTick = SHIELD_REGENERATE_TIME;
    }

    private void shockwave() {
        if (!this.isAlive()) {
            return;
        }
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0), NOT_BLAZE)) {
            entity.hurt(this.damageSources().mobAttack(this), 7.0F);
            entity.igniteForSeconds(3.0F);
            double dx = entity.getX() - this.getX();
            double dz = entity.getZ() - this.getZ();
            double distanceSqr = Math.max(dx * dx + dz * dz, 0.001);
            entity.push(dx / distanceSqr * 3.0, 0.2, dz / distanceSqr * 3.0);
        }
    }

    private boolean canSee(Vec3 from, Entity target) {
        Vec3 to = target.getEyePosition();
        if (to.distanceToSqr(from) > 128.0 * 128.0) {
            return false;
        }
        return this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    private boolean goodSummonSpot(BlockPos pos, LivingEntity target) {
        AABB box = EntityType.BLAZE.getDimensions().makeBoundingBox(Vec3.atBottomCenterOf(pos));
        return this.level().noCollision(box) && this.canSee(Vec3.atBottomCenterOf(pos).add(0.0, EntityType.BLAZE.getDimensions().eyeHeight(), 0.0), target);
    }

    private void summonBlaze(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int range = 5;
        int closeRange = 2;
        BlockPos pos = this.blockPosition().offset(-range + this.random.nextInt(range * 2 + 1), 0, -range + this.random.nextInt(range * 2 + 1));
        if (!this.goodSummonSpot(pos, target)) {
            pos = this.blockPosition().offset(-closeRange + this.random.nextInt(closeRange * 2 + 1), 0, -closeRange + this.random.nextInt(closeRange * 2 + 1));
        }
        if (!this.goodSummonSpot(pos, target)) {
            pos = this.blockPosition();
        }

        Blaze blaze = EntityType.BLAZE.create(level);
        if (blaze == null) {
            return;
        }
        blaze.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.random.nextInt(360), 0.0F);
        moveToGround(blaze);
        blaze.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
        blaze.setTarget(target);
        if (this.getTeam() != null) {
            level.getScoreboard().addPlayerToTeam(blaze.getScoreboardName(), level.getScoreboard().getPlayerTeam(this.getTeam().getName()));
        }
        level.addFreshEntityWithPassengers(blaze);
        this.summonedBlazes.add(blaze);
        level.sendParticles(ParticleTypes.FLAME, blaze.getX(), blaze.getY() + 0.9, blaze.getZ(), 30, 0.4, 0.8, 0.4, 0.05);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, blaze.getX(), blaze.getY() + 0.5, blaze.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        blaze.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 0.8F);
    }

    private static void moveToGround(Entity entity) {
        Level level = entity.level();
        BlockPos pos = entity.blockPosition();
        for (int i = 0; i < 8; i++) {
            BlockPos below = pos.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                BlockState state = level.getBlockState(pos);
                VoxelShape shape = state.getCollisionShape(level, pos);
                entity.setPos(entity.getX(), pos.getY() + (shape.isEmpty() ? 0.0 : shape.max(Direction.Axis.Y)), entity.getZ());
                return;
            }
            pos = below;
        }
    }

    private int livingSummons() {
        this.summonedBlazes.removeIf(blaze -> !blaze.isAlive());
        return this.summonedBlazes.size();
    }

    private abstract class ActionGoal extends Goal {
        @Nullable
        protected LivingEntity target;

        ActionGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        }

        protected abstract int animationTick();

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && this.animationTick() > 0;
        }

        @Override
        public void tick() {
            this.target = Wildfire.this.getTarget();
            if (this.target != null) {
                Wildfire.this.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
                this.act(this.target);
            }
        }

        protected abstract void act(LivingEntity target);
    }

    private class SummonBlazesGoal extends ActionGoal {
        @Override
        protected int animationTick() {
            return Wildfire.this.summonAnimationTick;
        }

        @Override
        public boolean canUse() {
            this.target = Wildfire.this.getTarget();
            int summons = Wildfire.this.livingSummons();
            return this.target != null && summons < MAX_SUMMONED_BLAZES && Wildfire.this.random.nextInt(80 * (summons + 1)) == 0
                    && Wildfire.this.hasLineOfSight(this.target) && this.animationTick() <= 0;
        }

        @Override
        public void start() {
            Wildfire.this.playSound(ModSounds.WILDFIRE_MOVE.get(), 1.0F, Wildfire.this.getVoicePitch());
            Wildfire.this.summonAnimationTick = SUMMON_LENGTH;
            Wildfire.this.level().broadcastEntityEvent(Wildfire.this, SUMMON_EVENT);
        }

        @Override
        protected void act(LivingEntity target) {
            if (this.animationTick() == SUMMON_ACTION_POINT) {
                Wildfire.this.summonBlaze(target);
            }
        }
    }

    private class ShockwaveGoal extends ActionGoal {
        @Override
        protected int animationTick() {
            return Wildfire.this.shockwaveAnimationTick;
        }

        @Override
        public boolean canUse() {
            this.target = Wildfire.this.getTarget();
            return this.target != null && Wildfire.this.onGround() && Wildfire.this.random.nextInt(20) == 0
                    && Wildfire.this.distanceTo(this.target) < 4 && Wildfire.this.hasLineOfSight(this.target) && this.animationTick() <= 0;
        }

        @Override
        public void start() {
            Wildfire.this.playSound(ModSounds.WILDFIRE_SHOCKWAVE.get(), 1.0F, Wildfire.this.getVoicePitch());
            Wildfire.this.shockwaveAnimationTick = SHOCKWAVE_LENGTH;
            Wildfire.this.level().broadcastEntityEvent(Wildfire.this, SHOCKWAVE_EVENT);
        }

        @Override
        protected void act(LivingEntity target) {
            if (this.animationTick() == SHOCKWAVE_ACTION_POINT) {
                Wildfire.this.shockwave();
            }
        }
    }

    private class ShootGoal extends ActionGoal {
        @Override
        protected int animationTick() {
            return Wildfire.this.shootAnimationTick;
        }

        @Override
        public boolean canUse() {
            this.target = Wildfire.this.getTarget();
            if (this.target == null || Wildfire.this.random.nextInt(15) != 0 || this.animationTick() > 0) {
                return false;
            }
            float distance = Wildfire.this.distanceTo(this.target);
            return distance > 4 && distance < 13 && Wildfire.this.hasLineOfSight(this.target);
        }

        @Override
        public void start() {
            Wildfire.this.shootAnimationTick = SHOOT_LENGTH;
            Wildfire.this.level().broadcastEntityEvent(Wildfire.this, SHOOT_EVENT);
        }

        @Override
        protected void act(LivingEntity target) {
            if (this.animationTick() == SHOOT_ACTION_POINT) {
                Vec3 direction = new Vec3(target.getX() - Wildfire.this.getX(), target.getY(0.5) - Wildfire.this.getY(0.75), target.getZ() - Wildfire.this.getZ());
                SmallFireball fireball = new SmallFireball(Wildfire.this.level(), Wildfire.this, direction);
                fireball.setPos(fireball.getX(), Wildfire.this.getY(0.5) + 0.5, fireball.getZ());
                Wildfire.this.level().addFreshEntity(fireball);
                Wildfire.this.playSound(ModSounds.WILDFIRE_SHOOT.get(), 1.0F, 1.0F);
            }
        }
    }
}
