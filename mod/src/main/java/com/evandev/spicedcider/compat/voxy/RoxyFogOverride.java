package com.evandev.spicedcider.compat.voxy;

import com.evandev.spicedcider.SpicedCider;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.fml.ModList;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public final class RoxyFogOverride {
    private static final String FOG_PATCH = "net.rasanovum.roxy.fog.RoxyVoxyFogPatch";
    private static final Handles HANDLES = lookup();
    private static boolean pending;
    private static boolean active;
    private static float start;
    private static float end;
    private static FogShape shape = FogShape.SPHERE;

    public static void overrideTerrainFog(float fogStart, float fogEnd, FogShape fogShape) {
        if (HANDLES == null) return;
        pending = true;
        start = fogStart;
        end = fogEnd;
        shape = fogShape;
    }

    public static void clear() {
        pending = false;
        active = false;
    }

    public static void apply() {
        if (!pending) return;
        pending = false;
        RenderSystem.setShaderFogStart(start);
        RenderSystem.setShaderFogEnd(end);
        RenderSystem.setShaderFogShape(shape);
        HANDLES.mode.setVolatile(shape == FogShape.CYLINDER ? 2 : 1);
        active = true;
    }

    public static void fillTerrainFog() {
        if (!active || end - start < 1.0F || !(boolean) HANDLES.supported.getVolatile()) return;
        float scale = 1.0F / (end - start);
        HANDLES.range[0] = scale;
        HANDLES.range[1] = -start * scale;
        HANDLES.range[2] = 1.0F;
        HANDLES.range[3] = shape == FogShape.CYLINDER ? 2.0F : 1.0F;
        System.arraycopy(RenderSystem.getShaderFogColor(), 0, HANDLES.colour, 0, 4);
        HANDLES.prepared.setVolatile(true);
    }

    private static Handles lookup() {
        if (!ModList.get().isLoaded("roxy")) return null;
        try {
            Class<?> patch = Class.forName(FOG_PATCH, false, RoxyFogOverride.class.getClassLoader());
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(patch, MethodHandles.lookup());
            return new Handles(
                    lookup.findStaticVarHandle(patch, "extendedFogMode", int.class),
                    lookup.findStaticVarHandle(patch, "normalFogShaderSupport", boolean.class),
                    lookup.findStaticVarHandle(patch, "terrainFogPrepared", boolean.class),
                    (float[]) lookup.findStaticVarHandle(patch, "terrainFogEnd", float[].class).get(),
                    (float[]) lookup.findStaticVarHandle(patch, "terrainFogColour", float[].class).get());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            SpicedCider.LOGGER.warn("Could not reach Roxy's terrain fog; distant terrain uses Roxy's own fog range", e);
            return null;
        }
    }

    private record Handles(VarHandle mode, VarHandle supported, VarHandle prepared, float[] range, float[] colour) {
    }
}
