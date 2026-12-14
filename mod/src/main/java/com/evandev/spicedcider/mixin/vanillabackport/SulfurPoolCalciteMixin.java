package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.registries.blocks.ModBlocks;
import com.evandev.spicedcider.content.block.geyser.GeyserBlock;
import com.evandev.spicedcider.content.block.geyser.ThermalCalciteBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(LakeFeature.class)
public class SulfurPoolCalciteMixin {

    @WrapOperation(
            method = "place",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/WorldGenLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
            )
    )
    private boolean spicedcider$placeCalciteRingForSulfurPool(
            WorldGenLevel level,
            BlockPos pos,
            BlockState state,
            int flags,
            Operation<Boolean> original,
            FeaturePlaceContext<LakeFeature.Configuration> context
    ) {
        if (state.is(ModBlocks.SULFUR.get())) {
            int originY = context.origin().getY();
            long roll = (Mth.getSeed(pos.getX(), pos.getY(), pos.getZ()) >>> 16) & 15L;
            boolean thermal = ThermalCalciteBlock.generates();
            if (pos.getY() >= originY - 1 && pos.getY() <= originY) {
                state = thermal && roll < 2 ? spicedcider$thermalCalcite(level, pos) : Blocks.CALCITE.defaultBlockState();
            } else if (thermal && pos.getY() >= originY - 3 && roll < 1 && GeyserBlock.isWaterSource(level.getFluidState(pos.above()))) {
                state = spicedcider$thermalCalcite(level, pos);
            }
        }
        return original.call(level, pos, state, flags);
    }

    @Unique
    private static BlockState spicedcider$thermalCalcite(WorldGenLevel level, BlockPos pos) {
        BlockState thermal = com.evandev.spicedcider.registry.ModBlocks.THERMAL_CALCITE.get().defaultBlockState();
        return thermal.getBlock() instanceof GeyserBlock geyser ? geyser.withGeyserState(thermal, level, pos) : thermal;
    }
}
