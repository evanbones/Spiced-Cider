package com.evandev.spicedcider.content.roe;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.fml.ModList;

public enum RoeMedium {
    WATER,
    LAVA,
    TEARS;

    public static final TagKey<Fluid> DIMENSIONAL_TEARS = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("dimensional_tears", "dimensional_tears"));

    private static Boolean tearsLoaded;

    public boolean matches(FluidState fluid) {
        return switch (this) {
            case WATER -> fluid.is(FluidTags.WATER);
            case LAVA -> fluid.is(FluidTags.LAVA);
            case TEARS -> hasTears() ? fluid.is(DIMENSIONAL_TEARS) : fluid.is(FluidTags.WATER);
        };
    }

    private static boolean hasTears() {
        if (tearsLoaded == null) tearsLoaded = ModList.get().isLoaded("dimensional_tears");
        return tearsLoaded;
    }
}
