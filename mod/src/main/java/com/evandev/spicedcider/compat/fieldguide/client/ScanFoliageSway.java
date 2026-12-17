package com.evandev.spicedcider.compat.fieldguide.client;

import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.foliage.FoliageShapes;
import com.evandev.spicedcider.client.windfx.foliage.FoliageSway;
import com.evandev.spicedcider.client.windfx.model.FoliageData;
import com.evandev.spicedcider.client.windfx.model.FoliageQuads;
import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScanFoliageSway {
    private static final int BLOCK_REFRESH_TICKS = 20;
    private static final long NO_LEAN = Long.MIN_VALUE;

    private record ListKey(long pos, int side, BlockState state) {
    }

    private record BlockInfo(BlockState state, FoliageProfile profile, FoliageData data) {
    }

    private static final Map<ListKey, List<BakedQuad>> FRAME_LISTS = new HashMap<>();
    private static final Long2LongOpenHashMap LEANS = new Long2LongOpenHashMap();
    private static final Long2ObjectOpenHashMap<BlockInfo> BLOCKS = new Long2ObjectOpenHashMap<>();
    private static final float[] LEAN = new float[2];
    private static long frame = -1L;
    private static long blocksTick = Long.MIN_VALUE;
    private static ClientLevel blocksLevel;
    private static double camX, camY, camZ;
    private static int originX, originY, originZ;

    public static List<BakedQuad> sway(List<BakedQuad> quads, BlockState state, BlockPos pos, Direction side) {
        if (quads.isEmpty() || !FoliageShader.markersActive()) return quads;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return quads;
        beginFrame(mc, level);
        ListKey key = new ListKey(pos.asLong(), side == null ? 6 : side.ordinal(), state);
        List<BakedQuad> done = FRAME_LISTS.get(key);
        if (done != null) return done;
        List<BakedQuad> result = displace(quads, state, pos, level);
        FRAME_LISTS.put(key, result);
        return result;
    }

    private static void beginFrame(Minecraft mc, ClientLevel level) {
        long now = mc.getFrameTimeNs();
        if (now == frame) return;
        frame = now;
        FRAME_LISTS.clear();
        LEANS.clear();
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        camX = camera.x;
        camY = camera.y;
        camZ = camera.z;
        originX = (int) Math.floor(camX);
        originY = (int) Math.floor(camY);
        originZ = (int) Math.floor(camZ);
        long tick = level.getGameTime();
        if (level != blocksLevel || tick - blocksTick >= BLOCK_REFRESH_TICKS || tick < blocksTick) {
            BLOCKS.clear();
            blocksLevel = level;
            blocksTick = tick;
        }
    }

    private static List<BakedQuad> displace(List<BakedQuad> quads, BlockState state, BlockPos pos, ClientLevel level) {
        BlockInfo info = info(level, pos, state);
        if (info == null) return quads;
        List<BakedQuad> marked = FoliageQuads.apply(quads, state, info.profile(), info.data());
        if (marked == quads) return quads;
        Vec3 offset = state.getOffset(level, pos);
        double bx = pos.getX() + offset.x;
        double by = pos.getY() + offset.y;
        double bz = pos.getZ() + offset.z;
        List<BakedQuad> out = null;
        for (int i = 0; i < quads.size(); i++) {
            BakedQuad quad = quads.get(i);
            BakedQuad mark = marked.get(i);
            BakedQuad moved = mark == quad ? quad : move(quad, mark.getVertices(), bx, by, bz);
            if (moved != quad && out == null) {
                out = new ArrayList<>(quads.size());
                for (int j = 0; j < i; j++) out.add(quads.get(j));
            }
            if (out != null) out.add(moved);
        }
        return out == null ? quads : out;
    }

    private static BakedQuad move(BakedQuad quad, int[] markedVertices, double bx, double by, double bz) {
        int[] source = quad.getVertices();
        int[] vertices = null;
        for (int base = 0; base + FoliageQuads.STRIDE <= source.length; base += FoliageQuads.STRIDE) {
            int alpha = markedVertices[base + FoliageQuads.COLOR] >>> 24;
            float x = Float.intBitsToFloat(source[base]);
            float z = Float.intBitsToFloat(source[base + 2]);
            long lean = lean(alpha, bx + x, by + Float.intBitsToFloat(source[base + 1]), bz + z);
            if (lean == NO_LEAN) continue;
            if (vertices == null) vertices = source.clone();
            vertices[base] = Float.floatToRawIntBits(x + Float.intBitsToFloat((int) (lean >>> 32)));
            vertices[base + 2] = Float.floatToRawIntBits(z + Float.intBitsToFloat((int) lean));
        }
        if (vertices == null) return quad;
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    private static long lean(int alpha, double wx, double wy, double wz) {
        long qx = Math.round((wx - originX) * 64.0) & 0x7FFF;
        long qy = Math.round((wy - originY) * 64.0) & 0x7FFF;
        long qz = Math.round((wz - originZ) * 64.0) & 0x7FFF;
        long key = (qx << 41) | (qy << 26) | (qz << 11) | (alpha & 0xFF);
        if (LEANS.containsKey(key)) return LEANS.get(key);
        long packed = FoliageSway.lean(alpha, wx, wy, wz, camX, camY, camZ, LEAN)
                ? ((long) Float.floatToRawIntBits(LEAN[0]) << 32) | (Float.floatToRawIntBits(LEAN[1]) & 0xFFFFFFFFL)
                : NO_LEAN;
        LEANS.put(key, packed);
        return packed;
    }

    private static BlockInfo info(ClientLevel level, BlockPos pos, BlockState state) {
        long key = pos.asLong();
        BlockInfo info = BLOCKS.get(key);
        if (info != null && info.state() == state) return info.profile() == null ? null : info;
        BlockState effective = FoliageShapes.effectiveState(level, pos, state);
        FoliageProfile profile = FoliageProfiles.get(effective);
        FoliageData data = profile == null ? null : FoliageData.compute(level, pos, state, effective);
        if (data == null || !data.markers()) profile = null;
        info = new BlockInfo(state, profile, data);
        BLOCKS.put(key, info);
        return profile == null ? null : info;
    }
}
