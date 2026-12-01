package com.evandev.spicedcider.compat.polytone;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class OverlayLightPos extends BlockPos {
    private final Vec3 offset;

    public OverlayLightPos(BlockPos host, Vec3 offset) {
        super(host.getX(), host.getY(), host.getZ());
        this.offset = offset;
    }

    public Vec3 offset() {
        return offset;
    }
}
