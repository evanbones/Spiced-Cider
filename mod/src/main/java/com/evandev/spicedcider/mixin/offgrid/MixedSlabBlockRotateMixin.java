package com.evandev.spicedcider.mixin.offgrid;

import com.mojang.serialization.MapCodec;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.slab.MixedSlabBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("offgrid")
@Mixin(MixedSlabBlock.class)
public abstract class MixedSlabBlockRotateMixin extends BaseEntityBlock {
    protected MixedSlabBlockRotateMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation != Rotation.CLOCKWISE_90 && rotation != Rotation.COUNTERCLOCKWISE_90) return state;
        Direction.Axis axis = state.getValue(MixedSlabBlock.AXIS);
        if (axis == Direction.Axis.X) return state.setValue(MixedSlabBlock.AXIS, Direction.Axis.Z);
        if (axis == Direction.Axis.Z) return state.setValue(MixedSlabBlock.AXIS, Direction.Axis.X);
        return state;
    }
}
