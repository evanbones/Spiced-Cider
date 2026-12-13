package com.evandev.spicedcider.content.item.musket;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModEntityTypes;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class MusketBallEntity extends AbstractHurtingProjectile {
    private static final EntityDataAccessor<Float> INITIAL_SPEED = SynchedEntityData.defineId(MusketBallEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> AMMO = SynchedEntityData.defineId(MusketBallEntity.class, EntityDataSerializers.BYTE);
    public static final TagKey<Block> DESTROYED_BY_BULLETS = TagKey.create(Registries.BLOCK, id("destroyed_by_musket_balls"));
    public static final TagKey<Block> DROPPED_BY_BULLETS = TagKey.create(Registries.BLOCK, id("dropped_by_musket_balls"));
    public static final TagKey<EntityType<?>> HEADSHOTABLE = TagKey.create(Registries.ENTITY_TYPE, id("headshotable"));
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, id("musket_ball"));
    private static final int LIFETIME = 100;
    private static final float MAX_DISTANCE = 256.0F;
    private static final float HEADSHOT_MULTIPLIER = 1.3F;
    private static final float RUBBER_KNOCKBACK = 1.6F;
    private static final float SILVER_UNDEAD_MULTIPLIER = 1.5F;
    public float damage;
    public int punch;
    private boolean touchedWater;
    private boolean headshot;
    private float distanceTravelled;
    private short tickCounter;
    private boolean packetSpeedReceived;

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, path);
    }

    public MusketBallEntity(EntityType<MusketBallEntity> type, Level level) {
        super(type, level);
    }

    public MusketBallEntity(Level level) {
        this(ModEntityTypes.MUSKET_BALL.get(), level);
    }

    public boolean isFirstTick() {
        return tickCounter == 0;
    }

    public MusketAmmoItem.Type ammo() {
        MusketAmmoItem.Type[] types = MusketAmmoItem.Type.values();
        int index = entityData.get(AMMO);
        return index >= 0 && index < types.length ? types[index] : MusketAmmoItem.Type.LEAD;
    }

    public void setAmmo(MusketAmmoItem.Type type) {
        entityData.set(AMMO, (byte) type.ordinal());
    }

    public boolean isRubber() {
        return ammo() == MusketAmmoItem.Type.RUBBER;
    }

    private float energyFraction() {
        double max = Math.pow(entityData.get(INITIAL_SPEED), 2.0);
        double energy = getDeltaMovement().lengthSqr();
        return (float) (energy / Math.max(max, energy));
    }

    public void setVelocity(float speed, Vec3 direction) {
        float tickSpeed = speed / 20.0F;
        entityData.set(INITIAL_SPEED, tickSpeed);
        setDeltaMovement(direction.scale(tickSpeed));
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    public void tick() {
        if (++tickCounter > LIFETIME || distanceTravelled > MAX_DISTANCE) {
            discard();
            return;
        }
        Level level = level();
        Vec3 velocity = getDeltaMovement();
        Vec3 from = position();
        Vec3 to = from.add(velocity);
        Vec3 waterPos = Vec3.ZERO;
        wasTouchingWater = updateFluidHeightAndDoFluidPushing(FluidTags.WATER, 0.0);
        if (wasTouchingWater) {
            waterPos = from;
            velocity = velocity.scale(0.6);
            to = from.add(velocity);
            setDeltaMovement(velocity);
        }
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) to = hit.getLocation();
        EntityHitResult entityHit = findHitEntity(from, to);
        if (entityHit != null) {
            hit = entityHit;
            to = entityHit.getLocation();
        }
        if (!wasTouchingWater) {
            BlockHitResult fluidHit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (fluidHit.getType() == HitResult.Type.BLOCK) {
                FluidState fluid = level.getFluidState(fluidHit.getBlockPos());
                double toFluid = fluidHit.getLocation().subtract(from).length();
                double toHit = to.subtract(from).length();
                if (fluid.is(FluidTags.WATER)) {
                    wasTouchingWater = true;
                    waterPos = fluidHit.getLocation();
                    double speed = velocity.length();
                    double inWater = 1.0 - toFluid / speed;
                    double newSpeed = speed * (1.0 - inWater + inWater * Math.pow(0.6, inWater));
                    if (hit.getType() != HitResult.Type.MISS) {
                        if (toFluid < toHit) {
                            if (toHit < newSpeed) {
                                inWater = (toHit - toFluid) / speed;
                                newSpeed = speed * (1.0 - inWater + inWater * Math.pow(0.6, inWater));
                            } else {
                                hit = BlockHitResult.miss(Vec3.ZERO, Direction.UP, BlockPos.ZERO);
                            }
                        } else {
                            fluidHit = BlockHitResult.miss(Vec3.ZERO, Direction.UP, BlockPos.ZERO);
                        }
                    }
                    velocity = velocity.scale(newSpeed / speed);
                    to = from.add(velocity);
                    setDeltaMovement(velocity);
                    if (level.isClientSide && fluidHit.getType() != HitResult.Type.MISS) {
                        double yv = fluidHit.getDirection() == Direction.UP ? 0.02 : 0.0;
                        hitParticles(ParticleTypes.SPLASH, waterPos, new Vec3(0.0, yv, 0.0));
                        hitSound(ModSounds.BULLET_WATER_HIT.get(), waterPos);
                    }
                } else if (fluid.is(FluidTags.LAVA) && (hit.getType() == HitResult.Type.MISS || toFluid < toHit)) {
                    hit = fluidHit;
                    to = fluidHit.getLocation();
                }
            }
        }
        if (wasTouchingWater) {
            touchedWater = true;
            extinguishFire();
        }
        if (!level.isClientSide) setSharedFlagOnFire(getRemainingFireTicks() > 0);
        if (hit.getType() != HitResult.Type.MISS) {
            if (touchedWater) damage *= energyFraction();
            if (!level.isClientSide) {
                onHit(hit);
                if (hit instanceof BlockHitResult blockHit && !isRubber() && random.nextFloat() < energyFraction()) breakBlock(blockHit.getBlockPos());
                tickCounter = LIFETIME;
            } else if (hit instanceof BlockHitResult blockHit) {
                Vec3 pos = hit.getLocation();
                BlockState state = level.getBlockState(blockHit.getBlockPos());
                hitParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos, Vec3.ZERO);
                if (isOnFire()) level.addParticle(ParticleTypes.DRIPPING_LAVA, pos.x, pos.y, pos.z, 0.0, 0.01, 0.0);
                hitSound(isRubber() ? ModSounds.RUBBER_BALL_HIT.get() : state.getSoundType().getBreakSound(), pos);
                discard();
            }
        } else if (level.isClientSide && !wasTouchingWater) {
            flyBySounds(from, velocity);
        }
        if (level.isClientSide && wasTouchingWater) {
            double length = velocity.length();
            Vec3 step = velocity.scale(1.0 / length);
            Vec3 pos = waterPos.add(step.scale(0.5));
            float chance = 1.5F * energyFraction();
            while (length > 0.5) {
                pos = pos.add(step);
                length--;
                if (random.nextFloat() < chance) level.addParticle(ParticleTypes.BUBBLE, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
        }
        if (!wasTouchingWater) velocity = velocity.scale(0.99);
        setDeltaMovement(velocity.subtract(0.0, 0.05, 0.0));
        setPos(to);
        distanceTravelled += (float) to.subtract(from).length();
        checkInsideBlocks();
    }

    private void breakBlock(BlockPos pos) {
        Level level = level();
        if (getOwner() instanceof Mob && !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.TNT)) {
            TntBlock.explode(level, pos);
            level.removeBlock(pos, false);
        } else if (state.is(DESTROYED_BY_BULLETS)) {
            if (level.removeBlock(pos, false)) state.getBlock().destroy(level, pos, state);
            level.levelEvent(2001, pos, Block.getId(state));
        } else if (state.is(DROPPED_BY_BULLETS) && level.removeBlock(pos, false)) {
            Block.dropResources(state, level, pos);
        }
    }

    private void flyBySounds(Vec3 from, Vec3 velocity) {
        double length = velocity.length();
        Vec3 dir = velocity.scale(1.0 / length);
        float volume = energyFraction();
        AABB box = getBoundingBox().expandTowards(velocity).inflate(8.0);
        for (Entity entity : level().getEntities(this, box, e -> e instanceof Player && !e.equals(getOwner()))) {
            Vec3 diff = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ()).subtract(from);
            double proj = dir.dot(diff);
            if (proj > 0.0 && proj < length) {
                Vec3 p = from.add(dir.scale(proj));
                level().playLocalSound(p.x, p.y, p.z, ModSounds.BULLET_FLY_BY.get(), SoundSource.NEUTRAL, volume, 0.92F + 0.16F * random.nextFloat(), false);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (energyFraction() < 0.05) return;
        Entity target = result.getEntity();
        Entity shooter = getOwner();
        if (shooter != null && shooter.getTeam() != null && shooter.getTeam().isAlliedTo(target.getTeam()) && !shooter.getTeam().isAllowFriendlyFire()) return;
        if (shooter instanceof Player p && target instanceof Player t && !p.canHarmPlayer(t)) return;
        Vec3 push = getDeltaMovement().multiply(1.0, 0.0, 1.0);
        if (isRubber()) {
            rubberHit(target, shooter, push);
            return;
        }
        Entity attacker = shooter != null ? shooter : this;
        DamageSource source = level().damageSources().source(DAMAGE_TYPE, this, attacker);
        target.invulnerableTime = 0;
        float amount = damage * (headshot ? HEADSHOT_MULTIPLIER : 1.0F);
        if (ammo() == MusketAmmoItem.Type.SILVER && target.getType().is(EntityTypeTags.UNDEAD)) amount *= SILVER_UNDEAD_MULTIPLIER;
        target.hurt(source, amount);
        if (punch > 0 && target instanceof LivingEntity living && push.lengthSqr() > 1.0E-7) {
            living.knockback(punch * 0.6, -push.x, -push.z);
        }
        if (isOnFire() && target.getType() != EntityType.ENDERMAN) target.igniteForSeconds(5.0F);
    }

    private void rubberHit(Entity target, Entity shooter, Vec3 push) {
        float strength = (RUBBER_KNOCKBACK + punch * 0.6F) * Math.max(0.35F, energyFraction());
        if (target instanceof LivingEntity living) {
            if (push.lengthSqr() > 1.0E-7) living.knockback(strength, -push.x, -push.z);
            living.setDeltaMovement(living.getDeltaMovement().add(0.0, 0.15, 0.0));
            if (shooter instanceof Player player) living.setLastHurtByPlayer(player);
            if (shooter instanceof LivingEntity attacker) living.setLastHurtByMob(attacker);
        } else if (push.lengthSqr() > 1.0E-7) {
            target.setDeltaMovement(target.getDeltaMovement().add(push.normalize().scale(strength * 0.5)));
        }
        target.hurtMarked = true;
        level().playSound(null, target.getX(), target.getY(0.5), target.getZ(), ModSounds.RUBBER_BALL_HIT.get(), SoundSource.NEUTRAL, 1.0F, 0.9F + 0.2F * random.nextFloat());
    }

    private boolean checkHeadshot(Entity entity, AABB box, Vec3 start, Vec3 end) {
        if (!entity.getType().is(HEADSHOTABLE)) return false;
        double width = (box.maxX - box.minX + box.maxZ - box.minZ) / 2.0;
        return box.setMinY(box.maxY - width).clip(start, end).isPresent();
    }

    private EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        Entity found = null;
        Vec3 foundPos = null;
        double foundDist = 0.0;
        AABB search = getBoundingBox().expandTowards(getDeltaMovement()).inflate(0.5);
        for (Entity entity : level().getEntities(this, search, this::canHitEntity)) {
            AABB box = entity.getBoundingBox();
            Optional<Vec3> clip = box.clip(start, end);
            if (clip.isEmpty()) {
                box = box.move(entity.xOld - entity.getX(), entity.yOld - entity.getY(), entity.zOld - entity.getZ());
                clip = box.clip(start, end);
            }
            if (clip.isPresent()) {
                double dist = start.distanceToSqr(clip.get());
                if (found == null || dist < foundDist) {
                    found = entity;
                    foundPos = clip.get();
                    foundDist = dist;
                    headshot = checkHeadshot(entity, box, start, end);
                }
            }
        }
        return found != null ? new EntityHitResult(found, foundPos) : null;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) || level().isClientSide && entity instanceof LivingEntity;
    }

    private void hitParticles(ParticleOptions particle, Vec3 pos, Vec3 velocity) {
        float amount = 5.0F * energyFraction();
        int count = (int) amount + (random.nextFloat() < amount % 1.0F ? 1 : 0);
        for (int i = 0; i < count; i++) {
            level().addParticle(particle, pos.x, pos.y, pos.z, velocity.x + 0.01 * random.nextGaussian(), velocity.y + 0.01 * random.nextGaussian(), velocity.z + 0.01 * random.nextGaussian());
        }
    }

    private void hitSound(SoundEvent sound, Vec3 pos) {
        level().playLocalSound(pos.x, pos.y, pos.z, sound, SoundSource.NEUTRAL, energyFraction(), 0.95F + 0.1F * random.nextFloat(), false);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(INITIAL_SPEED, 0.0F);
        builder.define(AMMO, (byte) 0);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("damage");
        punch = tag.getInt("punch");
        distanceTravelled = tag.getFloat("distanceTravelled");
        entityData.set(AMMO, tag.getByte("ammo"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("damage", damage);
        tag.putInt("punch", punch);
        tag.putFloat("distanceTravelled", distanceTravelled);
        tag.putByte("ammo", entityData.get(AMMO));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        Entity owner = getOwner();
        Vec3 pos = entity.getPositionBase();
        return new ClientboundAddEntityPacket(getId(), getUUID(), pos.x, pos.y, pos.z, entity.getLastSentXRot(), entity.getLastSentYRot(), getType(),
                owner != null ? owner.getId() : 0, entity.getLastSentMovement().scale(3.9 / entityData.get(INITIAL_SPEED)), 0.0);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDeltaMovement(new Vec3(packet.getXa(), packet.getYa(), packet.getZa()).scale(1.0 / 3.9));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (INITIAL_SPEED.equals(accessor) && level().isClientSide && !packetSpeedReceived) {
            setDeltaMovement(getDeltaMovement().scale(entityData.get(INITIAL_SPEED)));
            packetSpeedReceived = true;
        }
    }
}
