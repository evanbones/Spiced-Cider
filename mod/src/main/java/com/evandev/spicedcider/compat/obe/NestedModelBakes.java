package com.evandev.spicedcider.compat.obe;

import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class NestedModelBakes {
    private static volatile Thread bakingThread;

    public static boolean isBaking() {
        return bakingThread == Thread.currentThread();
    }

    public static <T> T bake(Supplier<T> bake) {
        Thread previous = bakingThread;
        bakingThread = Thread.currentThread();
        try {
            return bake.get();
        } finally {
            bakingThread = previous;
        }
    }

    public static void defer(BlockEntity blockEntity, Consumer<BlockEntity> onUpdate) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.tell(() -> {
            if (blockEntity.isRemoved() || blockEntity.getLevel() != minecraft.level) return;
            BlockEntityAPI.updateModel(blockEntity, onUpdate);
            RenderModeManager.setDirty(blockEntity.getBlockPos());
        });
    }
}
