package com.evandev.spicedcider.compat.snowyspirit;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class GlowLightsLevel {
    public static final int BRIGHT = 10;

    public static BlockBehaviour.Properties apply(BlockBehaviour.Properties properties) {
        return properties.lightLevel(state -> SpicedCiderConfig.startupOr(SpicedCiderConfig.STARTUP.brightGlowLights, false) ? BRIGHT : 6);
    }
}
