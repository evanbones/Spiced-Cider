package com.evandev.spicedcider.lodgen;

import com.evandev.spicedcider.mixin.minecraft.ChunkAccessLodAccessor;
import com.evandev.spicedcider.mixin.minecraft.NoiseBasedChunkGeneratorLodAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

final class LodPreview {
    static final int FINE = 1;
    static final int MEDIUM = 2;
    static final int COARSE = 4;
    private static final double SOLID = 0.390625;
    private static final int PROBE_STEP = 16;
    private static final int BELOW = 24;
    private static final int ABOVE = 40;
    private static final int GROW = 64;
    private static final int ATTEMPTS = 4;
    private static final int FULL_SKY = 15;
    private static final int SURFACE_DEPTH = 8;

    static boolean supports(ServerLevel level) {
        return level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator
                && level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling();
    }

    @Nullable
    static LodColumn build(ServerLevel level, Registry<Biome> biomes, int chunkX, int chunkZ, int size) {
        if (!(level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator)) return null;
        RandomState random = level.getChunkSource().randomState();
        NoiseGeneratorSettings settings = generator.generatorSettings().value();
        NoiseSettings base = settings.noiseSettings().clampToHeightAccessor(level);
        int vertical = size == COARSE ? COARSE : base.noiseSizeVertical();
        int cellHeight = QuartPos.toBlock(vertical);
        int floor = Mth.floor((double) base.minY() / 16) * 16;
        int ceiling = floor + base.height() / 16 * 16;
        ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        int minX = pos.getMinBlockX();
        int minZ = pos.getMinBlockZ();

        DensityFunction initial = random.router().initialDensityWithoutJaggedness();
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int i = 0; i < 3; i++) {
            int surface = probe(initial, minX + i * 8, minZ + i * 8, floor, ceiling);
            low = Math.min(low, surface);
            high = Math.max(high, surface);
        }
        low -= BELOW;
        high = Math.max(high, generator.getSeaLevel()) + ABOVE;

        ProtoChunk chunk = null;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            int minY = Math.max(floor, Math.floorDiv(low, 16) * 16);
            int top = Math.min(ceiling, Math.floorDiv(high + 15, 16) * 16);
            if (top <= minY) return null;
            NoiseSettings window = NoiseSettings.create(minY, top - minY, size, vertical);
            chunk = new ProtoChunk(pos, UpgradeData.EMPTY, level, biomes, null);
            NoiseChunk noise = new NoiseChunk(16 / window.getCellWidth(), random, minX, minZ, window, DensityFunctions.BeardifierMarker.INSTANCE,
                    settings, ((NoiseBasedChunkGeneratorLodAccessor) (Object) generator).spicedcider$globalFluidPicker().get(), Blender.empty());
            ((ChunkAccessLodAccessor) chunk).spicedcider$setNoiseChunk(noise);
            ((NoiseBasedChunkGeneratorLodAccessor) (Object) generator).spicedcider$doFill(Blender.empty(), level.structureManager(), random, chunk,
                    Mth.floorDiv(minY, cellHeight), (top - minY) / cellHeight);

            boolean clipped = false;
            boolean bottomless = false;
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int height = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                    if (height >= top - 2) clipped = true;
                    if (height < minY) bottomless = true;
                }
            }
            clipped &= top < ceiling;
            bottomless &= minY > floor;
            if (!clipped && !bottomless) break;
            if (clipped) high += GROW;
            if (bottomless) low -= GROW;
        }

        hideDeepStone(chunk, settings.defaultBlock());

        int quartX = QuartPos.fromBlock(minX);
        int quartZ = QuartPos.fromBlock(minZ);
        @SuppressWarnings("unchecked")
        Holder<Biome>[] grid = new Holder[36];
        for (int z = -1; z <= 4; z++) {
            for (int x = -1; x <= 4; x++) {
                int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, Mth.clamp(x, 0, 3) * 4 + 2, Mth.clamp(z, 0, 3) * 4 + 2);
                grid[(z + 1) * 6 + x + 1] = generator.getBiomeSource().getNoiseBiome(quartX + x, QuartPos.fromBlock(y), quartZ + z, random.sampler());
            }
        }
        int top = chunk.getHighestFilledSectionIndex();
        if (top < 0) return new LodColumn(chunkX, chunkZ, List.of());
        int last = Math.min(top + 1, chunk.getSectionsCount() - 1);
        int first = 0;
        while (first < top && chunk.getSection(first).hasOnlyAir()) first++;
        for (int i = first; i <= last; i++) {
            @SuppressWarnings("unchecked")
            PalettedContainer<Holder<Biome>> container = (PalettedContainer<Holder<Biome>>) chunk.getSection(i).getBiomes();
            for (int z = 0; z < 4; z++) {
                for (int x = 0; x < 4; x++) {
                    Holder<Biome> biome = grid[(z + 1) * 6 + x + 1];
                    for (int y = 0; y < 4; y++) container.getAndSetUnchecked(x, y, z, biome);
                }
            }
        }

        BiomeManager biomeManager = level.getBiomeManager().withDifferentSource((x, y, z) ->
                grid[(Mth.clamp(z - quartZ, -1, 4) + 1) * 6 + Mth.clamp(x - quartX, -1, 4) + 1]);
        generator.buildSurface(chunk, new WorldGenerationContext(generator, level), random, level.structureManager(), biomeManager, biomes, Blender.empty());

        List<LodColumn.Section> sections = new ArrayList<>(last - first + 1);
        for (int i = first; i <= last; i++) {
            LevelChunkSection section = chunk.getSection(i);
            sections.add(new LodColumn.Section(level.getSectionYFromSectionIndex(i), section, null, new DataLayer(FULL_SKY)));
        }
        return new LodColumn(chunkX, chunkZ, sections);
    }

    private static void hideDeepStone(ProtoChunk chunk, BlockState stone) {
        if (!stone.is(Blocks.STONE)) return;
        BlockState hidden = Blocks.INFESTED_STONE.defaultBlockState();
        int[] heights = new int[256];
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) heights[z * 16 + x] = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        }
        int bottom = chunk.getMinBuildHeight();
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int lowest = heights[z * 16 + x];
                if (x > 0) lowest = Math.min(lowest, heights[z * 16 + x - 1]);
                if (x < 15) lowest = Math.min(lowest, heights[z * 16 + x + 1]);
                if (z > 0) lowest = Math.min(lowest, heights[(z - 1) * 16 + x]);
                if (z < 15) lowest = Math.min(lowest, heights[(z + 1) * 16 + x]);
                for (int y = lowest - SURFACE_DEPTH; y >= bottom; y--) {
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(y));
                    if (section.hasOnlyAir()) break;
                    if (section.getBlockState(x, y & 15, z) == stone) section.setBlockState(x, y & 15, z, hidden, false);
                }
            }
        }
    }

    private static int probe(DensityFunction initial, int x, int z, int floor, int ceiling) {
        for (int y = ceiling; y >= floor; y -= PROBE_STEP) {
            if (initial.compute(new DensityFunction.SinglePointContext(x, y, z)) > SOLID) return y;
        }
        return floor;
    }
}
