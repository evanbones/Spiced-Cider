package com.evandev.spicedcider.compat.voxy;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import me.cortex.voxy.client.core.model.bakery.SoftwareRasterizer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.InventoryMenu;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL12C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL21C;
import org.lwjgl.opengl.GL42C;
import org.lwjgl.opengl.GL43C;

public final class RoxyAtlasSnapshot {
    private static final int[] PACK_STATE = {
            GL11C.GL_PACK_ROW_LENGTH, GL11C.GL_PACK_SKIP_ROWS, GL11C.GL_PACK_SKIP_PIXELS, GL12C.GL_PACK_IMAGE_HEIGHT,
            GL11C.GL_PACK_SWAP_BYTES, GL11C.GL_PACK_LSB_FIRST, GL11C.GL_PACK_ALIGNMENT
    };

    public static boolean load(SoftwareRasterizer rasterizer) {
        if (GL.getCapabilities().glCopyImageSubData == 0L || GL.getCapabilities().glTexStorage2D == 0L) return false;
        RenderSystem.assertOnRenderThread();
        int atlas = Minecraft.getInstance().getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).getId();
        int previous = GL11C.glGetInteger(GL11C.GL_TEXTURE_BINDING_2D);
        int packBuffer = GL11C.glGetInteger(GL21C.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] packState = new int[PACK_STATE.length];
        for (int i = 0; i < PACK_STATE.length; i++) packState[i] = GL11C.glGetInteger(PACK_STATE[i]);
        int copy = 0;
        try {
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, atlas);
            int width = GL11C.glGetTexLevelParameteri(GL11C.GL_TEXTURE_2D, 0, GL11C.GL_TEXTURE_WIDTH);
            int height = GL11C.glGetTexLevelParameteri(GL11C.GL_TEXTURE_2D, 0, GL11C.GL_TEXTURE_HEIGHT);
            if (width <= 0 || height <= 0) return false;
            while (GL11C.glGetError() != GL11C.GL_NO_ERROR) {
            }
            copy = GL11C.glGenTextures();
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, copy);
            GL42C.glTexStorage2D(GL11C.GL_TEXTURE_2D, 1, GL11C.GL_RGBA8, width, height);
            GL43C.glCopyImageSubData(atlas, GL11C.GL_TEXTURE_2D, 0, 0, 0, 0, copy, GL11C.GL_TEXTURE_2D, 0, 0, 0, 0, width, height, 1);
            if (GL11C.glGetError() != GL11C.GL_NO_ERROR) return false;
            GL15C.glBindBuffer(GL21C.GL_PIXEL_PACK_BUFFER, 0);
            for (int parameter : PACK_STATE) GL11C.glPixelStorei(parameter, parameter == GL11C.GL_PACK_ALIGNMENT ? 4 : 0);
            int[] pixels = new int[width * height];
            GL11C.glGetTexImage(GL11C.GL_TEXTURE_2D, 0, GL11C.GL_RGBA, GL11C.GL_UNSIGNED_BYTE, pixels);
            rasterizer.setSamplerTexture(pixels, width, height);
            return true;
        } finally {
            for (int i = 0; i < PACK_STATE.length; i++) GL11C.glPixelStorei(PACK_STATE[i], packState[i]);
            GL15C.glBindBuffer(GL21C.GL_PIXEL_PACK_BUFFER, packBuffer);
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, previous);
            if (copy != 0) GlStateManager._deleteTexture(copy);
        }
    }
}
