package com.evandev.spicedcider.compat.create;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VaultLockParts {
    private static final int MAX_PARTS = 256;

    @Nullable
    public static List<BlockEntity> parts(Level level, BlockEntity clicked) {
        if (!(clicked instanceof ItemVaultBlockEntity vault)) return null;
        BlockPos controller = vault.getController();
        List<BlockEntity> parts = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(clicked.getBlockPos());
        seen.add(clicked.getBlockPos());
        while (!queue.isEmpty() && parts.size() < MAX_PARTS) {
            BlockPos pos = queue.poll();
            if (!(level.getBlockEntity(pos) instanceof ItemVaultBlockEntity part)) continue;
            if (controller != null && !controller.equals(part.getController())) continue;
            parts.add(part);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next)) queue.add(next);
            }
        }
        return parts;
    }
}
