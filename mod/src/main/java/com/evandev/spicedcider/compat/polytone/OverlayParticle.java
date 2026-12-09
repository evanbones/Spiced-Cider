package com.evandev.spicedcider.compat.polytone;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

public interface OverlayParticle {
    @Nullable
    BlockPos spicedcider$overlayHost();

    int spicedcider$overlayId();
}
