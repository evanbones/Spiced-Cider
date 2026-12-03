package com.evandev.spicedcider.client.windfx.lantern;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.ChunkEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LanternRuns {
    private static final Set<Long> ATTACHED = ConcurrentHashMap.newKeySet();
    private static WeakReference<Level> owner = new WeakReference<>(null);

    public static boolean attached(BlockPos chain) {
        return ATTACHED.contains(chain.asLong());
    }

    public static void clear() {
        ATTACHED.clear();
        owner = new WeakReference<>(null);
    }

    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ClientLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) return;
        adopt(level);
        forget(chunk.getPos());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int top = chunk.getMaxBuildHeight();
        chunk.findBlocks(LanternBlocks::isHangingLantern, (lantern, state) -> {
            cursor.set(lantern);
            for (int i = 0; i < LanternBlocks.MAX_RUN; i++) {
                cursor.move(0, 1, 0);
                if (cursor.getY() >= top || !LanternBlocks.isVerticalChain(chunk.getBlockState(cursor))) break;
                ATTACHED.add(cursor.asLong());
            }
        });
    }

    public static void onChunkUnload(LevelChunk chunk) {
        forget(chunk.getPos());
    }

    @Nullable
    public static int[] onBlockChanged(ClientLevel level, BlockPos pos, BlockState oldState, BlockState newState) {
        adopt(level);
        if (!LanternBlocks.relevant(oldState) && !LanternBlocks.relevant(newState)) return null;
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int low = pos.getY();
        for (int i = 0; i < LanternBlocks.MAX_RUN && cursor.getY() > level.getMinBuildHeight(); i++) {
            cursor.move(0, -1, 0);
            low = cursor.getY();
            if (!LanternBlocks.isVerticalChain(level.getBlockState(cursor))) break;
        }
        int high = pos.getY();
        cursor.set(pos);
        for (int i = 0; i < LanternBlocks.MAX_RUN && cursor.getY() < level.getMaxBuildHeight() - 1; i++) {
            cursor.move(0, 1, 0);
            if (!LanternBlocks.isVerticalChain(level.getBlockState(cursor))) break;
            high = cursor.getY();
        }
        boolean hung = false;
        for (int y = low; y <= high; y++) {
            cursor.set(pos.getX(), y, pos.getZ());
            BlockState state = level.getBlockState(cursor);
            long key = cursor.asLong();
            if (LanternBlocks.isVerticalChain(state)) {
                if (hung) ATTACHED.add(key);
                else ATTACHED.remove(key);
            } else {
                ATTACHED.remove(key);
                hung = LanternBlocks.isHangingLantern(state);
            }
        }
        return new int[]{low, high};
    }

    private static void adopt(Level level) {
        if (owner.get() == level) return;
        ATTACHED.clear();
        owner = new WeakReference<>(level);
    }

    private static void forget(ChunkPos chunk) {
        ATTACHED.removeIf(key -> SectionPos.blockToSectionCoord(BlockPos.getX(key)) == chunk.x
                && SectionPos.blockToSectionCoord(BlockPos.getZ(key)) == chunk.z);
    }
}
