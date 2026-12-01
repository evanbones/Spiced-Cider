package com.evandev.spicedcider.compat.voxy;

import com.evandev.spicedcider.SpicedCider;
import me.cortex.voxy.client.config.VoxyConfig;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

import java.util.Locale;

public class VoxyGpuSupport {
    private static boolean unsupported;

    public static void check() {
        if (Boolean.getBoolean("spicedcider.forceVoxy")) return;
        String vendor = lower(GL11.glGetString(GL11.GL_VENDOR));
        String renderer = lower(GL11.glGetString(GL11.GL_RENDERER));
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        boolean intel = vendor.contains("intel") || renderer.contains("intel");
        unsupported = windows && intel && !GL.getCapabilities().GL_ARB_gpu_shader_int64;
        if (!unsupported) return;
        VoxyConfig config = VoxyConfig.CONFIG;
        if (config != null) config.enabled = false;
        SpicedCider.LOGGER.warn("Distant terrain is turned off: {} does not support 64-bit integers in shaders. Override with -Dspicedcider.forceVoxy=true.", renderer);
    }

    public static boolean unsupported() {
        return unsupported;
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
