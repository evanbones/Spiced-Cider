package com.evandev.spicedcider.mixin.slimebiome;

import com.evandev.spicedcider.compat.slimebiome.ColoredOozes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.snowdropp.slimebiome.features.OozeFeature;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("slimebiome")
@IfModLoaded("slime_time")
@Mixin(OozeFeature.class)
public class OozeFeatureColorMixin {

    @ModifyArg(method = "place", at = @At(value = "INVOKE", target = "Lcom/snowdropp/slimebiome/features/OozeFeature;safeSetBlock(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Ljava/util/function/Predicate;)V"), index = 2)
    private BlockState spicedcider$matchSlimeColor(BlockState state) {
        return ColoredOozes.recolor(state);
    }

    @WrapOperation(method = {"place", "neighbourFaceSolid"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/core/Holder;)Z"))
    private static boolean spicedcider$countColoredOoze(BlockState state, Holder<Block> holder, Operation<Boolean> original) {
        return original.call(state, holder) || ColoredOozes.matches(state, holder);
    }
}
