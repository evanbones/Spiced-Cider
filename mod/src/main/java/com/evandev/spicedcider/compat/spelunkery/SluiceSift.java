package com.evandev.spicedcider.compat.spelunkery;

import com.evandev.spicedcider.registry.ModCriteria;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class SluiceSift {
    public static void trigger(ServerLevel level, BlockPos sluicePos, ItemStack result) {
        BlockPos fluidPos = sluicePos.above();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(sluicePos).inflate(16))) {
            ModCriteria.SLUICE_SIFT.get().trigger(player, level, fluidPos, result);
        }
    }
}
