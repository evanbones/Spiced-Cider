package com.evandev.spicedcider.compat.shutterup;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ShutterToggle {
    boolean spicedcider$opensByHand();

    void spicedcider$toggleAlone(BlockState state, Level level, BlockPos pos, boolean open);
}
