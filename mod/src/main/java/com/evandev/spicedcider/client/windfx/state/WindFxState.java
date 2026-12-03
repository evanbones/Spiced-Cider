package com.evandev.spicedcider.client.windfx.state;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.WindFxConfig;
import com.evandev.spicedcider.wind.client.ClientWind;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class WindFxState {
    public static final float PROFILE_RATE = 0.7F;
    public static final float WEATHER_RISE = 1.7F;
    public static final float WEATHER_FALL = 1.05F;
    public static final float AMBIENT_RISE = 0.75F;
    public static final float AMBIENT_FALL = 0.48F;

    private static final WindClock CLOCK = new WindClock();
    private static volatile WindState state = WindState.CALM;
    private static volatile long seed = WindFxMath.dimensionSeed("minecraft", "overworld");
    private static ClientLevel lastLevel;
    private static ResourceKey<Level> lastDimension;
    private static boolean snapPending = true;
    private static float strengthMultiplier = 1.0F;
    private static float turbulenceMultiplier = 1.0F;
    private static float turbulenceBase;
    private static float rain;
    private static float thunder;
    private static float weatherPower;
    private static float fallbackAmbient;
    private static WindProfile adopted = WindProfile.NEUTRAL;

    public static WindState state() {
        return state;
    }

    public static long seed() {
        return seed;
    }

    public static float time() {
        Minecraft minecraft = Minecraft.getInstance();
        return CLOCK.read(minecraft.level != null, minecraft.isPaused(), minecraft.isWindowActive(), Util.getMillis());
    }

    public static float tickTime() {
        return CLOCK.time();
    }

    public static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        ResourceKey<Level> dimension = level == null ? null : level.dimension();
        if (level != lastLevel || dimension != lastDimension) {
            boolean had = lastLevel != null || level != null;
            lastLevel = level;
            lastDimension = dimension;
            if (dimension != null) {
                ResourceLocation id = dimension.location();
                seed = WindFxMath.dimensionSeed(id.getNamespace(), id.getPath());
            }
            if (had) WindFx.reset();
        }
        float dt = CLOCK.tick(level != null, minecraft.isPaused(), minecraft.isWindowActive(), Util.getMillis());
        Player player = minecraft.player;
        if (level == null || player == null) {
            publish(WindProfile.NEUTRAL);
            return;
        }
        WindFxConfig config = WindFx.config();
        WindProfile profile = WindProfiles.get(level.getBiome(player.blockPosition()));
        float clear = config.windFallbackCalm();
        float rainPower = config.windFallbackRain();
        float thunderPower = config.windFallbackStorm();
        float overall = config.windFallbackStrength();
        if (snapPending) {
            snapPending = false;
            adopted = profile;
            strengthMultiplier = profile.strength();
            turbulenceMultiplier = profile.turbulence();
            weatherPower = WindFxMath.weatherPowerTarget(level.getRainLevel(1.0F), level.getThunderLevel(1.0F), clear, rainPower, thunderPower);
            fallbackAmbient = weatherPower * overall;
        }
        if (dt > 0.0F) {
            adopted = profile;
            rain = level.getRainLevel(1.0F);
            thunder = level.getThunderLevel(1.0F);
            turbulenceBase = WindFxMath.turbulenceBase(rain, thunder, config.windGustiness(), config.windWeatherGustiness());
            strengthMultiplier = WindFxMath.approach(strengthMultiplier, adopted.strength(), PROFILE_RATE, dt);
            turbulenceMultiplier = WindFxMath.approach(turbulenceMultiplier, adopted.turbulence(), PROFILE_RATE, dt);
            float target = WindFxMath.weatherPowerTarget(rain, thunder, clear, rainPower, thunderPower);
            weatherPower = WindFxMath.approach(weatherPower, target, target > weatherPower ? WEATHER_RISE : WEATHER_FALL, dt);
            float ambientTarget = WindFxMath.fallbackAmbientTarget(weatherPower, CLOCK.time(), WindFxMath.seedPhase(seed), overall);
            fallbackAmbient = WindFxMath.approach(fallbackAmbient, ambientTarget, ambientTarget > fallbackAmbient ? AMBIENT_RISE : AMBIENT_FALL, dt);
        }
        publish(adopted);
    }

    private static void publish(WindProfile profile) {
        boolean coremod = ClientWind.active();
        float dx = coremod ? ClientWind.directionX() : WindFxMath.FALLBACK_DIRECTION_X;
        float dz = coremod ? ClientWind.directionZ() : WindFxMath.FALLBACK_DIRECTION_Z;
        float raw = coremod ? ClientWind.strength() : fallbackAmbient;
        state = new WindState(coremod, dx, dz, raw, strengthMultiplier, turbulenceMultiplier, turbulenceBase,
                rain, thunder, weatherPower, profile.id());
    }

    public static void reset() {
        CLOCK.reset();
        snapPending = true;
        turbulenceBase = 0.0F;
    }
}
