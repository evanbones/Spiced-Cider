package com.evandev.spicedcider.content.multiblock;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public abstract class CuboidBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final TagKey<Item> PORT_WRENCHES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "port_wrenches"));

    protected CuboidBlock(Properties properties) {
        super(properties);
    }

    public static boolean blocked(BlockState state, Direction side) {
        return side == Direction.UP || side == state.getValue(FACING);
    }

    public static int access(BlockState state, Cuboid cuboid, @Nullable Direction side) {
        if (side == null) return Cuboid.BOTH;
        if (!cuboid.exposed(side) || blocked(state, side)) return 0;
        int port = cuboid.port(side);
        return port == Cuboid.AUTO ? Cuboid.BOTH : port == Cuboid.CLOSED ? 0 : port;
    }

    private static int nextPort(int port) {
        return switch (port) {
            case Cuboid.INPUT -> Cuboid.OUTPUT;
            case Cuboid.OUTPUT -> Cuboid.CLOSED;
            case Cuboid.CLOSED -> Cuboid.AUTO;
            default -> Cuboid.INPUT;
        };
    }

    private static String portName(int port) {
        return switch (port) {
            case Cuboid.INPUT -> "input";
            case Cuboid.OUTPUT -> "output";
            case Cuboid.CLOSED -> "closed";
            default -> "auto";
        };
    }

    public static int lightLevel(BlockState state) {
        return state.getValue(LIT) ? 13 : 0;
    }

    @Nullable
    public static Cuboid cuboidAt(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CuboidEntity part ? part.cuboid() : null;
    }

    public static <T extends Comparable<T>> void setAll(Level level, BlockPos origin, Cuboid cuboid, Block block, Property<T> property, T value) {
        for (BlockPos pos : Cuboid.positions(origin, cuboid.width(), cuboid.height())) {
            BlockState state = level.getBlockState(pos);
            if (state.is(block) && !state.getValue(property).equals(value)) {
                level.setBlock(pos, state.setValue(property, value), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        if (context.isSecondaryUseActive()) return state;
        BlockState against = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
        return against.is(this) ? state.setValue(FACING, against.getValue(FACING)) : state;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.is(newState.getBlock()) || level.isClientSide() || !(level.getBlockEntity(pos) instanceof CuboidEntity part)) {
            super.onRemove(state, level, pos, newState, movedByPiston);
            return;
        }
        CuboidForming.removed(level, pos, this, part, () -> super.onRemove(state, level, pos, newState, movedByPiston));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(asItem())) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!stack.is(PORT_WRENCHES) || !player.mayBuild()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        Direction side = hit.getDirection();
        Cuboid cuboid = cuboidAt(level, pos);
        if (cuboid == null || !cuboid.exposed(side)) return ItemInteractionResult.CONSUME;
        if (!level.isClientSide()) {
            if (blocked(state, side)) {
                player.displayClientMessage(Component.translatable("spicedcider.port.blocked"), true);
                return ItemInteractionResult.CONSUME;
            }
            int port = nextPort(cuboid.port(side));
            setPort(level, pos, side, port);
            level.playSound(null, pos, port == Cuboid.CLOSED ? SoundEvents.COPPER_TRAPDOOR_CLOSE : SoundEvents.COPPER_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.7F, 1.2F);
            player.displayClientMessage(Component.translatable("spicedcider.port." + portName(port)), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    public void setPort(Level level, BlockPos pos, Direction side, int port) {
        if (!(level.getBlockEntity(pos) instanceof CuboidEntity part)) return;
        part.cuboid().setPort(side, port);
        part.cuboidChanged();
        level.invalidateCapabilities(pos);
        level.updateNeighborsAt(pos, this);
        BlockPos neighbor = pos.relative(side);
        BlockState state = level.getBlockState(neighbor);
        BlockState updated = state.updateShape(side.getOpposite(), level.getBlockState(pos), level, neighbor, pos);
        Block.updateOrDestroy(state, updated, level, neighbor, Block.UPDATE_ALL);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }
}
