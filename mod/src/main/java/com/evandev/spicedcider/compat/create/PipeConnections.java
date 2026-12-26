package com.evandev.spicedcider.compat.create;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PipeConnections {
    @Nullable
    public static Direction.Axis axis(BlockState state) {
        return state.getBlock() instanceof IAxisPipe pipe ? pipe.getAxis(state) : FluidPropagator.getStraightPipeAxis(state);
    }
}
