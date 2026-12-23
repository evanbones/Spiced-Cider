package com.evandev.spicedcider.client;

import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class TickInput {
    private static boolean resolved;
    @Nullable
    private static MethodHandle ixerisReplay;

    public static void drain() {
        if (!resolved) {
            ixerisReplay = findIxerisReplay();
            resolved = true;
        }
        if (ixerisReplay == null) {
            GLFW.glfwPollEvents();
            return;
        }
        try {
            ixerisReplay.invokeExact();
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    @Nullable
    private static MethodHandle findIxerisReplay() {
        if (!ModList.get().isLoaded("ixeris")) return null;
        try {
            Class<?> api = Class.forName("me.decce.ixeris.api.IxerisApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            if (!(boolean) api.getMethod("isEnabled").invoke(instance)) return null;
            Class<?> dispatcher = Class.forName("me.decce.ixeris.core.threading.RenderThreadDispatcher");
            return MethodHandles.publicLookup().findStatic(dispatcher, "replayQueue", MethodType.methodType(void.class));
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
