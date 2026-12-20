package com.evandev.spicedcider.mixin.roxy;

import com.evandev.spicedcider.compat.voxy.LodLavaTiling;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("roxy")
@Mixin(targets = "me.cortex.voxy.client.core.model.ModelFactory", remap = false)
public class VoxyLavaModelFlagMixin {
    @Unique
    private static final boolean spicedcider$BIG_WATER = ModList.get().isLoaded("bigwater");

    @WrapOperation(method = "processTextureBakeResult", at = @At(value = "INVOKE", target = "Lorg/lwjgl/system/MemoryUtil;memPutInt(JI)V", ordinal = 2))
    private void spicedcider$flagLava(long address, int flags, Operation<Void> original, @Local(argsOnly = true) BlockState state) {
        if (spicedcider$BIG_WATER && state.getBlock() instanceof LiquidBlock && state.getFluidState().is(FluidTags.LAVA)) {
            flags |= LodLavaTiling.MODEL_FLAG;
        }
        original.call(address, flags);
    }
}
