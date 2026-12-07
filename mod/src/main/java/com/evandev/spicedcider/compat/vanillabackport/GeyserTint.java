package com.evandev.spicedcider.compat.vanillabackport;

import org.jetbrains.annotations.Nullable;

public final class GeyserTint {
    public static final float[] CALCITE = {0.86F, 0.94F, 1.0F};
    public static final float[] SULFUR = {1.0F, 0.96F, 0.7F};

    @Nullable
    public static float[] current;

    public static void run(@Nullable float[] tint, Runnable action) {
        float[] previous = current;
        current = tint;
        try {
            action.run();
        } finally {
            current = previous;
        }
    }
}
