package com.evandev.spicedcider.client.windfx.lantern;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import com.evandev.spicedcider.client.windfx.state.WindSampleFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;

import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LanternAssemblies {
    private static final int RADIUS = 5;
    private static final int CACHE_LIMIT = 512;
    private static final int SWING_LIMIT = 4096;
    private static final int REBUILDS_PER_FRAME = 2;
    private static final float LANTERN_DROP = 0.96875F;

    private static final Set<Long> HIDDEN = ConcurrentHashMap.newKeySet();
    private static final Long2ObjectOpenHashMap<CacheEntry> CACHE = new Long2ObjectOpenHashMap<>();
    private static final Long2ObjectOpenHashMap<LanternMath.Pendulum> SWINGS = new Long2ObjectOpenHashMap<>();
    private static final LongOpenHashSet DRAWN = new LongOpenHashSet();

    private static ClientLevel activeLevel;
    private static Boolean lastEnabled;

    private record CacheEntry(LevelChunk chunk, long[] positions) {
    }

    public static boolean gate() {
        return WindFx.lanternsEnabled() && FoliageShader.markersActive();
    }

    static void registerHidden(BlockPos pos) {
        HIDDEN.add(pos.asLong());
    }

    private static void clearState() {
        CACHE.clear();
        SWINGS.clear();
        LanternModel.clearCache();
    }

    public static void onWindReset() {
        if (Minecraft.getInstance().level != activeLevel) HIDDEN.clear();
        activeLevel = null;
        clearState();
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        activeLevel = null;
        HIDDEN.clear();
        LanternRuns.clear();
        clearState();
    }

    public static void onBlockChanged(ClientLevel level, BlockPos pos, BlockState oldState, BlockState newState) {
        CACHE.remove(ChunkPos.asLong(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())));
        int[] span = LanternRuns.onBlockChanged(level, pos, oldState, newState);
        if (span == null || !gate()) return;
        int sectionX = SectionPos.blockToSectionCoord(pos.getX());
        int sectionZ = SectionPos.blockToSectionCoord(pos.getZ());
        int own = SectionPos.blockToSectionCoord(pos.getY());
        LevelRenderer renderer = Minecraft.getInstance().levelRenderer;
        for (int sy = SectionPos.blockToSectionCoord(span[0]); sy <= SectionPos.blockToSectionCoord(span[1]); sy++) {
            if (sy != own) renderer.setSectionDirty(sectionX, sy, sectionZ);
        }
    }

    public static void onChunkUnload(LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        CACHE.remove(chunkPos.toLong());
        LanternRuns.onChunkUnload(chunk);
        HIDDEN.removeIf(key -> SectionPos.blockToSectionCoord(BlockPos.getX(key)) == chunkPos.x
                && SectionPos.blockToSectionCoord(BlockPos.getZ(key)) == chunkPos.z);
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) return;

        boolean enabled = WindFx.lanternsEnabled();
        if (lastEnabled != null && lastEnabled != enabled && FoliageShader.markersActive()) minecraft.levelRenderer.allChanged();
        lastEnabled = enabled;
        if (!gate()) {
            if (activeLevel != null || !HIDDEN.isEmpty()) {
                HIDDEN.clear();
                clearState();
            }
            activeLevel = null;
            return;
        }

        if (activeLevel == null) {
            activeLevel = level;
        } else if (level != activeLevel) {
            activeLevel = level;
            HIDDEN.clear();
            clearState();
        }
        if (CACHE.size() > CACHE_LIMIT) CACHE.clear();
        if (SWINGS.size() > SWING_LIMIT) SWINGS.clear();

        Camera camera = event.getCamera();
        Vec3 cameraPos = camera.getPosition();
        Frustum frustum = event.getFrustum();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        BlockRenderDispatcher dispatcher = minecraft.getBlockRenderer();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long gameTime = level.getGameTime();
        double tick = gameTime + (double) partialTick;
        float time = WindFx.time();
        float strengthScale = WindFx.config().lanternSwingScale();
        BlockPos cameraBlock = camera.getBlockPosition();
        int cameraChunkX = SectionPos.blockToSectionCoord(cameraBlock.getX());
        int cameraChunkZ = SectionPos.blockToSectionCoord(cameraBlock.getZ());

        DRAWN.clear();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int rebuilds = 0;
        for (int chunkZ = cameraChunkZ - RADIUS; chunkZ <= cameraChunkZ + RADIUS; chunkZ++) {
            for (int chunkX = cameraChunkX - RADIUS; chunkX <= cameraChunkX + RADIUS; chunkX++) {
                ChunkAccess access = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                if (!(access instanceof LevelChunk chunk)) continue;
                long chunkKey = ChunkPos.asLong(chunkX, chunkZ);
                CacheEntry entry = CACHE.get(chunkKey);
                if (entry == null || entry.chunk() != chunk) {
                    if (rebuilds < REBUILDS_PER_FRAME) {
                        rebuilds++;
                        entry = scan(chunk);
                        CACHE.put(chunkKey, entry);
                    } else if (entry == null) {
                        continue;
                    }
                }
                for (long key : entry.positions()) {
                    pos.set(key);
                    if (assembly(level, pos, frustum, true, tick, gameTime, time, strengthScale, poseStack, buffers, dispatcher, cameraPos)) {
                        DRAWN.add(key);
                    }
                }
            }
        }

        double maxDistance = minecraft.options.getEffectiveRenderDistance() * 16.0 + 16.0;
        Iterator<Long> hidden = HIDDEN.iterator();
        while (hidden.hasNext()) {
            long key = hidden.next();
            if (DRAWN.contains(key)) continue;
            pos.set(key);
            if (!level.isLoaded(pos) || !LanternBlocks.isHangingLantern(level.getBlockState(pos))
                    || !LanternBlocks.isVerticalChain(level.getBlockState(pos.above()))) {
                hidden.remove();
                continue;
            }
            double dx = pos.getX() + 0.5 - cameraPos.x;
            double dz = pos.getZ() + 0.5 - cameraPos.z;
            if (dx * dx + dz * dz > maxDistance * maxDistance) continue;
            boolean near = Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - cameraChunkX) <= RADIUS
                    && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - cameraChunkZ) <= RADIUS;
            assembly(level, pos, frustum, near, tick, gameTime, time, strengthScale, poseStack, buffers, dispatcher, cameraPos);
        }
        buffers.endBatch();
    }

    private static CacheEntry scan(LevelChunk chunk) {
        LongArrayList found = new LongArrayList();
        chunk.findBlocks(LanternBlocks::isHangingLantern, (blockPos, state) -> found.add(blockPos.asLong()));
        return new CacheEntry(chunk, found.toLongArray());
    }

    private static boolean assembly(ClientLevel level, BlockPos pos, Frustum frustum, boolean animate, double tick, long gameTime,
                                    float time, float strengthScale, PoseStack poseStack, MultiBufferSource buffers,
                                    BlockRenderDispatcher dispatcher, Vec3 camera) {
        BlockState lantern = level.getBlockState(pos);
        if (!LanternBlocks.isHangingLantern(lantern)) return false;
        int n = LanternBlocks.chainsAbove(level, pos);
        if (n < 1) return false;
        AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + n + 2, pos.getZ() + 1).inflate(1.0);
        if (!frustum.isVisible(box)) return true;
        if (!animate) {
            draw(level, pos, lantern, n, 0.0F, 0.0F, 0.0F, poseStack, buffers, dispatcher, camera);
            return true;
        }
        long key = pos.asLong();
        LanternMath.Pendulum swing = SWINGS.get(key);
        if (swing == null) {
            swing = new LanternMath.Pendulum(tick);
            SWINGS.put(key, swing);
        }
        float delta = swing.elapse(tick);
        LanternMath.Rig rig = LanternMath.Rig.of(n);
        LanternMath.Aim aim = LanternMath.Aim.REST;
        if (!LanternBlocks.inWater(lantern)) {
            WindSampleFx sample = WindFx.sample(level, pos);
            LanternMath.Breeze air = new LanternMath.Breeze(sample.strength(), sample.turbulence(), sample.exposure(),
                    sample.directionX(), sample.directionZ());
            aim = LanternMath.aim(pos.getX(), pos.getZ(), rig, time, air, strengthScale, LanternMath.phase(pos.getX(), pos.getY(), pos.getZ()));
        }
        swing.step(aim, rig, delta);
        if ((!swing.probed || gameTime - swing.probedAt >= 2) && swing.lean() > 0.001F) {
            swing.probed = true;
            swing.probedAt = gameTime;
            if (blocked(level, pos, n, swing.tiltX, swing.tiltZ, 1.0F)) {
                float clear = 0.0F;
                float stuck = 1.0F;
                for (int i = 0; i < 7; i++) {
                    float mid = (clear + stuck) * 0.5F;
                    if (blocked(level, pos, n, swing.tiltX, swing.tiltZ, mid)) stuck = mid;
                    else clear = mid;
                }
                swing.brace(clear);
            }
        }
        draw(level, pos, lantern, n, swing.tiltX, swing.tiltZ, swing.twist, poseStack, buffers, dispatcher, camera);
        return true;
    }

    private static void draw(ClientLevel level, BlockPos pos, BlockState lantern, int n, float ax, float az, float yaw,
                             PoseStack poseStack, MultiBufferSource buffers, BlockRenderDispatcher dispatcher, Vec3 camera) {
        poseStack.pushPose();
        poseStack.translate(pos.getX() + 0.5 - camera.x, pos.getY() + n + 1 - camera.y, pos.getZ() + 0.5 - camera.z);
        float magnitude = (float) Math.sqrt(ax * ax + az * az);
        float axisX = magnitude > 0.001F ? -az / magnitude : 0.0F;
        float axisZ = magnitude > 0.001F ? ax / magnitude : 0.0F;
        float previous = 0.0F;
        BlockPos.MutableBlockPos chainPos = new BlockPos.MutableBlockPos();
        for (int i = n - 1; i >= 0; i--) {
            float bend = LanternMath.curve((n - i) / (float) n, n);
            float step = bend - previous;
            if (step > 0.0F && magnitude > 0.001F) {
                poseStack.mulPose(new Quaternionf().fromAxisAngleDeg(axisX, 0.0F, axisZ, magnitude * step));
            }
            previous = bend;
            chainPos.set(pos.getX(), pos.getY() + i + 1, pos.getZ());
            BlockState chain = level.getBlockState(chainPos);
            poseStack.pushPose();
            poseStack.translate(-0.5F, -1.0F, -0.5F);
            tesselate(level, chain, chainPos, poseStack, buffers, dispatcher);
            poseStack.popPose();
            poseStack.translate(0.0F, -1.0F, 0.0F);
        }
        float rest = 1.0F - previous;
        if (rest > 0.0F && magnitude > 0.001F) {
            poseStack.mulPose(new Quaternionf().fromAxisAngleDeg(axisX, 0.0F, axisZ, magnitude * rest));
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(-0.5F, -LANTERN_DROP, -0.5F);
        tesselate(level, lantern, pos, poseStack, buffers, dispatcher);
        poseStack.popPose();
    }

    private static void tesselate(ClientLevel level, BlockState state, BlockPos pos, PoseStack poseStack,
                                  MultiBufferSource buffers, BlockRenderDispatcher dispatcher) {
        BakedModel model = dispatcher.getBlockModel(state);
        long seed = state.getSeed(pos);
        RandomSource random = RandomSource.create(seed);
        for (RenderType type : model.getRenderTypes(state, random, ModelData.EMPTY)) {
            dispatcher.getModelRenderer().tesselateBlock(level, model, state, pos, poseStack,
                    buffers.getBuffer(RenderTypeHelper.getMovingBlockRenderType(type)), false, random, seed,
                    OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
        }
    }

    private static boolean blocked(ClientLevel level, BlockPos pos, int n, float ax, float az, float scale) {
        float magnitude = (float) Math.sqrt(ax * ax + az * az);
        if (magnitude <= 0.001F || scale <= 0.001F) return false;
        float ux = ax / magnitude;
        float uz = az / magnitude;
        float theta = magnitude * scale * Mth.DEG_TO_RAD;
        double x = pos.getX() + 0.5;
        double y = pos.getY() + n + 1;
        double z = pos.getZ() + 0.5;
        double restY = y;
        for (int s = 0; s < n; s++) {
            float bend = LanternMath.curve((s + 1) / (float) n, n);
            float sin = Mth.sin(theta * bend);
            x += ux * sin;
            z += uz * sin;
            y -= Mth.cos(theta * bend);
            restY -= 1.0;
            if (hits(level, pos, n, centred(x, y, z, 0.1, 0.1), centred(pos.getX() + 0.5, restY, pos.getZ() + 0.5, 0.1, 0.1))) return true;
        }
        double lanternY = y - 0.5 + 0.03125;
        double restLanternY = restY - 0.5 + 0.03125;
        return hits(level, pos, n, centred(x, lanternY, z, 0.42, 0.72), centred(pos.getX() + 0.5, restLanternY, pos.getZ() + 0.5, 0.42, 0.72));
    }

    private static AABB centred(double x, double y, double z, double width, double height) {
        return new AABB(x - width / 2, y - height / 2, z - width / 2, x + width / 2, y + height / 2, z + width / 2);
    }

    private static boolean hits(ClientLevel level, BlockPos origin, int n, AABB box, AABB rest) {
        int minX = Mth.floor(box.minX);
        int minY = Mth.floor(box.minY);
        int minZ = Mth.floor(box.minZ);
        int maxX = Mth.floor(box.maxX - 1.0E-7);
        int maxY = Mth.floor(box.maxY - 1.0E-7);
        int maxZ = Mth.floor(box.maxZ - 1.0E-7);
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        for (int cx = minX; cx <= maxX; cx++) {
            for (int cy = minY; cy <= maxY; cy++) {
                for (int cz = minZ; cz <= maxZ; cz++) {
                    if (cx == origin.getX() && cz == origin.getZ() && cy >= origin.getY() && cy <= origin.getY() + n + 1) continue;
                    cell.set(cx, cy, cz);
                    BlockState state = level.getBlockState(cell);
                    if (state.isAir()) continue;
                    VoxelShape shape = state.getCollisionShape(level, cell);
                    if (shape.isEmpty()) continue;
                    for (AABB part : shape.toAabbs()) {
                        AABB moved = part.move(cx, cy, cz);
                        if (box.intersects(moved) && !rest.intersects(moved)) return true;
                    }
                }
            }
        }
        return false;
    }
}
