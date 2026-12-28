package com.evandev.spicedcider.compat.offgrid;

import dev.tazer.offgrid.api.OffgridApi;
import dev.tazer.offgrid.api.OverlayBlock;
import dev.tazer.offgrid.world.Overlays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.SupportType;

public class OverlaySupport {
    public static boolean supportsCenter(BlockGetter level, BlockPos pos, Direction face) {
        for (OverlayBlock overlay : OffgridApi.getOverlays(level, pos)) {
            if (Overlays.isZero(overlay.getOffset())
                    && overlay.getState().isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, face, SupportType.CENTER)) {
                return true;
            }
        }
        return false;
    }
}
