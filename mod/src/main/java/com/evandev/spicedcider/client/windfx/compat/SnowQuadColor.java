package com.evandev.spicedcider.client.windfx.compat;

import com.evandev.spicedcider.client.windfx.foliage.FoliageVertexData;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class SnowQuadColor {
    private static volatile MethodHandle getter;
    private static volatile boolean failed;

    public static int keepMarker(Object quad, int vertex, int color) {
        int alpha = (existing(quad, vertex) >>> 24) & 0xFF;
        if (alpha < FoliageVertexData.PLANT_BASE || alpha > FoliageVertexData.COLUMN_MAX) return color;
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static int existing(Object quad, int vertex) {
        MethodHandle handle = getter;
        if (handle == null) {
            if (failed) return -1;
            try {
                Class<?> view = Class.forName("net.fabricmc.fabric.api.renderer.v1.mesh.QuadView", false, quad.getClass().getClassLoader());
                handle = MethodHandles.publicLookup().findVirtual(view, "color", MethodType.methodType(int.class, int.class));
                getter = handle;
            } catch (ReflectiveOperationException | RuntimeException exception) {
                failed = true;
                return -1;
            }
        }
        try {
            return (int) handle.invoke(quad, vertex);
        } catch (Throwable throwable) {
            return -1;
        }
    }
}
