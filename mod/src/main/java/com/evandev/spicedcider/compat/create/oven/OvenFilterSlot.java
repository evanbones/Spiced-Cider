package com.evandev.spicedcider.compat.create.oven;

import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class OvenFilterSlot extends ValueBoxTransform {
    @Override
    public @Nullable Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof BrickOvenBlockEntity oven) || !oven.holdsFilter()) return null;
        double across = oven.cuboid().width() == 2 ? switch (state.getValue(CuboidBlock.FACING)) {
            case NORTH, EAST -> 16 - 3.5;
            default -> 3.5;
        } : 8;
        double height = oven.cuboid().width() == 1 ? 12.5 : 11.5;
        return rotateHorizontally(state, VecHelper.voxelSpace(across, height, 16.05));
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack poseStack) {
        poseStack.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(state.getValue(CuboidBlock.FACING)) + 180));
    }
}
