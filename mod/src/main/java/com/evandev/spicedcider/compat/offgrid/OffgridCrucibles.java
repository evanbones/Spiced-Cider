package com.evandev.spicedcider.compat.offgrid;

import com.evandev.spicedcider.content.casting.CastingHeat;
import com.evandev.spicedcider.content.casting.CrucibleBlock;
import dev.tazer.offgrid.world.Cell;
import dev.tazer.offgrid.world.OffgridLevel;
import dev.tazer.offgrid.world.Offsets;
import dev.tazer.offgrid.world.Overlay;
import dev.tazer.offgrid.world.Overlays;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class OffgridCrucibles {

    @Nullable
    public static BlockState overlaySeat(BlockGetter level, BlockPos below) {
        Overlay overlay = seatOverlay(level, below);
        return overlay == null ? null : overlay.getState();
    }

    public static CastingHeat overlayHeat(Level level, BlockPos below) {
        CastingHeat best = CastingHeat.NONE;
        for (Overlay overlay : OffgridLevel.of(level).getOverlays(below)) {
            CastingHeat heat = CastingHeat.of(overlay.getState());
            if (heat.ordinal() > best.ordinal()) best = heat;
        }
        return best;
    }

    public static void alignToSeat(ServerLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        Vec3 offset = null;
        Overlay overlay = seatOverlay(level, below);
        if (overlay != null) {
            offset = overlay.getOffset();
        } else if (CrucibleBlock.isSeat(level.getBlockState(below))) {
            offset = Offsets.at(level, below);
        }
        if (offset != null && !Overlays.isZero(offset)) {
            Offsets.set(level, pos, offset);
        }
    }

    @Nullable
    private static Overlay seatOverlay(BlockGetter level, BlockPos below) {
        Cell cell = OffgridLevel.findCell(level, below);
        if (cell == null) return null;
        for (Overlay overlay : cell.overlays()) {
            if (CrucibleBlock.isSeat(overlay.getState())) return overlay;
        }
        return null;
    }
}
