package com.evandev.spicedcider.client.windfx;

import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.state.WindFxExposure;
import com.evandev.spicedcider.client.windfx.state.WindFxMath;
import com.evandev.spicedcider.client.windfx.state.WindFxState;
import com.evandev.spicedcider.client.windfx.state.WindProfile;
import com.evandev.spicedcider.client.windfx.state.WindProfiles;
import com.evandev.spicedcider.client.windfx.state.WindSampleFx;
import com.evandev.spicedcider.client.windfx.state.WindState;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class WindFx {
    private static final List<Runnable> RESET_LISTENERS = new CopyOnWriteArrayList<>();
    private static Boolean active;

    public static boolean active() {
        Boolean value = active;
        if (value == null) {
            value = FMLEnvironment.dist.isClient();
            active = value;
        }
        return value;
    }

    public static WindFxConfig config() {
        return SpicedCiderConfig.CLIENT.windfx;
    }

    public static boolean foliageEnabled() {
        return active() && config().foliageWind();
    }

    public static boolean interactivityEnabled() {
        return foliageEnabled() && config().foliagePush();
    }

    public static boolean lanternsEnabled() {
        return active() && config().lanternSwing();
    }

    public static boolean bannersEnabled() {
        return active() && config().bannerFlapping();
    }

    public static boolean streaksEnabled() {
        return active() && config().airStreaks();
    }

    public static WindState state() {
        return WindFxState.state();
    }

    public static float time() {
        return WindFxState.time();
    }

    public static float tickTime() {
        return WindFxState.tickTime();
    }

    public static long dimensionSeed() {
        return WindFxState.seed();
    }

    @Nullable
    public static FoliageProfile foliageProfile(BlockState state) {
        return FoliageProfiles.get(state);
    }

    public static float exposure(BlockAndTintGetter level, BlockPos pos) {
        WindState current = state();
        return WindFxExposure.at(level, pos, current.directionX(), current.directionZ());
    }

    public static WindProfile profileAt(Level level, BlockPos pos) {
        return WindProfiles.get(level.getBiome(pos));
    }

    public static WindSampleFx sample(Level level, double x, double y, double z) {
        return sample(level, BlockPos.containing(x, y, z));
    }

    public static WindSampleFx sample(Level level, BlockPos pos) {
        WindState current = state();
        WindProfile profile = profileAt(level, pos);
        boolean player = profile.id().equals(current.profile());
        float strengthMultiplier = player ? current.strengthMultiplier() : profile.strength();
        float turbulenceMultiplier = player ? current.turbulenceMultiplier() : profile.turbulence();
        float exposure = WindFxExposure.at(level, pos, current.directionX(), current.directionZ());
        float altitude = WindFxMath.altitude(pos.getY() + 0.5, level.getMinBuildHeight(), level.getHeight(),
                config().windHeightBoost(), profile.altitudeInfluence());
        float strength = WindFxMath.softCap(current.rawStrength() * strengthMultiplier * exposure * altitude);
        float turbulence = current.turbulenceBase() * turbulenceMultiplier * exposure;
        return new WindSampleFx(strength, current.directionX(), current.directionZ(), turbulence, exposure,
                current.weatherPower(), profile.id());
    }

    public static float visualStrength(float raw) {
        return WindFxMath.softCap(raw);
    }

    public static float weatherBlend(float clear, float rain, float thunder) {
        WindState current = state();
        return Mth.lerp(current.thunder(), Mth.lerp(current.rain(), clear, rain), thunder);
    }

    public static void onReset(Runnable listener) {
        RESET_LISTENERS.add(listener);
    }

    public static void reset() {
        WindFxState.reset();
        WindFxExposure.clear();
        com.evandev.spicedcider.client.windfx.foliage.FoliageColumns.clear();
        for (Runnable listener : RESET_LISTENERS) listener.run();
    }

    public static void onProfilesReloaded() {
        WindFxExposure.clear();
        com.evandev.spicedcider.client.windfx.foliage.FoliageColumns.clear();
    }
}
