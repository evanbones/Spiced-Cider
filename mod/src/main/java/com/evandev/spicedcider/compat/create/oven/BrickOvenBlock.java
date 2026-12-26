package com.evandev.spicedcider.compat.create.oven;

import com.evandev.spicedcider.compat.create.CreateMultiblocks;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.evandev.spicedcider.content.multiblock.CuboidEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BrickOvenBlock extends CuboidBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final MapCodec<BrickOvenBlock> CODEC = simpleCodec(BrickOvenBlock::new);

    public BrickOvenBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, OPEN);
    }

    @Nullable
    public static BrickOvenBlockEntity controller(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BrickOvenBlockEntity part ? CuboidEntity.controller(part, BrickOvenBlockEntity.class) : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Cuboid cuboid = cuboidAt(level, pos);
        BrickOvenBlockEntity oven = controller(level, pos);
        if (cuboid == null || oven == null) return InteractionResult.PASS;
        Direction side = hit.getDirection();
        int hatch = blocked(state, side) || !cuboid.exposed(side) ? Cuboid.AUTO : cuboid.port(side);
        if (hatch != Cuboid.AUTO && player.getMainHandItem().isEmpty()) {
            if (!level.isClientSide()) {
                boolean opening = hatch == Cuboid.CLOSED;
                setPort(level, pos, side, opening ? Cuboid.BOTH : Cuboid.CLOSED);
                level.playSound(null, pos, opening ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 1.1F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(oven, oven.getBlockPos());
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || !(level.getBlockEntity(pos) instanceof BrickOvenBlockEntity part) || !part.cuboid().isController()) return;
        double half = part.cuboid().width() / 2.0;
        double x = pos.getX() + half;
        double z = pos.getZ() + half;
        if (random.nextInt(12) == 0) {
            level.playLocalSound(x, pos.getY() + 0.5, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8F, 0.9F, false);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMOKE, x + (random.nextDouble() - 0.5) * half, pos.getY() + part.cuboid().height() + 0.05, z + (random.nextDouble() - 0.5) * half, 0.0, 0.03, 0.0);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BrickOvenBlockEntity(CreateMultiblocks.OVEN_ENTITY.get(), pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, CreateMultiblocks.OVEN_ENTITY.get(), (world, pos, blockState, oven) -> oven.tick());
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BrickOvenBlockEntity oven = controller(level, pos);
        return oven == null ? 0 : oven.comparatorSignal();
    }
}
