package com.evandev.spicedcider.client.slime;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

import java.util.function.BiFunction;

public abstract class DyedSplatRenderType extends RenderType {
    private static final long SCROLL_MILLIS = 400000L;
    private static final BiFunction<Integer, Integer, RenderType> TYPES = Util.memoize(DyedSplatRenderType::build);

    private DyedSplatRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, bufferSize, crumbling, sort, setup, clear);
    }

    public static RenderType get(int width, int height) {
        return TYPES.apply(width, height);
    }

    private static RenderType build(int width, int height) {
        return create("spicedcider_dyed_splat", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true, CompositeState.builder()
                .setTextureState(new EmptyTextureStateShard(
                        () -> RenderSystem.setShaderTexture(0, DyedSplatTextures.gray(ModTextures.SLIME_ENTITY_OVERLAY)),
                        () -> {
                        }))
                .setCullState(NO_CULL)
                .setShaderState(new ShaderStateShard(ClientRegistry.ENTITY_OFFSET_SHADER))
                .setOverlayState(OVERLAY)
                .setLightmapState(LIGHTMAP)
                .setDepthTestState(EQUAL_DEPTH_TEST)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setTexturingState(new TexturingStateShard("spicedcider_splat_scroll", () -> {
                    float scroll = (float) (System.currentTimeMillis() % SCROLL_MILLIS) / SCROLL_MILLIS;
                    RenderSystem.setTextureMatrix(new Matrix4f().translation(0.0F, -scroll, 0.0F).scale(width / 64.0F, height / 64.0F, 1.0F));
                }, RenderSystem::resetTextureMatrix))
                .createCompositeState(false));
    }
}
