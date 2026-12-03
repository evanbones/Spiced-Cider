package com.evandev.spicedcider.client.windfx.model;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;

public final class FoliageRenderContext {
    public record Entry(BlockAndTintGetter level, BlockPos pos) {
    }

    private static final ThreadLocal<ArrayDeque<Entry>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    public static void push(BlockAndTintGetter level, BlockPos pos) {
        STACK.get().push(new Entry(level, pos.immutable()));
    }

    public static void pop() {
        ArrayDeque<Entry> stack = STACK.get();
        if (!stack.isEmpty()) stack.pop();
    }

    @Nullable
    public static Entry current() {
        return STACK.get().peek();
    }
}
