package com.evandev.spicedcider.content.block.geyser;

import com.evandev.spicedcider.registry.ModBlockEntities;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class GeyserBlock extends BaseEntityBlock {
    public static final EnumProperty<GeyserState> GEYSER = EnumProperty.create("geyser", GeyserState.class);

    protected GeyserBlock(Properties properties, GeyserState initial) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(GEYSER, initial));
    }

    protected abstract boolean needsWater();

    @Nullable
    public abstract Plume plume(Level level, BlockPos pos);

    protected abstract int dormantSeconds(Plume plume, RandomSource random);

    protected abstract int eruptingSeconds(Plume plume, RandomSource random);

    protected abstract SoundEvent startSound(GeyserState state, @Nullable Plume plume);

    protected void affect(Level level, BlockPos pos, Plume plume, List<LivingEntity> entities) {
    }

    protected void ambientTick(Level level, BlockPos pos, BlockState state) {
    }

    protected boolean ticksWhileIdle() {
        return false;
    }

    protected abstract void eruptionParticles(Level level, BlockPos pos, BlockState state, Plume plume, long time);

    public static boolean isWaterSource(FluidState fluid) {
        return fluid.is(FluidTags.WATER) && fluid.isSource();
    }

    public static boolean passable(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.getCollisionShape(level, pos).isEmpty();
    }

    public static int unobstructed(BlockGetter level, BlockPos start, int max) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < max; i++) {
            if (!passable(level, pos)) return i;
            pos.move(Direction.UP);
        }
        return max;
    }

    public static int waterColumn(BlockGetter level, BlockPos start, int max) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < max; i++) {
            if (!isWaterSource(level.getFluidState(pos)) || !passable(level, pos)) return i;
            pos.move(Direction.UP);
        }
        return max;
    }

    public BlockState withGeyserState(BlockState state, LevelReader level, BlockPos pos) {
        GeyserState current = state.getValue(GEYSER);
        GeyserState next;
        if (this.needsWater() && !isWaterSource(level.getFluidState(pos.above()))) {
            next = GeyserState.DRY;
        } else {
            BlockState below = level.getBlockState(pos.below());
            if (below.is(ModTags.Blocks.CAUSES_CONTINUOUS_GEYSERS) && sourceIfFluid(below)) {
                next = GeyserState.CONTINUOUS;
            } else if (below.is(ModTags.Blocks.CAUSES_PERIODIC_GEYSERS) && sourceIfFluid(below)) {
                next = current == GeyserState.ERUPTING ? GeyserState.ERUPTING : GeyserState.DORMANT;
                if (!current.periodic() && level.getBlockEntity(pos) instanceof GeyserBlockEntity geyser) geyser.resetCountdown();
            } else {
                next = GeyserState.IDLE;
            }
        }
        return next == current ? state : state.setValue(GEYSER, next);
    }

    private static boolean sourceIfFluid(BlockState state) {
        FluidState fluid = state.getFluidState();
        return fluid.isEmpty() || fluid.isSource();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        builder.add(GEYSER);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        return this.withGeyserState(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction direction, @NotNull BlockState neighborState, @NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockPos neighborPos) {
        if (direction.getAxis() != Direction.Axis.Y) return state;
        return this.withGeyserState(state, level, pos);
    }

    @Override
    protected void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        GeyserState geyser = state.getValue(GEYSER);
        boolean wasActive = oldState.is(this) && oldState.getValue(GEYSER).active();
        if (geyser.active() && !wasActive) {
            level.playSound(null, pos, this.startSound(geyser, this.plume(level, pos)), SoundSource.BLOCKS, level.getFluidState(pos.above()).isEmpty() ? 1.0F : 0.5F, 1.0F);
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(state));
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new GeyserBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        GeyserState geyser = state.getValue(GEYSER);
        if (level.isClientSide) {
            return geyser.active() ? createTickerHelper(type, ModBlockEntities.GEYSER.get(), GeyserBlockEntity::clientTick) : null;
        }
        if (geyser == GeyserState.DRY || (geyser == GeyserState.IDLE && !this.ticksWhileIdle())) return null;
        return createTickerHelper(type, ModBlockEntities.GEYSER.get(), GeyserBlockEntity::serverTick);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    public enum Medium {
        WATER,
        SMOKE,
        FIRE
    }

    public record Plume(Medium medium, int waterBlocks, int height, @Nullable BlockPos surface) {
    }
}
