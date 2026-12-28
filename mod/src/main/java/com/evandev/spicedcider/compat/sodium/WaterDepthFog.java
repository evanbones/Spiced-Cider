package com.evandev.spicedcider.compat.sodium;

import com.evandev.spicedcider.client.render.DepthCopy;
import com.evandev.spicedcider.weather.CloudCover;
import com.evandev.spicedcider.weather.client.CloudCoverClient;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataUnsafe;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.SortedRenderLists;
import net.caffeinemc.mods.sodium.client.render.chunk.LocalSectionIndex;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.FogType;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL30C;

import java.util.Iterator;

public final class WaterDepthFog {
    public static final String FOG_UNIFORM = "u_SpicedCiderWaterFog";
    public static final String DEPTH_UNIFORM = "u_SpicedCiderSceneDepth";
    public static final String UV_UNIFORM = "u_SpicedCiderWaterUV";
    public static final String CAUSTICS_UNIFORM = "u_SpicedCiderCaustics";
    public static final String CAUSTIC_LIGHT_UNIFORM = "u_SpicedCiderCausticLight";
    public static final String COLOR_UNIFORM = "u_SpicedCiderSceneColor";
    public static final String UNDERWATER_UNIFORM = "u_SpicedCiderUnderwater";
    public static final String WATER_BOX_UNIFORM = "u_SpicedCiderWaterBox";
    public static final int SPRITE_SLOTS = 8;
    public static final int DEPTH_UNIT = 4;
    public static final int COLOR_UNIT = 5;

    public static final float DEEP_BRIGHTNESS = 0.35F;
    public static final float SURFACE_BLEND = 0.6F;
    public static final float SHALLOW_ALPHA = 0.55F;
    public static final float DENSITY = 0.12F;
    public static final float[] DISABLED = new float[4];
    private static final int CAUSTIC_TILE = 64;
    private static final long CAUSTIC_FRAME_MS = 100L;
    private static final long CAUSTIC_FRAMES = 32L;
    private static final float CAUSTIC_STRENGTH = 1.0F;
    private static final float CAUSTIC_NIGHT = 0.25F;
    private static final float CAUSTIC_FALLOFF = 0.16F;
    private static final int SURFACE_SCAN = 64;
    private static final int BODY_RADIUS = 64;
    private static final int CAUSTIC_RANGE = 96;
    private static final int BODY_LIMIT = 20000;
    private static final int BODY_REFRESH = 10;
    private static final float[] NO_RECT = {2.0F, 2.0F, -1.0F, -1.0F};
    private static final ResourceLocation[] WATER_SPRITES = {
            ResourceLocation.fromNamespaceAndPath("bigwater", "block/water_still"),
            ResourceLocation.fromNamespaceAndPath("bigwater", "block/water_flow"),
            ResourceLocation.withDefaultNamespace("block/water_still"),
            ResourceLocation.withDefaultNamespace("block/water_flow"),
            ResourceLocation.fromNamespaceAndPath("spelunkery", "block/spring_water"),
            ResourceLocation.fromNamespaceAndPath("spelunkery", "block/spring_water_flowing"),
            ResourceLocation.fromNamespaceAndPath("spicedcider", "block/fluid/soapy_water_still"),
            ResourceLocation.fromNamespaceAndPath("spicedcider", "block/fluid/soapy_water_flow")
    };

    private static final String VERTEX_DECLARATION = "uniform vec2 u_TexCoordShrink;";
    private static final String VERTEX_END = "v_Material = _material_params;";
    private static final String FRAGMENT_DECLARATION = "uniform float u_FogEnd;";
    private static final String FRAGMENT_OUTPUT = "fragColor = _linearFog(color, v_FragDistance, u_FogColor, u_FogStart, u_FogEnd);";

    private static final String VERTEX_HEADER = """
            uniform vec2 u_TexCoordShrink;
            uniform vec4 u_SpicedCiderWaterUV[%d];
            flat out float v_SpicedCiderWater;
            out vec3 v_SpicedCiderPosition;
            out float v_SpicedCiderSky;

            bool spicedciderInRect(vec2 uv, vec4 rect) {
                return all(greaterThanEqual(uv, rect.xy - 0.0001)) && all(lessThanEqual(uv, rect.zw + 0.0001));
            }""".formatted(SPRITE_SLOTS);
    private static final String VERTEX_BODY = """
            v_Material = _material_params;
                v_SpicedCiderWater = 0.0;
                for (int i = 0; i < %d; i++) {
                    if (spicedciderInRect(_vert_tex_diffuse_coord, u_SpicedCiderWaterUV[i])) v_SpicedCiderWater = 1.0;
                }
                v_SpicedCiderPosition = position;
                v_SpicedCiderSky = clamp(_vert_tex_light_coord.y * (256.0 / 240.0), 0.0, 1.0);""".formatted(SPRITE_SLOTS);
    private static final String FRAGMENT_HEADER = """
            uniform float u_FogEnd;
            uniform vec4 u_SpicedCiderWaterFog;
            uniform vec4 u_SpicedCiderCaustics;
            uniform vec4 u_SpicedCiderCausticLight;
            uniform vec4 u_SpicedCiderUnderwater;
            uniform vec4 u_SpicedCiderWaterBox;
            uniform sampler2D u_SpicedCiderSceneDepth;
            uniform sampler2D u_SpicedCiderSceneColor;
            uniform mat4 u_ProjectionMatrix;
            uniform mat4 u_ModelViewMatrix;
            flat in float v_SpicedCiderWater;
            in vec3 v_SpicedCiderPosition;
            in float v_SpicedCiderSky;
            uniform vec4 u_SpicedCiderWaterUV[%2$d];

            float spicedciderWaterAt(vec2 uv) {
                for (int i = 0; i < %2$d; i++) {
                    vec4 r = u_SpicedCiderWaterUV[i];
                    if (all(greaterThan(uv, r.xy)) && all(lessThan(uv, r.zw))) return 1.0;
                }
                return 0.0;
            }

            vec3 spicedciderUnproject(float depth) {
                vec2 ndc = gl_FragCoord.xy / vec2(textureSize(u_SpicedCiderSceneDepth, 0)) * 2.0 - 1.0;
                vec4 p = inverse(u_ProjectionMatrix * u_ModelViewMatrix) * vec4(ndc, depth * 2.0 - 1.0, 1.0);
                return p.xyz / p.w;
            }

            vec2 spicedciderHash2(vec2 cell) {
                return fract(sin(vec2(dot(cell, vec2(127.1, 311.7)), dot(cell, vec2(269.5, 183.3)))) * 43758.5453);
            }

            vec2 spicedciderCausticEdge(vec2 p, float cells, float t) {
                vec2 cell = floor(p);
                vec2 f = p - cell;
                float f1 = 8.0;
                float f2 = 8.0;
                float f3 = 8.0;
                for (int y = -1; y <= 1; y++) {
                    for (int x = -1; x <= 1; x++) {
                        vec2 o = vec2(float(x), float(y));
                        vec2 c = mod(cell + o, cells);
                        vec2 h = spicedciderHash2(c);
                        vec2 d = o + 0.15 + 0.7 * spicedciderHash2(c + 17.0) + 0.2 * sin(t + 6.2831853 * h) - f;
                        float l = length(d);
                        if (l < f1) {
                            f3 = f2;
                            f2 = f1;
                            f1 = l;
                        } else if (l < f2) {
                            f3 = f2;
                            f2 = l;
                        } else if (l < f3) {
                            f3 = l;
                        }
                    }
                }
                return vec2(f2 - f1, f3 - f1);
            }

            vec3 spicedciderTexel(vec3 world, vec3 normal) {
                return (floor((world - normal * 0.004) * 16.0) + 0.5) / 16.0;
            }

            vec3 spicedciderFaceNormal(vec3 position, vec3 view) {
                vec3 n = cross(dFdx(position), dFdy(position));
                float l = length(n);
                n = l > 1.0e-30 ? n / l : vec3(0.0, 1.0, 0.0);
                return dot(n, view) > 0.0 ? -n : n;
            }

            float spicedciderFaceWeight(vec3 n) {
                return max(smoothstep(0.8, 0.95, n.y), 0.3 * (1.0 - smoothstep(0.3, 0.6, abs(n.y))));
            }

            vec2 spicedciderPlane(vec3 p, vec3 n, bool layered) {
                vec3 a = abs(n);
                vec3 q = layered ? mod(floor(p), %1$d.0) : p;
                if (a.y >= a.x && a.y >= a.z) return p.xz + q.y * vec2(0.375, 0.3125);
                if (a.x >= a.z) return vec2(p.z, p.y * 0.4) + q.x * vec2(0.375, 0.3125);
                return vec2(p.x, p.y * 0.4) + q.z * vec2(0.375, 0.3125);
            }

            float spicedciderCaustic(vec3 world, vec3 normal, float t) {
                vec3 snapped = spicedciderTexel(world, normal);
                vec2 p = spicedciderPlane(snapped, normal, true) * 2.0;
                float w = 6.2831853 * 40.0 / (%1$d.0 * 2.0);
                p += 0.3 * vec2(sin(p.y * w + t), sin(p.x * w - t));
                vec2 uv = spicedciderPlane(world, normal, false) * 16.0;
                float px = max(length(dFdx(uv)), length(dFdy(uv)));
                vec2 e = spicedciderCausticEdge(p, %1$d.0 * 2.0, t);
                float node = 1.0 - clamp(e.y / 0.7, 0.0, 1.0);
                float width = 0.1 + 0.12 * node;
                float line = clamp(1.0 - e.x / width, 0.0, 1.0) * mix(0.35, 1.0, node * node);
                float v = floor(line * 4.0 + 0.5) * 0.22 - 0.04;
                return mix(v, 0.1, smoothstep(0.45, 1.1, px));
            }""".formatted(CAUSTIC_TILE, SPRITE_SLOTS);
    private static final String FRAGMENT_BODY = """
            float spicedciderIsWater = v_SpicedCiderWater > 0.5 ? spicedciderWaterAt(v_TexCoord) : 0.0;
                if (spicedciderIsWater > 0.5 && (u_SpicedCiderWaterFog.a > 0.0 || u_SpicedCiderCausticLight.x > 0.0)) {
                    float spicedciderSceneDepth = texelFetch(u_SpicedCiderSceneDepth, ivec2(gl_FragCoord.xy), 0).r;
                    bool spicedciderHasFloor = spicedciderSceneDepth < 0.99999;
                    vec3 spicedciderFloor = spicedciderHasFloor ? spicedciderUnproject(max(spicedciderSceneDepth, gl_FragCoord.z)) : v_SpicedCiderPosition * 2000.0;
                    float spicedciderViewDistance = length(v_SpicedCiderPosition);
                    if (u_SpicedCiderWaterFog.a > 0.0) {
                    float spicedciderThickness = spicedciderHasFloor ? distance(spicedciderFloor, v_SpicedCiderPosition) : 10000.0;
                    float spicedciderMurk = 1.0 - exp(-spicedciderThickness * u_SpicedCiderWaterFog.a);
                    color.a *= mix(u_SpicedCiderWaterFog.b, 1.0, spicedciderMurk);
                    vec3 spicedciderDeep = color.rgb * u_SpicedCiderWaterFog.r;
                    color.rgb = mix(color.rgb, spicedciderDeep, spicedciderMurk * u_SpicedCiderWaterFog.g);
                    float spicedciderAlpha = color.a + (1.0 - color.a) * spicedciderMurk;
                    color.rgb = (color.rgb * color.a + spicedciderDeep * (1.0 - color.a) * spicedciderMurk) / max(spicedciderAlpha, 0.0001);
                    color.a = spicedciderAlpha;
                    }
                    if (u_SpicedCiderCausticLight.x > 0.0 && spicedciderHasFloor) {
                        float spicedciderDepth = max(v_SpicedCiderPosition.y - spicedciderFloor.y, 0.0);
                        vec3 spicedciderNormal = cross(dFdx(v_SpicedCiderPosition), dFdy(v_SpicedCiderPosition));
                        float spicedciderNormalLength = length(spicedciderNormal);
                        float spicedciderFlat = smoothstep(0.6, 0.9, spicedciderNormalLength > 1.0e-30 ? abs(spicedciderNormal.y) / spicedciderNormalLength : 1.0);
                        vec3 spicedciderFloorNormal = spicedciderFaceNormal(spicedciderFloor, spicedciderFloor);
                        spicedciderFlat *= spicedciderFaceWeight(spicedciderFloorNormal);
                        float spicedciderView = smoothstep(0.0, 0.004, abs(v_SpicedCiderPosition.y) / max(spicedciderViewDistance, 0.0001));
                        float spicedciderFade = u_SpicedCiderCausticLight.x * v_SpicedCiderSky * v_SpicedCiderSky * spicedciderFlat * spicedciderView
                                * smoothstep(0.0, 0.35, spicedciderDepth) * exp(-spicedciderDepth * u_SpicedCiderCausticLight.y) * (1.0 - smoothstep(4.0, 8.0, spicedciderDepth))
                                * (1.0 - smoothstep(48.0, 96.0, spicedciderViewDistance));
                        vec3 spicedciderWorld = spicedciderFloor + u_SpicedCiderCaustics.xyz;
                        float spicedciderLight = spicedciderFade * spicedciderCaustic(spicedciderWorld, spicedciderFloorNormal, u_SpicedCiderCaustics.w);
                        vec3 spicedciderBehind = texelFetch(u_SpicedCiderSceneColor, ivec2(gl_FragCoord.xy), 0).rgb;
                        color.rgb = min(color.rgb + spicedciderBehind * vec3(1.0, 0.98, 0.9) * spicedciderLight * (1.0 - color.a) / max(color.a, 0.05), vec3(1.0));
                    }
                }
                if (u_SpicedCiderUnderwater.x > 0.0 && spicedciderIsWater < 0.5) {
                    float spicedciderDepth = u_SpicedCiderUnderwater.y - v_SpicedCiderPosition.y;
                    vec2 spicedciderEdge = min(v_SpicedCiderPosition.xz - u_SpicedCiderWaterBox.xy, u_SpicedCiderWaterBox.zw - v_SpicedCiderPosition.xz);
                    vec3 spicedciderFace = spicedciderFaceNormal(v_SpicedCiderPosition, v_SpicedCiderPosition);
                    float spicedciderUp = spicedciderFaceWeight(spicedciderFace);
                    float spicedciderSky = v_SpicedCiderSky > 0.01 ? clamp(v_SpicedCiderSky + max(spicedciderDepth, 0.0) / 15.0, 0.0, 1.0) : 0.0;
                    float spicedciderFade = u_SpicedCiderUnderwater.x * spicedciderSky * spicedciderSky * spicedciderUp
                            * smoothstep(0.0, 0.3, spicedciderDepth) * exp(-max(spicedciderDepth, 0.0) * u_SpicedCiderUnderwater.z) * (1.0 - smoothstep(4.0, 8.0, spicedciderDepth))
                            * smoothstep(-0.5, 0.5, min(spicedciderEdge.x, spicedciderEdge.y))
                            * (1.0 - smoothstep(48.0, 96.0, length(v_SpicedCiderPosition)));
                    vec3 spicedciderWorld = v_SpicedCiderPosition + u_SpicedCiderCaustics.xyz;
                    float spicedciderLight = spicedciderFade * spicedciderCaustic(spicedciderWorld, spicedciderFace, u_SpicedCiderCaustics.w);
                    color.rgb = min(color.rgb + vec3(1.0, 0.98, 0.88) * spicedciderLight * 0.4, vec3(1.0));
                }
                fragColor = _linearFog(color, v_FragDistance, u_FogColor, u_FogStart, u_FogEnd);""";

    private static final DepthCopy SCENE_COPY = new DepthCopy();
    private static TextureTarget sceneDepth;
    private static volatile boolean patch;
    private static volatile boolean patchComputed;
    private static boolean active;
    private static boolean fogActive;
    private static boolean causticsActive;
    private static final float[] CAUSTICS = new float[4];
    private static final float[] CAUSTIC_LIGHT = new float[4];
    private static final float[] UNDERWATER = new float[4];
    private static final float[] WATER_BOX = new float[4];
    private static float causticStrength;
    private static float sunlight = 1.0F;
    private static BlockPos bodyOrigin;
    private static long bodyTime = Long.MIN_VALUE;
    private static int bodyMinX;
    private static int bodyMinZ;
    private static int bodyMaxX;
    private static int bodyMaxZ;
    private static final float[] FOG = {DEEP_BRIGHTNESS, SURFACE_BLEND, SHALLOW_ALPHA, DENSITY};
    private static final float[][] rects = new float[SPRITE_SLOTS][];

    public static String patchVertex(String source) {
        if (!patchActive() || source == null || !source.contains(VERTEX_DECLARATION) || !source.contains(VERTEX_END)) return source;
        return source.replace(VERTEX_DECLARATION, VERTEX_HEADER).replace(VERTEX_END, VERTEX_BODY);
    }

    public static String patchFragment(String source) {
        if (!patchActive() || source == null || !source.contains(FRAGMENT_DECLARATION) || !source.contains(FRAGMENT_OUTPUT)) return source;
        return source.replace(FRAGMENT_DECLARATION, FRAGMENT_HEADER).replace(FRAGMENT_OUTPUT, FRAGMENT_BODY);
    }

    private static boolean patchWanted() {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.waterDepthFog, false) || SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.waterCaustics, false);
    }

    private static boolean patchActive() {
        if (!patchComputed) {
            patch = patchWanted();
            patchComputed = true;
        }
        return patch;
    }

    public static void tick() {
        boolean next = patchWanted();
        boolean previous = patchActive();
        patch = next;
        if (next == previous) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) minecraft.levelRenderer.allChanged();
    }

    public static boolean enabled() {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.waterDepthFog, false) && aboveWater();
    }

    public static boolean causticsEnabled() {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.waterCaustics, false) && aboveWater();
    }

    private static boolean aboveWater() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.gameRenderer.getMainCamera().getFluidInCamera() == FogType.NONE;
    }

    public static void beforeTranslucent(SortedRenderLists lists, double cameraX, double cameraY, double cameraZ) {
        active = false;
        fogActive = enabled();
        causticsActive = causticStrength > 0.0F && causticsEnabled() && translucentVisible(lists, cameraX, cameraY, cameraZ, CAUSTIC_RANGE);
        if (!causticsActive && !(fogActive && translucentVisible(lists, cameraX, cameraY, cameraZ, Double.POSITIVE_INFINITY))) return;
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getMainRenderTarget();
        if (GL11C.glGetInteger(GL30C.GL_DRAW_FRAMEBUFFER_BINDING) != main.frameBufferId) return;

        sceneDepth = SCENE_COPY.matching(main);
        GlStateManager._glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, sceneDepth.frameBufferId);
        int mask = causticsActive ? GL11C.GL_DEPTH_BUFFER_BIT | GL11C.GL_COLOR_BUFFER_BIT : GL11C.GL_DEPTH_BUFFER_BIT;
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, sceneDepth.width, sceneDepth.height, mask, GL11C.GL_NEAREST);
        main.bindWrite(false);

        updateSprites(minecraft);
        active = true;
    }

    private static boolean translucentVisible(SortedRenderLists lists, double cameraX, double cameraY, double cameraZ, double range) {
        Iterator<ChunkRenderList> iterator = lists.iterator(false);
        while (iterator.hasNext()) {
            ChunkRenderList list = iterator.next();
            RenderRegion region = list.getRegion();
            SectionRenderDataStorage storage = region.getStorage(DefaultTerrainRenderPasses.TRANSLUCENT);
            ByteIterator sections = list.sectionsWithGeometryIterator(false);
            if (storage == null || sections == null) continue;
            while (sections.hasNext()) {
                int section = sections.nextByteAsInt();
                if (SectionRenderDataUnsafe.getSliceMask(storage.getDataPointer(section)) == 0) continue;
                double x = region.getOriginX() + LocalSectionIndex.unpackX(section) * 16;
                double y = region.getOriginY() + LocalSectionIndex.unpackY(section) * 16;
                double z = region.getOriginZ() + LocalSectionIndex.unpackZ(section) * 16;
                double dx = cameraX - Mth.clamp(cameraX, x, x + 16.0);
                double dy = cameraY - Mth.clamp(cameraY, y, y + 16.0);
                double dz = cameraZ - Mth.clamp(cameraZ, z, z + 16.0);
                if (dx * dx + dy * dy + dz * dz <= range * range) return true;
            }
        }
        return false;
    }

    public static boolean bind() {
        if (!active || sceneDepth == null) return false;
        GlStateManager._activeTexture(GL13C.GL_TEXTURE0 + DEPTH_UNIT);
        GlStateManager._bindTexture(sceneDepth.getDepthTextureId());
        if (causticsActive) {
            GlStateManager._activeTexture(GL13C.GL_TEXTURE0 + COLOR_UNIT);
            GlStateManager._bindTexture(sceneDepth.getColorTextureId());
        }
        GlStateManager._activeTexture(GL13C.GL_TEXTURE0);
        return true;
    }

    public static float[] fog() {
        return active && fogActive ? FOG : DISABLED;
    }

    public static float[] caustics() {
        return CAUSTICS;
    }

    public static float[] causticLight() {
        return active && causticsActive ? CAUSTIC_LIGHT : DISABLED;
    }

    public static float[] underwater() {
        return UNDERWATER;
    }

    public static float[] waterBox() {
        return WATER_BOX;
    }

    public static void beforeTerrain(double cameraX, double cameraY, double cameraZ) {
        UNDERWATER[0] = 0.0F;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.waterCaustics, false)) return;
        updateCaustics(minecraft, cameraX, cameraY, cameraZ);
        if (causticStrength <= 0.0F || minecraft.gameRenderer.getMainCamera().getFluidInCamera() != FogType.WATER) return;
        BlockPos.MutableBlockPos pos = BlockPos.containing(cameraX, cameraY, cameraZ).mutable();
        if (!level.getFluidState(pos).is(FluidTags.WATER)) pos.move(0, -1, 0);
        if (!level.getFluidState(pos).is(FluidTags.WATER)) return;
        int top = pos.getY() + SURFACE_SCAN;
        while (pos.getY() < top && level.getFluidState(pos.above()).is(FluidTags.WATER)) pos.move(0, 1, 0);
        if (pos.getY() >= top) return;
        float surface = pos.getY() + level.getFluidState(pos).getHeight(level, pos);
        BlockPos origin = pos.immutable();
        long time = level.getGameTime();
        if (!origin.equals(bodyOrigin) || time - bodyTime >= BODY_REFRESH || time < bodyTime) {
            measureBody(level, origin);
            bodyOrigin = origin;
            bodyTime = time;
        }
        UNDERWATER[0] = causticStrength;
        UNDERWATER[1] = (float) (surface - cameraY);
        UNDERWATER[2] = CAUSTIC_FALLOFF;
        WATER_BOX[0] = (float) (bodyMinX - cameraX);
        WATER_BOX[1] = (float) (bodyMinZ - cameraZ);
        WATER_BOX[2] = (float) (bodyMaxX + 1 - cameraX);
        WATER_BOX[3] = (float) (bodyMaxZ + 1 - cameraZ);
        updateSprites(minecraft);
    }

    private static void measureBody(ClientLevel level, BlockPos origin) {
        bodyMinX = bodyMaxX = origin.getX();
        bodyMinZ = bodyMaxZ = origin.getZ();
        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        seen.add(origin.asLong());
        queue.enqueue(origin.asLong());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty()) {
            if (seen.size() > BODY_LIMIT) {
                bodyMinX = origin.getX() - BODY_RADIUS;
                bodyMinZ = origin.getZ() - BODY_RADIUS;
                bodyMaxX = origin.getX() + BODY_RADIUS;
                bodyMaxZ = origin.getZ() + BODY_RADIUS;
                return;
            }
            long current = queue.dequeueLong();
            int x = BlockPos.getX(current);
            int z = BlockPos.getZ(current);
            bodyMinX = Math.min(bodyMinX, x);
            bodyMaxX = Math.max(bodyMaxX, x);
            bodyMinZ = Math.min(bodyMinZ, z);
            bodyMaxZ = Math.max(bodyMaxZ, z);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int nx = x + direction.getStepX();
                int nz = z + direction.getStepZ();
                if (Math.abs(nx - origin.getX()) > BODY_RADIUS || Math.abs(nz - origin.getZ()) > BODY_RADIUS) continue;
                pos.set(nx, origin.getY(), nz);
                long key = pos.asLong();
                if (seen.contains(key) || !level.getFluidState(pos).is(FluidTags.WATER)) continue;
                seen.add(key);
                queue.enqueue(key);
            }
        }
    }

    private static void updateCaustics(Minecraft minecraft, double cameraX, double cameraY, double cameraZ) {
        ClientLevel level = minecraft.level;
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        float strength = 0.0F;
        if (level.dimensionType().hasSkyLight()) {
            float day = Mth.clamp((level.getSkyDarken(partialTick) - 0.2F) / 0.8F, 0.0F, 1.0F);
            CloudCover cover = CloudCoverClient.currentCover();
            float target = cover == null ? 1.0F : switch (cover) {
                case CLEAR -> 1.0F;
                case MOSTLY_CLEAR -> 0.85F;
                case PARTLY_CLOUDY -> 0.55F;
                case CLOUDY -> 0.15F;
            };
            sunlight += (target - sunlight) * 0.02F;
            float rain = level.getRainLevel(partialTick);
            strength = CAUSTIC_STRENGTH * Mth.lerp(day * day, CAUSTIC_NIGHT, 1.0F) * sunlight * (1.0F - rain) * (1.0F - rain);
        }
        CAUSTICS[0] = (float) Mth.positiveModulo(cameraX, CAUSTIC_TILE);
        CAUSTICS[1] = (float) cameraY;
        CAUSTICS[2] = (float) Mth.positiveModulo(cameraZ, CAUSTIC_TILE);
        long frame = Util.getMillis() / CAUSTIC_FRAME_MS;
        CAUSTICS[3] = (float) ((frame % CAUSTIC_FRAMES) / (double) CAUSTIC_FRAMES * Math.PI * 2.0);
        causticStrength = strength;
        CAUSTIC_LIGHT[0] = strength;
        CAUSTIC_LIGHT[1] = CAUSTIC_FALLOFF;
    }

    public static float[] rect(int slot) {
        float[] rect = rects[slot];
        return rect == null ? NO_RECT : rect;
    }

    private static void updateSprites(Minecraft minecraft) {
        TextureAtlas atlas = minecraft.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
        for (int i = 0; i < SPRITE_SLOTS; i++) {
            TextureAtlasSprite sprite = atlas.getSprite(WATER_SPRITES[i]);
            rects[i] = sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())
                    ? null
                    : new float[]{sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1()};
        }
    }
}
