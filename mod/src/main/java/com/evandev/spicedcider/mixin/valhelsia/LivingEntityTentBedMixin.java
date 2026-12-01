package com.evandev.spicedcider.mixin.valhelsia;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.stal111.valhelsia_structures.common.block.ExplorersTentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("valhelsia_structures")
@Mixin(LivingEntity.class)
public abstract class LivingEntityTentBedMixin {
    @WrapMethod(method = "setPosToBed")
    private void spicedcider$sleepOnTentPillow(BlockPos pos, Operation<Void> original) {
        original.call(pos);
        LivingEntity entity = (LivingEntity) (Object) this;
        BlockState state = entity.level().getBlockState(pos);
        if (!(state.getBlock() instanceof ExplorersTentBlock)) return;
        Direction back = state.getValue(ExplorersTentBlock.FACING).getOpposite();
        entity.setPos(entity.getX() + back.getStepX() * 0.4, entity.getY(), entity.getZ() + back.getStepZ() * 0.4);
    }
}
