package com.evandev.spicedcider.client.render;

import com.evandev.spicedcider.compat.vista.VistaFeeds;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.Minecraft;

public final class DepthCopy {
    private TextureTarget screen;
    private TextureTarget feed;

    public TextureTarget matching(RenderTarget source) {
        if (VistaFeeds.rendering()) return feed = match(feed, source);
        return screen = match(screen, source);
    }

    private static TextureTarget match(TextureTarget target, RenderTarget source) {
        if (target != null && target.isStencilEnabled() != source.isStencilEnabled()) {
            target.destroyBuffers();
            target = null;
        }
        if (target == null) {
            target = new TextureTarget(source.width, source.height, true, Minecraft.ON_OSX);
            if (source.isStencilEnabled()) target.enableStencil();
        } else if (target.width != source.width || target.height != source.height) {
            target.resize(source.width, source.height, Minecraft.ON_OSX);
        }
        return target;
    }
}
