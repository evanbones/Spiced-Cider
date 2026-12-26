package com.evandev.spicedcider.content.casting.smeltery;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.evandev.spicedcider.content.multiblock.CuboidEntity;
import com.evandev.spicedcider.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

public class SmelteryBlock extends CuboidBlock {
    public static final MapCodec<SmelteryBlock> CODEC = simpleCodec(SmelteryBlock::new);
    public static final TagKey<Block> TAPS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "smeltery_taps"));

    public SmelteryBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    public static int access(Level level, BlockPos pos, SmelteryBlockEntity part, @Nullable Direction side) {
        BlockState state = part.getBlockState();
        if (side != null && part.cuboid().exposed(side) && blocked(state, side) && level.getBlockState(pos.relative(side)).is(TAPS)) return Cuboid.OUTPUT;
        return access(state, part.cuboid(), side);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || !(level.getBlockEntity(pos) instanceof SmelteryBlockEntity part) || !part.cuboid().isController()) return;
        Direction facing = state.getValue(FACING);
        Direction right = facing.getClockWise();
        double half = part.cuboid().width() / 2.0;
        double x = pos.getX() + half + facing.getStepX() * (half + 0.02);
        int size = Math.min(part.cuboid().width(), part.cuboid().height());
        double y = pos.getY() + (size == 1 ? 0.22 : size == 2 ? 0.53 : 0.8);
        double z = pos.getZ() + half + facing.getStepZ() * (half + 0.02);
        if (random.nextDouble() < 0.1) {
            level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
        double spread = (random.nextDouble() - 0.5) * (size == 3 ? 0.9 : 0.5);
        double py = y + random.nextDouble() * 0.12 - 0.06;
        level.addParticle(ParticleTypes.SMOKE, x + right.getStepX() * spread, py, z + right.getStepZ() * spread, 0.0, 0.0, 0.0);
        level.addParticle(ParticleTypes.FLAME, x + right.getStepX() * spread, py, z + right.getStepZ() * spread, 0.0, 0.0, 0.0);
    }

    @Nullable
    public static SmelteryBlockEntity controller(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SmelteryBlockEntity part ? CuboidEntity.controller(part, SmelteryBlockEntity.class) : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult wrenched = super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (wrenched != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) return wrenched;
        SmelteryBlockEntity smeltery = controller(level, pos);
        if (smeltery != null && FluidUtil.getFluidHandler(stack).isPresent()) {
            if (level.isClientSide()) {
                return ItemInteractionResult.SUCCESS;
            }
            if (FluidUtil.interactWithFluidHandler(player, hand, smeltery.getFluidHandler())) {
                return ItemInteractionResult.CONSUME;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        SmelteryBlockEntity smeltery = controller(level, pos);
        if (smeltery == null) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(smeltery, buf -> {
                buf.writeBlockPos(smeltery.getBlockPos());
                buf.writeVarInt(smeltery.slots());
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmelteryBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.SMELTERY.get(), SmelteryBlockEntity::serverTick);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        SmelteryBlockEntity smeltery = controller(level, pos);
        return smeltery == null ? 0 : Math.round(15.0F * smeltery.metalAmount() / smeltery.metalCapacity());
    }
}
