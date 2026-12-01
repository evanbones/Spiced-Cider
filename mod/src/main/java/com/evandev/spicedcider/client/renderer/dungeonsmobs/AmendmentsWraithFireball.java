package com.evandev.spicedcider.client.renderer.dungeonsmobs;

import com.evandev.spicedcider.entities.dungeonsmobs.WraithFireball;
import net.mehvahdjukaar.amendments.AmendmentsClient;
import net.mehvahdjukaar.amendments.client.renderers.Fireball3DRenderer;
import net.mehvahdjukaar.amendments.configs.ClientConfigs;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;

final class AmendmentsWraithFireball {
    private static final float SCALE = 0.75F * 0.75F;

    @Nullable
    static EntityRenderer<WraithFireball> create(EntityRendererProvider.Context context) {
        if (!ClientConfigs.FIREBALL_3D.get()) {
            return null;
        }
        return new Fireball3DRenderer<>(context, SCALE, WraithFireballRenderers.BALL_TEXTURE, WraithFireballRenderers.OVERLAY_TEXTURE,
                null, AmendmentsClient.MEDIUM_THROWN_BALL, true);
    }
}
