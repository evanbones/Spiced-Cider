package com.evandev.spicedcider.compat.create.rollerdoor;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.AbstractMovingDoorBlock;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.RollerDoorBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;

public final class RollerDoorContraptions {

    public static void register() {
        BlockMovementChecks.registerMovementNecessaryCheck((state, level, pos) ->
                state.getBlock() instanceof AbstractMovingDoorBlock ? CheckResult.SUCCESS : CheckResult.PASS);
        BlockMovementChecks.registerMovementAllowedCheck((state, level, pos) ->
                state.getBlock() instanceof AbstractMovingDoorBlock ? CheckResult.SUCCESS : CheckResult.PASS);
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) -> {
            if (!(state.getBlock() instanceof AbstractMovingDoorBlock door)) return CheckResult.PASS;
            Direction above = door.getAboveDirection(state);
            if (direction == above) return CheckResult.SUCCESS;
            if (direction == above.getOpposite() && level.getBlockState(pos.relative(direction)).getBlock() instanceof AbstractMovingDoorBlock below && !below.isHeader()) {
                return CheckResult.SUCCESS;
            }
            if (door.isHeader() && door instanceof RollerDoorBlock && state.getValue(RollerDoorBlock.FACE) == AttachFace.WALL
                    && direction == state.getValue(RollerDoorBlock.FACING).getOpposite()) {
                return CheckResult.SUCCESS;
            }
            return CheckResult.PASS;
        });
        RollerDoorMovementBehaviour behaviour = new RollerDoorMovementBehaviour();
        for (var block : BuiltInRegistries.BLOCK) {
            if (block instanceof AbstractMovingDoorBlock door && door.isHeader()) MovementBehaviour.REGISTRY.register(block, behaviour);
        }
    }

    static boolean isSegment(BlockState state) {
        return state.getBlock() instanceof AbstractMovingDoorBlock door && !door.isHeader();
    }
}
