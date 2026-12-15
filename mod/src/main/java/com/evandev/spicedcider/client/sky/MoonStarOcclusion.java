package com.evandev.spicedcider.client.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public final class MoonStarOcclusion {
    private static final float DISTANCE = 50.0F;
    private static final float ANGULAR_RADIUS = 0.155F;
    private static final int SEGMENTS = 24;
    private static final double STAR_DEPTH = 0.5;

    private static final Vector3f TANGENT = new Vector3f();
    private static final Vector3f BITANGENT = new Vector3f();
    private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);
    private static final Vector3f EAST = new Vector3f(1.0F, 0.0F, 0.0F);

    public static void drawMasked(Vector3f moonDirection, Matrix4f skyModelView, Runnable draw) {
        boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        int depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        RenderSystem.disableCull();
        disc(moonDirection, skyModelView, 0.0);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(false);
        GL11.glDepthRange(STAR_DEPTH, STAR_DEPTH);
        try {
            draw.run();
        } finally {
            GL11.glDepthRange(0.0, 1.0);
            disc(moonDirection, skyModelView, 1.0);
            RenderSystem.depthMask(depthWrite);
            RenderSystem.depthFunc(depthFunc);
            if (!depthTest) RenderSystem.disableDepthTest();
            if (cull) RenderSystem.enableCull();
        }
    }

    private static void disc(Vector3f direction, Matrix4f pose, double depth) {
        direction.cross(Math.abs(direction.y) < 0.9F ? UP : EAST, TANGENT).normalize();
        direction.cross(TANGENT, BITANGENT).normalize();
        float radius = DISTANCE * ANGULAR_RADIUS;
        float cx = direction.x * DISTANCE;
        float cy = direction.y * DISTANCE;
        float cz = direction.z * DISTANCE;

        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.colorMask(false, false, false, false);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        GL11.glDepthRange(depth, depth);

        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        builder.addVertex(pose, cx, cy, cz);
        for (int i = 0; i <= SEGMENTS; i++) {
            float angle = i * Mth.TWO_PI / SEGMENTS;
            float c = Mth.cos(angle) * radius;
            float s = Mth.sin(angle) * radius;
            builder.addVertex(pose, cx + TANGENT.x * c + BITANGENT.x * s,
                    cy + TANGENT.y * c + BITANGENT.y * s,
                    cz + TANGENT.z * c + BITANGENT.z * s);
        }
        BufferUploader.drawWithShader(builder.buildOrThrow());

        GL11.glDepthRange(0.0, 1.0);
        RenderSystem.colorMask(true, true, true, true);
    }
}
