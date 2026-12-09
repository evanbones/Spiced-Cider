package com.evandev.spicedcider.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class FruitCrownBlock extends RotatedPillarBlock implements BonemealableBlock {
    public static final MapCodec<FruitCrownBlock> CODEC = simpleCodec(properties -> new FruitCrownBlock(() -> null, properties));
    public static final BooleanProperty PLACED = BooleanProperty.create("placed");
    private static final int FRUIT_SPROUT_CHANCE = 8;
    private static final List<Direction> SIDES = List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);

    private final Supplier<? extends Block> fruit;

    public FruitCrownBlock(Supplier<? extends Block> fruit, Properties properties) {
        super(properties);
        this.fruit = fruit;
        this.registerDefaultState(this.defaultBlockState().setValue(PLACED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PLACED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(PLACED, true);
    }

    @Override
    public @NotNull MapCodec<? extends RotatedPillarBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean isRandomlyTicking(@NotNull BlockState state) {
        return !state.getValue(PLACED);
    }

    @Override
    protected void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (random.nextInt(FRUIT_SPROUT_CHANCE) == 0) sprout(level, pos, random);
    }

    private BlockState fruitFacing(Direction direction) {
        BlockState state = this.fruit.get().defaultBlockState();
        return state.hasProperty(SideFruitBlock.FACING) ? state.setValue(SideFruitBlock.FACING, direction) : state;
    }

    private @Nullable Direction findSide(LevelReader level, BlockPos pos, List<Direction> order) {
        for (Direction direction : order) {
            BlockPos spot = pos.relative(direction);
            if (level.getBlockState(spot).isAir() && fruitFacing(direction).canSurvive(level, spot)) return direction;
        }
        return null;
    }

    private void sprout(ServerLevel level, BlockPos pos, RandomSource random) {
        Direction side = findSide(level, pos, Util.shuffledCopy(SIDES.toArray(Direction[]::new), random));
        if (side != null) level.setBlock(pos.relative(side), fruitFacing(side), 3);
    }

    @Override
    public boolean isValidBonemealTarget(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState state) {
        return !state.getValue(PLACED) && findSide(level, pos, SIDES) != null;
    }

    @Override
    public boolean isBonemealSuccess(@NotNull Level level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state) {
        sprout(level, pos, random);
    }
}
