package com.evandev.spicedcider.content.block.geyser;

import com.evandev.spicedcider.compat.vanillabackport.VanillaBackportCompat;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.effect.AmbientComfort;
import com.evandev.spicedcider.registry.ModParticleTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ThermalCalciteBlock extends GeyserBlock {
    public static final MapCodec<ThermalCalciteBlock> CODEC = simpleCodec(ThermalCalciteBlock::new);
    private static final int MAX_WATER = 5;
    private static final int STEAM_RADIUS = 2;
    private static final int STEAM_PER_TICK = 6;

    public ThermalCalciteBlock(Properties properties) {
        super(properties, GeyserState.IDLE);
    }

    public static boolean generates() {
        return SpicedCiderConfig.feature("thermalCalcite");
    }

    public static BlockState unlessDisabled(BlockState state) {
        return state.getBlock() instanceof ThermalCalciteBlock && !generates() ? Blocks.CALCITE.defaultBlockState() : state;
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean needsWater() {
        return true;
    }

    @Override
    protected boolean ticksWhileIdle() {
        return true;
    }

    @Override
    public @Nullable Plume plume(Level level, BlockPos pos) {
        int water = waterColumn(level, pos.above(), MAX_WATER);
        if (water == 0) return null;
        BlockPos top = pos.above(water + 1);
        BlockPos surface = water < MAX_WATER || passable(level, top) && !isWaterSource(level.getFluidState(top)) ? top : null;
        if (surface != null && !passable(level, surface)) surface = null;
        int height = unobstructed(level, pos.above(), 6 * water);
        return height == 0 ? null : new Plume(Medium.WATER, water, height, surface);
    }

    @Override
    protected int dormantSeconds(Plume plume, RandomSource random) {
        return 10 * (plume.waterBlocks() - 1) + 15 + random.nextInt(16);
    }

    @Override
    protected int eruptingSeconds(Plume plume, RandomSource random) {
        return plume.waterBlocks() - 1 + 1 + random.nextInt(2);
    }

    @Override
    protected SoundEvent startSound(GeyserState state, @Nullable Plume plume) {
        return sound(state == GeyserState.CONTINUOUS ? "block.potent_sulfur.geyser_continuous_eruption" : "block.potent_sulfur.geyser_eruption", SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT);
    }

    private static SoundEvent sound(String vanillaBackportId, SoundEvent fallback) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.withDefaultNamespace(vanillaBackportId)).orElse(fallback);
    }

    @Override
    protected void ambientTick(Level level, BlockPos pos, BlockState state) {
        int water = waterColumn(level, pos.above(), MAX_WATER);
        if (water == 0) return;
        AABB area = new AABB(pos.above()).expandTowards(0.0, water - 1, 0.0).inflate(1.0, 0.5, 1.0);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && !entity.isSpectator() && entity.isInWater())) {
            AmbientComfort.refresh(entity);
        }
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (state.getValue(GEYSER) == GeyserState.DRY) return;
        int water = waterColumn(level, pos.above(), MAX_WATER);
        if (water == 0) return;
        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 1.05, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.03, 0.0);
        }
        BlockPos surface = pos.above(water + 1);
        if (!level.getBlockState(surface).isAir()) return;
        BlockPos.MutableBlockPos spot = new BlockPos.MutableBlockPos();
        for (int i = 0; i < STEAM_PER_TICK; i++) {
            int dx = random.nextInt(STEAM_RADIUS * 2 + 1) - STEAM_RADIUS;
            int dz = random.nextInt(STEAM_RADIUS * 2 + 1) - STEAM_RADIUS;
            spot.set(surface.getX() + dx, surface.getY(), surface.getZ() + dz);
            if (!level.getBlockState(spot).isAir() || !level.getFluidState(spot.move(Direction.DOWN)).is(FluidTags.WATER)) continue;
            double x = spot.getX() + random.nextDouble();
            double z = spot.getZ() + random.nextDouble();
            level.addParticle(ModParticleTypes.THERMAL_STEAM.get(), x, surface.getY() + 0.05, z, 0.0, 0.0, 0.0);
        }
        if (random.nextInt(40) == 0) {
            level.playLocalSound(pos.getX() + 0.5, surface.getY(), pos.getZ() + 0.5, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.AMBIENT, 0.3F, 1.2F, false);
        }
    }

    @Override
    protected void eruptionParticles(Level level, BlockPos pos, BlockState state, Plume plume, long time) {
        RandomSource random = level.random;
        BlockPos surface = plume.surface();
        long phase = time + Math.floorMod(pos.asLong(), 40L);
        if (phase % 40L == 0L) {
            SoundEvent active = sound(state.getValue(GEYSER) == GeyserState.CONTINUOUS ? "block.potent_sulfur.geyser_continuous_eruption_active" : "block.potent_sulfur.geyser_eruption_active", SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT);
            level.playLocalSound(pos.getX() + 0.5, (surface != null ? surface.getY() : pos.getY() + 1) + 0.5, pos.getZ() + 0.5, active, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
        if (surface != null && phase % 20L == 0L && VanillaBackportCompat.spawnGeyser(level, surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5, plume.waterBlocks())) {
            return;
        }
        if (VanillaBackportCompat.isLoaded() && surface != null) return;
        for (int i = 0; i < 2; i++) {
            double y = pos.getY() + 1.0 + random.nextDouble() * plume.waterBlocks();
            level.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, pos.getX() + 0.3 + random.nextDouble() * 0.4, y, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.2, 0.0);
        }
        if (surface == null) return;
        double lift = 0.3 + Math.min(plume.height(), 12) * 0.03;
        for (int i = 0; i < 3; i++) {
            level.addParticle(ParticleTypes.CLOUD, surface.getX() + 0.35 + random.nextDouble() * 0.3, surface.getY() + 0.1, surface.getZ() + 0.35 + random.nextDouble() * 0.3,
                    (random.nextDouble() - 0.5) * 0.05, lift + random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.05);
        }
        if (random.nextInt(3) == 0) {
            level.addParticle(ModParticleTypes.WHITE_VENT_SMOKE.get(), surface.getX() + 0.5, surface.getY() + 0.2, surface.getZ() + 0.5, 0.0, lift * 0.5, 0.0);
        }
    }
}
