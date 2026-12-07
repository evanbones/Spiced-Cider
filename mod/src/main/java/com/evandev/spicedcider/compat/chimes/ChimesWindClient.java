package com.evandev.spicedcider.compat.chimes;

import com.evandev.spicedcider.wind.client.ClientWind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Map;
import java.util.WeakHashMap;

public final class ChimesWindClient {
    private static final float CALM_SOUND_STRENGTH = 0.05F;
    private static final float BASELINE_STRENGTH = 0.35F;
    private static final float RING_BOOST = 2.0F;
    private static final float RING_TICKS = 200.0F;
    private static final double RING_SMOOTHING_TICKS = 3.0;
    private static final Map<BlockEntity, double[]> RINGS = new WeakHashMap<>();

    private static double phase;
    private static float rate = 1.0F;
    private static long lastTick = Long.MIN_VALUE;
    private static ClientLevel lastLevel;

    public static float phase(float partialTicks, BlockPos pos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            long tick = level.getGameTime();
            if (level != lastLevel || tick < lastTick) {
                lastLevel = level;
                lastTick = tick;
            }
            long steps = Math.min(tick - lastTick, 20L);
            for (long i = 0; i < steps; i++) phase += rate;
            lastTick = tick;
            rate = ClientWind.active() ? 0.4F + 1.6F * ClientWind.strength() : 1.0F;
        }
        return (float) (phase + rate * partialTicks) + pos.getX() * 7 + pos.getZ() * 13;
    }

    public static BlockPos anchor(BlockEntity chime) {
        BlockPos pos = chime.getBlockPos();
        BlockState state = chime.getBlockState();
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER) return pos.above();
        return pos;
    }

    public static float strength(BlockPos pos) {
        if (!ClientWind.active()) return BASELINE_STRENGTH;
        return ClientWind.exposedStrength(pos);
    }

    public static float amplitude(BlockPos pos) {
        return Mth.clamp(0.15F + 2.4F * strength(pos), 0.15F, 2.5F);
    }

    public static float ringBoost(BlockEntity chime, boolean swinging, int ticks, float partialTicks) {
        float target = 1.0F;
        if (swinging) {
            float fade = 1.0F - Mth.clamp((ticks + partialTicks) / RING_TICKS, 0.0F, 1.0F);
            target += RING_BOOST * fade * fade;
        }
        if (chime.getLevel() == null) return target;
        double now = chime.getLevel().getGameTime() + partialTicks;
        double[] ring = RINGS.get(chime);
        if (ring == null) {
            RINGS.put(chime, new double[]{target, now});
            return target;
        }
        double elapsed = Mth.clamp(now - ring[1], 0.0, 20.0);
        ring[0] += (target - ring[0]) * (1.0 - Math.exp(-elapsed / RING_SMOOTHING_TICKS));
        ring[1] = now;
        return (float) ring[0];
    }

    public static float soundFactor(BlockPos pos) {
        float strength = strength(pos);
        if (strength < CALM_SOUND_STRENGTH) return 0.0F;
        return Mth.clamp(strength / BASELINE_STRENGTH, 0.0F, 3.0F);
    }
}
