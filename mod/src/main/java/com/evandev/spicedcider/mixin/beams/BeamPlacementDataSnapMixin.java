package com.evandev.spicedcider.mixin.beams;

import com.evandev.spicedcider.compat.beams.BeamSnapping;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.attachment.BeamPlacementData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("beams")
@Mixin(value = BeamPlacementData.class, remap = false)
public class BeamPlacementDataSnapMixin {

    @ModifyReturnValue(method = "snapHit", at = @At("RETURN"))
    private static int[] spicedcider$snapToSurface(int[] original, @Local(argsOnly = true) Vec3 hit,
                                                   @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Direction face) {
        return BeamSnapping.snap(original, hit, pos, face);
    }

    @WrapMethod(method = "snapToWorld")
    private static Vec3 spicedcider$eighthDepth(BlockPos pos, Direction face, int u, int v, int d, Operation<Vec3> original) {
        return original.call(pos, face, u, v, 2).add(BeamSnapping.depthOffset(face, d));
    }
}
