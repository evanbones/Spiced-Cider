package com.evandev.spicedcider.content.entity;

import com.evandev.spicedcider.registry.ModEntityTypes;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class MeteorEntity extends Entity {
    public static final ResourceLocation METEORITE = ResourceLocation.fromNamespaceAndPath("modestmining", "meteorite");
    public static final double CRATER_RADIUS = 5.75;
    private static final double SPEED = 1.6;
    private static final int CRATER_DEPTH = 3;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void launch(ServerLevel level, Entity owner, BlockPos target) {
        RandomSource random = level.random;
        Vec3 impact = Vec3.atBottomCenterOf(target);
        Vec3 from = owner.position().subtract(impact).multiply(1.0, 0.0, 1.0);
        if (from.lengthSqr() < 1.0) from = Vec3.directionFromRotation(0.0F, owner.getYRot() + 180.0F);
        from = from.normalize().yRot((random.nextFloat() - 0.5F) * 0.8F);
        Vec3 start = impact.add(from.scale(40.0)).add(0.0, 90.0, 0.0);

        MeteorEntity meteor = new MeteorEntity(ModEntityTypes.METEOR.get(), level);
        meteor.setPos(start);
        meteor.setDeltaMovement(impact.subtract(start).normalize().scale(SPEED));
        level.addFreshEntity(meteor);
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.5F);
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), ModSounds.METEOR_INCOMING.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 pos = position();
        Vec3 motion = getDeltaMovement();
        Vec3 next = pos.add(motion);
        if (level() instanceof ServerLevel server) {
            BlockHitResult hit = server.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) {
                impact(server, hit);
                return;
            }
            if (tickCount > 600 || next.y < server.getMinBuildHeight() - 16) {
                discard();
                return;
            }
        } else {
            trail(pos, motion);
        }
        setPos(next);
    }

    private void trail(Vec3 pos, Vec3 motion) {
        RandomSource random = this.random;
        Level level = level();
        for (int i = 0; i < 10; i++) {
            double t = random.nextDouble();
            double x = pos.x - motion.x * t + (random.nextDouble() - 0.5) * 1.8;
            double y = pos.y + 1.0 - motion.y * t + (random.nextDouble() - 0.5) * 1.8;
            double z = pos.z - motion.z * t + (random.nextDouble() - 0.5) * 1.8;
            level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x, y, z, motion.x * 0.1, motion.y * 0.1, motion.z * 0.1);
            if (i % 3 == 0) level.addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, true, x - motion.x, y - motion.y, z - motion.z, 0.0, 0.02, 0.0);
        }
        level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, pos.x - motion.x, pos.y + 1.0 - motion.y, pos.z - motion.z, 0.0, 0.01, 0.0);
        level.addAlwaysVisibleParticle(ParticleTypes.LAVA, true, pos.x, pos.y + 1.0, pos.z, 0.0, 0.0, 0.0);
    }

    private void impact(ServerLevel level, BlockHitResult hit) {
        Vec3 at = hit.getLocation();
        BlockPos surface = hit.getBlockPos().relative(hit.getDirection());
        level.explode(this, at.x, at.y, at.z, 4.0F, Level.ExplosionInteraction.NONE);
        carveCrater(level, surface, random);
        level.playSound(null, at.x, at.y, at.z, ModSounds.METEOR_IMPACT.get(), SoundSource.BLOCKS, 8.0F, 0.9F + random.nextFloat() * 0.2F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 1.0, at.z, 2, 1.5, 0.5, 1.5, 0.0);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 1.0, at.z, 40, 2.5, 1.0, 2.5, 0.0);
        level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.x, at.y + 1.0, at.z, 30, 3.0, 1.0, 3.0, 0.02);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.0, at.z, 60, 3.5, 1.5, 3.5, 0.05);
        discard();
    }

    private static void carveCrater(ServerLevel level, BlockPos surface, RandomSource random) {
        BlockState ground = level.getBlockState(surface.below());
        Holder<Biome> biome = level.getBiome(surface);
        boolean badlands = biome.is(BiomeTags.IS_BADLANDS) || ground.is(Blocks.RED_SAND) || ground.is(Blocks.RED_SANDSTONE) || ground.is(Blocks.TERRACOTTA);
        boolean desert = biome.is(Biomes.DESERT) || ground.is(Blocks.SAND) || ground.is(Blocks.SANDSTONE);
        Block meteorite = BuiltInRegistries.BLOCK.getOptional(METEORITE).orElse(Blocks.MAGMA_BLOCK);

        int cx = surface.getX();
        int cy = surface.getY();
        int cz = surface.getZ();
        double centerX = cx - 0.5;
        double centerZ = cz - 0.5;
        double radius = CRATER_RADIUS - 0.25 + random.nextDouble() * 0.5;
        int reach = (int) Math.ceil(radius + 1.0);
        for (int x = cx - reach; x <= cx + reach; x++) {
            for (int z = cz - reach; z <= cz + reach; z++) {
                double dx = x - centerX;
                double dz = z - centerZ;
                double distSq = dx * dx + dz * dz;
                if (distSq > radius * radius) continue;
                int floor = (int) Math.round(cy - CRATER_DEPTH + distSq / (radius * radius) * CRATER_DEPTH);
                for (int y = floor; y <= cy + 4; y++) clear(level, new BlockPos(x, y, z));
                BlockPos floorPos = new BlockPos(x, floor - 1, z);
                BlockState floorState = level.getBlockState(floorPos);
                if (!floorState.isAir() && !floorState.is(meteorite) && floorState.getDestroySpeed(level, floorPos) >= 0.0F && !floorState.hasBlockEntity()) {
                    level.setBlockAndUpdate(floorPos, scorched(random, desert, badlands));
                }
            }
        }
        int baseY = cy - CRATER_DEPTH - 1;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dz = 0; dz <= 1; dz++) {
                    BlockPos pos = new BlockPos(cx - 1 + dx, baseY + dy, cz - 1 + dz);
                    if (level.getBlockState(pos).getDestroySpeed(level, pos) >= 0.0F) level.setBlockAndUpdate(pos, meteorite.defaultBlockState());
                }
            }
        }
    }

    private static void clear(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) return;
        if (state.hasBlockEntity()) {
            level.destroyBlock(pos, true);
        } else {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static BlockState scorched(RandomSource random, boolean desert, boolean badlands) {
        float roll = random.nextFloat();
        if (badlands) return roll < 0.6F ? Blocks.RED_SAND.defaultBlockState() : roll < 0.85F ? Blocks.RED_SANDSTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
        if (desert) return roll < 0.6F ? Blocks.SAND.defaultBlockState() : roll < 0.85F ? Blocks.SANDSTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
        return roll < 0.6F ? Blocks.COARSE_DIRT.defaultBlockState() : roll < 0.85F ? Blocks.DIRT.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
    }

    @Override
    public boolean displayFireAnimation() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0 * 256.0;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
