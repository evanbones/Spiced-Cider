package com.evandev.spicedcider.compat.vanillabackport;

import com.evandev.spicedcider.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class StrippedCreakingHeartBlockEntity extends BlockEntity {
    public StrippedCreakingHeartBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRIPPED_CREAKING_HEART.get(), pos, state);
    }
}
