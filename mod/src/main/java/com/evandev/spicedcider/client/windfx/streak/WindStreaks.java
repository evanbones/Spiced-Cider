package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.WindFxConfig;
import com.evandev.spicedcider.client.windfx.state.WindSampleFx;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Path;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Pool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public final class WindStreaks {
    static final WindStreak[] POOL = new WindStreak[Pool.SLOTS];
    private static final StreakSpawner SPAWNER = new StreakSpawner();
    private static final double[] STEP = new double[3];

    static {
        for (int i = 0; i < POOL.length; i++) POOL[i] = new WindStreak();
    }

    public static void clear() {
        for (WindStreak streak : POOL) streak.stop();
    }

    static boolean anyActive() {
        for (WindStreak streak : POOL) {
            if (streak.active) return true;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null || !WindFx.streaksEnabled()) {
            clear();
        } else if (!minecraft.isPaused()) {
            update(level, player);
        }
    }

    private static void update(ClientLevel level, LocalPlayer player) {
        WindSampleFx wind = WindFx.sample(level, BlockPos.containing(player.getX(), player.getEyeY(), player.getZ()));
        int wanted = allowed(level, player) ? wanted(wind) : 0;
        double time = WindFx.tickTime();
        for (int i = 0; i < POOL.length; i++) {
            WindStreak streak = POOL[i];
            if (i < wanted) {
                if (streak.active) advance(level, player, streak, time);
                else SPAWNER.fill(level, player, streak, POOL, wind, time);
            } else if (streak.active) {
                streak.startFading();
                streak.coast();
            }
        }
    }

    private static boolean allowed(ClientLevel level, LocalPlayer player) {
        return level.dimensionType().hasSkyLight() && !player.isUnderWater()
                && StreakWorld.openAir(level, player.getX(), player.getEyeY(), player.getZ(), 0.0);
    }

    private static int wanted(WindSampleFx wind) {
        WindFxConfig config = WindFx.config();
        return StreakMath.targetCount(wind.strength(), config.airStreakAmount(), config.airStreakDensity());
    }

    private static void advance(ClientLevel level, LocalPlayer player, WindStreak streak, double time) {
        streak.remember();
        if (streak.fading) {
            streak.coast();
            return;
        }
        streak.age++;
        if (--streak.untilSample <= 0 && !resample(level, streak)) {
            streak.startFading();
            return;
        }
        streak.inTicks = Math.min(streak.inTicks + 1, StreakTuning.Fade.IN_TICKS);
        if (!StreakWorld.openAir(level, streak.x, streak.y, streak.z, 0.0)
                || !StreakWorld.bodyFits(level, streak, streak.x, streak.y, streak.z, time)) {
            streak.startFading();
        } else if (streak.age >= streak.lifetime()) {
            streak.stop();
        } else if (player.getEyePosition().distanceToSqr(streak.x, streak.y, streak.z) > Path.DESPAWN_DISTANCE_SQR) {
            streak.startFading();
        } else {
            step(level, streak, time);
        }
    }

    private static boolean resample(ClientLevel level, WindStreak streak) {
        WindSampleFx local = WindFx.sample(level, BlockPos.containing(streak.x, streak.y, streak.z));
        if (streak.dirX * local.directionX() + streak.dirZ * local.directionZ() < Path.ALIGNMENT) return false;
        streak.absorb(local.strength(), local.turbulence());
        return true;
    }

    private static void step(ClientLevel level, WindStreak streak, double time) {
        double aheadX = streak.x + Path.FAR_PROBE * streak.dirX;
        double aheadZ = streak.z + Path.FAR_PROBE * streak.dirZ;
        double offX = Path.SIDE_PROBE * streak.sideX();
        double offZ = Path.SIDE_PROBE * streak.sideZ();
        streak.avoidTerrain(
                StreakWorld.surface(level, streak.x, streak.z),
                StreakWorld.surface(level, streak.x + Path.NEAR_PROBE * streak.dirX, streak.z + Path.NEAR_PROBE * streak.dirZ),
                StreakWorld.surface(level, aheadX, aheadZ),
                StreakWorld.surface(level, aheadX - offX, aheadZ - offZ),
                StreakWorld.surface(level, aheadX + offX, aheadZ + offZ));
        streak.proposeStep(STEP);
        double nx = STEP[0];
        double nz = STEP[2];
        double ny = StreakWorld.raise(level, nx, STEP[1], nz, Path.CLEARANCE);
        if (!StreakWorld.bodyFits(level, streak, nx, ny, nz, time)) {
            streak.startFading();
            return;
        }
        streak.x = nx;
        streak.y = ny;
        streak.z = nz;
    }
}
