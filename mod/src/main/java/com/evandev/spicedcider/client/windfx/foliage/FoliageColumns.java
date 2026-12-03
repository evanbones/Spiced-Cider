package com.evandev.spicedcider.client.windfx.foliage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class FoliageColumns {
    public static final int TICK_BUDGET = 256;

    private static final ConcurrentHashMap<Long, ConcurrentHashMap<Integer, FoliageShapes.Segment>> COLUMNS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, FoliageShapes.Segment> SHOWN = new ConcurrentHashMap<>();
    private static final ConcurrentLinkedQueue<Long> QUEUE = new ConcurrentLinkedQueue<>();
    private static ClientLevel owner;
    private static volatile boolean clearRequested;

    @Nullable
    static FoliageShapes.Segment cached(BlockPos pos) {
        Map<Integer, FoliageShapes.Segment> column = COLUMNS.get(ChunkPos.asLong(pos.getX(), pos.getZ()));
        return column == null ? null : column.get(pos.getY());
    }

    static FoliageShapes.Segment resolve(BlockPos pos, FoliageShapes.Segment estimate) {
        FoliageShapes.Segment hit = cached(pos);
        if (hit != null) return hit;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isSameThread() && minecraft.level != null) {
            adopt(minecraft.level);
            FoliageShapes.Segment real = compute(minecraft.level, pos);
            if (real != null) {
                put(pos, real);
                return real;
            }
            return estimate;
        }
        long key = pos.asLong();
        if (SHOWN.put(key, estimate) == null) QUEUE.add(key);
        return estimate;
    }

    public static void tick(Minecraft minecraft) {
        if (clearRequested) clearNow();
        ClientLevel level = minecraft.level;
        if (level == null) {
            if (owner != null) clear();
            owner = null;
            return;
        }
        adopt(level);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Long key;
        int budget = TICK_BUDGET;
        while (budget-- > 0 && (key = QUEUE.poll()) != null) {
            cursor.set(key);
            if (!level.isLoaded(cursor)) {
                SHOWN.remove(key);
                continue;
            }
            BlockPos pos = cursor.immutable();
            FoliageShapes.Segment real = compute(level, pos);
            if (real != null) put(pos, real);
            FoliageShapes.Segment shown = SHOWN.remove(key);
            if (shown != null && !shown.equals(real)) dirty(pos);
        }
    }

    public static void onBlockChanged(BlockPos pos) {
        if (!Minecraft.getInstance().isSameThread()) return;
        Map<Integer, FoliageShapes.Segment> column = COLUMNS.remove(ChunkPos.asLong(pos.getX(), pos.getZ()));
        if (column == null) return;
        for (Map.Entry<Integer, FoliageShapes.Segment> entry : column.entrySet()) {
            long key = BlockPos.asLong(pos.getX(), entry.getKey(), pos.getZ());
            if (SHOWN.put(key, entry.getValue()) == null) QUEUE.add(key);
        }
    }

    public static void onChunkUnloaded(ChunkPos chunk) {
        COLUMNS.keySet().removeIf(key -> {
            int x = ChunkPos.getX(key);
            int z = ChunkPos.getZ(key);
            return x >> 4 == chunk.x && z >> 4 == chunk.z;
        });
    }

    public static void clear() {
        if (Minecraft.getInstance().isSameThread()) {
            clearNow();
        } else {
            clearRequested = true;
        }
    }

    private static void clearNow() {
        clearRequested = false;
        QUEUE.clear();
        SHOWN.clear();
        COLUMNS.clear();
    }

    @Nullable
    private static FoliageShapes.Segment compute(BlockGetter level, BlockPos pos) {
        BlockState state = FoliageShapes.effectiveState(level, pos);
        FoliageProfile profile = FoliageProfiles.get(state);
        if (profile == null || !profile.plant()) return null;
        return FoliageShapes.segment(level, pos, state, profile, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    private static void put(BlockPos pos, FoliageShapes.Segment segment) {
        COLUMNS.computeIfAbsent(ChunkPos.asLong(pos.getX(), pos.getZ()), k -> new ConcurrentHashMap<>()).put(pos.getY(), segment);
    }

    private static void adopt(ClientLevel level) {
        if (level != owner) {
            clear();
            owner = level;
        }
    }

    private static void dirty(BlockPos pos) {
        Minecraft.getInstance().levelRenderer.setSectionDirty(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }
}
