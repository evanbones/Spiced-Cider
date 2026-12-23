package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.level.entities.mob.animal.golem.copper_golem.container.ContainerOpenersCounterAdapter;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("vanillabackport")
@Mixin(ContainerOpenersCounterAdapter.class)
public class ContainerOpenersAdapterMixin {

    @WrapMethod(method = "incrementOpeners")
    private static void spicedcider$recheckGolemOpeners(ContainerOpenersCounter counter, LivingEntity entity, Level level, BlockPos pos, BlockState state, double range, Operation<Void> original) {
        original.call(counter, entity, level, pos, state, range);
        level.scheduleTick(pos, state.getBlock(), 5);
    }

    @WrapMethod(method = "decrementOpeners")
    private static void spicedcider$keepOpenersPositive(ContainerOpenersCounter counter, LivingEntity entity, Level level, BlockPos pos, BlockState state, Operation<Void> original) {
        if (counter.getOpenerCount() > 0) original.call(counter, entity, level, pos, state);
    }
}
