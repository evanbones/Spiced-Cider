package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.level.block_entities.PotentSulfurBlockEntity;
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
@Mixin(PotentSulfurBlockEntity.class)
public class PotentSulfurBlockEntitySpringWaterMixin {

    @WrapOperation(method = {"findNoxiousGasSourceBlock", "isWater"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isSourceOfType(Lnet/minecraft/world/level/material/Fluid;)Z"))
    private static boolean spicedcider$springWaterColumn(FluidState fluid, Fluid type, Operation<Boolean> original) {
        return original.call(fluid, type) || type == Fluids.WATER && GeyserBlock.isWaterSource(fluid);
    }
}
