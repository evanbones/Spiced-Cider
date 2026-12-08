package com.evandev.spicedcider.compat.spelunkery;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.mixin.minecraft.FlowingFluidInvoker;
import com.ordana.spelunkery.blocks.ChannelBlock;
import com.ordana.spelunkery.blocks.ChannelSluiceBlock;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public final class ChannelWater {
    public static final int SOURCE = 8;
    public static final int FED = 7;
    public static final IntegerProperty FLUID = IntegerProperty.create("fluid", 0, Kind.values().length * SOURCE);
    private static final Map<Level, Long2LongOpenHashMap> PENDING = new WeakHashMap<>();

    public enum Kind {
        WATER, LAVA, SPRING_WATER;

        public Fluid fluid() {
            return switch (this) {
                case WATER -> Fluids.WATER;
                case LAVA -> Fluids.LAVA;
                case SPRING_WATER -> BuiltInRegistries.FLUID.get(ResourceLocation.fromNamespaceAndPath("spelunkery", "spring_water"));
            };
        }

        public int value(int level) {
            return level <= 0 ? 0 : ordinal() * SOURCE + Math.min(SOURCE, level);
        }

        public int dropOff(Level level) {
            return fluid() instanceof FlowingFluidInvoker flowing ? Math.max(1, flowing.spicedcider$getDropOff(level)) : 1;
        }
    }

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.channelsHoldWater, false);
    }

    public static int level(BlockState state) {
        if (!(state.getBlock() instanceof ChannelBlock) || !state.hasProperty(FLUID)) return 0;
        int value = state.getValue(FLUID);
        return value == 0 ? 0 : (value - 1) % SOURCE + 1;
    }

    @Nullable
    public static Kind kind(BlockState state) {
        if (level(state) == 0) return null;
        return Kind.values()[(state.getValue(FLUID) - 1) / SOURCE];
    }

    @Nullable
    public static Kind kindOf(Fluid fluid) {
        if (fluid == Fluids.EMPTY) return null;
        if (SpringWaterAsWater.isSpringWater(fluid)) return Kind.SPRING_WATER;
        if (fluid.is(FluidTags.WATER)) return Kind.WATER;
        if (fluid.is(FluidTags.LAVA)) return Kind.LAVA;
        return null;
    }

    public static boolean accepts(BlockState state, Kind kind) {
        return state.hasProperty(FLUID) && (kind != Kind.LAVA || !state.ignitedByLava());
    }

    public static BlockState with(BlockState state, @Nullable Kind kind, int level) {
        return state.setValue(FLUID, kind == null ? 0 : kind.value(level));
    }

    public static void update(Level level, BlockPos pos) {
        if (level.isClientSide || !enabled()) return;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChannelBlock) || !state.hasProperty(FLUID)) return;
        Kind currentKind = kind(state);
        int current = level(state);

        int[] best = new int[Kind.values().length];
        boolean[] fromAbove = new boolean[best.length];
        BlockPos above = pos.above();
        Kind aboveKind = kindOf(level.getFluidState(above).getType());
        if (aboveKind != null && accepts(state, aboveKind)) {
            boolean source = level.getFluidState(above).isSource() && level.getBlockState(above).getBlock() instanceof LiquidBlock;
            best[aboveKind.ordinal()] = source ? SOURCE : FED;
            fromAbove[aboveKind.ordinal()] = source;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            Kind kind;
            int offered;
            if (connects(state, neighbor, direction)) {
                kind = kind(neighbor);
                offered = kind == null ? 0 : level(neighbor) - kind.dropOff(level);
            } else {
                kind = kindOf(level.getFluidState(neighborPos).getType());
                offered = FED;
            }
            if (kind != null && accepts(state, kind) && offered > best[kind.ordinal()]) {
                best[kind.ordinal()] = offered;
                fromAbove[kind.ordinal()] = false;
            }
        }

        Kind targetKind = null;
        int target = 0;
        if (current == SOURCE) {
            targetKind = currentKind;
            target = SOURCE;
        } else {
            for (Kind kind : Kind.values()) {
                int offered = best[kind.ordinal()];
                if (offered > target || offered == target && offered > 0 && kind == currentKind) {
                    target = offered;
                    targetKind = kind;
                }
            }
        }
        if (target <= 0) {
            target = 0;
            targetKind = null;
        }

        long key = pos.asLong();
        Long2LongOpenHashMap pending = PENDING.computeIfAbsent(level, l -> new Long2LongOpenHashMap());
        if (target == current && targetKind == currentKind) {
            pending.remove(key);
            return;
        }
        Kind timing = targetKind != null ? targetKind : currentKind;
        int delay = timing == null ? 1 : Math.max(1, timing.fluid().getTickDelay(level) - 1);
        long now = level.getGameTime();
        long due = pending.containsKey(key) ? pending.get(key) : now + delay;
        if (now < due) {
            pending.put(key, due);
            level.scheduleTick(pos, state.getBlock(), (int) (due - now));
            return;
        }
        pending.remove(key);
        if (targetKind != null && fromAbove[targetKind.ordinal()] && target == SOURCE) {
            level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        level.setBlock(pos, with(state, targetKind, target), Block.UPDATE_ALL);
    }

    public static boolean connects(BlockState state, BlockState neighbor, Direction direction) {
        if (!(neighbor.getBlock() instanceof ChannelBlock) || !neighbor.hasProperty(FLUID)) return false;
        return open(state, direction) && open(neighbor, direction.getOpposite());
    }

    private static boolean open(BlockState state, Direction direction) {
        BooleanProperty wall = ChannelBlock.PROPERTY_BY_DIRECTION.get(direction);
        return !state.hasProperty(wall) || !state.getValue(wall) || grated(state, direction);
    }

    public static boolean grated(BlockState state, Direction direction) {
        BooleanProperty grate = ChannelSluiceBlock.GRATE_PROPERTY_BY_DIRECTION.get(direction);
        return grate != null && state.hasProperty(grate) && state.getValue(grate);
    }

    public static boolean flowing(BlockGetter level, BlockPos pos, BlockState state) {
        int amount = level(state);
        if (amount == 0) return false;
        if (amount == FED) return true;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (connects(state, neighbor, direction) && kind(neighbor) == kind(state) && level(neighbor) != amount) return true;
        }
        return false;
    }

    public static FluidState fluidAbove(BlockGetter level, BlockPos pos, FluidState original) {
        if (!original.isEmpty() || !enabled()) return original;
        Kind kind = kind(level.getBlockState(pos.below()));
        return kind != null && kind.fluid() instanceof FlowingFluid flowing ? flowing.getSource(false) : original;
    }

    @Nullable
    public static Direction downstream(BlockGetter level, BlockPos pos, BlockState state) {
        int amount = level(state);
        Kind kind = kind(state);
        Direction best = null;
        int lowest = amount;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (grated(state, direction)) continue;
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (!connects(state, neighbor, direction) || grated(neighbor, direction.getOpposite()) || kind(neighbor) != kind) continue;
            int other = level(neighbor);
            if (other > 0 && other < lowest) {
                lowest = other;
                best = direction;
            }
        }
        return best;
    }
}
