package com.evandev.spicedcider.compat.create.framedpipe;

import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FrameBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

public class FramedPipeBlock extends EncasedPipeBlock {
    public FramedPipeBlock(Properties properties, Supplier<Block> frame) {
        super(properties, frame);
        registerDefaultState(defaultBlockState().setValue(FrameBlock.HAS_BLOCK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FrameBlock.HAS_BLOCK);
    }

    @Override
    public BlockEntityType<? extends FluidPipeBlockEntity> getBlockEntityType() {
        return FramedPipes.ENTITY.get();
    }

    @Override
    public void handleEncasing(BlockState state, Level level, BlockPos pos, ItemStack heldItem, Player player, InteractionHand hand, BlockHitResult ray) {
        super.handleEncasing(state, level, pos, heldItem, player, hand, ray);
        if (!player.getAbilities().instabuild) heldItem.shrink(1);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FramedPipeBlockEntity framed)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (state.getValue(FrameBlock.HAS_BLOCK)) {
            if (!stack.isEmpty() || !player.isSecondaryUseActive()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!level.isClientSide) {
                BlockState held = framed.getMimic();
                if (!player.getAbilities().instabuild) Block.popResourceFromFace(level, pos, hit.getDirection(), new ItemStack(held.getBlock()));
                framed.setMimic(null);
                level.setBlockAndUpdate(pos, state.setValue(FrameBlock.HAS_BLOCK, false));
                playSound(level, pos, held.getSoundType(), false);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!(stack.getItem() instanceof BlockItem item)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        BlockState placed = item.getBlock().getStateForPlacement(new BlockPlaceContext(player, hand, stack, hit));
        if (placed == null || placed.hasBlockEntity() || !FrameBlockTile.isValidBlock(placed, pos, level)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            framed.setMimic(placed);
            level.setBlockAndUpdate(pos, state.setValue(FrameBlock.HAS_BLOCK, true));
            if (!player.getAbilities().instabuild) stack.shrink(1);
            playSound(level, pos, placed.getSoundType(), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void playSound(Level level, BlockPos pos, SoundType sound, boolean place) {
        level.playSound(null, pos, place ? sound.getPlaceSound() : sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide && (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild)) {
            Block.popResourceFromFace(level, context.getClickedPos(), context.getClickedFace(), new ItemStack(getCasing()));
        }
        return super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock() && !level.isClientSide && level.getBlockEntity(pos) instanceof FramedPipeBlockEntity framed) {
            BlockState held = framed.getMimic();
            if (!held.isAir()) Block.popResource(level, pos, new ItemStack(held.getBlock()));
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
