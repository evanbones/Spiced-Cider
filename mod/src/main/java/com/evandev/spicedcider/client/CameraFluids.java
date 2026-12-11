package com.evandev.spicedcider.client;

import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;

public class CameraFluids {
    public static boolean submerged(Camera camera) {
        if (camera.getEntity() == null) return false;
        Level level = camera.getEntity().level();
        BlockPos pos = camera.getBlockPosition();
        FluidState state = level.getFluidState(pos);
        return !state.isEmpty() && camera.getPosition().y < pos.getY() + state.getHeight(level, pos);
    }
}
