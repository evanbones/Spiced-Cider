package com.evandev.spicedcider.mixin.minecraft;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.FeatureSorter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(value = FeatureSorter.class, priority = 800)
public class FeatureSorterOrderMixin {

    @ModifyVariable(method = "buildFeaturesPerStep", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static List<Object> spicedcider$stableBiomeOrder(List<Object> sources) {
        if (sources.size() < 2) return sources;
        List<Object> sorted = new ArrayList<>(sources);
        sorted.sort(Comparator.comparing(FeatureSorterOrderMixin::spicedcider$key));
        return sorted;
    }

    private static String spicedcider$key(Object source) {
        return source instanceof Holder<?> holder ? holder.unwrapKey().map(key -> key.location().toString()).orElse("") : "";
    }
}
