package com.evandev.spicedcider.client.renderer.dungeonsmobs;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.entities.dungeonsmobs.WraithFireball;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

public class WraithFireballRenderers {
    static final ResourceLocation FLAT_TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/projectile/wraith_fireball.png");
    static final ResourceLocation BALL_TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/projectile/wraith_fireball_3d.png");
    static final ResourceLocation OVERLAY_TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/projectile/wraith_fireball_3d_overlay.png");

    public static EntityRenderer<WraithFireball> create(EntityRendererProvider.Context context) {
        if (ModList.get().isLoaded("amendments")) {
            EntityRenderer<WraithFireball> renderer = AmendmentsWraithFireball.create(context);
            if (renderer != null) {
                return renderer;
            }
        }
        return new FlatWraithFireballRenderer(context);
    }
}
