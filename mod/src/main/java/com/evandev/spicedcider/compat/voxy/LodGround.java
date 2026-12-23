package com.evandev.spicedcider.compat.voxy;

import com.evandev.spicedcider.SpicedCider;
import me.cortex.voxy.common.world.WorldEngine;
import me.cortex.voxy.common.world.WorldSection;
import me.cortex.voxy.common.world.other.Mapper;
import net.minecraft.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

public final class LodGround {
    private static final int LOD = 3;
    private static final int COARSE_LOD = 4;
    private static final int COARSE_CELL = 64;
    private static final int TOP = 511;
    private static final int BOTTOM = -256;

    private static boolean initialized;
    private static MethodHandle engineOf;
    private static MethodHandle stateOf;

    public record Grid(int originX, int originZ, int size, float[] heights, String[] biomes) {
        public int index(int cellX, int cellZ) {
            int x = cellX - originX, z = cellZ - originZ;
            if (x < 0 || z < 0 || x >= size || z >= size) return -1;
            int index = z * size + x;
            return Float.isNaN(heights[index]) ? -1 : index;
        }
    }

    @Nullable
    public static CompletableFuture<Grid> request(Level level, int originX, int originZ, int size, int cell, Predicate<BlockState> ground) {
        if (!init()) return null;
        WorldEngine engine;
        try {
            engine = (WorldEngine) engineOf.invoke(level);
            if (engine == null || !engine.isLive()) return null;
            engine.acquireRef();
        } catch (Throwable throwable) {
            return null;
        }
        try {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return read(engine, originX, originZ, size, cell, ground);
                } catch (Throwable throwable) {
                    SpicedCider.LOGGER.warn("Could not read LoD ground heights", throwable);
                    return null;
                } finally {
                    engine.releaseRef();
                }
            }, Util.backgroundExecutor());
        } catch (RuntimeException exception) {
            engine.releaseRef();
            throw exception;
        }
    }

    private static Grid read(WorldEngine engine, int originX, int originZ, int size, int cell, Predicate<BlockState> ground) throws Throwable {
        int lod = cell >= COARSE_CELL ? COARSE_LOD : LOD;
        int voxelSize = 1 << lod;
        int shift = lod + 5;
        float[] heights = new float[size * size];
        String[] biomes = new String[size * size];
        Arrays.fill(heights, Float.NaN);
        Mapper mapper = engine.getMapper();
        Mapper.BiomeEntry[] biomeEntries = mapper.getBiomeEntries();
        int minX = originX * cell + cell / 2 >> shift, maxX = (originX + size - 1) * cell + cell / 2 >> shift;
        int minZ = originZ * cell + cell / 2 >> shift, maxZ = (originZ + size - 1) * cell + cell / 2 >> shift;
        for (int sectionY = TOP >> shift; sectionY >= BOTTOM >> shift; sectionY--) {
            for (int sectionZ = minZ; sectionZ <= maxZ; sectionZ++) {
                for (int sectionX = minX; sectionX <= maxX; sectionX++) {
                    WorldSection section = engine.acquireIfExists(lod, sectionX, sectionY, sectionZ);
                    if (section == null) continue;
                    try {
                        long[] data = section._unsafeGetRawDataArray();
                        for (int z = 0; z < size; z++) {
                            int blockZ = (originZ + z) * cell + cell / 2;
                            if (blockZ >> shift != sectionZ) continue;
                            for (int x = 0; x < size; x++) {
                                int blockX = (originX + x) * cell + cell / 2;
                                int index = z * size + x;
                                if (blockX >> shift != sectionX || !Float.isNaN(heights[index])) continue;
                                for (int y = 31; y >= 0; y--) {
                                    long voxel = data[WorldSection.getIndex(blockX >> lod & 31, y, blockZ >> lod & 31)];
                                    if (Mapper.isAir(voxel) || !ground.test((BlockState) stateOf.invoke(mapper, Mapper.getBlockId(voxel)))) continue;
                                    heights[index] = (sectionY << shift) + y * voxelSize + voxelSize * 0.5F;
                                    int biome = Mapper.getBiomeId(voxel);
                                    if (biome < biomeEntries.length) biomes[index] = biomeEntries[biome].biome;
                                    break;
                                }
                            }
                        }
                    } finally {
                        section.release();
                    }
                }
            }
        }
        return new Grid(originX, originZ, size, heights, biomes);
    }

    private static boolean init() {
        if (!initialized) {
            initialized = true;
            try {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                engineOf = lookup.unreflect(Class.forName("me.cortex.voxy.commonImpl.WorldIdentifier").getMethod("ofEngineNullable", Level.class));
                stateOf = lookup.unreflect(Class.forName("me.cortex.voxy.common.world.other.Mapper").getMethod("getBlockStateFromBlockId", int.class));
            } catch (ReflectiveOperationException | LinkageError exception) {
                engineOf = null;
                SpicedCider.LOGGER.warn("Voxy is installed but its world API did not match", exception);
            }
        }
        return engineOf != null && stateOf != null;
    }
}
