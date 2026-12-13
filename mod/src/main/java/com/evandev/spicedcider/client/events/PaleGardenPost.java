package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.SpicedCider;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class PaleGardenPost {
    public static final String EFFECT = "spicedcider:pale_garden";
    private static final ResourceLocation CHAIN = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "shaders/post/pale_garden.json");
    private static final float MIN_WEIGHT = 0.001F;

    private static final Matrix4f INVERSE_PROJECTION = new Matrix4f();

    private static PostChain chain;
    private static boolean failed;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        if (PaleGardenFog.weight() < MIN_WEIGHT || PaleGardenFog.greyWeight() < MIN_WEIGHT || failed) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.gameRenderer.getMainCamera().getFluidInCamera() != FogType.NONE) return;

        event.getProjectionMatrix().invert(INVERSE_PROJECTION);
        RenderTarget main = minecraft.getMainRenderTarget();
        PostChain postChain = chain(minecraft, main);
        if (postChain == null) return;
        postChain.process(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        main.bindWrite(false);
    }

    public static void applyUniforms(EffectInstance effect) {
        float[] fogColor = RenderSystem.getShaderFogColor();
        effect.safeGetUniform("FogColor").set(fogColor[0], fogColor[1], fogColor[2]);
        effect.safeGetUniform("FogRange").set(PaleGardenFog.fogStart(), PaleGardenFog.fogEnd());
        effect.safeGetUniform("InvProjMat").set(INVERSE_PROJECTION);
        effect.safeGetUniform("HeartProximity").set(PaleGardenFog.greyWeight());
    }

    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> close());
    }

    private static PostChain chain(Minecraft minecraft, RenderTarget main) {
        if (chain == null) {
            try {
                chain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(), main, CHAIN);
                chain.resize(main.width, main.height);
            } catch (Exception exception) {
                SpicedCider.LOGGER.error("Failed to load the Creaking Heart shader", exception);
                failed = true;
                chain = null;
                return null;
            }
        } else if (chain.getTempTarget("swap").width != main.width || chain.getTempTarget("swap").height != main.height) {
            chain.resize(main.width, main.height);
        }
        return chain;
    }

    private static void close() {
        if (chain != null) chain.close();
        chain = null;
        failed = false;
    }
}
