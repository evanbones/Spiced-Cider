package com.evandev.spicedcider.mixin.biolith;

import com.evandev.spicedcider.compat.biolith.FittestSearch;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.terraformersmc.biolith.api.biome.BiolithFittestNodes;
import com.terraformersmc.biolith.impl.compat.VanillaCompat;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("biolith")
@Mixin(value = VanillaCompat.class, remap = false)
public class VanillaCompatSearchMixin {

    @WrapOperation(
            method = "getBiome",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Climate$RTree;biolith$searchTreeGet(Lnet/minecraft/world/level/biome/Climate$TargetPoint;Lnet/minecraft/world/level/biome/Climate$DistanceMetric;)Lcom/terraformersmc/biolith/api/biome/BiolithFittestNodes;")
    )
    private static BiolithFittestNodes<Holder<Biome>> spicedcider$fasterSearch(Climate.RTree<Holder<Biome>> tree, Climate.TargetPoint point,
                                                                             Climate.DistanceMetric<Holder<Biome>> metric,
                                                                             Operation<BiolithFittestNodes<Holder<Biome>>> original) {
        BiolithFittestNodes<Holder<Biome>> found = FittestSearch.search(tree, point, metric);
        return found != null ? found : original.call(tree, point, metric);
    }
}
