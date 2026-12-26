package com.evandev.spicedcider.content.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class CuboidBlockItem extends BlockItem {
    public CuboidBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        List<BlockPos> layer = layer(context);
        InteractionResult result = super.place(context);
        if (!result.consumesAction()) return result;
        for (BlockPos pos : layer) {
            if (!pos.equals(context.getClickedPos())) super.place(BlockPlaceContext.at(context, pos, context.getClickedFace()));
        }
        return result;
    }

    private List<BlockPos> layer(BlockPlaceContext context) {
        Player player = context.getPlayer();
        Direction face = context.getClickedFace();
        if (player == null || context.isSecondaryUseActive() || face.getAxis() != Direction.Axis.Y) return List.of();
        Level level = context.getLevel();
        BlockPos on = context.getClickedPos().relative(face.getOpposite());
        if (!level.getBlockState(on).is(getBlock())) return List.of();
        Cuboid cuboid = CuboidBlock.cuboidAt(level, on);
        if (cuboid == null || cuboid.width() == 1 || cuboid.height() >= Cuboid.MAX_HEIGHT || !cuboid.exposed(face)) return List.of();
        BlockPos origin = cuboid.origin(on);
        BlockPos start = face == Direction.UP ? origin.above(cuboid.height()) : origin.below();
        List<BlockPos> layer = new ArrayList<>();
        for (BlockPos pos : Cuboid.positions(start, cuboid.width(), 1)) {
            if (level.getBlockState(pos).is(getBlock())) continue;
            if (!level.getBlockState(pos).canBeReplaced()) return List.of();
            layer.add(pos);
        }
        return player.isCreative() || context.getItemInHand().getCount() >= layer.size() ? layer : List.of();
    }
}
