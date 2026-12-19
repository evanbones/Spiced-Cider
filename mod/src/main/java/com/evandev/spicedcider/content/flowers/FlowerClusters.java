package com.evandev.spicedcider.content.flowers;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlowerClusters {
    public static final int MAX = 4;
    public static final IntegerProperty FLOWERS = IntegerProperty.create("flowers", 1, MAX);

    public static final TagKey<Block> NO_CLUSTERS = BlockTags.create(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "no_flower_clusters"));

    public static boolean clusters(BlockState state) {
        return state.hasProperty(FLOWERS) && state.is(BlockTags.SMALL_FLOWERS) && !state.is(NO_CLUSTERS);
    }

    public static boolean enabled() {
        return SpicedCiderConfig.feature("flowerClusters");
    }

    public static int count(BlockState state) {
        return state.hasProperty(FLOWERS) ? state.getValue(FLOWERS) : 1;
    }

    public static boolean canAddTo(BlockState state, BlockPlaceContext context) {
        return clusters(state) && state.getValue(FLOWERS) < MAX
                && context.getItemInHand().getItem() instanceof BlockItem item && item.getBlock() == state.getBlock() && enabled();
    }

    public static BlockState added(Block block, BlockState placed, BlockPlaceContext context) {
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (placed == null || !existing.is(block) || !existing.hasProperty(FLOWERS)) return placed;
        return existing.setValue(FLOWERS, Math.min(MAX, existing.getValue(FLOWERS) + 1));
    }

    public static VoxelShape shape(int count, VoxelShape single) {
        double inset = switch (count) {
            case 2 -> 3.0;
            case 3 -> 2.0;
            default -> 1.0;
        };
        double height = single.isEmpty() ? 10.0 : single.max(net.minecraft.core.Direction.Axis.Y) * 16.0;
        return Block.box(inset, 0.0, inset, 16.0 - inset, height, 16.0 - inset);
    }

    public static BlockState randomCluster(BlockState state, RandomSource random) {
        if (!clusters(state) || !enabled()) return state;
        int roll = random.nextInt(20);
        int count = roll < 3 ? 1 : roll < 10 ? 2 : roll < 17 ? 3 : 4;
        return state.setValue(FLOWERS, count);
    }
}
