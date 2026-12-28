package com.evandev.spicedcider.content.dripping;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class DryMortars {
    private static final ResourceLocation MORTAR = ResourceLocation.fromNamespaceAndPath("manual_labour", "mortar");

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.dryMortars, false);
    }

    public static boolean rejectsDrips(BlockState state) {
        return enabled() && MORTAR.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}
