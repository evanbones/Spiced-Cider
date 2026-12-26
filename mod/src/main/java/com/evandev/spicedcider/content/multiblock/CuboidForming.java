package com.evandev.spicedcider.content.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CuboidForming {
    private static final int MAX_PARTS = 512;
    private static final Comparator<BlockPos> ORDER = Comparator.comparingInt((BlockPos pos) -> pos.getY())
            .thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ);

    private record Structure(BlockPos origin, int width, int height) {
        List<BlockPos> positions() {
            return Cuboid.positions(origin, width, height);
        }

        int volume() {
            return width * width * height;
        }
    }

    private record Displaced(Structure from, Object contents) {
    }

    public static void tick(Level level, BlockPos pos, CuboidEntity part) {
        Cuboid cuboid = part.cuboid();
        if (!cuboid.pending() && cuboid.verified()) return;
        int reach = Cuboid.MAX_WIDTH;
        if (!level.hasChunksAt(pos.offset(-reach, 0, -reach), pos.offset(reach, 0, reach))) return;
        Block block = level.getBlockState(pos).getBlock();
        if (!cuboid.pending()) {
            cuboid.markVerified();
            CuboidEntity controller = entity(level, cuboid.origin(pos), block);
            if (controller != null && controller.cuboid().matches(cuboid.origin(pos), cuboid.origin(pos), cuboid.width(), cuboid.height())) return;
            cuboid.assign(pos, pos, 1, 1);
        }
        form(level, List.of(pos), block, List.of());
    }

    public static void removed(Level level, BlockPos pos, Block block, CuboidEntity part, Runnable removal) {
        Cuboid cuboid = part.cuboid();
        BlockPos origin = cuboid.origin(pos);
        Structure structure = new Structure(origin, cuboid.width(), cuboid.height());
        CuboidEntity controller = cuboid.isController() ? part : entity(level, origin, block);
        Object contents = controller == null ? null : controller.takeContents();
        removal.run();
        List<BlockPos> seeds = new ArrayList<>(structure.positions());
        seeds.remove(pos);
        seeds.removeIf(seed -> entity(level, seed, block) == null);
        for (BlockPos seed : seeds) {
            entity(level, seed, block).cuboid().assign(seed, seed, 1, 1);
            entity(level, seed, block).cuboid().markPending();
        }
        if (seeds.isEmpty()) {
            if (contents != null) part.dropContents(level, pos, contents);
            return;
        }
        form(level, seeds, block, contents == null ? List.of() : List.of(new Displaced(structure, contents)));
    }

    @Nullable
    private static CuboidEntity entity(Level level, BlockPos pos, Block block) {
        if (!level.isLoaded(pos) || !level.getBlockState(pos).is(block)) return null;
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof CuboidEntity part && !be.isRemoved() ? part : null;
    }

    private static void form(Level level, Collection<BlockPos> seeds, Block block, List<Displaced> carried) {
        Map<BlockPos, CuboidEntity> parts = new LinkedHashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(seeds);
        Set<BlockPos> seen = new HashSet<>(seeds);
        while (!queue.isEmpty() && parts.size() < MAX_PARTS) {
            BlockPos pos = queue.poll();
            CuboidEntity part = entity(level, pos, block);
            if (part == null) continue;
            parts.put(pos, part);
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (seen.add(next)) queue.add(next);
            }
        }

        Set<Structure> old = new LinkedHashSet<>();
        for (Map.Entry<BlockPos, CuboidEntity> entry : parts.entrySet()) {
            Cuboid cuboid = entry.getValue().cuboid();
            if (cuboid.isController()) old.add(new Structure(entry.getKey(), cuboid.width(), cuboid.height()));
        }
        List<Structure> formed = partition(parts, old);

        Map<BlockPos, Structure> byPosition = new HashMap<>();
        for (Structure structure : formed) {
            for (BlockPos pos : structure.positions()) byPosition.put(pos, structure);
        }

        List<Displaced> displaced = new ArrayList<>(carried);
        Map<Structure, Direction> fronts = new HashMap<>();
        for (Structure structure : formed) {
            if (!old.contains(structure) || parts.get(structure.origin()).cuboid().pending()) {
                fronts.put(structure, front(level, structure, old));
            }
        }
        for (Structure structure : old) {
            if (formed.contains(structure)) continue;
            Object contents = parts.get(structure.origin()).takeContents();
            if (contents != null) displaced.add(new Displaced(structure, contents));
        }

        for (Map.Entry<Structure, Direction> entry : fronts.entrySet()) {
            Structure structure = entry.getKey();
            for (BlockPos pos : structure.positions()) {
                CuboidEntity part = parts.get(pos);
                part.cuboid().assign(pos, structure.origin(), structure.width(), structure.height());
                BlockState state = level.getBlockState(pos);
                BlockState turned = state.setValue(HorizontalDirectionalBlock.FACING, entry.getValue());
                if (state != turned) {
                    level.setBlock(pos, turned, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                level.invalidateCapabilities(pos);
                level.updateNeighborsAt(pos, block);
            }
        }
        for (Structure structure : fronts.keySet()) {
            for (BlockPos pos : structure.positions()) parts.get(pos).cuboidChanged();
        }

        for (Displaced entry : displaced) {
            Set<Structure> targets = new LinkedHashSet<>();
            for (BlockPos pos : entry.from().positions()) {
                Structure structure = byPosition.get(pos);
                if (structure != null) targets.add(structure);
            }
            Object left = entry.contents();
            for (Structure target : targets.stream().sorted(Comparator.comparingInt(Structure::volume).reversed()).toList()) {
                if (left == null) break;
                left = parts.get(target.origin()).addContents(left);
            }
            if (left != null && !parts.isEmpty()) {
                parts.values().iterator().next().dropContents(level, entry.from().origin(), left);
            }
        }
    }

    private static List<Structure> partition(Map<BlockPos, CuboidEntity> parts, Set<Structure> old) {
        List<Structure> formed = new ArrayList<>();
        Set<BlockPos> free = new HashSet<>(parts.keySet());
        List<BlockPos> sorted = parts.keySet().stream().sorted(ORDER).toList();
        for (int width = Cuboid.MAX_WIDTH; width >= 1; width--) {
            int wide = width;
            List<Structure> kept = old.stream().filter(structure -> structure.width() == wide)
                    .sorted(Comparator.comparingInt(Structure::height).reversed().thenComparing(Structure::origin, ORDER)).toList();
            for (Structure structure : kept) {
                if (!free.containsAll(structure.positions())) continue;
                BlockPos origin = structure.origin();
                int height = structure.height();
                while (height < Cuboid.MAX_HEIGHT && free.containsAll(Cuboid.positions(origin.above(height), width, 1))) height++;
                while (height < Cuboid.MAX_HEIGHT && free.containsAll(Cuboid.positions(origin.below(), width, 1))) {
                    origin = origin.below();
                    height++;
                }
                take(formed, free, new Structure(origin, width, height));
            }
            for (BlockPos origin : sorted) {
                int height = 0;
                while (height < Cuboid.MAX_HEIGHT && free.containsAll(Cuboid.positions(origin.above(height), width, 1))) height++;
                if (height > 0) take(formed, free, new Structure(origin, width, height));
            }
        }
        return formed;
    }

    private static void take(List<Structure> formed, Set<BlockPos> free, Structure structure) {
        formed.add(structure);
        structure.positions().forEach(free::remove);
    }

    private static Direction front(Level level, Structure structure, Set<Structure> old) {
        Structure largest = null;
        Set<BlockPos> covered = new HashSet<>(structure.positions());
        for (Structure other : old) {
            if (covered.contains(other.origin()) && (largest == null || other.volume() > largest.volume())) largest = other;
        }
        BlockPos source = largest == null ? structure.origin() : largest.origin();
        return level.getBlockState(source).getValue(HorizontalDirectionalBlock.FACING);
    }
}
