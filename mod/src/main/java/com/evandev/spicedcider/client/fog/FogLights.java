package com.evandev.spicedcider.client.fog;

import com.evandev.spicedcider.client.handlantern.HandLanternCone;
import com.evandev.spicedcider.compat.polytone.FogPointLights;
import com.evandev.spicedcider.compat.polytone.HandLanternCones;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class FogLights {
    private static final int MAX_POINTS = 16;
    private static final float POINT_RANGE = 96.0F;
    private static final boolean POLYTONE = ModList.get().isLoaded("polytone");
    private static final boolean LANTERNS = POLYTONE && ModList.get().isLoaded("lambdynlights");
    private static final float[] positions = new float[MAX_POINTS * 4];
    private static final float[] colors = new float[MAX_POINTS * 4];

    static void upload(ShaderInstance shader, Vec3 camera, float partialTick) {
        int points = POLYTONE ? FogPointLights.pack(camera, positions, colors, MAX_POINTS, POINT_RANGE) : 0;
        int beams = LANTERNS ? HandLanternCones.packFor(camera) : 0;
        int zones = FogClearing.pack(camera, partialTick);
        shader.safeGetUniform("PointCount").set(points);
        shader.safeGetUniform("BeamCount").set(beams);
        shader.safeGetUniform("ZoneCount").set(zones);
        shader.safeGetUniform("BeamShape").set((float) HandLanternCone.BASE_RADIUS, (float) HandLanternCone.SPREAD, (float) HandLanternCone.RANGE, (float) HandLanternCone.END_FADE);
        if (points + beams + zones == 0) return;
        int program = shader.getId();
        int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GlStateManager._glUseProgram(program);
        if (points > 0) {
            array(program, "PointPos", positions);
            array(program, "PointColor", colors);
        }
        if (beams > 0) {
            array(program, "BeamPos", HandLanternCones.positions());
            array(program, "BeamDir", HandLanternCones.directions());
            array(program, "BeamColor", HandLanternCones.colors());
        }
        if (zones > 0) array(program, "ClearZone", FogClearing.packed());
        GlStateManager._glUseProgram(previous);
    }

    private static void array(int program, String name, float[] values) {
        int location = GL20.glGetUniformLocation(program, name);
        if (location >= 0) GL20.glUniform4fv(location, values);
    }
}
