package com.evandev.spicedcider.client.fog;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.render.DepthCopy;
import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.state.WindState;
import com.evandev.spicedcider.compat.voxy.LodDepth;
import com.evandev.spicedcider.compat.voxy.VoxyBridge;
import com.evandev.spicedcider.compat.voxy.VoxyFog;
import com.evandev.spicedcider.compat.voxy.VoxyIngest;
import com.evandev.spicedcider.config.FogQuality;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.weather.client.GroundFog;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.io.IOException;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public final class VolumetricFog {
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "volumetric_fog");
    private static final ResourceLocation UPSAMPLE_SHADER = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "volumetric_fog_upsample");
    private static final int FAR_CELLS = 72;
    private static final int FAR_CELL_MIN = 16;
    private static final int FAR_CELL_MAX = 128;
    private static final float EXTINCTION = 0.075F;
    private static final float SUNSET_GLOW = 0.4F;
    private static final float DAY_GLOW = 0.08F;
    private static final float SUN_HAZE = 0.25F;
    private static final float NIGHT_GLOW = 0.15F;
    private static final float VEIL_DENSITY = 1.6F;
    private static final float WIND_DRIFT = 0.6F;
    private static final float WIND_GUST_DRIFT = 2.4F;

    private static ShaderInstance shader;
    private static ShaderInstance upsampleShader;
    private static final DepthCopy DEPTH_COPY = new DepthCopy();
    private static TextureTarget depthCopy;
    private static final FogField near = new FogField(40, 16, 4, 0, false);
    private static final FogField far = new FogField(FAR_CELLS, 32, 2, 4, true);
    private static float lodDistance;
    private static float driftX;
    private static float driftZ;
    private static long lastNanos;
    private static float sunVeil;
    private static long veilNanos;

    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION), loaded -> shader = loaded);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), UPSAMPLE_SHADER, DefaultVertexFormat.POSITION), loaded -> upsampleShader = loaded);
    }

    public static FogQuality quality() {
        return SpicedCiderConfig.CLIENT_SPEC.isLoaded() ? SpicedCiderConfig.CLIENT.volumetricFog.get() : FogQuality.OFF;
    }

    public static boolean enabled() {
        return shader != null && upsampleShader != null && quality() != FogQuality.OFF && SpicedCiderConfig.feature("fogWeather");
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Vec3 position = minecraft.gameRenderer.getMainCamera().getPosition();
        if (level == null || level.dimension() != Level.OVERWORLD) FogClearing.reset();
        else FogClearing.tick(level, position);
        if (level == null || !enabled() || level.dimension() != Level.OVERWORLD) {
            near.reset();
            far.reset();
            FogBuffer.release();
            return;
        }
        near.tick(level, position);
        lodDistance = VoxyIngest.available() ? VoxyBridge.lodDistance() : 0.0F;
        if (lodDistance <= quality().distance || !FogField.active(level)) {
            far.reset();
            return;
        }
        int cell = Mth.smallestEncompassingPowerOfTwo(Mth.ceil(lodDistance * 2.0F / (FAR_CELLS - 8)));
        far.cell(Mth.clamp(cell, FAR_CELL_MIN, FAR_CELL_MAX));
        far.tick(level, position);
    }

    public static float sunVeil() {
        return sunVeil;
    }

    private static void updateSunVeil(Vec3 position, float partialTick) {
        long now = System.nanoTime();
        float seconds = Math.min((now - veilNanos) / 1.0E9F, 0.25F);
        veilNanos = now;
        float density = enabled() ? near.densityAt(position) : GroundFog.cameraDensity();
        float target = Mth.clamp(density * VEIL_DENSITY, 0.0F, 1.0F) * FogClearing.remaining(position, partialTick);
        sunVeil += (target - sunVeil) * (1.0F - (float) Math.exp(-seconds * 2.0F));
    }

    static float night(float dayTime) {
        if (dayTime < 12500.0F || dayTime > 23500.0F) return 0.0F;
        if (dayTime < 13500.0F) return (float) Mth.smoothstep((dayTime - 12500.0F) / 1000.0F);
        if (dayTime > 22500.0F) return 1.0F - (float) Mth.smoothstep((dayTime - 22500.0F) / 1000.0F);
        return 1.0F;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
        boolean lodDepth = LodDepth.take();
        updateSunVeil(event.getCamera().getPosition(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || !near.any() && !far.any() || !enabled() || level.dimension() != Level.OVERWORLD) return;
        Camera camera = event.getCamera();
        if (camera.getFluidInCamera() != FogType.NONE) return;
        if (camera.getEntity() instanceof LivingEntity living && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS))) return;

        long now = System.nanoTime();
        float seconds = lastNanos == 0 ? 0.0F : Math.min((now - lastNanos) / 1.0E9F, 0.25F);
        lastNanos = now;
        WindState wind = WindFx.state();
        float speed = WIND_DRIFT + WIND_GUST_DRIFT * Mth.clamp(wind.ambientStrength(), 0.0F, 1.0F);
        driftX += wind.directionX() * speed * seconds;
        driftZ += wind.directionZ() * speed * seconds;
        if (Math.abs(driftX) > 50000.0F || Math.abs(driftZ) > 50000.0F) {
            driftX = 0.0F;
            driftZ = 0.0F;
        }

        FogQuality quality = quality();
        boolean farFog = far.any();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 position = camera.getPosition();
        RenderTarget main = minecraft.getMainRenderTarget();
        depthCopy = DEPTH_COPY.matching(main);
        depthCopy.copyDepthFrom(main);
        main.bindWrite(false);

        float timeOfDay = level.getTimeOfDay(partialTick);
        float angle = timeOfDay * Mth.TWO_PI;
        float sunX = -Mth.sin(angle);
        float sunY = Mth.cos(angle);
        float daylight = Mth.clamp(sunY * 2.0F + 0.5F, 0.0F, 1.0F);
        float[] sunrise = level.effects().getSunriseColor(timeOfDay, partialTick);
        float sunset = sunrise == null ? 0.0F : sunrise[3];
        float red = sunrise == null ? 1.0F : Mth.lerp(sunset, 1.0F, sunrise[0]);
        float green = sunrise == null ? 0.92F : Mth.lerp(sunset, 0.92F, sunrise[1]);
        float blue = sunrise == null ? 0.8F : Mth.lerp(sunset, 0.8F, sunrise[2]);
        float clear = 1.0F - level.getRainLevel(partialTick) * 0.8F;
        float glow = (SUNSET_GLOW * sunset + DAY_GLOW * daylight) * clear;
        float haze = SUN_HAZE * daylight * clear;
        float dirX = sunX, dirY = sunY;
        if (sunY < -0.1F) {
            dirX = -sunX;
            dirY = -sunY;
            red = 0.6F;
            green = 0.7F;
            blue = 1.0F;
            glow = NIGHT_GLOW * clear * level.getMoonBrightness();
            haze = 0.0F;
        }
        float rain = level.getRainLevel(partialTick);
        float storm = 1.0F - level.getThunderLevel(partialTick) * 0.5F;
        float ambientRed = (daylight * 0.94F + 0.06F) * (1.0F - rain * 0.5F) * storm;
        float ambientBlue = (daylight * 0.91F + 0.09F) * (1.0F - rain * 0.4F) * storm;
        if (camera.getEntity() instanceof LivingEntity living && living.hasEffect(MobEffects.NIGHT_VISION)) {
            float vision = GameRenderer.getNightVisionScale(living, partialTick);
            ambientRed = Mth.lerp(vision, ambientRed, 1.0F);
            ambientBlue = Mth.lerp(vision, ambientBlue, 1.0F);
        }
        float flash = level.getSkyFlashTime() > 0 ? 0.25F : 0.0F;

        Matrix4f inverse = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert();
        int viewportX = GlStateManager.Viewport.x();
        int viewportY = GlStateManager.Viewport.y();
        int viewportWidth = GlStateManager.Viewport.width();
        int viewportHeight = GlStateManager.Viewport.height();
        int divisor = Math.max(1, Mth.positiveCeilDiv(main.height, quality.maxLines));
        FogBuffer buffer = divisor == 1 ? null : FogBuffer.sized(Mth.positiveCeilDiv(main.width, divisor), Mth.positiveCeilDiv(main.height, divisor));

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        if (buffer == null) {
            blendFog();
        } else {
            buffer.bindWrite(true);
            RenderSystem.disableBlend();
        }
        RenderSystem.setShader(() -> shader);
        shader.setSampler("DepthSampler", depthCopy.getDepthTextureId());
        shader.setSampler("FieldA", near.textureA());
        shader.setSampler("FieldB", near.textureB());
        shader.setSampler("FarFieldA", farFog ? far.textureA() : near.textureA());
        shader.setSampler("FarFieldB", farFog ? far.textureB() : near.textureB());
        shader.setSampler("LodDepthSampler", lodDepth ? LodDepth.texture() : depthCopy.getDepthTextureId());
        shader.safeGetUniform("InvViewProjMat").set(inverse);
        shader.safeGetUniform("NoiseOrigin").set((float) (position.x % 65536.0), (float) position.y, (float) (position.z % 65536.0));
        shader.safeGetUniform("FieldOrigin").set(near.originX(position), near.originZ(position));
        shader.safeGetUniform("FieldInvSize").set(near.inverseSize());
        shader.safeGetUniform("FarFieldOrigin").set(farFog ? far.originX(position) : 0.0F, farFog ? far.originZ(position) : 0.0F);
        shader.safeGetUniform("FarFieldInvSize").set(farFog ? far.inverseSize() : 0.0F);
        shader.safeGetUniform("FarDist").set(farFog ? lodDistance : 0.0F);
        shader.safeGetUniform("FarSteps").set((float) quality.farSteps);
        shader.safeGetUniform("FarLayer").set(far.minY(), far.maxY());
        shader.safeGetUniform("LodInvViewProjMat").set(lodDepth ? LodDepth.inverse() : inverse);
        shader.safeGetUniform("LodDepthMode").set(lodDepth ? 1.0F : 0.0F, lodDepth && LodDepth.zeroToOne() ? 1.0F : 0.0F);
        float[] horizon = RenderSystem.getShaderFogColor();
        shader.safeGetUniform("HorizonColor").set(horizon[0], horizon[1], horizon[2]);
        shader.safeGetUniform("TerrainFog").set(VoxyFog.terrainFogStart(), VoxyFog.terrainFogEnd());
        shader.safeGetUniform("CameraY").set((float) position.y);
        shader.safeGetUniform("SunDir").set(dirX, dirY, 0.0F);
        shader.safeGetUniform("SunColor").set(red, green, blue);
        shader.safeGetUniform("SunGlow").set(glow);
        shader.safeGetUniform("SunHaze").set(haze);
        shader.safeGetUniform("Wind").set(driftX, driftZ);
        shader.safeGetUniform("Time").set(1.0F);
        shader.safeGetUniform("Steps").set((float) quality.steps);
        shader.safeGetUniform("MaxDist").set(quality.distance);
        shader.safeGetUniform("Extinction").set(EXTINCTION);
        shader.safeGetUniform("Flash").set(flash);
        shader.safeGetUniform("AmbientColor").set(ambientRed, ambientRed, ambientBlue);
        shader.safeGetUniform("LayerMin").set(near.any() ? near.minY() : 0.0F);
        shader.safeGetUniform("LayerMax").set(near.any() ? near.maxY() : -1.0F);
        shader.safeGetUniform("FieldHeight").set(FogField.FIELD_MIN_Y, FogField.FIELD_RANGE_Y);
        FogLights.upload(shader, position, partialTick);
        drawFullScreen();
        if (buffer != null) {
            main.bindWrite(false);
            RenderSystem.viewport(viewportX, viewportY, viewportWidth, viewportHeight);
            blendFog();
            RenderSystem.setShader(() -> upsampleShader);
            upsampleShader.setSampler("FogSampler", buffer.getColorTextureId());
            upsampleShader.setSampler("DepthSampler", depthCopy.getDepthTextureId());
            upsampleShader.setSampler("LodDepthSampler", lodDepth ? LodDepth.texture() : depthCopy.getDepthTextureId());
            upsampleShader.safeGetUniform("InvViewProjMat").set(inverse);
            upsampleShader.safeGetUniform("LodInvViewProjMat").set(lodDepth ? LodDepth.inverse() : inverse);
            upsampleShader.safeGetUniform("LodDepthMode").set(lodDepth ? 1.0F : 0.0F, lodDepth && LodDepth.zeroToOne() ? 1.0F : 0.0F);
            upsampleShader.safeGetUniform("Reach").set(Math.max(quality.distance, farFog ? lodDistance : 0.0F));
            drawFullScreen();
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
    }

    private static void blendFog() {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
    }

    private static void drawFullScreen() {
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        quad.addVertex(0.0F, 0.0F, 0.0F);
        quad.addVertex(1.0F, 0.0F, 0.0F);
        quad.addVertex(1.0F, 1.0F, 0.0F);
        quad.addVertex(0.0F, 1.0F, 0.0F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }
}
