package com.evandev.spicedcider.mixin.offgrid;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import dev.tazer.offgrid.slab.MixedSlabBlock;
import dev.tazer.offgrid.slab.MixedSlabBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@IfModLoaded("offgrid")
@IfModLoaded("create")
@Mixin(MixedSlabBlockEntity.class)
public abstract class MixedSlabBlockEntityTransformMixin implements TransformableBlockEntity {
    @Shadow(remap = false)
    public abstract BlockState getFirst();

    @Shadow(remap = false)
    public abstract BlockState getSecond();

    @Shadow(remap = false)
    public abstract void setHalves(BlockState first, BlockState second);

    @Shadow(remap = false)
    public abstract void swapHalfEntities();

    @Override
    public void transform(BlockEntity be, StructureTransform transform) {
        BlockState first = getFirst();
        BlockState second = getSecond();
        if (first == null || second == null) return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(MixedSlabBlock.AXIS)) return;
        BlockPos positive = BlockPos.ZERO.relative(Direction.get(Direction.AxisDirection.POSITIVE, state.getValue(MixedSlabBlock.AXIS)));
        BlockPos before = transform.unapplyWithoutOffset(positive);
        boolean swap = before.getX() + before.getY() + before.getZ() < 0;
        BlockState newFirst = transform.apply(first);
        BlockState newSecond = transform.apply(second);
        if (swap) swapHalfEntities();
        setHalves(swap ? newSecond : newFirst, swap ? newFirst : newSecond);
    }
}
