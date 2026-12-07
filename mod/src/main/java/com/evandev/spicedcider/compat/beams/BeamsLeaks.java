package com.evandev.spicedcider.compat.beams;

import com.evandev.spicedcider.mixin.leaks.BeamTargetingAccessor;

import java.util.Optional;

public final class BeamsLeaks {
    public static void releaseClient() {
        BeamTargetingAccessor.spicedcider$setLastClientLevel(null);
        BeamTargetingAccessor.spicedcider$setLastClientResult(Optional.empty());
    }
}
