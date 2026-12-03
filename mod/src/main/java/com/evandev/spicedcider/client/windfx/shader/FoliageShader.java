package com.evandev.spicedcider.client.windfx.shader;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.loading.LoadingModList;
import org.slf4j.Logger;

import java.lang.reflect.Method;

public final class FoliageShader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long IRIS_INTERVAL_MS = 250L;
    public static final boolean SODIUM = loaded("sodium");
    private static final boolean FADE_IN = loaded("chunksfadein");
    private static final boolean IRIS = loaded("iris") || loaded("oculus");
    private static volatile boolean sodiumFailed;
    private static volatile boolean vanillaFailed;
    private static volatile boolean irisInUse = IRIS;
    private static volatile boolean markers;
    private static volatile boolean computed;
    private static long irisCheckedAt = Long.MIN_VALUE;
    private static Method irisInstance;
    private static Method irisShaderPackInUse;
    private static boolean irisResolved;

    private static boolean loaded(String id) {
        LoadingModList mods = LoadingModList.get();
        return mods != null && mods.getModFileById(id) != null;
    }

    public static boolean markersActive() {
        if (!computed) {
            markers = compute();
            computed = true;
        }
        return markers;
    }

    public static boolean sodiumPatchWanted() {
        return SODIUM && !FADE_IN && !sodiumFailed && WindFx.foliageEnabled() && WindFx.config().foliageWindOnSodium();
    }

    public static boolean vanillaActive() {
        return !SODIUM && markersActive();
    }

    private static boolean compute() {
        if (!WindFx.foliageEnabled() || FADE_IN || irisInUse) return false;
        if (SODIUM) return !sodiumFailed && WindFx.config().foliageWindOnSodium();
        return !vanillaFailed;
    }

    public static void tick() {
        long now = Util.getMillis();
        if (IRIS && (irisCheckedAt == Long.MIN_VALUE || now - irisCheckedAt >= IRIS_INTERVAL_MS)) {
            irisCheckedAt = now;
            irisInUse = queryIris();
        }
        boolean next = compute();
        boolean previous = markersActive();
        markers = next;
        computed = true;
        if (next != previous) Minecraft.getInstance().levelRenderer.allChanged();
    }

    public static void disableSodium(String reason) {
        if (sodiumFailed) return;
        sodiumFailed = true;
        LOGGER.warn("Foliage wind shader patch disabled until restart: {}", reason);
    }

    public static void disableVanilla(String reason, Throwable error) {
        if (vanillaFailed) return;
        vanillaFailed = true;
        LOGGER.warn("Foliage wind shader disabled until restart: {}", reason, error);
    }

    private static boolean queryIris() {
        try {
            if (!irisResolved) {
                irisResolved = true;
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisInstance = api.getMethod("getInstance");
                irisShaderPackInUse = api.getMethod("isShaderPackInUse");
            }
            if (irisInstance == null) return true;
            return (Boolean) irisShaderPackInUse.invoke(irisInstance.invoke(null));
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            irisInstance = null;
            return true;
        }
    }
}
