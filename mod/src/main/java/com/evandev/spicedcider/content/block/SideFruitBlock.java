package com.evandev.spicedcider.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class SideFruitBlock extends HangingFruitBlock {
    public static final MapCodec<SideFruitBlock> CODEC = simpleCodec(properties -> new SideFruitBlock(null, null, BUNCH_SHAPES, properties));
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private final TagKey<Block> supports;
    private final Map<Direction, VoxelShape[]> shapes = new EnumMap<>(Direction.class);

    public SideFruitBlock(TagKey<Block> supports, ResourceLocation fruit, VoxelShape[] centeredShapes, Properties properties) {
        super(supports, fruit, centeredShapes, properties);
        this.supports = supports;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            VoxelShape[] rotated = new VoxelShape[centeredShapes.length];
            for (int i = 0; i < centeredShapes.length; i++) rotated[i] = attach(centeredShapes[i], direction);
            this.shapes.put(direction, rotated);
        }
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape attach(VoxelShape shape, Direction facing) {
        VoxelShape result = Shapes.empty();
        double shift = 1.0 - shape.max(Direction.Axis.Z);
        for (AABB box : shape.toAabbs()) {
            double minX = box.minX, maxX = box.maxX, minZ = box.minZ + shift, maxZ = box.maxZ + shift;
            AABB turned = switch (facing) {
                case EAST -> new AABB(1.0 - maxZ, box.minY, minX, 1.0 - minZ, box.maxY, maxX);
                case SOUTH -> new AABB(1.0 - maxX, box.minY, 1.0 - maxZ, 1.0 - minX, box.maxY, 1.0 - minZ);
                case WEST -> new AABB(minZ, box.minY, 1.0 - maxX, maxZ, box.maxY, 1.0 - minX);
                default -> new AABB(minX, box.minY, minZ, maxX, box.maxY, maxZ);
            };
            result = Shapes.or(result, Shapes.create(turned));
        }
        return result.optimize();
    }

    @Override
    protected @NotNull MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    protected boolean canSurvive(@NotNull BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())).is(this.supports) && !level.isWaterAt(pos);
    }

    @Override
    protected @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction direction, @NotNull BlockState neighborState,
                                              @NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockPos neighborPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
                : state;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return this.shapes.get(state.getValue(FACING))[state.getValue(AGE)];
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
