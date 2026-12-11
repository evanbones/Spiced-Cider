package com.evandev.spicedcider.entities.lumberjackgolem;

import com.evandev.spicedcider.compat.treeliable.TreeliableFelling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TreeFelling {
    private static final boolean TREELIABLE = ModList.get().isLoaded("treeliable");
    private static final int MAX_LOGS = 256;

    public record Tree(BlockPos base, int logs, int logsBesideBase) {
    }

    @Nullable
    public static Tree find(ServerLevel level, BlockPos base) {
        return TREELIABLE ? TreeliableFelling.find(level, base) : findConnected(level, base);
    }

    public static void fell(ServerLevel level, LumberjackGolem golem, BlockPos base, ItemStack axe) {
        if (TREELIABLE) {
            TreeliableFelling.fell(level, golem, base, axe);
            return;
        }
        List<BlockPos> logs = new ArrayList<>(connectedLogs(level, base));
        logs.sort(Comparator.comparingInt(BlockPos::getY));
        for (BlockPos pos : logs) {
            BlockState state = level.getBlockState(pos);
            Block.dropResources(state, level, pos, null, golem, axe);
            level.destroyBlock(pos, false, golem);
        }
        axe.hurtAndBreak(1, golem, EquipmentSlot.MAINHAND);
    }

    @Nullable
    private static Tree findConnected(ServerLevel level, BlockPos base) {
        Set<BlockPos> logs = connectedLogs(level, base);
        if (logs.isEmpty() || !hasNaturalLeaves(level, logs)) {
            return null;
        }
        return new Tree(base, logs.size(), (int) logs.stream().filter(pos -> pos.getY() == base.getY()).count() - 1);
    }

    private static Set<BlockPos> connectedLogs(ServerLevel level, BlockPos base) {
        Set<BlockPos> logs = new HashSet<>();
        if (!level.getBlockState(base).is(BlockTags.LOGS)) {
            return logs;
        }
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(base);
        logs.add(base);
        while (!open.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos pos = open.poll();
            for (BlockPos next : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 1, 1))) {
                if (!logs.contains(next) && level.getBlockState(next).is(BlockTags.LOGS)) {
                    BlockPos found = next.immutable();
                    logs.add(found);
                    open.add(found);
                }
            }
        }
        return logs;
    }

    private static boolean hasNaturalLeaves(ServerLevel level, Set<BlockPos> logs) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (BlockPos log : logs) {
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
                BlockState state = level.getBlockState(cursor.setWithOffset(log, direction));
                if (state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT)) {
                    return true;
                }
            }
        }
        return false;
    }
}
