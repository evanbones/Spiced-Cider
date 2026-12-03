package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.state.WindSampleFx;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Path;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Spawn;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

import java.util.Random;

final class StreakSpawner {
    private final Random random = new Random();
    private final double[] spot = new double[3];

    void fill(ClientLevel level, LocalPlayer player, WindStreak slot, WindStreak[] pool, WindSampleFx wind, double time) {
        for (int attempt = 0; attempt < Spawn.ATTEMPTS; attempt++) {
            if (!pickSpot(level, player, pool, wind)) return;
            WindSampleFx local = WindFx.sample(level, BlockPos.containing(spot[0], spot[1], spot[2]));
            double chance = StreakMath.acceptChance(local.strength());
            if (chance <= 0.0 || random.nextDouble() >= chance) continue;
            StreakShape shape = StreakShape.roll(random, local.strength(), local.turbulence());
            int startAge = random.nextInt(Math.max(1, shape.lifetime() / 2));
            slot.start(shape, spot[0], spot[1], spot[2], local.directionX(), local.directionZ(), local.strength(), local.turbulence(), startAge);
            if (StreakWorld.bodyFits(level, slot, spot[0], spot[1], spot[2], time)) return;
            slot.stop();
        }
    }

    private boolean pickSpot(ClientLevel level, LocalPlayer player, WindStreak[] pool, WindSampleFx wind) {
        for (int i = 0; i < Spawn.POSITION_TRIES; i++) {
            double along = random.nextDouble() < Spawn.UPWIND_CHANCE ? Spawn.UPWIND.pick(random) : Spawn.NEARBY.pick(random);
            double across = (random.nextDouble() - random.nextDouble()) * Spawn.SPREAD.pick(random);
            double x = player.getX() + along * wind.directionX() + across * wind.crossX();
            double z = player.getZ() + along * wind.directionZ() + across * wind.crossZ();
            double low = groundLayer(level, x, z);
            double high = Math.max(low, player.getEyeY() + Spawn.EYE.pick(random));
            double mix = StreakMath.ease(Math.pow(random.nextDouble(), Spawn.LAYER_CURVE));
            double y = StreakWorld.raise(level, x, low + (high - low) * mix, z, Path.CLEARANCE);
            if (crowded(pool, x, y, z) || !StreakWorld.openAir(level, x, y, z, Path.CLEARANCE)) continue;
            spot[0] = x;
            spot[1] = y;
            spot[2] = z;
            return true;
        }
        return false;
    }

    private double groundLayer(ClientLevel level, double x, double z) {
        double hover = Spawn.GROUND_OFFSET + Spawn.GROUND_SPAN * Math.pow(random.nextDouble(), Spawn.GROUND_CURVE);
        if (random.nextDouble() < Spawn.RAISED_CHANCE) hover += Spawn.RAISED.pick(random);
        return StreakWorld.surface(level, x, z) + Path.CLEARANCE + hover;
    }

    private static boolean crowded(WindStreak[] pool, double x, double y, double z) {
        double reach = Spawn.SPACING * Spawn.SPACING;
        for (WindStreak other : pool) {
            if (!other.active || Math.abs(other.y - y) >= Spawn.SPACING_HEIGHT) continue;
            double dx = other.x - x;
            double dz = other.z - z;
            if (dx * dx + dz * dz < reach) return true;
        }
        return false;
    }
}
