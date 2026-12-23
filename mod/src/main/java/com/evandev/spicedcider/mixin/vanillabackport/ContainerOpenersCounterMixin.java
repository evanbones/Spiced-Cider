package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.level.entities.mob.animal.golem.copper_golem.container.ContainerManager;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(ContainerOpenersCounter.class)
public class ContainerOpenersCounterMixin {

    @Shadow
    private int openCount;

    @ModifyExpressionValue(method = "recheckOpeners", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int spicedcider$countGolems(int players, Level level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) return players;
        for (LivingEntity user : ContainerManager.getEntitiesWithContainerOpen(blockEntity)) {
            if (!(user instanceof Player) && user.isAlive()) players++;
        }
        return players;
    }

    @WrapMethod(method = "decrementOpeners")
    private void spicedcider$keepOpenersPositive(Player player, Level level, BlockPos pos, BlockState state, Operation<Void> original) {
        if (openCount > 0) original.call(player, level, pos, state);
    }
}
