package com.evandev.spicedcider.client.fog;

import com.evandev.spicedcider.client.ClientGround;
import com.evandev.spicedcider.compat.voxy.LodGround;
import com.evandev.spicedcider.compat.voxy.VoxyIngest;
import com.evandev.spicedcider.weather.client.GroundFog;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.concurrent.CompletableFuture;

final class FogField {
    private static final int LOD_REFRESH_TICKS = 200;
    private static final int DEFAULT_FOG_COLOR = 0xC0D8FF;
    static final float FIELD_MIN_Y = -64.0F;
    static final float FIELD_RANGE_Y = 448.0F;
    private static final float FOG_THICKNESS = 26.0F;
    private static final float MIST_THICKNESS = 5.0F;
    private static final float AMBIENT_THICKNESS = 6.0F;
    private static final float FOG_FADE = 12.0F;
    private static final float MIST_FADE = 3.0F;
    private static final float DROP_PER_THICKNESS = 2.0F;
    private static final float SHELTERED = 0.06F;
    private static final float EXPOSED = 0.4F;
    private static final float RAIN_HAZE = 0.12F;
    private static final float THUNDER_HAZE = 0.12F;

    private final int cells;
    private final int exposureRadius;
    private final float[] exposureWeights;
    private final int slack;
    private final boolean lodOnly;
    private final float[] ground;
    private final boolean[] known;
    private final boolean[] covered;
    private final FogProfile[] profiles;
    private final int[] fogColors;
    private final float[] densities;
    private final float[] tops;

    private int cell;
    private int originX = Integer.MIN_VALUE;
    private int originZ = Integer.MIN_VALUE;
    private LodGround.Grid lodGround;
    private CompletableFuture<LodGround.Grid> lodRequest;
    private int lodRefreshIn;
    private int rebuildIn;
    private int resampleIn;
    private DynamicTexture textureA;
    private DynamicTexture textureB;
    private boolean any;
    private float minY;
    private float maxY;

    FogField(int cells, int cell, int exposureRadius, int slack, boolean lodOnly) {
        this.cells = cells;
        this.cell = cell;
        this.exposureRadius = exposureRadius;
        exposureWeights = exposureWeights(exposureRadius);
        this.slack = slack;
        this.lodOnly = lodOnly;
        ground = new float[cells * cells];
        known = new boolean[cells * cells];
        covered = new boolean[cells * cells];
        profiles = new FogProfile[cells * cells];
        fogColors = new int[cells * cells];
        densities = new float[cells * cells];
        tops = new float[cells * cells];
    }

    static boolean active(ClientLevel level) {
        float dayTime = Math.floorMod(level.getDayTime(), 24000L);
        return GroundFog.fog() > 0.0F || GroundFog.mist() > 0.0F || level.getRainLevel(1.0F) > 0.0F
                || GroundFog.dawn(dayTime) > 0.0F || VolumetricFog.night(dayTime) > 0.0F;
    }

    void reset() {
        any = false;
        originX = Integer.MIN_VALUE;
        lodGround = null;
        lodRequest = null;
        lodRefreshIn = 0;
    }

    void cell(int size) {
        if (cell == size) return;
        reset();
        cell = size;
    }

    boolean any() {
        return any;
    }

    float densityAt(Vec3 position) {
        if (!any) return 0.0F;
        int x = Mth.floor(position.x / cell) - originX;
        int z = Mth.floor(position.z / cell) - originZ;
        if (x < 0 || z < 0 || x >= cells || z >= cells) return 0.0F;
        int index = z * cells + x;
        return densities[index] * Mth.clamp((tops[index] - (float) position.y) / FOG_FADE, 0.0F, 1.0F);
    }

    int textureA() {
        return textureA.getId();
    }

    int textureB() {
        return textureB.getId();
    }

    float originX(Vec3 camera) {
        return (float) (originX * (double) cell - camera.x);
    }

    float originZ(Vec3 camera) {
        return (float) (originZ * (double) cell - camera.z);
    }

    float inverseSize() {
        return 1.0F / (cells * cell);
    }

    float minY() {
        return minY;
    }

    float maxY() {
        return maxY;
    }

    void tick(ClientLevel level, Vec3 camera) {
        int cellX = Mth.floor(camera.x / cell) - cells / 2;
        int cellZ = Mth.floor(camera.z / cell) - cells / 2;
        if (originX != Integer.MIN_VALUE && Math.abs(cellX - originX) <= slack && Math.abs(cellZ - originZ) <= slack) {
            cellX = originX;
            cellZ = originZ;
        }
        boolean moved = cellX != originX || cellZ != originZ;
        boolean lodArrived = pollLodGround(level, cellX, cellZ, moved);
        if (!moved && !lodArrived && --rebuildIn > 0) return;
        rebuildIn = 10;
        if (moved || lodArrived || --resampleIn <= 0) {
            originX = cellX;
            originZ = cellZ;
            resampleIn = 4;
            if (!lodOnly || moved || lodArrived) sampleTerrain(level);
        }
        buildField(level);
    }

    private boolean pollLodGround(ClientLevel level, int cellX, int cellZ, boolean moved) {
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
            lodRequest = LodGround.request(level, cellX, cellZ, cells, cell, ClientGround::isGround);
        }
        return arrived;
    }

    private void sampleTerrain(ClientLevel level) {
        int seaLevel = level.getSeaLevel();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Registry<Biome> biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        for (int z = 0; z < cells; z++) {
            for (int x = 0; x < cells; x++) {
                int index = z * cells + x;
                int blockX = (originX + x) * cell + cell / 2;
                int blockZ = (originZ + z) * cell + cell / 2;
                LevelChunk chunk = lodOnly ? null : level.getChunkSource().getChunkNow(blockX >> 4, blockZ >> 4);
                if (chunk == null) {
                    int lod = lodGround == null ? -1 : lodGround.index(originX + x, originZ + z);
                    if (lod >= 0) {
                        known[index] = true;
                        ground[index] = lodGround.heights()[lod];
                        Holder<Biome> biome = biome(biomes, lodGround.biomes()[lod]);
                        profiles[index] = biome == null ? FogProfile.DEFAULT : FogProfile.of(biome);
                        fogColors[index] = biome == null ? DEFAULT_FOG_COLOR : biome.value().getFogColor();
                        continue;
                    }
                    known[index] = false;
                    ground[index] = seaLevel;
                    profiles[index] = FogProfile.DEFAULT;
                    fogColors[index] = DEFAULT_FOG_COLOR;
                    continue;
                }
                int height = ClientGround.height(chunk, blockX, blockZ);
                known[index] = height > level.getMinBuildHeight();
                ground[index] = known[index] ? height : seaLevel;
                pos.set(blockX, Math.max(height, seaLevel), blockZ);
                Holder<Biome> biome = level.getBiome(pos);
                profiles[index] = FogProfile.of(biome);
                fogColors[index] = biome.value().getFogColor();
            }
        }
        for (int z = 0; z < cells; z++) {
            for (int x = 0; x < cells; x++) {
                int index = z * cells + x;
                covered[index] = known[index] || !lodOnly;
                if (known[index]) continue;
                float sum = 0.0F;
                int count = 0;
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        int nx = x + dx, nz = z + dz;
                        if (nx < 0 || nz < 0 || nx >= cells || nz >= cells || !known[nz * cells + nx]) continue;
                        sum += ground[nz * cells + nx];
                        count++;
                    }
                }
                if (count > 0) {
                    ground[index] = sum / count;
                    covered[index] = true;
                }
            }
        }
    }

    private static Holder<Biome> biome(Registry<Biome> biomes, String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);
        return location == null ? null : biomes.getHolder(ResourceKey.create(Registries.BIOME, location)).orElse(null);
    }

    private void buildField(ClientLevel level) {
        if (textureA == null) {
            textureA = new DynamicTexture(cells, cells, false);
            textureB = new DynamicTexture(cells, cells, false);
        }
        NativeImage a = textureA.getPixels();
        NativeImage b = textureB.getPixels();
        if (a == null || b == null) return;

        float fog = GroundFog.fog();
        float mist = GroundFog.mist();
        float weatherAmount = Math.max(fog, mist);
        float share = fog + mist > 0.001F ? fog / (fog + mist) : 0.0F;
        float dayTime = Math.floorMod(level.getDayTime(), 24000L);
        float ambientTime = Math.max(GroundFog.dawn(dayTime), VolumetricFog.night(dayTime));
        float haze = level.getRainLevel(1.0F) * RAIN_HAZE + level.getThunderLevel(1.0F) * THUNDER_HAZE;
        float weatherThickness = Mth.lerp(share, MIST_THICKNESS, FOG_THICKNESS);
        float weatherFade = Mth.lerp(share, MIST_FADE, FOG_FADE);

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        boolean any = false;
        for (int z = 0; z < cells; z++) {
            for (int x = 0; x < cells; x++) {
                int index = z * cells + x;
                FogProfile profile = profiles[index] == null ? FogProfile.DEFAULT : profiles[index];
                float weather = weatherAmount * profile.weather();
                float ambient = profile.ambient() * ambientTime;
                float density = covered[index] ? Mth.clamp(weather + ambient + haze, 0.0F, 2.0F) : 0.0F;
                float total = weather + ambient + haze;
                float thickness = total > 0.0F
                        ? (weather * weatherThickness + ambient * AMBIENT_THICKNESS + haze * FOG_THICKNESS) / total * profile.thickness()
                        : 0.0F;
                float fade = total > 0.0F ? (weather * weatherFade + ambient * MIST_FADE + haze * FOG_FADE) / total : 1.0F;
                float shelter = density > 0.004F ? shelter(x, z, thickness * DROP_PER_THICKNESS) : 0.0F;
                density *= shelter;
                float top = ground[index] + thickness * Mth.lerp(shelter, 0.5F, 1.0F);
                float floor = ground[index] - 2.0F;
                if (density > 0.004F) {
                    any = true;
                    min = Math.min(min, floor - 6.0F);
                    max = Math.max(max, top);
                } else {
                    density = 0.0F;
                }
                densities[index] = density;
                tops[index] = top;
                int fogColor = fogColors[index];
                a.setPixelRGBA(x, z, abgr(density * 0.5F,
                        profile.tint(profile.blue(), FastColor.ARGB32.blue(fogColor)),
                        profile.tint(profile.green(), FastColor.ARGB32.green(fogColor)),
                        profile.tint(profile.red(), FastColor.ARGB32.red(fogColor))));
                b.setPixelRGBA(x, z, abgr(1.0F, fade / 32.0F, height(floor), height(top)));
            }
        }
        this.any = any;
        minY = min;
        maxY = max;
        textureA.upload();
        textureB.upload();
        linear(textureA);
        linear(textureB);
    }

    private float shelter(int x, int z, float fullDrop) {
        float here = ground[z * cells + x];
        float exposure = 0.0F;
        float total = 0.0F;
        int weight = 0;
        for (int dz = -exposureRadius; dz <= exposureRadius; dz++) {
            for (int dx = -exposureRadius; dx <= exposureRadius; dx++, weight++) {
                int nx = x + dx, nz = z + dz;
                if (nx < 0 || nz < 0 || nx >= cells || nz >= cells) continue;
                float drop = here - ground[nz * cells + nx];
                if (drop > 0.0F) exposure += exposureWeights[weight] * Math.min(drop / fullDrop, 1.0F);
                total += exposureWeights[weight];
            }
        }
        float open = Mth.clamp((exposure / total - SHELTERED) / (EXPOSED - SHELTERED), 0.0F, 1.0F);
        return 1.0F - open * open * (3.0F - 2.0F * open);
    }

    private static float[] exposureWeights(int radius) {
        int size = radius * 2 + 1;
        float[] weights = new float[size * size];
        for (int i = 0; i < weights.length; i++) {
            float dx = (i % size - radius) * 2.0F / radius;
            float dz = (i / size - radius) * 2.0F / radius;
            weights[i] = (float) Math.exp(-0.5F * (dx * dx + dz * dz));
        }
        return weights;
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
}
