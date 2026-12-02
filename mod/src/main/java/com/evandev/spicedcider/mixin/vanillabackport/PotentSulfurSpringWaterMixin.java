package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.level.blocks.PotentSulfurBlock;
import com.evandev.spicedcider.content.block.geyser.GeyserBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(PotentSulfurBlock.class)
public class PotentSulfurSpringWaterMixin {

    @WrapOperation(method = "validBlockState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isSourceOfType(Lnet/minecraft/world/level/material/Fluid;)Z"))
    private static boolean spicedcider$springWaterState(FluidState fluid, Fluid type, Operation<Boolean> original) {
        return original.call(fluid, type) || type == Fluids.WATER && GeyserBlock.isWaterSource(fluid);
    }

    @WrapOperation(method = "animateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isSourceOfType(Lnet/minecraft/world/level/material/Fluid;)Z"))
    private boolean spicedcider$springWaterBubbles(FluidState fluid, Fluid type, Operation<Boolean> original) {
        return original.call(fluid, type) || type == Fluids.WATER && GeyserBlock.isWaterSource(fluid);
    }
}
