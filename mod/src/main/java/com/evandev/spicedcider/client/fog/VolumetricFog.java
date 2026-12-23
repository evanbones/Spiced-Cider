package com.evandev.spicedcider.client.fog;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.ClientGround;
import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.state.WindState;
import com.evandev.spicedcider.compat.voxy.LodGround;
import com.evandev.spicedcider.compat.voxy.VoxyIngest;
import com.evandev.spicedcider.config.FogQuality;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.weather.client.GroundFog;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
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
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.Tags;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public final class VolumetricFog {
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "volumetric_fog");
    private static final int CELLS = 40;
    private static final int CELL = 16;
    private static final int POOL_RADIUS = 2;
    private static final int LOD_REFRESH_TICKS = 200;
    private static final int DEFAULT_FOG_COLOR = 0xC0D8FF;
    private static final float FIELD_MIN_Y = -64.0F;
    private static final float FIELD_RANGE_Y = 448.0F;
    private static final float EXTINCTION = 0.075F;
    private static final float FOG_THICKNESS = 26.0F;
    private static final float MIST_THICKNESS = 5.0F;
    private static final float AMBIENT_THICKNESS = 6.0F;
    private static final float FOG_FADE = 12.0F;
    private static final float MIST_FADE = 3.0F;
    private static final float RAIN_HAZE = 0.12F;
    private static final float THUNDER_HAZE = 0.12F;
    private static final float SUNSET_GLOW = 0.4F;
    private static final float DAY_GLOW = 0.08F;
    private static final float SUN_HAZE = 0.25F;
    private static final float NIGHT_GLOW = 0.15F;
    private static final float WIND_DRIFT = 0.6F;
    private static final float WIND_GUST_DRIFT = 2.4F;

    private static ShaderInstance shader;
    private static TextureTarget depthCopy;
    private static DynamicTexture fieldA;
    private static DynamicTexture fieldB;
    private static int originX = Integer.MIN_VALUE;
    private static int originZ = Integer.MIN_VALUE;
    private static LodGround.Grid lodGround;
    private static CompletableFuture<LodGround.Grid> lodRequest;
    private static int lodRefreshIn;
    private static int rebuildIn;
    private static int resampleIn;
    private static float layerMin;
    private static float layerMax;
    private static boolean anyFog;
    private static float driftX;
    private static float driftZ;
    private static long lastNanos;

    private static final float[] ground = new float[CELLS * CELLS];
    private static final boolean[] known = new boolean[CELLS * CELLS];
    private static final Profile[] profiles = new Profile[CELLS * CELLS];
    private static final int[] fogColors = new int[CELLS * CELLS];

    private record Profile(float weather, float ambient, float thickness, float red, float green, float blue) {
        static final Profile DEFAULT = new Profile(1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
        static final Profile SWAMP = new Profile(1.5F, 0.4F, 1.0F, 0.86F, 0.93F, 0.78F);
        static final Profile JUNGLE = new Profile(1.3F, 0.25F, 1.1F, 0.9F, 0.97F, 0.88F);
        static final Profile RIVER = new Profile(1.4F, 0.2F, 0.8F, 0.94F, 0.97F, 1.0F);
        static final Profile OCEAN = new Profile(1.15F, 0.0F, 1.4F, 0.86F, 0.9F, 0.96F);
        static final Profile SNOWY = new Profile(1.0F, 0.0F, 1.0F, 1.04F, 1.05F, 1.08F);
        static final Profile FOREST = new Profile(1.15F, 0.08F, 1.0F, 0.95F, 0.98F, 0.95F);
        static final Profile MOUNTAIN = new Profile(0.7F, 0.0F, 0.8F, 1.0F, 1.0F, 1.02F);
        static final Profile DRY = new Profile(0.25F, 0.0F, 0.7F, 1.04F, 0.98F, 0.9F);
    }

    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION), loaded -> shader = loaded);
    }

    public static FogQuality quality() {
        return SpicedCiderConfig.CLIENT_SPEC.isLoaded() ? SpicedCiderConfig.CLIENT.volumetricFog.get() : FogQuality.OFF;
    }

    public static boolean enabled() {
        return shader != null && quality() != FogQuality.OFF;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || !enabled() || level.dimension() != Level.OVERWORLD) {
            anyFog = false;
            originX = Integer.MIN_VALUE;
            lodGround = null;
            lodRequest = null;
            lodRefreshIn = 0;
            return;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 position = camera.getPosition();
        int cellX = Mth.floor(position.x / CELL) - CELLS / 2;
        int cellZ = Mth.floor(position.z / CELL) - CELLS / 2;
        boolean moved = cellX != originX || cellZ != originZ;
        boolean lodArrived = pollLodGround(level, cellX, cellZ, moved);
        if (!moved && !lodArrived && --rebuildIn > 0) return;
        rebuildIn = 10;
        if (moved || lodArrived) {
            originX = cellX;
            originZ = cellZ;
            sampleTerrain(level);
            resampleIn = 4;
        } else if (--resampleIn <= 0) {
            resampleIn = 4;
            sampleTerrain(level);
        }
        buildField(level);
    }

    private static boolean pollLodGround(ClientLevel level, int cellX, int cellZ, boolean moved) {
        boolean arrived = false;
        if (lodRequest != null && lodRequest.isDone()) {
            LodGround.Grid grid = lodRequest.join();
            lodRequest = null;
            if (grid != null) {
                lodGround = grid;
                arrived = true;
            }
        }
        lodRefreshIn = moved ? 0 : lodRefreshIn - 1;
        if (lodRequest == null && VoxyIngest.available() && (lodRefreshIn <= 0 || lodGround != null && (lodGround.originX() != cellX || lodGround.originZ() != cellZ))) {
            lodRefreshIn = LOD_REFRESH_TICKS;
            lodRequest = LodGround.request(level, cellX, cellZ, CELLS, CELL, ClientGround::isGround);
        }
        return arrived;
    }

    private static void sampleTerrain(ClientLevel level) {
        int seaLevel = level.getSeaLevel();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Registry<Biome> biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        for (int z = 0; z < CELLS; z++) {
            for (int x = 0; x < CELLS; x++) {
                int index = z * CELLS + x;
                int blockX = (originX + x) * CELL + CELL / 2;
                int blockZ = (originZ + z) * CELL + CELL / 2;
                LevelChunk chunk = level.getChunkSource().getChunkNow(blockX >> 4, blockZ >> 4);
                if (chunk == null) {
                    int lod = lodGround == null ? -1 : lodGround.index(originX + x, originZ + z);
                    if (lod >= 0) {
                        known[index] = true;
                        ground[index] = lodGround.heights()[lod];
                        Holder<Biome> biome = biome(biomes, lodGround.biomes()[lod]);
                        profiles[index] = biome == null ? Profile.DEFAULT : profile(biome);
                        fogColors[index] = biome == null ? DEFAULT_FOG_COLOR : biome.value().getFogColor();
                        continue;
                    }
                    known[index] = false;
                    ground[index] = seaLevel;
                    profiles[index] = Profile.DEFAULT;
                    fogColors[index] = DEFAULT_FOG_COLOR;
                    continue;
                }
                int height = ClientGround.height(chunk, blockX, blockZ);
                known[index] = height > level.getMinBuildHeight();
                ground[index] = known[index] ? height : seaLevel;
                pos.set(blockX, Math.max(height, seaLevel), blockZ);
                Holder<Biome> biome = level.getBiome(pos);
                profiles[index] = profile(biome);
                fogColors[index] = biome.value().getFogColor();
            }
        }
        for (int z = 0; z < CELLS; z++) {
            for (int x = 0; x < CELLS; x++) {
                int index = z * CELLS + x;
                if (known[index]) continue;
                float sum = 0.0F;
                int count = 0;
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        int nx = x + dx, nz = z + dz;
                        if (nx < 0 || nz < 0 || nx >= CELLS || nz >= CELLS || !known[nz * CELLS + nx]) continue;
                        sum += ground[nz * CELLS + nx];
                        count++;
                    }
                }
                if (count > 0) ground[index] = sum / count;
            }
        }
    }

    private static Holder<Biome> biome(Registry<Biome> biomes, String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);
        return location == null ? null : biomes.getHolder(ResourceKey.create(Registries.BIOME, location)).orElse(null);
    }

    private static Profile profile(Holder<Biome> biome) {
        if (biome.is(Tags.Biomes.IS_SWAMP)) return Profile.SWAMP;
        if (biome.is(BiomeTags.IS_RIVER)) return Profile.RIVER;
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH)) return Profile.OCEAN;
        if (biome.is(BiomeTags.IS_JUNGLE)) return Profile.JUNGLE;
        if (biome.is(Tags.Biomes.IS_DESERT) || biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.IS_SAVANNA)) return Profile.DRY;
        if (biome.is(Tags.Biomes.IS_SNOWY)) return Profile.SNOWY;
        if (biome.is(BiomeTags.IS_MOUNTAIN)) return Profile.MOUNTAIN;
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) return Profile.FOREST;
        return Profile.DEFAULT;
    }

    private static void buildField(ClientLevel level) {
        if (fieldA == null) {
            fieldA = new DynamicTexture(CELLS, CELLS, false);
            fieldB = new DynamicTexture(CELLS, CELLS, false);
        }
        NativeImage a = fieldA.getPixels();
        NativeImage b = fieldB.getPixels();
        if (a == null || b == null) return;

        float fog = GroundFog.fog();
        float mist = GroundFog.mist();
        float weatherAmount = Math.max(fog, mist);
        float share = fog + mist > 0.001F ? fog / (fog + mist) : 0.0F;
        float dayTime = Math.floorMod(level.getDayTime(), 24000L);
        float ambientTime = Math.max(GroundFog.dawn(dayTime), night(dayTime));
        float haze = level.getRainLevel(1.0F) * RAIN_HAZE + level.getThunderLevel(1.0F) * THUNDER_HAZE;
        float weatherThickness = Mth.lerp(share, MIST_THICKNESS, FOG_THICKNESS);
        float weatherFade = Mth.lerp(share, MIST_FADE, FOG_FADE);

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        boolean any = false;
        for (int z = 0; z < CELLS; z++) {
            for (int x = 0; x < CELLS; x++) {
                int index = z * CELLS + x;
                Profile profile = profiles[index] == null ? Profile.DEFAULT : profiles[index];
                float pool = ground[index];
                for (int dz = -POOL_RADIUS; dz <= POOL_RADIUS; dz++) {
                    for (int dx = -POOL_RADIUS; dx <= POOL_RADIUS; dx++) {
                        int nx = x + dx, nz = z + dz;
                        if (nx < 0 || nz < 0 || nx >= CELLS || nz >= CELLS) continue;
                        pool = Math.min(pool, ground[nz * CELLS + nx]);
                    }
                }
                float weather = weatherAmount * profile.weather();
                float ambient = profile.ambient() * ambientTime;
                float density = Mth.clamp(weather + ambient + haze, 0.0F, 2.0F);
                float total = weather + ambient + haze;
                float thickness = total > 0.0F
                        ? (weather * weatherThickness + ambient * AMBIENT_THICKNESS + haze * FOG_THICKNESS) / total * profile.thickness()
                        : 0.0F;
                float fade = total > 0.0F ? (weather * weatherFade + ambient * MIST_FADE + haze * FOG_FADE) / total : 1.0F;
                float base = Mth.lerp(0.6F, ground[index], pool);
                float top = base + thickness;
                float floor = ground[index] - 2.0F;
                if (density > 0.004F && top > floor) {
                    any = true;
                    min = Math.min(min, floor - 6.0F);
                    max = Math.max(max, top);
                } else {
                    density = 0.0F;
                }
                int fogColor = fogColors[index];
                a.setPixelRGBA(x, z, abgr(density * 0.5F,
                        profile.blue() / 1.1F * FastColor.ARGB32.blue(fogColor) / 255.0F,
                        profile.green() / 1.1F * FastColor.ARGB32.green(fogColor) / 255.0F,
                        profile.red() / 1.1F * FastColor.ARGB32.red(fogColor) / 255.0F));
                b.setPixelRGBA(x, z, abgr(1.0F, fade / 32.0F, height(floor), height(top)));
            }
        }
        anyFog = any;
        layerMin = min;
        layerMax = max;
        fieldA.upload();
        fieldB.upload();
        linear(fieldA);
        linear(fieldB);
    }

    private static void linear(DynamicTexture texture) {
        RenderSystem.bindTexture(texture.getId());
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 0x812F);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 0x812F);
    }

    private static float height(float y) {
        return Mth.clamp((y - FIELD_MIN_Y) / FIELD_RANGE_Y, 0.0F, 1.0F);
    }

    private static int abgr(float alpha, float blue, float green, float red) {
        return channel(alpha) << 24 | channel(blue) << 16 | channel(green) << 8 | channel(red);
    }

    private static int channel(float value) {
        return Mth.clamp(Math.round(value * 255.0F), 0, 255);
    }

    private static float night(float dayTime) {
        if (dayTime < 12500.0F || dayTime > 23500.0F) return 0.0F;
        if (dayTime < 13500.0F) return (float) Mth.smoothstep((dayTime - 12500.0F) / 1000.0F);
        if (dayTime > 22500.0F) return 1.0F - (float) Mth.smoothstep((dayTime - 22500.0F) / 1000.0F);
        return 1.0F;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || !anyFog || !enabled() || fieldA == null || level.dimension() != Level.OVERWORLD) return;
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
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 position = camera.getPosition();
        RenderTarget main = minecraft.getMainRenderTarget();
        if (depthCopy == null) {
            depthCopy = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
            if (main.isStencilEnabled()) depthCopy.enableStencil();
        } else if (depthCopy.width != main.width || depthCopy.height != main.height) {
            depthCopy.resize(main.width, main.height, Minecraft.ON_OSX);
        }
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
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        quad.addVertex(0.0F, 0.0F, 0.0F);
        quad.addVertex(1.0F, 0.0F, 0.0F);
        quad.addVertex(1.0F, 1.0F, 0.0F);
        quad.addVertex(0.0F, 1.0F, 0.0F);

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.setShader(() -> shader);
        shader.setSampler("DepthSampler", depthCopy.getDepthTextureId());
        shader.setSampler("FieldA", fieldA.getId());
        shader.setSampler("FieldB", fieldB.getId());
        shader.safeGetUniform("InvViewProjMat").set(inverse);
        shader.safeGetUniform("NoiseOrigin").set((float) (position.x % 65536.0), (float) position.y, (float) (position.z % 65536.0));
        shader.safeGetUniform("FieldOrigin").set((float) (originX * CELL - position.x), (float) (originZ * CELL - position.z));
        shader.safeGetUniform("FieldInvSize").set(1.0F / (CELLS * CELL));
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
        shader.safeGetUniform("LayerMin").set(layerMin);
        shader.safeGetUniform("LayerMax").set(layerMax);
        shader.safeGetUniform("FieldHeight").set(FIELD_MIN_Y, FIELD_RANGE_Y);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
    }
}
