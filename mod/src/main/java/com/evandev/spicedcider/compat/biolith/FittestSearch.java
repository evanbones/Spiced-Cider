package com.evandev.spicedcider.compat.biolith;

import com.evandev.spicedcider.util.ThreadCacheRegistry;
import com.terraformersmc.biolith.api.biome.BiolithFittestNodes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Climate;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class FittestSearch {
    private static final int MAX_DEPTH = 64;
    private static final int PARAMETERS = 7;
    private static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("biolith", "null");
    private static final Map<Climate.RTree<?>, Mirror> MIRRORS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<State> STATE = ThreadLocal.withInitial(State::new);

    @Nullable
    public static <T> BiolithFittestNodes<T> search(Climate.RTree<T> tree, Climate.TargetPoint point, Climate.DistanceMetric<T> metric) {
        State state = STATE.get();
        Slot slot = state.slots.get(tree);
        if (slot == null) {
            Mirror root = MIRRORS.computeIfAbsent(tree, key -> mirror(key.root));
            slot = new Slot(root, root.children != null && sameDistances(root, metric, point.toParameterArray()));
            state.slots.put(tree, slot);
        }
        if (!slot.usable) return null;
        Mirror root = slot.root;

        long[] parameters = point.toParameterArray();
        Mirror ultimate = slot.ultimate;
        Mirror penultimate = slot.penultimate;
        long ultimateDistance = ultimate != null ? distance(ultimate.bounds, parameters, Long.MAX_VALUE) : Long.MAX_VALUE;
        long penultimateDistance = penultimate != null ? distance(penultimate.bounds, parameters, Long.MAX_VALUE) : Long.MAX_VALUE;
        if (ultimateDistance > penultimateDistance) {
            Mirror swap = ultimate;
            ultimate = penultimate;
            penultimate = swap;
            long swapDistance = ultimateDistance;
            ultimateDistance = penultimateDistance;
            penultimateDistance = swapDistance;
        }
        ResourceLocation ultimateKey = ultimate != null ? ultimate.key : NONE;

        Mirror[][] nodes = state.nodes;
        int[] cursors = state.cursors;
        int depth = 0;
        nodes[0] = root.children;
        cursors[0] = 0;
        while (true) {
            while (depth >= 0 && cursors[depth] == nodes[depth].length) depth--;
            if (depth < 0) break;
            Mirror node = nodes[depth][cursors[depth]++];
            long nodeDistance = distance(node.bounds, parameters, penultimateDistance);
            if (node.children != null) {
                if (penultimateDistance <= nodeDistance) continue;
                if (nodeDistance >= ultimateDistance && node.key != null && node.key.equals(ultimateKey)) continue;
                depth++;
                nodes[depth] = node.children;
                cursors[depth] = 0;
            } else if (penultimateDistance > nodeDistance) {
                if (ultimateDistance > nodeDistance) {
                    if (!node.key.equals(ultimateKey)) {
                        penultimateDistance = ultimateDistance;
                        penultimate = ultimate;
                    }
                    ultimateDistance = nodeDistance;
                    ultimate = node;
                    ultimateKey = node.key;
                } else if (!node.key.equals(ultimateKey)) {
                    penultimateDistance = nodeDistance;
                    penultimate = node;
                }
            }
        }

        slot.ultimate = ultimate;
        slot.penultimate = penultimate;
        return penultimate == null
                ? new BiolithFittestNodes<>(leaf(ultimate), ultimateDistance)
                : new BiolithFittestNodes<>(leaf(ultimate), ultimateDistance, leaf(penultimate), penultimateDistance);
    }

    private static long distance(long[] bounds, long[] parameters, long limit) {
        long total = 0L;
        for (int i = 0; i < PARAMETERS; i++) {
            long value = parameters[i];
            long above = value - bounds[i * 2 + 1];
            long below = bounds[i * 2] - value;
            long gap = above > 0L ? above : Math.max(below, 0L);
            total += gap * gap;
            if (total >= limit) return total;
        }
        return total;
    }

    @SuppressWarnings("unchecked")
    private static <T> boolean sameDistances(Mirror node, Climate.DistanceMetric<T> metric, long[] parameters) {
        if (metric.distance((Climate.RTree.Node<T>) node.node, parameters) != distance(node.bounds, parameters, Long.MAX_VALUE)) return false;
        if (node.children != null) {
            for (Mirror child : node.children) {
                if (!sameDistances(child, metric, parameters)) return false;
            }
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private static <T> Climate.RTree.Leaf<T> leaf(Mirror node) {
        return (Climate.RTree.Leaf<T>) node.node;
    }

    private static Mirror mirror(Climate.RTree.Node<?> node) {
        if (node instanceof Climate.RTree.SubTree<?> tree) {
            Mirror[] children = new Mirror[tree.children.length];
            ResourceLocation shared = null;
            boolean mixed = false;
            for (int i = 0; i < children.length; i++) {
                children[i] = mirror(tree.children[i]);
                ResourceLocation key = children[i].key;
                if (key == null || (shared != null && !shared.equals(key))) mixed = true;
                if (shared == null) shared = key;
            }
            return new Mirror(node, bounds(node), children, mixed ? null : shared);
        }
        Climate.RTree.Leaf<?> leaf = (Climate.RTree.Leaf<?>) node;
        return new Mirror(node, bounds(node), null, ((Holder<?>) leaf.value).unwrapKey().orElseThrow().location());
    }

    private static long[] bounds(Climate.RTree.Node<?> node) {
        long[] bounds = new long[PARAMETERS * 2];
        for (int i = 0; i < PARAMETERS; i++) {
            bounds[i * 2] = node.parameterSpace[i].min();
            bounds[i * 2 + 1] = node.parameterSpace[i].max();
        }
        return bounds;
    }

    private record Mirror(Climate.RTree.Node<?> node, long[] bounds, @Nullable Mirror[] children, @Nullable ResourceLocation key) {
    }

    private static final class Slot {
        final Mirror root;
        final boolean usable;
        Mirror ultimate;
        Mirror penultimate;

        Slot(Mirror root, boolean usable) {
            this.root = root;
            this.usable = usable;
        }
    }

    private static final class State {
        final Map<Climate.RTree<?>, Slot> slots = new IdentityHashMap<>();
        final Mirror[][] nodes = new Mirror[MAX_DEPTH][];
        final int[] cursors = new int[MAX_DEPTH];

        State() {
            ThreadCacheRegistry.track(slots);
        }
    }
}
