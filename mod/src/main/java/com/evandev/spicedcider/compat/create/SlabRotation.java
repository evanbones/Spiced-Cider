package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import dev.tazer.clutternomore.block.VerticalSlabBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

public final class SlabRotation {
    private static final String CNM = "clutternomore";
    private static final Map<Block, Block> PARTNERS = new ConcurrentHashMap<>();

    public static BlockState rotate(BlockState state, UnaryOperator<Direction> transform) {
        Block block = state.getBlock();
        boolean vertical = isVertical(block);
        if (!vertical && !(block instanceof SlabBlock)) return null;
        Block partner = partner(block, vertical);
        if (partner == null) return null;
        boolean doubled;
        Direction half;
        if (vertical) {
            doubled = state.getValue(VerticalSlabBlock.DOUBLE);
            half = state.getValue(VerticalSlabBlock.FACING);
        } else {
            SlabType type = state.getValue(SlabBlock.TYPE);
            doubled = type == SlabType.DOUBLE;
            half = type == SlabType.TOP ? Direction.UP : Direction.DOWN;
        }
        Direction rotated = transform.apply(half);
        boolean wantVertical = rotated.getAxis().isHorizontal();
        if (wantVertical == vertical) return null;
        boolean waterlogged = state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED);
        BlockState result = partner.defaultBlockState();
        if (wantVertical) {
            result = result.setValue(VerticalSlabBlock.FACING, rotated).setValue(VerticalSlabBlock.DOUBLE, doubled);
        } else {
            result = result.setValue(SlabBlock.TYPE, doubled ? SlabType.DOUBLE : rotated == Direction.UP ? SlabType.TOP : SlabType.BOTTOM);
        }
        if (result.hasProperty(BlockStateProperties.WATERLOGGED)) result = result.setValue(BlockStateProperties.WATERLOGGED, waterlogged && !doubled);
        return result;
    }

    private static boolean isVertical(Block block) {
        return block instanceof VerticalSlabBlock && BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(CNM);
    }

    private static Block partner(Block block, boolean vertical) {
        Block cached = PARTNERS.get(block);
        if (cached != null) return cached == Blocks.AIR ? null : cached;
        Block found = find(block, vertical);
        if (found != null && (ReliableRemoverCompat.isRemoved(found.asItem()) || (vertical ? !(found instanceof SlabBlock) : !isVertical(found)))) found = null;
        PARTNERS.put(block, found == null ? Blocks.AIR : found);
        return found;
    }

    private static Block find(Block block, boolean vertical) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        ResourceLocation target;
        if (vertical) {
            String path = id.getPath();
            int slash = path.indexOf('/');
            String namespace = slash < 0 ? "minecraft" : path.substring(0, slash);
            target = ResourceLocation.tryBuild(namespace, path.substring(slash + 1 + "vertical_".length()));
        } else {
            String prefix = id.getNamespace().equals("minecraft") ? "" : id.getNamespace() + "/";
            target = ResourceLocation.tryBuild(CNM, prefix + "vertical_" + id.getPath());
        }
        if (target == null) return null;
        return BuiltInRegistries.BLOCK.getOptional(target).orElse(null);
    }
}
