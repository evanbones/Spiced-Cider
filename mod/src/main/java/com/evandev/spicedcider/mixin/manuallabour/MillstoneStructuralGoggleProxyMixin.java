package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.compat.create.impl.millstone.MillstoneStructuralBlock;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("manual_labour")
@IfModLoaded("create")
@Mixin(value = MillstoneStructuralBlock.class, remap = false)
public class MillstoneStructuralGoggleProxyMixin implements IProxyHoveringInformation {

    @Override
    public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
        BlockPos master = MillstoneStructuralBlock.getMaster(level, pos, state);
        return master == null ? pos : master;
    }
}
