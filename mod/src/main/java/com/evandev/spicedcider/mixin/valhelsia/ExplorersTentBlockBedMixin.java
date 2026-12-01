package com.evandev.spicedcider.mixin.valhelsia;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.stal111.valhelsia_structures.common.block.ExplorersTentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("valhelsia_structures")
@Mixin(ExplorersTentBlock.class)
public class ExplorersTentBlockBedMixin {
    public Direction getBedDirection(BlockState state, LevelReader level, BlockPos pos) {
        return state.getValue(ExplorersTentBlock.FACING).getOpposite();
    }
}
