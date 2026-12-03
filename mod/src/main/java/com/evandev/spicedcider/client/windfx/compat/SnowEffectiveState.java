package com.evandev.spicedcider.client.windfx.compat;

import com.evandev.spicedcider.client.windfx.foliage.FoliageShapes;
import com.evandev.spicedcider.compat.snowrealmagic.SnowContainedState;
import net.minecraft.world.level.block.Block;

public final class SnowEffectiveState {
    private static final ClassValue<Boolean> SNOW_BLOCK = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return type.getName().startsWith("snownee.snow.");
        }
    };

    public static void install() {
        FoliageShapes.setEffectiveState((level, pos, state) -> {
            Block block = state.getBlock();
            if (!SNOW_BLOCK.get(block.getClass()) || !state.hasBlockEntity()) return state;
            return SnowContainedState.unwrap(level, pos, state);
        });
    }
}
