package com.evandev.spicedcider.compat.create.framedpipe;

import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBraceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

public class BracedPipeBlock extends FramedPipeBlock {
    public BracedPipeBlock(Properties properties, Supplier<Block> frame) {
        super(properties, frame);
        registerDefaultState(defaultBlockState().setValue(FrameBraceBlock.FLIPPED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FrameBraceBlock.FLIPPED);
    }

    @Override
    public void handleEncasing(BlockState state, Level level, BlockPos pos, ItemStack heldItem, Player player, InteractionHand hand, BlockHitResult ray) {
        super.handleEncasing(state, level, pos, heldItem, player, hand, ray);
        Direction face = ray.getDirection();
        boolean flipped = face == Direction.UP || face != Direction.DOWN && ray.getLocation().y - pos.getY() <= 0.5;
        BlockState placed = level.getBlockState(pos);
        if (placed.is(this)) level.setBlock(pos, placed.setValue(FrameBraceBlock.FLIPPED, flipped), Block.UPDATE_ALL);
    }
}
