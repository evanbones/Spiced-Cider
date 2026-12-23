package com.evandev.spicedcider.compat.polytone;

import com.evandev.spicedcider.client.handlantern.HandLanternCone;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.mehvahdjukaar.polytone.api.IShaderInputs;
import net.mehvahdjukaar.polytone.compat.CompatHandler;
import net.mehvahdjukaar.polytone.content.shaders.GLHelper;
import net.mehvahdjukaar.polytone.content.shaders.LevelRenderPassTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class HandLanternCones {
    private static final int MAX = HandLanternCone.MAX_CONES;
    private static final Map<Object, double[]> CONES = new IdentityHashMap<>();
    private static final Int2IntOpenHashMap UPLOADED = new Int2IntOpenHashMap();
    private static final float[] POSITIONS = new float[MAX * 4];
    private static final float[] DIRECTIONS = new float[MAX * 4];
    private static final float[] COLORS = new float[MAX * 4];
    private static int color = -1;
    private static int version;
    private static int packedVersion = -1;
    private static int packSerial;
    private static int count;
    private static Vec3 packedCamera = Vec3.ZERO;

    static {
        UPLOADED.defaultReturnValue(Integer.MIN_VALUE);
    }

    public static boolean refreshColor() {
        int resolved = PolytoneLodLight.lightColor(Blocks.LANTERN.defaultBlockState());
        if (resolved != color) {
            color = resolved;
            version++;
        }
        return color != -1 && !CompatHandler.irisShaderPackActive();
    }

    public static void set(Object key, double[] cone) {
        CONES.put(key, cone.clone());
        version++;
    }

    public static void remove(Object key) {
        if (CONES.remove(key) != null) version++;
    }

    public static void bind(IShaderInputs inputs) {
        int program = inputs.programId();
        Minecraft minecraft = Minecraft.getInstance();
        boolean active = !CONES.isEmpty() && color != -1 && LevelRenderPassTracker.isInLevelPass()
                && LevelRenderPassTracker.currentLevel() == minecraft.level && !CompatHandler.irisShaderPackActive();
        if (!active) {
            if (UPLOADED.remove(program) != Integer.MIN_VALUE) {
                GLHelper.setProgramUniform(program, HandLanternCone.VERTEX_COUNT, 0);
                GLHelper.setProgramUniform(program, HandLanternCone.PIXEL_COUNT, 0);
                GLHelper.setProgramUniform(program, HandLanternCone.AURA_ONLY, 0);
            }
            return;
        }
        Vec3 camera = LevelRenderPassTracker.currentCamera().getPosition();
        if (packedVersion != version || !camera.equals(packedCamera)) pack(camera);
        if (UPLOADED.get(program) == packSerial) return;
        UPLOADED.put(program, packSerial);
        GLHelper.setProgramUniform4fv(program, "CiderConePos", POSITIONS);
        GLHelper.setProgramUniform4fv(program, "CiderConeDir", DIRECTIONS);
        GLHelper.setProgramUniform4fv(program, "CiderConeColor", COLORS);
        boolean pixel = GLHelper.usesUniform(program, HandLanternCone.PIXEL_COUNT);
        GLHelper.setProgramUniform(program, HandLanternCone.VERTEX_COUNT, count);
        GLHelper.setProgramUniform(program, HandLanternCone.PIXEL_COUNT, pixel ? count : 0);
        GLHelper.setProgramUniform(program, HandLanternCone.AURA_ONLY, pixel ? 1 : 0);
    }

    public static int packFor(Vec3 camera) {
        if (CONES.isEmpty() || color == -1) return 0;
        if (packedVersion != version || !camera.equals(packedCamera)) pack(camera);
        return count;
    }

    public static float[] positions() {
        return POSITIONS;
    }

    public static float[] directions() {
        return DIRECTIONS;
    }

    public static float[] colors() {
        return COLORS;
    }

    private static void pack(Vec3 camera) {
        packedVersion = version;
        packedCamera = camera;
        packSerial++;
        List<double[]> cones = new ArrayList<>(CONES.values());
        if (cones.size() > MAX) {
            cones.sort(Comparator.comparingDouble(cone -> camera.distanceToSqr(cone[0], cone[1], cone[2])));
        }
        count = Math.min(MAX, cones.size());
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        for (int i = 0; i < count; i++) {
            double[] cone = cones.get(i);
            int j = i * 4;
            POSITIONS[j] = (float) (cone[0] - camera.x);
            POSITIONS[j + 1] = (float) (cone[1] - camera.y);
            POSITIONS[j + 2] = (float) (cone[2] - camera.z);
            POSITIONS[j + 3] = (float) cone[6];
            DIRECTIONS[j] = (float) cone[3];
            DIRECTIONS[j + 1] = (float) cone[4];
            DIRECTIONS[j + 2] = (float) cone[5];
            COLORS[j] = r;
            COLORS[j + 1] = g;
            COLORS[j + 2] = b;
            COLORS[j + 3] = 1.0F;
        }
    }
}
