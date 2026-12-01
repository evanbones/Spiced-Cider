package com.evandev.spicedcider.content.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class BananaDigSiteFeature extends Feature<BananaDigSiteConfiguration> {
    public BananaDigSiteFeature() {
        super(BananaDigSiteConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<BananaDigSiteConfiguration> context) {
        BananaDigSiteConfiguration config = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean grass = level.getBlockState(origin.below()).is(Blocks.GRASS_BLOCK);
        if (!config.feature().value().place(level, context.chunkGenerator(), random, origin)) return false;
        if (grass && level.getBiome(origin).is(config.biomes()) && random.nextFloat() < config.chance()) {
            digSite(level, random, origin, config);
        }
        return true;
    }

    private static void digSite(WorldGenLevel level, RandomSource random, BlockPos pos, BananaDigSiteConfiguration config) {
        if (level.getBlockState(pos.below()).is(BlockTags.DIRT)) level.setBlock(pos.below(), Blocks.GRAVEL.defaultBlockState(), 19);
        boolean chimpHead = random.nextFloat() < 0.25F;
        int range = 3 + random.nextInt(2);
        int rare = 0;
        int common = 0;
        int rareMax = config.rareMin() + random.nextInt(2);
        int total = 8 + random.nextInt(3) + random.nextInt(2);
        if (chimpHead) {
            int more = 2 + random.nextInt(3);
            rareMax += more;
            total += more - 1;
            Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            chimpHead(level, pos.relative(facing, random.nextInt(2)).relative(facing.getClockWise(), 1 + random.nextInt(2)).below(3 + random.nextInt(3)), facing, random);
        }
        for (int x = -range; x <= range; x++) {
            for (int y = -8; y < 2; y++) {
                for (int z = -range; z <= range; z++) {
                    if (Math.abs(x) == Math.abs(z) && Math.abs(x) == range) continue;
                    if (y < -3 && (Math.abs(x) >= range || Math.abs(z) >= range)) continue;
                    if (y < -6 && (Math.abs(x) >= range - 1 || Math.abs(z) >= range - 1)) continue;
                    BlockPos at = pos.offset(x, y, z);
                    int dist = (int) Mth.sqrt((float) at.distSqr(pos));
                    int clamped = Math.max(1, Math.min(y < -1 && (Math.abs(x) >= 3 || Math.abs(z) >= 3) ? dist : 3, dist));
                    BlockState state = level.getBlockState(at);
                    if (random.nextInt(clamped) != 0 || !(state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.DIRT))) continue;
                    if (common + rare < total && random.nextFloat() < 0.05F * (Math.abs(y) + 1)) {
                        level.setBlock(at, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), 19);
                        boolean isRare = rare < rareMax && random.nextInt(3) == 0 || common == total - rareMax;
                        if (isRare) rare++;
                        else common++;
                        level.getBlockEntity(at, BlockEntityType.BRUSHABLE_BLOCK)
                                .ifPresent(block -> block.setLootTable(isRare ? config.rareLoot() : config.commonLoot(), at.asLong()));
                    } else {
                        level.setBlock(at, Blocks.GRAVEL.defaultBlockState(), 19);
                    }
                    BlockPos above = at.above();
                    if (!level.getBlockState(above).canSurvive(level, above)) level.setBlock(above, Blocks.AIR.defaultBlockState(), 19);
                }
            }
        }
    }

    private static void chimpHead(WorldGenLevel level, BlockPos origin, Direction facing, RandomSource random) {
        for (BlockPos p : BlockPos.betweenClosed(origin, origin.below(3).relative(facing.getOpposite(), 2).relative(facing.getCounterClockWise(), 3))) {
            mossy(level, random, null, p.immutable(), 0, 0, 0, Blocks.COBBLESTONE.defaultBlockState());
        }
        BlockState stairs = Blocks.COBBLESTONE_STAIRS.defaultBlockState();
        mossy(level, random, facing, origin, -1, -1, -1, Blocks.COBBLESTONE.defaultBlockState());
        mossy(level, random, facing, origin, 4, -1, -1, Blocks.COBBLESTONE.defaultBlockState());
        mossy(level, random, facing, origin, -1, 0, -1, Blocks.COBBLESTONE_SLAB.defaultBlockState());
        mossy(level, random, facing, origin, 4, 0, -1, Blocks.COBBLESTONE_SLAB.defaultBlockState());
        mossy(level, random, facing, origin, 1, -1, -1, Blocks.EMERALD_BLOCK.defaultBlockState());
        mossy(level, random, facing, origin, 2, -1, -1, Blocks.EMERALD_BLOCK.defaultBlockState());
        mossy(level, random, facing, origin, 1, -1, 0, stairs.setValue(StairBlock.FACING, facing.getCounterClockWise()));
        mossy(level, random, facing, origin, 2, -1, 0, stairs.setValue(StairBlock.FACING, facing.getClockWise()));
        mossy(level, random, facing, origin, 1, -1, 1, Blocks.COBBLESTONE_SLAB.defaultBlockState());
        mossy(level, random, facing, origin, 2, -1, 1, Blocks.COBBLESTONE_SLAB.defaultBlockState());
        mossy(level, random, facing, origin, 1, -2, 1, stairs.setValue(StairBlock.FACING, facing.getClockWise()).setValue(StairBlock.HALF, Half.TOP));
        mossy(level, random, facing, origin, 2, -2, 1, stairs.setValue(StairBlock.FACING, facing.getCounterClockWise()).setValue(StairBlock.HALF, Half.TOP));
        mossy(level, random, facing, origin, 1, -3, 1, Blocks.COBBLESTONE.defaultBlockState());
        mossy(level, random, facing, origin, 2, -3, 1, Blocks.COBBLESTONE.defaultBlockState());
    }

    private static void mossy(WorldGenLevel level, RandomSource random, Direction facing, BlockPos pos, int x, int y, int z, BlockState state) {
        if (state.is(Blocks.EMERALD_BLOCK)) {
            if (random.nextBoolean()) return;
        } else if (random.nextFloat() < 0.4F) {
            if (state.is(Blocks.COBBLESTONE)) {
                state = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            } else if (state.is(Blocks.COBBLESTONE_SLAB)) {
                state = Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, state.getValue(SlabBlock.TYPE));
            } else {
                state = Blocks.MOSSY_COBBLESTONE_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, state.getValue(StairBlock.FACING)).setValue(StairBlock.HALF, state.getValue(StairBlock.HALF));
            }
        }
        if (facing != null) {
            if (facing.getAxis() == Direction.Axis.X) {
                int temp = x;
                x = z;
                z = temp - 3;
                if (state.hasProperty(StairBlock.FACING)) state = state.setValue(StairBlock.FACING, state.getValue(StairBlock.FACING).getOpposite());
            }
            x *= facing.getAxisDirection().getStep();
            z *= facing.getAxisDirection().getStep();
        }
        level.setBlock(pos.offset(x, y, z), state, 19);
    }
}
