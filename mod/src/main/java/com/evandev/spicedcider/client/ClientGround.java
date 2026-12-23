package com.evandev.spicedcider.client;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ClientGround {
    public static int height(Level level, int x, int z) {
        return height(level.getChunk(x >> 4, z >> 4), x, z);
    }

    public static int height(LevelChunk chunk, int x, int z) {
        int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        int bottom = chunk.getMinBuildHeight();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = top; y >= bottom; y--) {
            if (isGround(chunk.getBlockState(pos.set(x, y, z)))) return y + 1;
        }
        return top + 1;
    }

    public static boolean isGround(BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) return false;
        return state.blocksMotion() || !state.getFluidState().isEmpty();
    }
}
