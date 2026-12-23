package com.evandev.spicedcider.compat.voxy;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class LodDepth {
    private static final Matrix4f inverse = new Matrix4f();
    private static int texture;
    private static boolean zeroToOne;
    private static boolean fresh;

    public static void capture(int depthTexture, Matrix4fc viewProjection, boolean zeroToOneDepth) {
        texture = depthTexture;
        viewProjection.invert(inverse);
        zeroToOne = zeroToOneDepth;
        fresh = true;
    }

    public static boolean take() {
        boolean available = fresh;
        fresh = false;
        return available;
    }

    public static int texture() {
        return texture;
    }

    public static Matrix4f inverse() {
        return inverse;
    }

    public static boolean zeroToOne() {
        return zeroToOne;
    }
}
