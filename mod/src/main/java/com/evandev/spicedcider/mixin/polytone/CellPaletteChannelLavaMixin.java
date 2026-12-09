package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.polytone.content.shaders.voxel.CellPalette;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("polytone")
@IfModLoaded("spelunkery")
@Mixin(value = CellPalette.class, remap = false)
public class CellPaletteChannelLavaMixin {

    @WrapOperation(method = "paletteEntryOf", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"))
    private int spicedcider$lavaChannelEmission(BlockState state, Operation<Integer> original) {
        return ChannelWater.kind(state) == ChannelWater.Kind.LAVA ? 15 : original.call(state);
    }
}
