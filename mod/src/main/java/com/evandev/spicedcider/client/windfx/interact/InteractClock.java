package com.evandev.spicedcider.client.windfx.interact;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;

public final class InteractClock {
    private static long pausedTotal;
    private static long pauseStart;
    private static boolean paused;

    public static void poll() {
        boolean now = Minecraft.getInstance().isPaused();
        long wall = Util.getMillis();
        if (now && !paused) {
            paused = true;
            pauseStart = wall;
        } else if (!now && paused) {
            paused = false;
            pausedTotal += wall - pauseStart;
        }
    }

    public static boolean paused() {
        return paused;
    }

    public static long now() {
        return (paused ? pauseStart : Util.getMillis()) - pausedTotal;
    }
}
