package com.evandev.spicedcider.client.windfx.lantern;

import com.evandev.spicedcider.client.windfx.WindFx;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class LanternBlocks {
    public static final int MAX_RUN = 512;
    private static final TagKey<Block> COMMON_CHAINS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "chains"));
    private static final TagKey<Block> VANILLA_CHAINS = TagKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace("chains"));

    public enum Kind {
        LANTERN, CHAIN
    }

    private static volatile Set<Block> chainCandidates;

    public static boolean isHangingLantern(BlockState state) {
        return state.getBlock() instanceof LanternBlock
                && state.hasProperty(LanternBlock.HANGING) && state.getValue(LanternBlock.HANGING);
    }

    public static boolean isVerticalChain(BlockState state) {
        Block block = state.getBlock();
        if (!state.hasProperty(BlockStateProperties.AXIS) || state.getValue(BlockStateProperties.AXIS) != Direction.Axis.Y) return false;
        if (block instanceof ChainBlock) return true;
        return chainCandidates().contains(block) && (state.is(COMMON_CHAINS) || state.is(VANILLA_CHAINS));
    }

    public static boolean inWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER);
    }

    public static int chainsAbove(BlockGetter level, BlockPos lantern) {
        BlockPos.MutableBlockPos pos = lantern.mutable();
        int count = 0;
        int top = level.getMaxBuildHeight();
        while (count < MAX_RUN) {
            pos.move(Direction.UP);
            if (pos.getY() >= top || !isVerticalChain(level.getBlockState(pos))) break;
            count++;
        }
        return count;
    }

    public static boolean swinging(BlockGetter level, BlockPos pos) {
        if (!WindFx.lanternsEnabled()) return false;
        BlockState state = level.getBlockState(pos);
        if (isHangingLantern(state)) return !inWater(state) && isVerticalChain(level.getBlockState(pos.above()));
        if (!isVerticalChain(state)) return false;
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int bottom = level.getMinBuildHeight();
        for (int i = 0; i < MAX_RUN; i++) {
            cursor.move(Direction.DOWN);
            if (cursor.getY() < bottom) return false;
            BlockState below = level.getBlockState(cursor);
            if (isVerticalChain(below)) continue;
            return isHangingLantern(below) && !inWater(below);
        }
        return false;
    }

    public static boolean relevant(BlockState state) {
        return state.getBlock() instanceof LanternBlock || isVerticalChain(state);
    }

    public static Map<ModelResourceLocation, Kind> modelLocations() {
        Map<ModelResourceLocation, Kind> locations = new HashMap<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            Kind kind = kindOf(block);
            if (kind == null) continue;
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                locations.put(BlockModelShaper.stateToModelLocation(state), kind);
            }
        }
        return locations;
    }

    private static Kind kindOf(Block block) {
        if (block instanceof LanternBlock) return Kind.LANTERN;
        if (chainCandidates().contains(block)) return Kind.CHAIN;
        return null;
    }

    private static Set<Block> chainCandidates() {
        Set<Block> current = chainCandidates;
        if (current == null) {
            HashSet<Block> found = new HashSet<>();
            for (Block block : BuiltInRegistries.BLOCK) {
                if (block instanceof ChainBlock) {
                    found.add(block);
                    continue;
                }
                if (!block.defaultBlockState().hasProperty(BlockStateProperties.AXIS)) continue;
                if (BuiltInRegistries.BLOCK.getKey(block).getPath().contains("chain")) found.add(block);
            }
            current = Set.copyOf(found);
            chainCandidates = current;
        }
        return current;
    }
}
