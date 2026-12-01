package com.evandev.spicedcider.content.worldgen;

import com.evandev.spicedcider.content.block.FrondBlock;
import com.evandev.spicedcider.content.block.SideFruitBlock;
import com.evandev.spicedcider.content.block.WallFrondBlock;
import com.evandev.spicedcider.registry.ModTreeFeatures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;

public class CrownTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<CrownTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> trunkPlacerParts(instance)
            .and(BlockStateProvider.CODEC.fieldOf("crown_provider").forGetter(placer -> placer.crown))
            .and(BlockStateProvider.CODEC.fieldOf("frond_provider").forGetter(placer -> placer.frond))
            .and(BlockStateProvider.CODEC.fieldOf("wall_frond_provider").forGetter(placer -> placer.wallFrond))
            .and(BlockStateProvider.CODEC.fieldOf("fruit_provider").forGetter(placer -> placer.fruit))
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("fruit_chance").forGetter(placer -> placer.fruitChance))
            .apply(instance, CrownTrunkPlacer::new));

    private final BlockStateProvider crown;
    private final BlockStateProvider frond;
    private final BlockStateProvider wallFrond;
    private final BlockStateProvider fruit;
    private final float fruitChance;

    public CrownTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, BlockStateProvider crown, BlockStateProvider frond,
                            BlockStateProvider wallFrond, BlockStateProvider fruit, float fruitChance) {
        super(baseHeight, heightRandA, heightRandB);
        this.crown = crown;
        this.frond = frond;
        this.wallFrond = wallFrond;
        this.fruit = fruit;
        this.fruitChance = fruitChance;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreeFeatures.CROWN_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        int logs = Math.max(1, freeTreeHeight - 2);
        for (int i = 0; i < logs; i++) {
            this.placeLog(level, blockSetter, random, pos.above(i), config);
        }
        BlockPos lowerCrown = pos.above(logs);
        BlockPos upperCrown = lowerCrown.above();
        if (!TreeFeature.validTreePos(level, lowerCrown) || !TreeFeature.validTreePos(level, upperCrown)) return List.of();
        blockSetter.accept(lowerCrown, this.crown.getState(random, lowerCrown));
        blockSetter.accept(upperCrown, this.crown.getState(random, upperCrown));
        BlockPos top = upperCrown.above();
        if (TreeFeature.validTreePos(level, top)) {
            blockSetter.accept(top, sized(this.frond.getState(random, top), random));
        }
        boolean fruited = false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = upperCrown.relative(direction);
            if (TreeFeature.validTreePos(level, side)) {
                BlockState wall = this.wallFrond.getState(random, side);
                if (wall.hasProperty(WallFrondBlock.FACING)) wall = wall.setValue(WallFrondBlock.FACING, direction);
                blockSetter.accept(side, sized(wall, random));
            }
            BlockPos beside = lowerCrown.relative(direction);
            if ((random.nextFloat() < this.fruitChance || !fruited && direction == Direction.WEST) && TreeFeature.validTreePos(level, beside)) {
                BlockState fruit = this.fruit.getState(random, beside);
                if (fruit.hasProperty(SideFruitBlock.FACING)) fruit = fruit.setValue(SideFruitBlock.FACING, direction);
                blockSetter.accept(beside, fruit);
                fruited = true;
            }
        }
        return List.of();
    }

    private static BlockState sized(BlockState state, RandomSource random) {
        return state.hasProperty(FrondBlock.SIZE) ? state.setValue(FrondBlock.SIZE, random.nextIntBetweenInclusive(1, FrondBlock.MAX_SIZE)) : state;
    }
}
