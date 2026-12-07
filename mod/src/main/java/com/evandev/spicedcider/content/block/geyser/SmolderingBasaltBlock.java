package com.evandev.spicedcider.content.block.geyser;

import com.evandev.spicedcider.registry.ModParticleTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SmolderingBasaltBlock extends GeyserBlock {
    public static final MapCodec<SmolderingBasaltBlock> CODEC = simpleCodec(SmolderingBasaltBlock::new);
    private static final int FIRE_HEIGHT = 8;
    private static final int SMOKE_HEIGHT = 10;
    private static final float BURN_SECONDS = 4.0F;
    private static final int BLIND_TICKS = 60;
    private static final double LAVA_GRAVITY = 0.036;

    public SmolderingBasaltBlock(Properties properties) {
        super(properties, GeyserState.IDLE);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean needsWater() {
        return false;
    }

    @Override
    public @Nullable Plume plume(Level level, BlockPos pos) {
        BlockPos above = pos.above();
        if (!passable(level, above)) return null;
        if (level.getFluidState(above).is(FluidTags.WATER)) {
            int height = unobstructed(level, above, SMOKE_HEIGHT);
            return new Plume(Medium.SMOKE, waterColumn(level, above, SMOKE_HEIGHT), height, null);
        }
        return new Plume(Medium.FIRE, 0, unobstructed(level, above, FIRE_HEIGHT), null);
    }

    @Override
    protected int dormantSeconds(Plume plume, RandomSource random) {
        return 20 + random.nextInt(26);
    }

    @Override
    protected int eruptingSeconds(Plume plume, RandomSource random) {
        return 2 + random.nextInt(3);
    }

    @Override
    protected SoundEvent startSound(GeyserState state, @Nullable Plume plume) {
        return plume != null && plume.medium() == Medium.SMOKE ? SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT : SoundEvents.FIRECHARGE_USE;
    }

    @Override
    protected void affect(Level level, BlockPos pos, Plume plume, List<LivingEntity> entities) {
        for (LivingEntity entity : entities) {
            if (plume.medium() == Medium.SMOKE) {
                entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS, 0, false, true, true));
            } else if (!entity.fireImmune() && !entity.isInWaterRainOrBubble()) {
                entity.igniteForSeconds(BURN_SECONDS);
            }
        }
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        BlockPos above = pos.above();
        if (!passable(level, above)) return;
        FluidState fluid = level.getFluidState(above);
        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        if (fluid.is(FluidTags.WATER)) {
            if (random.nextInt(2) == 0) {
                level.addParticle(ModParticleTypes.BLACK_VENT_SMOKE.get(), x, pos.getY() + 1.02, z, 0.0, 0.0, 0.0);
            }
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, x, pos.getY() + 1.05, z, 0.0, 0.02, 0.0);
            }
        } else if (fluid.isEmpty()) {
            for (int i = 0; i < 2; i++) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.15 + random.nextDouble() * 0.7, pos.getY() + 1.02, pos.getZ() + 0.15 + random.nextDouble() * 0.7, 0.0, 0.02 + random.nextDouble() * 0.02, 0.0);
            }
            if (random.nextInt(60) == 0) {
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.4F, 0.7F + random.nextFloat() * 0.3F, false);
            }
        }
    }

    @Override
    protected void eruptionParticles(Level level, BlockPos pos, BlockState state, Plume plume, long time) {
        RandomSource random = level.random;
        long phase = time + Math.floorMod(pos.asLong(), 40L);
        double bx = pos.getX() + 0.5;
        double by = pos.getY() + 1.05;
        double bz = pos.getZ() + 0.5;
        int height = Math.max(plume.height(), 1);
        double launch = 0.1 * height;
        if (plume.medium() == Medium.SMOKE) {
            for (int i = 0; i < 2; i++) {
                level.addParticle(ModParticleTypes.ERUPTION_SMOKE.get(), bx + (random.nextDouble() - 0.5) * 0.3, by, bz + (random.nextDouble() - 0.5) * 0.3,
                        (random.nextDouble() - 0.5) * 0.04, launch * (0.8 + random.nextDouble() * 0.35), (random.nextDouble() - 0.5) * 0.04);
            }
            for (int i = 0; i < 2; i++) {
                level.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, bx + (random.nextDouble() - 0.5) * 0.6, by + random.nextDouble() * height, bz + (random.nextDouble() - 0.5) * 0.6, 0.0, 0.2, 0.0);
            }
            if (phase % 40L == 0L) {
                level.playLocalSound(bx, by, bz, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 1.0F, 0.6F, false);
            }
            return;
        }
        for (int i = 0; i < 3; i++) {
            double rise = Math.sqrt(2.0 * LAVA_GRAVITY * height * (0.45 + random.nextDouble() * 0.55));
            double angle = random.nextDouble() * Math.PI * 2.0;
            double spread = 0.02 + random.nextDouble() * 0.06;
            level.addParticle(ModParticleTypes.LAVA_SPRAY.get(), bx + (random.nextDouble() - 0.5) * 0.3, by, bz + (random.nextDouble() - 0.5) * 0.3,
                    Math.cos(angle) * spread, rise, Math.sin(angle) * spread);
        }
        for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.FLAME, bx + (random.nextDouble() - 0.5) * 0.5, by, bz + (random.nextDouble() - 0.5) * 0.5,
                    (random.nextDouble() - 0.5) * 0.03, 0.1 + random.nextDouble() * 0.15, (random.nextDouble() - 0.5) * 0.03);
        }
        level.addParticle(random.nextBoolean() ? ModParticleTypes.ERUPTION_SOOT.get() : ModParticleTypes.ERUPTION_ASH.get(),
                bx + (random.nextDouble() - 0.5) * 0.4, by + 0.3, bz + (random.nextDouble() - 0.5) * 0.4,
                (random.nextDouble() - 0.5) * 0.05, launch * 1.2 * (0.8 + random.nextDouble() * 0.4), (random.nextDouble() - 0.5) * 0.05);
        if (phase % 20L == 0L) {
            level.playLocalSound(bx, by, bz, SoundEvents.BLAZE_BURN, SoundSource.BLOCKS, 0.8F, 0.6F + random.nextFloat() * 0.2F, false);
        }
        if (random.nextInt(8) == 0) {
            level.playLocalSound(bx, by, bz, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.6F, 0.8F + random.nextFloat() * 0.3F, false);
        }
    }
}
