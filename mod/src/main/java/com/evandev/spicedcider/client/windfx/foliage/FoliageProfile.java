package com.evandev.spicedcider.client.windfx.foliage;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public record FoliageProfile(ResourceLocation id, FoliageType type, int priority, boolean interactive,
                             float swayStart, float heightScale, float interactionHeightScale,
                             float swayStrength, float interactionStrength, Set<ResourceLocation> blocks,
                             Set<TagKey<Block>> tags) {

    public boolean plant() {
        return type.plant();
    }

    public boolean leaves() {
        return type.leaves();
    }

    public boolean column() {
        return type.column();
    }

    public boolean hanging() {
        return type.hanging();
    }

    public boolean coherent() {
        return type.coherent();
    }
}
