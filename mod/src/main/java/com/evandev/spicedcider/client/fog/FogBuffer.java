package com.evandev.spicedcider.client.fog;

import com.evandev.spicedcider.compat.vista.VistaFeeds;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

final class FogBuffer extends TextureTarget {
    private static FogBuffer screen;
    private static FogBuffer feed;
    private static int colorFramebuffer;

    private FogBuffer(int width, int height) {
        super(width, height, false, Minecraft.ON_OSX);
    }

    static FogBuffer sized(int width, int height) {
        if (VistaFeeds.rendering()) return feed = sized(feed, width, height);
        return screen = sized(screen, width, height);
    }

    private static FogBuffer sized(FogBuffer buffer, int width, int height) {
        if (buffer == null) return new FogBuffer(width, height);
        if (buffer.width != width || buffer.height != height) buffer.resize(width, height, Minecraft.ON_OSX);
        return buffer;
    }

    static void bindColor(RenderTarget target) {
        if (colorFramebuffer == 0) colorFramebuffer = GlStateManager.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, colorFramebuffer);
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, target.getColorTextureId(), 0);
    }

    static void release() {
        if (screen != null) screen.destroyBuffers();
        if (feed != null) feed.destroyBuffers();
        screen = null;
        feed = null;
    }

    @Override
    public void createBuffers(int width, int height, boolean clearError) {
        super.createBuffers(width, height, clearError);
        GlStateManager._bindTexture(colorTextureId);
        GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA16F, width, height, 0, GL11.GL_RGBA, GL11.GL_FLOAT, null);
        GlStateManager._bindTexture(0);
    }
}
