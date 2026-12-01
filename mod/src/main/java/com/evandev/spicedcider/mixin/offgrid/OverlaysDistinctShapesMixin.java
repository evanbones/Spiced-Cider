package com.evandev.spicedcider.mixin.offgrid;

import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.Overlay;
import dev.tazer.offgrid.world.Overlays;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("offgrid")
@Mixin(value = Overlays.class, remap = false)
public class OverlaysDistinctShapesMixin {

    @WrapOperation(method = "obstructedInWorld", at = @At(value = "INVOKE", target = "Ldev/tazer/offgrid/world/Overlay;isSamePlacement(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)Z"))
    private static boolean spicedcider$distinctShapes(Overlay existing, BlockState state, Vec3 offset, Operation<Boolean> original) {
        if (!original.call(existing, state, offset)) return false;
        if (!state.is(ModTags.Blocks.SHAPE_DISTINCT_OVERLAYS)) return true;
        VoxelShape placed = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
        VoxelShape resident = existing.getState().getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
        return placed.isEmpty() || resident.isEmpty() || Shapes.joinIsNotEmpty(placed, resident, BooleanOp.AND);
    }
}
