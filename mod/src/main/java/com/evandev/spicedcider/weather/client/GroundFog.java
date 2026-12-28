package com.evandev.spicedcider.weather.client;

import com.evandev.spicedcider.client.fog.FogClearing;
import com.evandev.spicedcider.client.fog.VolumetricFog;
import com.evandev.spicedcider.config.FogQuality;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.networking.FogWeatherPayload;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public final class GroundFog {
    private static final float FADE_SECONDS = 60.0F;
    private static final float FAST_FADE_SECONDS = 15.0F;
    private static final float MIST_FADE_SECONDS = 20.0F;

    private static final float FOG_TOP = 30.0F;
    private static final float FOG_FALLOFF = 10.0F;
    private static final float FOG_VISIBILITY = 40.0F;
    private static final float MIST_TOP = 3.0F;
    private static final float MIST_FALLOFF = 4.0F;
    private static final float MIST_VISIBILITY = 64.0F;
    private static final float CAP = 0.8F;

    private static boolean fogTarget;
    private static boolean mistTarget;
    private static long fastUntil;
    private static float fogLinear;
    private static float fog;
    private static float mistLinear;
    private static float mistDay;
    private static float mist;
    private static float cameraDensity;
    private static float cameraFogEnd;
    private static long lastNanos;
    private static final float[] uniform = new float[4];

    public static void receive(FogWeatherPayload payload) {
        boolean enabled = SpicedCiderConfig.feature("fogWeather");
        fogTarget = enabled && payload.fog();
        mistTarget = enabled && payload.mist();
        if (payload.fast()) fastUntil = System.nanoTime() + 15_000_000_000L;
    }

    public static void reset() {
        fogTarget = false;
        mistTarget = false;
        clear();
    }

    private static void clear() {
        fogLinear = 0.0F;
        fog = 0.0F;
        mistLinear = 0.0F;
        mistDay = 0.0F;
        mist = 0.0F;
        cameraDensity = 0.0F;
        lastNanos = 0;
    }

    public static float fog() {
        return fog;
    }

    public static float mist() {
        return mist;
    }

    public static float cameraDensity() {
        return VolumetricFog.enabled() ? 0.0F : cameraDensity;
    }

    public static void update(ClientLevel level, Camera camera, float partialTick, float underground) {
        if (VolumetricFog.quality() == FogQuality.OFF) {
            clear();
            return;
        }
        long now = System.nanoTime();
        boolean snap = lastNanos == 0;
        float seconds = snap ? 0.0F : Math.min((now - lastNanos) / 1.0E9F, 1.0F);
        lastNanos = now;
        boolean overworld = level.dimension() == Level.OVERWORLD;
        float fade = now < fastUntil ? FAST_FADE_SECONDS : FADE_SECONDS;
        fogLinear = snap ? (overworld && fogTarget ? 1.0F : 0.0F) : approach(fogLinear, overworld && fogTarget ? 1.0F : 0.0F, seconds, fade);
        mistLinear = snap ? (overworld && mistTarget ? 1.0F : 0.0F) : approach(mistLinear, overworld && mistTarget ? 1.0F : 0.0F, seconds, MIST_FADE_SECONDS);
        fog = (float) Mth.smoothstep(fogLinear);
        mistDay = (float) Mth.smoothstep(mistLinear);
        mist = mistDay * dawn(Math.floorMod(level.getDayTime(), 24000L) + partialTick) * (1.0F - fog);

        float sky = (1.0F - underground) * FogClearing.remaining(camera.getPosition(), partialTick);
        float seaLevel = level.getSeaLevel();
        float y = (float) camera.getPosition().y;
        float fogDensity = fog * density(y - seaLevel - FOG_TOP, FOG_FALLOFF);
        float mistDensity = mist * density(y - seaLevel - MIST_TOP, MIST_FALLOFF);
        cameraDensity = sky * Math.max(fogDensity, mistDensity);
        float total = fogDensity + mistDensity;
        cameraFogEnd = total > 0.0F ? Mth.lerp(fogDensity / total, 160.0F, 80.0F) : 160.0F;
    }

    public static float cameraFogEnd() {
        return cameraFogEnd;
    }

    public static float[] uniform(float start, float end, float underground, double cameraY, float seaLevel) {
        float weight = fog + mist;
        if (weight < 0.001F || end <= start || VolumetricFog.enabled()) {
            uniform[0] = 0.0F;
            uniform[1] = 1.0F;
            uniform[2] = 0.0F;
            uniform[3] = 0.0F;
            return uniform;
        }
        float clear = (1.0F - underground) * FogClearing.remaining(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), 1.0F);
        float share = fog / weight;
        float top = Mth.lerp(share, MIST_TOP, FOG_TOP);
        float falloff = Mth.lerp(share, MIST_FALLOFF, FOG_FALLOFF);
        float visibility = Mth.lerp(share, MIST_VISIBILITY, FOG_VISIBILITY);
        float strength = Math.max(fog, mist) * clear * (end - start) / visibility;
        uniform[0] = (float) (cameraY - seaLevel - top);
        uniform[1] = falloff;
        uniform[2] = strength;
        uniform[3] = start + CAP * (end - start);
        return uniform;
    }

    private static float density(float above, float falloff) {
        return above <= 0.0F ? 1.0F : (float) Math.exp(-above / falloff);
    }

    public static float dawn(float dayTime) {
        float t = dayTime - 22500.0F;
        if (t < 0.0F) t += 24000.0F;
        if (t < 1000.0F) return (float) Mth.smoothstep(t / 1000.0F);
        if (t < 2500.0F) return 1.0F;
        if (t < 5000.0F) return 1.0F - (float) Mth.smoothstep((t - 2500.0F) / 2500.0F);
        return 0.0F;
    }

    private static float approach(float value, float target, float seconds, float fadeSeconds) {
        float step = seconds / fadeSeconds;
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }
}
