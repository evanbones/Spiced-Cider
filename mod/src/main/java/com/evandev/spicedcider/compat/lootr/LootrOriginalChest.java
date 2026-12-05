package com.evandev.spicedcider.compat.lootr;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.jetbrains.annotations.Nullable;

public final class LootrOriginalChest {
    public static final String KEY = "spicedcider:lootr_original";
    public static final String NEOFORGE_DATA = "NeoForgeData";

    public static void remember(BlockEntity original) {
        if (!(original instanceof ChestBlockEntity)) return;
        Block block = original.getBlockState().getBlock();
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) return;
        original.getPersistentData().putString(KEY, BuiltInRegistries.BLOCK.getKey(block).toString());
    }

    @Nullable
    public static Block of(BlockEntity lootr) {
        CompoundTag data = lootr.getPersistentData();
        if (!data.contains(KEY)) return null;
        ResourceLocation id = ResourceLocation.tryParse(data.getString(KEY));
        if (id == null) return null;
        return BuiltInRegistries.BLOCK.getOptional(id).filter(block -> block != Blocks.AIR).orElse(null);
    }

    public static void addToUpdateTag(BlockEntity lootr, CompoundTag tag) {
        CompoundTag data = lootr.getPersistentData();
        if (data.contains(KEY)) tag.put(NEOFORGE_DATA, data.copy());
    }

    @Nullable
    public static BlockEntity standIn(Block block) {
        if (!(block instanceof EntityBlock entityBlock)) return null;
        return entityBlock.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
    }
}
