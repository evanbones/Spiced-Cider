package com.evandev.spicedcider.compat.beams;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import com.syl.beams.blocks.beam.BeamAnchorBlock;

public final class BeamContraptions {

    public static void register() {
        BlockMovementChecks.registerMovementNecessaryCheck((state, level, pos) ->
                state.getBlock() instanceof BeamAnchorBlock ? CheckResult.SUCCESS : CheckResult.PASS);
        BlockMovementChecks.registerMovementAllowedCheck((state, level, pos) ->
                state.getBlock() instanceof BeamAnchorBlock ? CheckResult.SUCCESS : CheckResult.PASS);
    }
}
