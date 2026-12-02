package com.evandev.spicedcider.client.abyss;

import com.evandev.spicedcider.SpicedCider;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.lang.ref.WeakReference;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class AbyssFog {
    public static final ResourceKey<Biome> BIOME = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "abyss"));

    private static final float FOG_START = 4.0F;
    private static final float FOG_END = 40.0F;
    private static final float VISION_FOG_START = 12.0F;
    private static final float VISION_FOG_END = 80.0F;
    private static final float TRANSITION_SECONDS = 1.5F;
    private static final float[] DARK = {0.03F, 0.075F, 0.12F};
    private static final float[] VISION = {0.06F, 0.13F, 0.2F};

    private static float weight;
    private static float vision;
    private static long lastNanos;
    private static WeakReference<ClientLevel> lastLevel = new WeakReference<>(null);

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        Camera camera = event.getCamera();
        boolean water = event.getType() == FogType.WATER;
        float target = water && level.getBiome(camera.getBlockPosition()).is(BIOME) ? 1.0F : 0.0F;
        float visionTarget = visionStrength(camera, (float) event.getPartialTick());
        long now = System.nanoTime();
        if (lastLevel.get() != level || lastNanos == 0) {
            lastLevel = new WeakReference<>(level);
            weight = target;
            vision = visionTarget;
        } else {
            float seconds = Math.min((now - lastNanos) / 1.0E9F, 1.0F);
            float blend = 1.0F - (float) Math.exp(-seconds / (TRANSITION_SECONDS / 3.0F));
            weight += (target - weight) * blend;
            vision += (visionTarget - vision) * blend;
        }
        lastNanos = now;
        if (!water || weight < 0.001F) return;

        float fogEnd = Mth.lerp(vision, FOG_END, VISION_FOG_END);
        float fogStart = Mth.lerp(vision, FOG_START, VISION_FOG_START);
        if (event.getFarPlaneDistance() <= fogEnd) return;

        float baseFar = event.getFarPlaneDistance();
        float far = 1.0F / Mth.lerp(weight, 1.0F / baseFar, 1.0F / fogEnd);
        float startRatio = Mth.lerp(weight, event.getNearPlaneDistance() / baseFar, fogStart / fogEnd);
        event.setNearPlaneDistance(far * startRatio);
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (weight < 0.001F || event.getCamera().getFluidInCamera() != FogType.WATER) return;
        event.setRed(Mth.lerp(weight, event.getRed(), Mth.lerp(vision, DARK[0], VISION[0])));
        event.setGreen(Mth.lerp(weight, event.getGreen(), Mth.lerp(vision, DARK[1], VISION[1])));
        event.setBlue(Mth.lerp(weight, event.getBlue(), Mth.lerp(vision, DARK[2], VISION[2])));
    }

    private static float visionStrength(Camera camera, float partialTick) {
        if (!(camera.getEntity() instanceof LivingEntity entity)) return 0.0F;
        if (entity.hasEffect(MobEffects.CONDUIT_POWER)) return 1.0F;
        if (entity.hasEffect(MobEffects.NIGHT_VISION)) return GameRenderer.getNightVisionScale(entity, partialTick);
        return 0.0F;
    }
}
