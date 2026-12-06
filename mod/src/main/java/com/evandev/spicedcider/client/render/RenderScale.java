package com.evandev.spicedcider.client.render;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.mixin.minecraft.client.MinecraftRenderTargetAccessor;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class RenderScale {
    private static TextureTarget target;
    private static RenderTarget main;
    private static boolean active;

    public static boolean isActive() {
        return active;
    }

    public static int width(int fallback) {
        return active ? target.width : fallback;
    }

    public static int height(int fallback) {
        return active ? target.height : fallback;
    }

    public static void onBind(RenderTarget bound) {
        if (active && bound == target) {
            RenderSystem.viewport(0, 0, target.width, target.height);
        }
    }

    private static float factor() {
        return SpicedCiderConfig.CLIENT.renderScale.get() / 100.0F;
    }

    public static void begin() {
        Minecraft minecraft = Minecraft.getInstance();
        if (active || SpicedCiderConfig.CLIENT.renderScale.get() == 100 || minecraft.gameRenderer.currentEffect() != null) return;
        main = minecraft.getMainRenderTarget();
        Window window = minecraft.getWindow();
        int width = Math.max(1, Math.round(window.getWidth() * factor()));
        int height = Math.max(1, Math.round(window.getHeight() * factor()));
        if (target == null) {
            target = new TextureTarget(width, height, true, Minecraft.ON_OSX);
            target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        } else if (target.width != width || target.height != height) {
            target.resize(width, height, Minecraft.ON_OSX);
        }
        if (main.isStencilEnabled() && !target.isStencilEnabled()) {
            target.enableStencil();
        }
        target.clear(Minecraft.ON_OSX);
        ((MinecraftRenderTargetAccessor) minecraft).spicedcider$setMainRenderTarget(target);
        active = true;
        target.bindWrite(true);
    }

    public static void end() {
        if (!active) return;
        active = false;
        Minecraft minecraft = Minecraft.getInstance();
        ((MinecraftRenderTargetAccessor) minecraft).spicedcider$setMainRenderTarget(main);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, target.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
        GL30.glBlitFramebuffer(0, 0, target.width, target.height, 0, 0, main.width, main.height, GL11.GL_COLOR_BUFFER_BIT, target.width < main.width ? GL11.GL_NEAREST : GL11.GL_LINEAR);
        main.bindWrite(true);
        main = null;
    }

    public static void release() {
        if (target != null && !active) {
            target.destroyBuffers();
            target = null;
        }
    }
}
