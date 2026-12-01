package com.evandev.spicedcider.client.renderer.dungeonsmobs;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.models.dungeonsmobs.WraithModel;
import com.evandev.spicedcider.entities.dungeonsmobs.Wraith;
import com.evandev.spicedcider.registry.ModModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WraithRenderer extends MobRenderer<Wraith, WraithModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/wraith/wraith.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/wraith/wraith_glow.png");

    public WraithRenderer(EntityRendererProvider.Context context) {
        super(context, new WraithModel(context.bakeLayer(ModModelLayers.WRAITH)), 0.5F);
        this.addLayer(new PulsingGlowLayer<>(this, GLOW, 0.1F, 1.0F, 0.25F));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(Wraith entity) {
        return TEXTURE;
    }

    @Override
    protected @Nullable RenderType getRenderType(Wraith entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(TEXTURE) : null;
        }
        return RenderType.entityTranslucent(TEXTURE);
    }
}
