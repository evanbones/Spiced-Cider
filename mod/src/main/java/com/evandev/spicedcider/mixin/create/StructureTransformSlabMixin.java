package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.SlabRotation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("create")
@IfModLoaded("clutternomore")
@Mixin(value = StructureTransform.class, remap = false)
public abstract class StructureTransformSlabMixin {
    @WrapMethod(method = "apply(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;")
    private BlockState spicedcider$slabToVerticalSlab(BlockState state, Operation<BlockState> original) {
        StructureTransform transform = (StructureTransform) (Object) this;
        if (transform.rotationAxis != null && transform.rotationAxis != Direction.Axis.Y) {
            BlockState rotated = SlabRotation.rotate(state, facing -> transform.rotateFacing(transform.mirrorFacing(facing)));
            if (rotated != null) return rotated;
        }
        return original.call(state);
    }
}
