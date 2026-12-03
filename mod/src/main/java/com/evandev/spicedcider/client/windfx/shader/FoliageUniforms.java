package com.evandev.spicedcider.client.windfx.shader;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.WindFxConfig;
import com.evandev.spicedcider.client.windfx.interact.Interactors;
import com.evandev.spicedcider.client.windfx.state.WindState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

public final class FoliageUniforms {
    public static final String TIME = "u_WindFxTime";
    public static final String WIND = "u_WindFxWind";
    public static final String WEATHER = "u_WindFxWeather";
    public static final String SWAY = "u_WindFxSway";
    public static final String CAMERA_INT = "u_WindFxCameraInt";
    public static final String CAMERA_FRAC = "u_WindFxCameraFrac";
    public static final String INTERACTORS = "u_WindFxInteractors";
    public static final float LEAF_SWAY_SCALE = 0.35F;

    public static final float[] time = new float[4];
    public static final float[] wind = new float[4];
    public static final float[] weather = new float[4];
    public static final float[] sway = new float[4];
    public static final float[] cameraInt = new float[4];
    public static final float[] cameraFrac = new float[4];
    public static final float[] interactors = new float[Interactors.VEC4S * 4];

    public static void update() {
        Interactors.requestUpdate();
        if (!FoliageShader.markersActive()) {
            clear();
            return;
        }
        WindFxConfig config = WindFx.config();
        WindState state = WindFx.state();
        float rain = state.rain();
        float thunder = state.thunder();
        float[] swayValues = swayStrengths(config.foliageMotion(), config.foliagePlantMotion(), config.foliageLeafMotion(), config.foliageShimmer(),
                config.foliageMotionScale(), config.foliageShimmerScale(),
                blend(rain, thunder, config.foliageCalmMotion(), config.foliageRainMotion(), config.foliageStormMotion()),
                blend(rain, thunder, config.foliageCalmShimmer(), config.foliageRainShimmer(), config.foliageStormShimmer()));
        System.arraycopy(swayValues, 0, sway, 0, 4);
        time[0] = WindFx.time();
        time[1] = config.foliageSteppedAnimation() ? config.foliageStepsPerSecond() : 0.0F;
        time[2] = config.foliageTint() ? config.foliageTintScale() : 0.0F;
        time[3] = WindFx.lanternsEnabled() ? config.lanternSwingScale() : 0.0F;
        wind[0] = state.directionX();
        wind[1] = state.directionZ();
        wind[2] = state.ambientStrength();
        wind[3] = state.ambientTurbulence();
        weather[0] = rain;
        weather[1] = thunder;
        weather[2] = state.lull();
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double fx = Math.floor(camera.x);
        double fy = Math.floor(camera.y);
        double fz = Math.floor(camera.z);
        cameraInt[0] = (float) fx;
        cameraInt[1] = (float) fy;
        cameraInt[2] = (float) fz;
        cameraFrac[0] = (float) (camera.x - fx);
        cameraFrac[1] = (float) (camera.y - fy);
        cameraFrac[2] = (float) (camera.z - fz);
        weather[3] = Interactors.write(interactors, camera.x, camera.y, camera.z);
    }

    public static float blend(float rain, float thunder, float clear, float rainy, float stormy) {
        float wet = clear + (rainy - clear) * rain;
        return wet + (stormy - wet) * thunder;
    }

    public static float[] swayStrengths(boolean foliageSway, boolean plantSway, boolean leafSway, boolean windSheen,
                                        float swayStrength, float sheenStrength, float weatherSway, float weatherSheen) {
        float swayBase = Math.max(swayStrength, weatherSway);
        float plant = foliageSway && plantSway ? swayBase : 0.0F;
        float leaf = foliageSway && leafSway ? LEAF_SWAY_SCALE * swayBase : 0.0F;
        float sheen = plantSway && windSheen ? Math.max(sheenStrength, weatherSheen) : 0.0F;
        return new float[]{plant, leaf, sheen, 0.0F};
    }

    private static void clear() {
        Arrays.fill(time, 0.0F);
        Arrays.fill(wind, 0.0F);
        Arrays.fill(weather, 0.0F);
        Arrays.fill(sway, 0.0F);
        Arrays.fill(cameraInt, 0.0F);
        Arrays.fill(cameraFrac, 0.0F);
        Arrays.fill(interactors, 0.0F);
    }
}
